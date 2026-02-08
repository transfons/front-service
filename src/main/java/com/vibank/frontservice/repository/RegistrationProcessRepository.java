package com.vibank.frontservice.repository;

import com.vibank.frontservice.entity.RegistrationProcess;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RegistrationProcessRepository extends JpaRepository<RegistrationProcess, Long> {
    Optional<RegistrationProcess> findByAuthUserId(Long authUserId);
}