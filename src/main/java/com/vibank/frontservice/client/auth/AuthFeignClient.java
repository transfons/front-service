package com.vibank.frontservice.client.auth;

import com.vibank.frontservice.dto.AuthRegisterRequest;
import com.vibank.frontservice.dto.AuthRegisterResponse;
import com.vibank.frontservice.dto.AuthValidateResponse;
import com.vibank.frontservice.dto.LoginRequest;
import com.vibank.frontservice.dto.RefreshRequest;
import com.vibank.frontservice.dto.TokenResponse;
import com.vibank.frontservice.logging.LogExecutionTime;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth", url = "${services.auth.base-url}")
public interface AuthFeignClient {

    @LogExecutionTime
    @PostMapping("/auth/register")
    AuthRegisterResponse register(@RequestBody AuthRegisterRequest request);

    @LogExecutionTime
    @PostMapping("/auth/login")
    TokenResponse login(@RequestBody LoginRequest request);

    @PostMapping("/auth/logout")
    void logout(@RequestHeader("Authorization") String bearer);

    @PostMapping("/auth/validate")
    AuthValidateResponse validate(@RequestHeader("Authorization") String bearerToken);

    @PostMapping("/auth/refresh")
    TokenResponse refresh(@RequestBody RefreshRequest request);
}