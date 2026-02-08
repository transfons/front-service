package com.vibank.frontservice.dto;

public record AuthRegisterResponse(
        Long userId,
        String accessToken,
        String refreshToken
) {}