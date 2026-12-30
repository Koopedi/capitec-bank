package com.capitec.aggregation.api;

import com.capitec.aggregation.domain.TransactionCategory;
import java.math.BigDecimal;

public record CategoryTotalResponse(TransactionCategory category, String currency, long transactionCount,
                                    BigDecimal totalAmount) { }