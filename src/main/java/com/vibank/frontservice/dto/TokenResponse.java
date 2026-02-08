package com.vibank.frontservice.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {}