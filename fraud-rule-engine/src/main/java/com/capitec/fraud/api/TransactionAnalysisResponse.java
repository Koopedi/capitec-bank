package com.capitec.fraud.api;

import java.util.List;
import java.util.UUID;

public record TransactionAnalysisResponse(UUID transactionId, String externalTransactionId, boolean flagged,
                                          List<AlertResponse> alerts) { }