package com.capitec.aggregation.api;

import java.time.Instant;
import java.util.Map;

public record SyncResponse(int importedCount, int skippedCount, Map<String, Integer> importedBySource, Instant completedAt) { }