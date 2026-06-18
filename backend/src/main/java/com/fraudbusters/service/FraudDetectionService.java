package com.fraudbusters.service;

import com.fraudbusters.config.FraudRiskProperties;
import com.fraudbusters.dto.FraudAlertResponse;
import com.fraudbusters.exception.ResourceNotFoundException;
import com.fraudbusters.model.AlertStatus;
import com.fraudbusters.model.FraudAlert;
import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.RiskScore;
import com.fraudbusters.model.Transaction;
import com.fraudbusters.repository.FraudAlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class FraudDetectionService {

    private final FraudAlertRepository fraudAlertRepository;
    private final FraudRiskProperties fraudRiskProperties;

    public FraudDetectionService(FraudAlertRepository fraudAlertRepository, FraudRiskProperties fraudRiskProperties) {
        this.fraudAlertRepository = fraudAlertRepository;
        this.fraudRiskProperties = fraudRiskProperties;
    }

    @Transactional
    public List<FraudAlert> evaluate(Transaction transaction, RiskScore riskScore) {
        List<FraudAlert> alerts = new ArrayList<>();
        Instant now = Instant.now();

        if (riskScore.getScore() >= fraudRiskProperties.getBlockThreshold()) {
            alerts.add(createAlert(transaction, "HIGH_RISK_SCORE",
                    "Transaction blocked due to critical risk score: " + riskScore.getScore(), now));
        }

        if (riskScore.getRiskLevel() == RiskLevel.HIGH || riskScore.getRiskLevel() == RiskLevel.CRITICAL) {
            alerts.add(createAlert(transaction, "ELEVATED_RISK",
                    "Transaction flagged for manual review", now));
        }

        if (transaction.getIpAddress() == null) {
            alerts.add(createAlert(transaction, "MISSING_IP",
                    "Transaction submitted without IP address", now));
        }

        return fraudAlertRepository.saveAll(alerts);
    }

    @Transactional(readOnly = true)
    public List<FraudAlertResponse> getAlerts(AlertStatus status) {
        List<FraudAlert> alerts = status == null
                ? fraudAlertRepository.findAll()
                : fraudAlertRepository.findByStatus(status);
        return alerts.stream().map(this::toResponse).toList();
    }

    @Transactional
    public FraudAlertResponse resolveAlert(Long alertId, AlertStatus status) {
        FraudAlert alert = fraudAlertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Fraud alert not found: " + alertId));

        alert.setStatus(status);
        alert.setResolvedAt(Instant.now());
        return toResponse(fraudAlertRepository.save(alert));
    }

    private FraudAlert createAlert(Transaction transaction, String rule, String description, Instant createdAt) {
        FraudAlert alert = new FraudAlert();
        alert.setTransaction(transaction);
        alert.setRuleTriggered(rule);
        alert.setDescription(description);
        alert.setStatus(AlertStatus.OPEN);
        alert.setCreatedAt(createdAt);
        return alert;
    }

    private FraudAlertResponse toResponse(FraudAlert alert) {
        return new FraudAlertResponse(
                alert.getId(),
                alert.getTransaction().getId(),
                alert.getTransaction().getExternalId(),
                alert.getRuleTriggered(),
                alert.getDescription(),
                alert.getStatus(),
                alert.getCreatedAt(),
                alert.getResolvedAt()
        );
    }
}
