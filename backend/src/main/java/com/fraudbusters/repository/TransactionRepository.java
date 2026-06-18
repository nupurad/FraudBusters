package com.fraudbusters.repository;

import com.fraudbusters.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByExternalId(String externalId);

    long countByAccountIdAndCreatedAtAfter(String accountId, java.time.Instant since);
}
