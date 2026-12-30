package com.capitec.fraud.dto;

import java.util.List;
import java.util.UUID;

public record TransactionAnalysisResponse(UUID transactionId, String externalTransactionId, boolean flagged,
                                          List<AlertResponse> alerts) { }