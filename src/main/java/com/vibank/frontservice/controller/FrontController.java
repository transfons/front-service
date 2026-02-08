package com.vibank.frontservice.controller;

import com.vibank.frontservice.client.auth.AuthFeignClient;
import com.vibank.frontservice.client.clientprofile.ClientProfileHttpClient;
import com.vibank.frontservice.client.corebanking.CoreBankingClient;
import com.vibank.frontservice.dto.AuthRegisterRequest;
import com.vibank.frontservice.dto.AuthRegisterResponse;
import com.vibank.frontservice.dto.AuthValidateResponse;
import com.vibank.frontservice.dto.LoginRequest;
import com.vibank.frontservice.dto.RefreshRequest;
import com.vibank.frontservice.dto.RegistrationRequest;
import com.vibank.frontservice.dto.RegistrationResponse;
import com.vibank.frontservice.dto.TokenResponse;
import com.vibank.frontservice.logging.LogExecutionTime;
import com.vibank.frontservice.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FrontController {

    private final AuthFeignClient authFeignClient;
    private final RegistrationService registrationService;
    private final ClientProfileHttpClient clientProfileClient;
    private final CoreBankingClient coreBankingClient;

//    @LogExecutionTime
//    @PostMapping("/register")
//    public AuthRegisterResponse register(@RequestBody @Valid AuthRegisterRequest request) {
//        return authFeignClient.register(request);
//    }

    @LogExecutionTime
    @PostMapping("/register")
    public RegistrationResponse register(@RequestBody @Valid RegistrationRequest request) {
        return registrationService.register(request);
    }

    @LogExecutionTime
    @PostMapping("/login")
    public TokenResponse login(@RequestBody @Valid LoginRequest request) {
        return authFeignClient.login(request);
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String bearer) {
        authFeignClient.logout(bearer);
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return authFeignClient.refresh(request);
    }

    @PostMapping("/validate")
    public AuthValidateResponse validate(@RequestHeader(HttpHeaders.AUTHORIZATION) String bearer) {
        return authFeignClient.validate(bearer);
    }
}