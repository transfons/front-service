package com.vibank.frontservice.dto;

public record TransferResponse(
        String externalId,
        Long from,
        Long to,
        String status
) {}
