package com.capitec.aggregation.service;

import com.capitec.aggregation.domain.TransactionCategory;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class TransactionCategorizer {
    public TransactionCategory categorize(String description) {
        String normalized = description.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "grocery", "market", "food", "restaurant")) return TransactionCategory.FOOD;
        if (containsAny(normalized, "salary", "payroll", "wage")) return TransactionCategory.INCOME;
        if (containsAny(normalized, "transfer", "savings")) return TransactionCategory.TRANSFER;
        if (containsAny(normalized, "utility", "electricity", "water", "bill")) return TransactionCategory.BILL;
        if (containsAny(normalized, "store", "shop", "retail", "electronics")) return TransactionCategory.SHOPPING;
        return TransactionCategory.OTHER;
    }

    private boolean containsAny(String value, String... terms) {
        for (String term : terms) if (value.contains(term)) return true;
        return false;
    }
}