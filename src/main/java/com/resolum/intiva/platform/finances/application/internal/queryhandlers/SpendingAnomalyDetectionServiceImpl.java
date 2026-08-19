package com.resolum.intiva.platform.finances.application.internal.queryhandlers;

import com.resolum.intiva.platform.finances.domain.model.aggregates.Transaction;
import com.resolum.intiva.platform.finances.domain.model.valueobjects.AnomalyDetectionResult;
import com.resolum.intiva.platform.finances.domain.services.SpendingAnomalyDetectionService;
import com.resolum.intiva.platform.finances.infrastructure.persistence.jpa.repositories.TransactionRepository;
import com.resolum.intiva.platform.shared.domain.valueobjects.TransactionTypes;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class SpendingAnomalyDetectionServiceImpl
        implements SpendingAnomalyDetectionService {

    private static final int MINIMUM_HISTORY = 5;
    private static final int MAX_HISTORY = 20;
    private static final BigDecimal STANDARD_DEVIATION_MULTIPLIER =
            BigDecimal.valueOf(2);

    private final TransactionRepository transactionRepository;

    public SpendingAnomalyDetectionServiceImpl(
            TransactionRepository transactionRepository
    ) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public AnomalyDetectionResult analyze(
            Long ownerId,
            BigDecimal amount
    ) {

        if (ownerId == null) {
            throw new IllegalArgumentException("Owner ID cannot be null");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        List<Transaction> expenses =
                transactionRepository
                        .findTop20ByOwnerIdAndTransactionTypeOrderByCreatedAtDesc(
                                ownerId,
                                TransactionTypes.EXPENSE
                        );

        if (expenses.size() < MINIMUM_HISTORY) {

            return new AnomalyDetectionResult(
                    false,
                    amount,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    expenses.size(),
                    "Not enough transaction history to detect anomalies."
            );
        }

        List<BigDecimal> amounts = expenses.stream()
                .map(transaction -> transaction.getAmount().getAmount())
                .toList();

        BigDecimal average = calculateAverage(amounts);

        BigDecimal variance = amounts.stream()
                .map(value -> {
                    BigDecimal difference = value.subtract(average);

                    return difference.multiply(difference);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(
                        BigDecimal.valueOf(amounts.size()),
                        MathContext.DECIMAL128
                );

        BigDecimal standardDeviation =
                BigDecimal.valueOf(
                        Math.sqrt(variance.doubleValue())
                );

        BigDecimal threshold =
                average.add(
                        standardDeviation.multiply(
                                STANDARD_DEVIATION_MULTIPLIER
                        )
                );

        boolean anomaly =
                amount.compareTo(threshold) > 0;

        String message;

        if (anomaly) {

            message =
                    "Unusual spending detected. This transaction is significantly higher than your recent spending pattern.";

        } else {

            message =
                    "Transaction is within your normal spending pattern.";
        }

        return new AnomalyDetectionResult(
                anomaly,
                amount,
                average.setScale(2, RoundingMode.HALF_UP),
                standardDeviation.setScale(2, RoundingMode.HALF_UP),
                threshold.setScale(2, RoundingMode.HALF_UP),
                Math.min(expenses.size(), MAX_HISTORY),
                message
        );
    }

    private BigDecimal calculateAverage(
            List<BigDecimal> amounts
    ) {

        BigDecimal total =
                amounts.stream()
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(amounts.size()),
                MathContext.DECIMAL128
        );
    }
}