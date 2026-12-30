package com.capitec.statement.repository;

import com.capitec.statement.domain.StatementRecord;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatementRepository extends JpaRepository<StatementRecord, UUID> {
    List<StatementRecord> findByCustomerIdOrderByUploadedAtDesc(String customerId);
}