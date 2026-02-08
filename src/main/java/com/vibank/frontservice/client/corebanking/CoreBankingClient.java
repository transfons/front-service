package com.vibank.frontservice.client.corebanking;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(
        name = "core-banking",
        url = "${services.core-banking.base-url}"
)
public interface CoreBankingClient {

    @PostMapping("/internal/interest/daily")
    void applyDailyInterest();
}