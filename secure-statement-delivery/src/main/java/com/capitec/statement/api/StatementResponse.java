package com.capitec.statement.api;

import com.capitec.statement.domain.StatementRecord;
import java.time.Instant;
import java.util.UUID;

public record StatementResponse(UUID id, String customerId, String accountId, String statementPeriod,
                               String originalFilename, long contentLength, Instant uploadedAt) {
    public static StatementResponse from(StatementRecord statement) {
        return new StatementResponse(statement.getId(), statement.getCustomerId(), statement.getAccountId(),
                statement.getStatementPeriod(), statement.getOriginalFilename(), statement.getContentLength(),
                statement.getUploadedAt());
    }
}