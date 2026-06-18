package com.fraudbusters.controller;

import com.fraudbusters.dto.FraudAlertResponse;
import com.fraudbusters.model.AlertStatus;
import com.fraudbusters.service.FraudDetectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fraud-alerts")
public class FraudAlertController {

    private final FraudDetectionService fraudDetectionService;

    public FraudAlertController(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @GetMapping
    public ResponseEntity<List<FraudAlertResponse>> getAlerts(
            @RequestParam(required = false) AlertStatus status) {
        return ResponseEntity.ok(fraudDetectionService.getAlerts(status));
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<FraudAlertResponse> resolveAlert(
            @PathVariable Long id,
            @RequestParam AlertStatus status) {
        return ResponseEntity.ok(fraudDetectionService.resolveAlert(id, status));
    }
}
