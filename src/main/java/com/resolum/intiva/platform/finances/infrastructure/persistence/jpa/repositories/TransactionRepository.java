package com.resolum.intiva.platform.finances.infrastructure.persistence.jpa.repositories;

import com.resolum.intiva.platform.finances.domain.model.aggregates.Transaction;
import com.resolum.intiva.platform.shared.domain.valueobjects.TransactionTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findTransactionByOwnerId(Long ownerId);

    List<Transaction> findTransactionByOwnerIdAndTransactionType(
            Long ownerId,
            TransactionTypes transactionType
    );

    List<Transaction> findTop5ByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<Transaction> findTop20ByOwnerIdAndTransactionTypeOrderByCreatedAtDesc(
            Long ownerId,
            TransactionTypes transactionType
    );

    Optional<Transaction> findByClientOperationId(String clientOperationId);

    boolean existsByClientOperationId(String clientOperationId);
}