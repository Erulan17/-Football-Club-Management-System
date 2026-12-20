package com.footballclub.repository;

import com.footballclub.entity.RegistrationRequest;
import com.footballclub.entity.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<RegistrationRequest, Long> {

    List<RegistrationRequest> findAllByOrderByCreatedAtDesc();

    List<RegistrationRequest> findByStatusOrderByCreatedAtDesc(RegistrationStatus status);

    List<RegistrationRequest> findTop5ByOrderByCreatedAtDesc();

    long countByStatus(RegistrationStatus status);

    List<RegistrationRequest> findByCreatedPlayerId(Long playerId);

    boolean existsByEmailIgnoreCaseAndStatus(String email, RegistrationStatus status);
}
