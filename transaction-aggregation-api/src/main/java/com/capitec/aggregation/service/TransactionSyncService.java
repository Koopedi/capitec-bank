package com.capitec.aggregation.service;

import com.capitec.aggregation.dto.SyncResponse;
import com.capitec.aggregation.domain.TransactionRecord;
import com.capitec.aggregation.repository.TransactionRepository;
import com.capitec.aggregation.source.SourceTransaction;
import com.capitec.aggregation.source.TransactionSource;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionSyncService {
    private final List<TransactionSource> sources;
    private final TransactionRepository repository;
    private final TransactionCategorizer categorizer;

    public TransactionSyncService(List<TransactionSource> sources, TransactionRepository repository,
                                  TransactionCategorizer categorizer) {
        this.sources = sources;
        this.repository = repository;
        this.categorizer = categorizer;
    }

    @Transactional
    public SyncResponse synchronize() {
        int imported = 0;
        int skipped = 0;
        Map<String, Integer> importedBySource = new LinkedHashMap<>();
        for (TransactionSource source : sources) {
            int sourceImported = 0;
            for (SourceTransaction candidate : source.fetchTransactions()) {
                if (repository.existsBySourceNameAndSourceTransactionId(source.sourceName(), candidate.sourceTransactionId())) {
                    skipped++;
                    continue;
                }
                repository.save(new TransactionRecord(source.sourceName(), candidate.sourceTransactionId(),
                        candidate.customerId(), candidate.accountId(), candidate.amount(), candidate.currency(),
                        categorizer.categorize(candidate.description()), candidate.description(), candidate.occurredAt()));
                imported++;
                sourceImported++;
            }
            importedBySource.put(source.sourceName(), sourceImported);
        }
        return new SyncResponse(imported, skipped, Map.copyOf(importedBySource), Instant.now());
    }
}