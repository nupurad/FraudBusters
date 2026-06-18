package com.fraudbusters.dto;

import com.fraudbusters.model.RiskLevel;

import java.time.Instant;

public record RiskScoreResponse(
        Long id,
        Long transactionId,
        String externalTransactionId,
        int score,
        RiskLevel riskLevel,
        String reason,
        Instant scoredAt
) {
}
