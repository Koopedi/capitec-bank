package com.capitec.fraud.repository;

import com.capitec.fraud.domain.AlertSeverity;
import com.capitec.fraud.domain.FraudAlert;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {
    @Query("""
            select alert from FraudAlert alert join fetch alert.transaction transaction
            where (:customerId is null or transaction.customerId = :customerId)
              and (:severity is null or alert.severity = :severity)
              and (:ruleCode is null or alert.ruleCode = :ruleCode)
            """)
    Page<FraudAlert> findAlerts(@Param("customerId") String customerId,
                                @Param("severity") AlertSeverity severity,
                                @Param("ruleCode") String ruleCode, Pageable pageable);

    @Query("select alert from FraudAlert alert join fetch alert.transaction where alert.id = :id")
    Optional<FraudAlert> findWithTransactionById(@Param("id") UUID id);
}