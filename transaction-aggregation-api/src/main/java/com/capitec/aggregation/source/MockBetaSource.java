package com.capitec.aggregation.source;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class MockBetaSource implements TransactionSource {
    @Override public String sourceName() { return "mock-beta"; }

    @Override
    public List<SourceTransaction> fetchTransactions() {
        return List.of(
                new SourceTransaction("beta-2001", "customer-100", "account-100",
                        new BigDecimal("250.00"), "ZAR", "Transfer to savings", Instant.now().minus(3, ChronoUnit.HOURS)),
                new SourceTransaction("beta-2002", "customer-200", "account-200",
                        new BigDecimal("899.99"), "ZAR", "Electronics Store", Instant.now().minus(1, ChronoUnit.HOURS)));
    }
}