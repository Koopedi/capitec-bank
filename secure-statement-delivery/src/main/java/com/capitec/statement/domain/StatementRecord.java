package com.capitec.statement.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "statements")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StatementRecord {
    @Id
    private UUID id;
    @Column(name = "customer_id", nullable = false, length = 100)
    private String customerId;
    @Column(name = "account_id", nullable = false, length = 100)
    private String accountId;
    @Column(name = "statement_period", nullable = false, length = 20)
    private String statementPeriod;
    @Column(name = "original_filename", nullable = false, length = 120)
    private String originalFilename;
    @Column(name = "content_length", nullable = false)
    private long contentLength;
    @Column(name = "uploaded_at", nullable = false)
    private Instant uploadedAt;

    public StatementRecord(UUID id, String customerId, String accountId, String statementPeriod,
                           String originalFilename, long contentLength) {
        this.id = id;
        this.customerId = customerId;
        this.accountId = accountId;
        this.statementPeriod = statementPeriod;
        this.originalFilename = originalFilename;
        this.contentLength = contentLength;
        this.uploadedAt = Instant.now();
    }
}