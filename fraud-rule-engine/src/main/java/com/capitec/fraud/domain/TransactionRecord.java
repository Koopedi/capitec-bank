package com.capitec.fraud.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "transactions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TransactionRecord {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;
    @Column(name = "external_transaction_id", nullable = false, unique = true, length = 100)
    private String externalTransactionId;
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
    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;
    @Column(name = "received_at", nullable = false)
    private Instant receivedAt;

    public TransactionRecord(String externalTransactionId, String customerId, String accountId, BigDecimal amount,
                             String currency, TransactionCategory category, Instant occurredAt) {
        this.externalTransactionId = externalTransactionId;
        this.customerId = customerId;
        this.accountId = accountId;
        this.amount = amount;
        this.currency = currency;
        this.category = category;
        this.occurredAt = occurredAt;
        this.receivedAt = Instant.now();
    }

}