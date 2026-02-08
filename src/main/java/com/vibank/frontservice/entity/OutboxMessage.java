package com.vibank.frontservice.entity;

import com.fasterxml.jackson.databind.JsonNode;
import com.vibank.frontservice.enums.StatusOutbox;
import com.vibank.frontservice.enums.TypeOutbox;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Setter
@Getter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "outbox_message",
        indexes = {
                @Index(name = "ix_outbox_status_next_attempt", columnList = "status,next_attempt_at"),
                @Index(name = "ix_outbox_reg_process", columnList = "registration_process_id"),
                @Index(name = "ix_outbox_type", columnList = "type")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_outbox_idempotency", columnNames = {"idempotency_key"})
        }
)
public class OutboxMessage extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 30)
    private TypeOutbox type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusOutbox status;

    @Column(name = "idempotency_key", nullable = false, length = 120)
    private String idempotencyKey;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false, columnDefinition = "jsonb")
    private JsonNode payload;

    @Column(name = "attempts", nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_process_id", nullable = false)
    private RegistrationProcess registrationProcess;

    @PrePersist
    public void prePersist() {
        if (nextAttemptAt == null) nextAttemptAt = Instant.now();
        if (status == null) status = StatusOutbox.NEW;
    }

    public void incrementAttempts() {
        this.attempts += 1;
    }
}