package com.vibank.frontservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull Long from,
        @NotNull Long to,
        @NotNull @Positive BigDecimal amount
) {}