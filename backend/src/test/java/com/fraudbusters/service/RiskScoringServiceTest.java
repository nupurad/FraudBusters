package com.fraudbusters.service;

import com.fraudbusters.config.FraudRiskProperties;
import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.Transaction;
import com.fraudbusters.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskScoringServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    private RiskScoringService riskScoringService;

    @BeforeEach
    void setUp() {
        FraudRiskProperties fraudRiskProperties = new FraudRiskProperties();
        fraudRiskProperties.setHighThreshold(75);
        fraudRiskProperties.setMediumThreshold(40);
        fraudRiskProperties.setBlockThreshold(90);
        riskScoringService = new RiskScoringService(transactionRepository, fraudRiskProperties);
    }

    @Test
    void calculateScore_returnsLowRiskForTypicalTransaction() {
        Transaction transaction = new Transaction();
        transaction.setAccountId("acc-1");
        transaction.setAmount(new BigDecimal("100.00"));
        transaction.setCountryCode("US");
        transaction.setIpAddress("192.168.1.1");
        transaction.setDeviceId("device-1");
        transaction.setCreatedAt(Instant.now());

        when(transactionRepository.countByAccountIdAndCreatedAtAfter(eq("acc-1"), any()))
                .thenReturn(0L);

        int score = riskScoringService.calculateScore(transaction);

        assertThat(score).isLessThan(40);
        assertThat(riskScoringService.resolveRiskLevel(score)).isEqualTo(RiskLevel.LOW);
    }
}
