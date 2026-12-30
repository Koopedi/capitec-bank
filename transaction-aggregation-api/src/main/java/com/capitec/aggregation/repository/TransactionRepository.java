package com.capitec.aggregation.repository;

import com.capitec.aggregation.domain.TransactionCategory;
import com.capitec.aggregation.domain.TransactionRecord;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<TransactionRecord, UUID> {
    boolean existsBySourceNameAndSourceTransactionId(String sourceName, String sourceTransactionId);

    @Query("select transaction from TransactionRecord transaction " +
            "where (:customerId is null or transaction.customerId = :customerId) " +
            "and (:category is null or transaction.category = :category)")
    Page<TransactionRecord> search(@Param("customerId") String customerId,
                                   @Param("category") TransactionCategory category, Pageable pageable);

    @Query("select transaction.category as category, transaction.currency as currency, " +
            "count(transaction) as transactionCount, sum(transaction.amount) as totalAmount " +
            "from TransactionRecord transaction where transaction.customerId = :customerId " +
            "and transaction.occurredAt >= :from and transaction.occurredAt < :to " +
            "group by transaction.category, transaction.currency order by transaction.currency, transaction.category")
    java.util.List<CategoryCurrencyAggregation> aggregate(@Param("customerId") String customerId,
                                                           @Param("from") Instant from,
                                                           @Param("to") Instant to);

    interface CategoryCurrencyAggregation {
        TransactionCategory getCategory();
        String getCurrency();
        long getTransactionCount();
        BigDecimal getTotalAmount();
    }
}