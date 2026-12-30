package com.capitec.fraud.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "fraud_alerts", uniqueConstraints = @UniqueConstraint(columnNames = {"transaction_id", "rule_code"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FraudAlert {
    @Id @GeneratedValue @UuidGenerator
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "transaction_id", nullable = false)
    private TransactionRecord transaction;
    @Column(name = "rule_code", nullable = false, length = 50)
    private String ruleCode;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private AlertSeverity severity;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public FraudAlert(TransactionRecord transaction, String ruleCode, AlertSeverity severity, String description) {
        this.transaction = transaction;
        this.ruleCode = ruleCode;
        this.severity = severity;
        this.description = description;
        this.createdAt = Instant.now();
    }
}