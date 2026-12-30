package com.capitec.aggregation.source;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MockAlphaSource implements TransactionSource {
    @Override public String sourceName() { return "mock-alpha"; }

    @Override
    public List<SourceTransaction> fetchTransactions() {
        Instant now = Instant.now();
        return List.of(
                new SourceTransaction("alpha-1001", "customer-100", "account-100",
                        new BigDecimal("42.75"), "ZAR", "Grocery Market", now.minus(2, ChronoUnit.DAYS)),
                new SourceTransaction("alpha-1002", "customer-100", "account-100",
                        new BigDecimal("18500.00"), "ZAR", "Monthly Salary", now.minus(1, ChronoUnit.DAYS)));
    }
}