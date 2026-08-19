package com.resolum.intiva.platform.finances.domain.services;

import com.resolum.intiva.platform.finances.domain.model.valueobjects.AnomalyDetectionResult;

import java.math.BigDecimal;

public interface SpendingAnomalyDetectionService {

    AnomalyDetectionResult analyze(
            Long ownerId,
            BigDecimal amount
    );
}