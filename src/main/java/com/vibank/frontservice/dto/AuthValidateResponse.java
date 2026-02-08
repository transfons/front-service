package com.vibank.frontservice.dto;

import java.util.List;

public record AuthValidateResponse(
        Long userId,
        String username,
        List<String> roles,
        Long sid,
        boolean valid
) {}