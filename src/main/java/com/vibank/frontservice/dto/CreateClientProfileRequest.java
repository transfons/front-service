package com.vibank.frontservice.dto;

public record CreateClientProfileRequest(
        Long authUserId,
        String firstName,
        String lastName,
        String phone,
        String email
) {}