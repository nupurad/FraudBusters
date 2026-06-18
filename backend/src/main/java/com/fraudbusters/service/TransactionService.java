package com.fraudbusters.service;

import com.fraudbusters.config.FraudRiskProperties;
import com.fraudbusters.dto.RiskScoreResponse;
import com.fraudbusters.dto.TransactionRequest;
import com.fraudbusters.dto.TransactionResponse;
import com.fraudbusters.exception.DuplicateResourceException;
import com.fraudbusters.exception.ResourceNotFoundException;
import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.RiskScore;
import com.fraudbusters.model.Transaction;
import com.fraudbusters.model.TransactionStatus;
import com.fraudbusters.repository.RiskScoreRepository;
import com.fraudbusters.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final RiskScoreRepository riskScoreRepository;
    private final RiskScoringService riskScoringService;
    private final FraudDetectionService fraudDetectionService;
    private final FraudRiskProperties fraudRiskProperties;

    public TransactionService(
            TransactionRepository transactionRepository,
            RiskScoreRepository riskScoreRepository,
            RiskScoringService riskScoringService,
            FraudDetectionService fraudDetectionService,
            FraudRiskProperties fraudRiskProperties) {
        this.transactionRepository = transactionRepository;
        this.riskScoreRepository = riskScoreRepository;
        this.riskScoringService = riskScoringService;
        this.fraudDetectionService = fraudDetectionService;
        this.fraudRiskProperties = fraudRiskProperties;
    }

    @Transactional
    public TransactionResponse submitTransaction(TransactionRequest request) {
        transactionRepository.findByExternalId(request.externalId())
                .ifPresent(existing -> {
                    throw new DuplicateResourceException(
                            "Transaction already exists with externalId: " + request.externalId());
                });

        Transaction transaction = new Transaction();
        transaction.setExternalId(request.externalId());
        transaction.setAccountId(request.accountId());
        transaction.setMerchantId(request.merchantId());
        transaction.setAmount(request.amount());
        transaction.setCurrency(request.currency());
        transaction.setIpAddress(request.ipAddress());
        transaction.setDeviceId(request.deviceId());
        transaction.setCountryCode(request.countryCode());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setCreatedAt(Instant.now());

        transaction = transactionRepository.save(transaction);

        int score = riskScoringService.calculateScore(transaction);
        RiskLevel riskLevel = riskScoringService.resolveRiskLevel(score);

        RiskScore riskScore = new RiskScore();
        riskScore.setTransaction(transaction);
        riskScore.setScore(score);
        riskScore.setRiskLevel(riskLevel);
        riskScore.setReason(riskScoringService.buildReason(score, riskLevel));
        riskScore.setScoredAt(Instant.now());
        riskScoreRepository.save(riskScore);

        transaction.setStatus(resolveStatus(score, riskLevel));
        transaction = transactionRepository.save(transaction);

        fraudDetectionService.evaluate(transaction, riskScore);

        return toResponse(transaction, riskScore);
    }

    @Transactional(readOnly = true)
    public TransactionResponse getTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
        RiskScore riskScore = riskScoreRepository.findByTransactionId(id).orElse(null);
        return toResponse(transaction, riskScore);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(transaction -> {
                    RiskScore riskScore = riskScoreRepository.findByTransactionId(transaction.getId()).orElse(null);
                    return toResponse(transaction, riskScore);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public RiskScoreResponse getRiskScore(Long transactionId) {
        RiskScore riskScore = riskScoreRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Risk score not found for transaction: " + transactionId));
        return toRiskScoreResponse(riskScore);
    }

    private TransactionStatus resolveStatus(int score, RiskLevel riskLevel) {
        if (score >= fraudRiskProperties.getBlockThreshold()) {
            return TransactionStatus.BLOCKED;
        }
        if (riskLevel == RiskLevel.HIGH || riskLevel == RiskLevel.CRITICAL) {
            return TransactionStatus.REVIEW;
        }
        return TransactionStatus.APPROVED;
    }

    private TransactionResponse toResponse(Transaction transaction, RiskScore riskScore) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getExternalId(),
                transaction.getAccountId(),
                transaction.getMerchantId(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getStatus(),
                riskScore != null ? riskScore.getScore() : null,
                riskScore != null ? riskScore.getRiskLevel() : null,
                transaction.getCreatedAt()
        );
    }

    private RiskScoreResponse toRiskScoreResponse(RiskScore riskScore) {
        return new RiskScoreResponse(
                riskScore.getId(),
                riskScore.getTransaction().getId(),
                riskScore.getTransaction().getExternalId(),
                riskScore.getScore(),
                riskScore.getRiskLevel(),
                riskScore.getReason(),
                riskScore.getScoredAt()
        );
    }
}
