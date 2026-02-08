package com.vibank.frontservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibank.frontservice.client.auth.AuthFeignClient;
import com.vibank.frontservice.dto.AuthRegisterRequest;
import com.vibank.frontservice.dto.AuthRegisterResponse;
import com.vibank.frontservice.dto.CreateClientProfileRequest;
import com.vibank.frontservice.dto.RegistrationRequest;
import com.vibank.frontservice.dto.RegistrationResponse;
import com.vibank.frontservice.entity.OutboxMessage;
import com.vibank.frontservice.entity.RegistrationProcess;
import com.vibank.frontservice.enums.StatusOutbox;
import com.vibank.frontservice.enums.StatusRegistration;
import com.vibank.frontservice.enums.TypeOutbox;
import com.vibank.frontservice.repository.OutboxMessageRepository;
import com.vibank.frontservice.repository.RegistrationProcessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final AuthFeignClient authFeignClient;
    private final RegistrationProcessRepository processRepo;
    private final OutboxMessageRepository outboxRepo;
    private final ObjectMapper objectMapper;

    @Transactional
    public RegistrationResponse register(RegistrationRequest req) {
        // 1) синхронно создаём пользователя в Auth
        AuthRegisterResponse auth = authFeignClient.register(new AuthRegisterRequest(req.username(), req.password()));
        Long authUserId = auth.userId();

        // 2) создаём процесс
        RegistrationProcess process = new RegistrationProcess();
        process.setAuthUserId(authUserId);
        process.setStatus(StatusRegistration.AUTH_DONE);
        processRepo.save(process);

        // 3) кладём outbox на создание профиля
        CreateClientProfileRequest payload = new CreateClientProfileRequest(
                authUserId,
                req.firstName(),
                req.lastName(),
                req.phone(),
                req.email()
        );

        String idempotencyKey = "reg-profile-" + authUserId;
        if (!outboxRepo.existsByIdempotencyKey(idempotencyKey)) {
            OutboxMessage msg = new OutboxMessage();
            msg.setType(TypeOutbox.CLIENT_PROFILE_CREATE);
            msg.setStatus(StatusOutbox.NEW);
            msg.setIdempotencyKey(idempotencyKey);
            msg.setRegistrationProcess(process);

            msg.setPayload(toJsonNode(payload));
            msg.setAttempts(0);
            msg.setNextAttemptAt(Instant.now());
            outboxRepo.save(msg);
        }

        // 4) возвращаем токены сразу (профиль создастся асинхронно)
        return new RegistrationResponse(authUserId, auth.accessToken(), auth.refreshToken());
    }

    private JsonNode toJsonNode(Object o) {
        try {
            return objectMapper.valueToTree(o);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot serialize outbox payload", e);
        }
    }
}