package com.fraudbusters.service;

import com.fraudbusters.config.FraudRiskProperties;
import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.Transaction;
import com.fraudbusters.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class RiskScoringService {

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = new BigDecimal("10000");

    private final TransactionRepository transactionRepository;
    private final FraudRiskProperties fraudRiskProperties;

    public RiskScoringService(TransactionRepository transactionRepository, FraudRiskProperties fraudRiskProperties) {
        this.transactionRepository = transactionRepository;
        this.fraudRiskProperties = fraudRiskProperties;
    }

    public int calculateScore(Transaction transaction) {
        int score = 0;

        if (transaction.getAmount().compareTo(HIGH_AMOUNT_THRESHOLD) >= 0) {
            score += 35;
        } else if (transaction.getAmount().compareTo(new BigDecimal("5000")) >= 0) {
            score += 20;
        }

        if (transaction.getCountryCode() != null && !"US".equalsIgnoreCase(transaction.getCountryCode())) {
            score += 15;
        }

        if (transaction.getIpAddress() == null || transaction.getDeviceId() == null) {
            score += 10;
        }

        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        long recentCount = transactionRepository.countByAccountIdAndCreatedAtAfter(
                transaction.getAccountId(), oneHourAgo);
        if (recentCount >= 5) {
            score += 25;
        }

        return Math.min(score, 100);
    }

    public RiskLevel resolveRiskLevel(int score) {
        if (score >= fraudRiskProperties.getBlockThreshold()) {
            return RiskLevel.CRITICAL;
        }
        if (score >= fraudRiskProperties.getHighThreshold()) {
            return RiskLevel.HIGH;
        }
        if (score >= fraudRiskProperties.getMediumThreshold()) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }

    public String buildReason(int score, RiskLevel riskLevel) {
        return "Computed risk score %d mapped to %s risk level".formatted(score, riskLevel);
    }
}
