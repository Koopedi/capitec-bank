package com.capitec.fraud.dto;

import com.capitec.fraud.domain.AlertSeverity;
import java.time.Instant;
import java.util.UUID;

public record AlertResponse(UUID id, UUID transactionId, String externalTransactionId, String customerId,
                            String accountId, String ruleCode, AlertSeverity severity, String description,
                            Instant createdAt) { }