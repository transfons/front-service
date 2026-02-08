package com.vibank.frontservice.client.clientprofile;

import com.vibank.frontservice.dto.CreateClientProfileRequest;
import com.vibank.frontservice.dto.CreateClientProfileResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class ClientProfileHttpClient {

    private final RestClient clientProfileRestClient;

    public CreateClientProfileResponse createProfile(String idempotencyKey, CreateClientProfileRequest req) {
        return clientProfileRestClient.post()
                .uri("/clients")
                .header("Idempotency-Key", idempotencyKey)
                .body(req)
                .retrieve()
                .body(CreateClientProfileResponse.class);
    }
}