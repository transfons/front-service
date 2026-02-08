package com.vibank.frontservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegistrationRequest(
        @NotBlank String username,
        @NotBlank String password,

        @NotBlank String firstName,
        @NotBlank String lastName,

        @NotBlank String phone,
        @Email @NotBlank String email
) {}