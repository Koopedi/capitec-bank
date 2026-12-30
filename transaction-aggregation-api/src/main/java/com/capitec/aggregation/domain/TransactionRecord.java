package com.capitec.aggregation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "transactions", uniqueConstraints =
        @UniqueConstraint(columnNames = {"source_name", "source_transaction_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionRecord {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;
    @Column(name = "source_name", nullable = false, length = 50)
    private String sourceName;
    @Column(name = "source_transaction_id", nullable = false, length = 100)
    private String sourceTransactionId;
    @Column(name = "customer_id", nullable = false, length = 100)
    private String customerId;
    @Column(name = "account_id", nullable = false, length = 100)
    private String accountId;
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
    private TransactionCategory category;
    @Column(nullable = false, length = 250)
    private String description;
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(name = "imported_at", nullable = false)
    private Instant importedAt;

    public TransactionRecord(String sourceName, String sourceTransactionId, String customerId, String accountId,
                             BigDecimal amount, String currency, TransactionCategory category,
                             String description, Instant occurredAt) {
        this.sourceName = sourceName;
        this.sourceTransactionId = sourceTransactionId;
        this.customerId = customerId;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.description = description;
        this.occurredAt = occurredAt;
        this.importedAt = Instant.now();
    }
}