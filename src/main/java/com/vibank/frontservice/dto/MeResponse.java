package com.vibank.frontservice.dto;

import java.util.List;

public record MeResponse(
        ClientProfileDto profile,
        List<AccountDto> accounts
) {}