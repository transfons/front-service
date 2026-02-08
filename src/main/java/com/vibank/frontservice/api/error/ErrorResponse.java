package com.vibank.frontservice.api.error;

public record ErrorResponse(
        String code,
        String message
) {}