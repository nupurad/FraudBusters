package com.fraudbusters.repository;

import com.fraudbusters.model.AlertStatus;
import com.fraudbusters.model.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, Long> {

    List<FraudAlert> findByStatus(AlertStatus status);

    List<FraudAlert> findByTransactionId(Long transactionId);
}
