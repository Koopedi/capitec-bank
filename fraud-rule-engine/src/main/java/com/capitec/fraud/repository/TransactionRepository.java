package com.capitec.fraud.repository;

import com.capitec.fraud.domain.TransactionRecord;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<TransactionRecord, UUID> {
    boolean existsByExternalTransactionId(String externalTransactionId);
    long countByAccountIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            String accountId, Instant windowStart, Instant occurredAt);
}