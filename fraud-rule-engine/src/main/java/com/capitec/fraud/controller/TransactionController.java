package com.capitec.fraud.controller;

import com.capitec.fraud.dto.AnalyzeTransactionRequest;
import com.capitec.fraud.dto.TransactionAnalysisResponse;
import com.capitec.fraud.service.TransactionAnalysisService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@SecurityRequirement(name = "basicAuth")
public class TransactionController {
    private final TransactionAnalysisService transactionAnalysisService;

    public TransactionController(TransactionAnalysisService transactionAnalysisService) {
        this.transactionAnalysisService = transactionAnalysisService;
    }

    @PostMapping("/analyze")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionAnalysisResponse analyze(@Valid @RequestBody AnalyzeTransactionRequest request) {
        return transactionAnalysisService.analyze(request);
    }
}