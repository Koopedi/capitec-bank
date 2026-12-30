package com.capitec.aggregation.api;

import com.capitec.aggregation.domain.TransactionCategory;
import com.capitec.aggregation.domain.TransactionRecord;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(UUID id, String sourceName, String sourceTransactionId, String customerId,
                                 String accountId, BigDecimal amount, String currency,
                                 TransactionCategory category, String description, Instant occurredAt) {
    public static TransactionResponse from(TransactionRecord transaction) {
        return new TransactionResponse(transaction.getId(), transaction.getSourceName(),
                transaction.getSourceTransactionId(), transaction.getCustomerId(), transaction.getAccountId(),
                transaction.getAmount(), transaction.getCurrency(), transaction.getCategory(),
                transaction.getDescription(), transaction.getOccurredAt());
    }
}