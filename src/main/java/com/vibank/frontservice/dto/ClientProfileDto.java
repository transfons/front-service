package com.vibank.frontservice.dto;

public record ClientProfileDto(
        String clientUuid,
        String firstName,
        String lastName,
        String phone,
        String email
) {}