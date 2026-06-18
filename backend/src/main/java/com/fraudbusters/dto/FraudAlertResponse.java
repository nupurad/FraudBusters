package com.fraudbusters.dto;

import com.fraudbusters.model.AlertStatus;

import java.time.Instant;

public record FraudAlertResponse(
        Long id,
        Long transactionId,
        String externalTransactionId,
        String ruleTriggered,
        String description,
        AlertStatus status,
        Instant createdAt,
        Instant resolvedAt
) {
}
