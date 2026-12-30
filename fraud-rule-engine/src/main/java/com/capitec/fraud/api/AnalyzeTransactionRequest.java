package com.capitec.fraud.api;

import com.capitec.fraud.domain.TransactionCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record AnalyzeTransactionRequest(
        @NotBlank @Size(max = 100) String externalTransactionId,
        @NotBlank @Size(max = 100) String customerId,
        @NotBlank @Size(max = 100) String accountId,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) @Digits(integer = 15, fraction = 4) BigDecimal amount,
        @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
        @NotNull TransactionCategory category,
        @NotNull Instant occurredAt) { }