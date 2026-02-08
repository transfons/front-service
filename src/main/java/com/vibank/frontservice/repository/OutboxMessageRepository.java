package com.vibank.frontservice.repository;

import com.vibank.frontservice.entity.OutboxMessage;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select m from OutboxMessage m
        where m.status in (
          com.vibank.frontservice.enums.StatusOutbox.NEW,
          com.vibank.frontservice.enums.StatusOutbox.ERROR
        )
          and m.nextAttemptAt <= :now
        order by m.createdAt asc
        """)
    List<OutboxMessage> lockBatchToSend(@Param("now") Instant now,
                                        Pageable pageable);

    boolean existsByIdempotencyKey(String idempotencyKey);
}