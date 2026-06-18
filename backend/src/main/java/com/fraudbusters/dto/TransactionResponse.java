package com.fraudbusters.dto;

import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        String externalId,
        String accountId,
        String merchantId,
        BigDecimal amount,
        String currency,
        TransactionStatus status,
        Integer riskScore,
        RiskLevel riskLevel,
        Instant createdAt
) {
}
