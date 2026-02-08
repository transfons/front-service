package com.vibank.frontservice.dto;

public record RegistrationResponse(
        Long authUserId,
        String accessToken,
        String refreshToken
) {}