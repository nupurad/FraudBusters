package com.fraudbusters.repository;

import com.fraudbusters.model.RiskScore;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RiskScoreRepository extends JpaRepository<RiskScore, Long> {

    Optional<RiskScore> findByTransactionId(Long transactionId);
}
