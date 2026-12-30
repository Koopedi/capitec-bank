package com.capitec.aggregation.source;

import java.math.BigDecimal;
import java.time.Instant;

public record SourceTransaction(String sourceTransactionId, String customerId, String accountId,
                                BigDecimal amount, String currency, String description, Instant occurredAt) { }