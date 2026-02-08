package com.vibank.frontservice.service.outbox;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vibank.frontservice.client.clientprofile.ClientProfileHttpClient;
import com.vibank.frontservice.dto.CreateClientProfileRequest;
import com.vibank.frontservice.dto.CreateClientProfileResponse;
import com.vibank.frontservice.entity.OutboxMessage;
import com.vibank.frontservice.entity.RegistrationProcess;
import com.vibank.frontservice.enums.StatusRegistration;
import com.vibank.frontservice.repository.OutboxMessageRepository;
import com.vibank.frontservice.repository.RegistrationProcessRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxDispatcher {

    private final OutboxMessageRepository outboxRepo;
    private final RegistrationProcessRepository processRepo;
    private final ClientProfileHttpClient clientProfileHttpClient;
    private final ObjectMapper objectMapper;
    private final OutboxMessageHelper helper;

    @Scheduled(fixedDelayString = "${app.outbox.poll-ms:1000}")
    @Transactional
    public void dispatch() {
        List<OutboxMessage> batch = outboxRepo.lockBatchToSend(Instant.now(), PageRequest.of(0, 50));
        for (OutboxMessage msg : batch) {
            handle(msg);
        }
    }

    private void handle(OutboxMessage msg) {
        helper.markProcessing(msg);

        try {
            switch (msg.getType()) {
                case CLIENT_PROFILE_CREATE -> sendCreateProfile(msg);
                case AUTH_DISABLE_USER -> sendAuthDisable(msg);
            }

            helper.markSent(msg);

        } catch (Exception ex) {
            helper.markErrorOrDead(msg, ex);

            log.warn("Outbox send failed: id={}, type={}, attempts={}, err={}",
                    msg.getId(), msg.getType(), msg.getAttempts(), ex.toString());
        }
    }

    private void sendCreateProfile(OutboxMessage msg) throws Exception {
        CreateClientProfileRequest payload = objectMapper.treeToValue(msg.getPayload(), CreateClientProfileRequest.class);

        CreateClientProfileResponse response = clientProfileHttpClient.createProfile(msg.getIdempotencyKey(), payload);

        RegistrationProcess process = msg.getRegistrationProcess();
        process.setStatus(StatusRegistration.COMPLETED);
        processRepo.save(process);
    }

    private void sendAuthDisable(OutboxMessage msg) {
        // НА БУДУЩЕЕ, КОМПЕНСАЦИЯ
    }
}