package com.vibank.frontservice.service.outbox;

import com.vibank.frontservice.entity.OutboxMessage;
import com.vibank.frontservice.enums.StatusOutbox;
import com.vibank.frontservice.repository.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
@RequiredArgsConstructor
public class OutboxMessageHelper {

    private static final int MAX_ATTEMPTS = 10;
    private static final int ATTEMPT_MAX_SECONDS = 300;
    private static final int ERROR_MAX_LEN = 500;

    private final OutboxMessageRepository outboxRepo;

    public void markProcessing(OutboxMessage msg) {
        msg.setStatus(StatusOutbox.PROCESSING);
        msg.incrementAttempts();
        outboxRepo.save(msg);
    }

    public void markSent(OutboxMessage msg) {
        msg.setStatus(StatusOutbox.SENT);
        msg.setLastError(null);
        outboxRepo.save(msg);
    }

    public void markErrorOrDead(OutboxMessage msg, Exception e) {
        String err = shortError(e);
        msg.setLastError(err);

        if (msg.getAttempts() >= MAX_ATTEMPTS) {
            msg.setStatus(StatusOutbox.DEAD);
            msg.setNextAttemptAt(Instant.now());
        } else {
            msg.setStatus(StatusOutbox.ERROR);
            msg.setNextAttemptAt(calcNextAttempt(msg.getAttempts(), Instant.now()));
        }
        outboxRepo.save(msg);
    }

    private Instant calcNextAttempt(int attempts, Instant now) {
        long seconds = Math.min((long) Math.pow(2, Math.max(1, attempts)), ATTEMPT_MAX_SECONDS);
        return now.plus(Duration.ofSeconds(seconds));
    }

    private String shortError(Exception e) {
        String m = e.getMessage();
        if (m == null) m = e.getClass().getSimpleName();
        return m.length() > 500 ? m.substring(0, ERROR_MAX_LEN) : m;
    }
}