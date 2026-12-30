package com.capitec.aggregation.dto;

import java.time.Instant;
import java.util.Map;

public record SyncResponse(int importedCount, int skippedCount, Map<String, Integer> importedBySource, Instant completedAt) { }