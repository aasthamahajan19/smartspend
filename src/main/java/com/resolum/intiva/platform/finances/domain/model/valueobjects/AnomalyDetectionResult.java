package com.resolum.intiva.platform.finances.domain.model.valueobjects;

import java.math.BigDecimal;

public record AnomalyDetectionResult(
        boolean anomaly,
        BigDecimal amount,
        BigDecimal averageAmount,
        BigDecimal standardDeviation,
        BigDecimal threshold,
        int transactionCount,
        String message
) {
}