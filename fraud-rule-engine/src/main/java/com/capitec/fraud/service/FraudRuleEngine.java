package com.capitec.fraud.service;

import com.capitec.fraud.config.FraudRuleProperties;
import com.capitec.fraud.domain.AlertSeverity;
import com.capitec.fraud.domain.FraudAlert;
import com.capitec.fraud.domain.TransactionRecord;
import com.capitec.fraud.repository.TransactionRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FraudRuleEngine {
    private final FraudRuleProperties properties;
    private final TransactionRepository transactionRepository;

    public FraudRuleEngine(FraudRuleProperties properties, TransactionRepository transactionRepository) {
        this.properties = properties;
        this.transactionRepository = transactionRepository;
    }

    public List<FraudAlert> evaluate(TransactionRecord transaction) {
        List<FraudAlert> alerts = new ArrayList<>();
        if (transaction.getCurrency().equals(properties.highAmountCurrency())
            && transaction.getAmount().compareTo(properties.highAmountThreshold()) > 0) {
            alerts.add(new FraudAlert(transaction, "HIGH_AMOUNT", AlertSeverity.HIGH,
                    "Transaction amount exceeds the configured high-amount threshold."));
        }
        Instant windowStart = transaction.getOccurredAt().minus(properties.velocityWindow());
        long recentTransactions = transactionRepository.countByAccountIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
            transaction.getAccountId(), windowStart, transaction.getOccurredAt());
        if (recentTransactions >= properties.velocityMaxTransactions()) {
            alerts.add(new FraudAlert(transaction, "ACCOUNT_VELOCITY", AlertSeverity.MEDIUM,
                    "Account transaction count exceeds the configured rolling-window limit."));
        }
        return alerts;
    }
}