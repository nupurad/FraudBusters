package com.fraudbusters.controller;

import com.fraudbusters.dto.RiskScoreResponse;
import com.fraudbusters.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/risk-scores")
public class RiskScoreController {

    private final TransactionService transactionService;

    public RiskScoreController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<RiskScoreResponse> getRiskScore(@PathVariable Long transactionId) {
        return ResponseEntity.ok(transactionService.getRiskScore(transactionId));
    }
}
