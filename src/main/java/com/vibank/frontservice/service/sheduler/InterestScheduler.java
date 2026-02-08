package com.vibank.frontservice.service.sheduler;

import com.vibank.frontservice.client.corebanking.CoreBankingClient;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InterestScheduler {

    private final CoreBankingClient coreBankingClient;

    @Scheduled(cron = "${app.interest.cron:0 0 1 * * *}", zone = "${app.interest.zone:UTC}")
    public void runDailyInterest() {
        coreBankingClient.applyDailyInterest();
    }
}