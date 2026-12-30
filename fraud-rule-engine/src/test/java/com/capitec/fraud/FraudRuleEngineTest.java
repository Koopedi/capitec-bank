package com.capitec.fraud;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.capitec.fraud.config.FraudRuleProperties;
import com.capitec.fraud.domain.AlertSeverity;
import com.capitec.fraud.domain.TransactionCategory;
import com.capitec.fraud.domain.TransactionRecord;
import com.capitec.fraud.repository.TransactionRepository;
import com.capitec.fraud.service.FraudRuleEngine;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FraudRuleEngineTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Test
    void flagsHighAmountAndVelocityIndependently() {
        Instant occurredAt = Instant.parse("2026-12-14T12:00:00Z");
        TransactionRecord transaction = new TransactionRecord("tx-1", "customer-1", "account-1",
                new BigDecimal("12000.00"), "ZAR", TransactionCategory.TRANSFER, occurredAt);
        when(transactionRepository.countByAccountIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                "account-1", occurredAt.minus(Duration.ofMinutes(10)), occurredAt))
                .thenReturn(5L);
        FraudRuleEngine engine = new FraudRuleEngine(
                new FraudRuleProperties(new BigDecimal("10000.00"), "ZAR", 5, Duration.ofMinutes(10)),
                transactionRepository);

        var alerts = engine.evaluate(transaction);

        assertThat(alerts).extracting("ruleCode").containsExactly("HIGH_AMOUNT", "ACCOUNT_VELOCITY");
        assertThat(alerts).extracting("severity").containsExactly(AlertSeverity.HIGH, AlertSeverity.MEDIUM);
    }

    @Test
    void doesNotFlagAmountAtThresholdOrVelocityBelowLimit() {
        Instant occurredAt = Instant.parse("2026-12-14T12:00:00Z");
        TransactionRecord transaction = new TransactionRecord("tx-2", "customer-1", "account-1",
                new BigDecimal("10000.00"), "ZAR", TransactionCategory.PURCHASE, occurredAt);
        when(transactionRepository.countByAccountIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                "account-1", occurredAt.minus(Duration.ofMinutes(10)), occurredAt))
                .thenReturn(4L);
        FraudRuleEngine engine = new FraudRuleEngine(
                new FraudRuleProperties(new BigDecimal("10000.00"), "ZAR", 5, Duration.ofMinutes(10)),
                transactionRepository);

        assertThat(engine.evaluate(transaction)).isEmpty();
    }

        @Test
        void doesNotCompareAmountAcrossCurrencies() {
                Instant occurredAt = Instant.parse("2026-12-14T12:00:00Z");
                TransactionRecord transaction = new TransactionRecord("tx-3", "customer-1", "account-1",
                                new BigDecimal("12000.00"), "USD", TransactionCategory.PURCHASE, occurredAt);
                when(transactionRepository.countByAccountIdAndOccurredAtGreaterThanEqualAndOccurredAtLessThan(
                                "account-1", occurredAt.minus(Duration.ofMinutes(10)), occurredAt)).thenReturn(0L);
                FraudRuleEngine engine = new FraudRuleEngine(
                                new FraudRuleProperties(new BigDecimal("10000.00"), "ZAR", 5, Duration.ofMinutes(10)),
                                transactionRepository);

                assertThat(engine.evaluate(transaction)).isEmpty();
        }
}