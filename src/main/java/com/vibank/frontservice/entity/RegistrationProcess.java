package com.vibank.frontservice.entity;

import com.vibank.frontservice.enums.StatusRegistration;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "registration_process",
        indexes = {
                @Index(name = "ix_reg_process_status", columnList = "status"),
                @Index(name = "ix_reg_process_auth_user_id", columnList = "auth_user_id")
        }
)
public class RegistrationProcess extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusRegistration status;

    @Column(name = "auth_user_id", nullable = false)
    private Long authUserId;

    @Column(name = "last_error", nullable = false, length = 20)
    private String lastError;
}