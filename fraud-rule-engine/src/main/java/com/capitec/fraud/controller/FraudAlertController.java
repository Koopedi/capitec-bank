package com.capitec.fraud.controller;

import com.capitec.fraud.dto.AlertResponse;
import com.capitec.fraud.domain.AlertSeverity;
import com.capitec.fraud.domain.FraudAlert;
import com.capitec.fraud.domain.TransactionRecord;
import com.capitec.fraud.repository.FraudAlertRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/alerts")
@SecurityRequirement(name = "basicAuth")
public class FraudAlertController {
    private final FraudAlertRepository fraudAlertRepository;

    public FraudAlertController(FraudAlertRepository fraudAlertRepository) {
        this.fraudAlertRepository = fraudAlertRepository;
    }

    @GetMapping
    public Page<AlertResponse> list(@RequestParam(required = false) String customerId,
                                    @RequestParam(required = false) AlertSeverity severity,
                                    @RequestParam(required = false) String ruleCode,
                                    @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return fraudAlertRepository.findAlerts(customerId, severity, ruleCode, pageable).map(this::toResponse);
    }

    @GetMapping("/{alertId}")
    public AlertResponse get(@PathVariable UUID alertId) {
        FraudAlert alert = fraudAlertRepository.findWithTransactionById(alertId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
        return toResponse(alert);
    }

    private AlertResponse toResponse(FraudAlert alert) {
        TransactionRecord transaction = alert.getTransaction();
        return new AlertResponse(alert.getId(), transaction.getId(), transaction.getExternalTransactionId(),
                transaction.getCustomerId(), transaction.getAccountId(), alert.getRuleCode(), alert.getSeverity(),
                alert.getDescription(), alert.getCreatedAt());
    }
}