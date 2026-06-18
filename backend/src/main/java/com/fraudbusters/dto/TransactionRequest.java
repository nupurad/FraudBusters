package com.fraudbusters.dto;

import com.fraudbusters.model.RiskLevel;
import com.fraudbusters.model.TransactionStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionRequest(
        @NotBlank String externalId,
        @NotBlank String accountId,
        @NotBlank String merchantId,
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount,
        @NotBlank @Size(min = 3, max = 3) String currency,
        String ipAddress,
        String deviceId,
        String countryCode
) {
}
