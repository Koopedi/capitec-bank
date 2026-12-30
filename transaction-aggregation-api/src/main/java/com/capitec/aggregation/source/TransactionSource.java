package com.capitec.aggregation.source;

import java.util.List;

public interface TransactionSource {
    String sourceName();
    List<SourceTransaction> fetchTransactions();
}