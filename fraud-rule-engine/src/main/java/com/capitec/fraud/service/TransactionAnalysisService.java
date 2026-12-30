package com.capitec.fraud.service;

import com.capitec.fraud.dto.AnalyzeTransactionRequest;
import com.capitec.fraud.dto.AlertResponse;
import com.capitec.fraud.dto.TransactionAnalysisResponse;
import com.capitec.fraud.domain.FraudAlert;
import com.capitec.fraud.domain.TransactionRecord;
import com.capitec.fraud.repository.FraudAlertRepository;
import com.capitec.fraud.repository.TransactionRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionAnalysisService {
    private final TransactionRepository transactionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final FraudRuleEngine ruleEngine;

    public TransactionAnalysisService(TransactionRepository transactionRepository,
                                      FraudAlertRepository fraudAlertRepository, FraudRuleEngine ruleEngine) {
        this.transactionRepository = transactionRepository;
        this.fraudAlertRepository = fraudAlertRepository;
        this.ruleEngine = ruleEngine;
    }

    @Transactional
    public TransactionAnalysisResponse analyze(AnalyzeTransactionRequest request) {
        if (transactionRepository.existsByExternalTransactionId(request.externalTransactionId())) {
            throw new DuplicateTransactionException(request.externalTransactionId());
        }
        TransactionRecord transaction = new TransactionRecord(request.externalTransactionId(), request.customerId(),
                request.accountId(), request.amount(), request.currency(), request.category(), request.occurredAt());
        try {
            transactionRepository.saveAndFlush(transaction);
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateTransactionException(request.externalTransactionId());
        }
        List<FraudAlert> savedAlerts = fraudAlertRepository.saveAll(ruleEngine.evaluate(transaction));
        return new TransactionAnalysisResponse(transaction.getId(), transaction.getExternalTransactionId(),
                !savedAlerts.isEmpty(), savedAlerts.stream().map(this::toResponse).toList());
    }

    private AlertResponse toResponse(FraudAlert alert) {
        TransactionRecord transaction = alert.getTransaction();
        return new AlertResponse(alert.getId(), transaction.getId(), transaction.getExternalTransactionId(),
                transaction.getCustomerId(), transaction.getAccountId(), alert.getRuleCode(), alert.getSeverity(),
                alert.getDescription(), alert.getCreatedAt());
    }
}