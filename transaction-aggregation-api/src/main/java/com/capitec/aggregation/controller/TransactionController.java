package com.capitec.aggregation.controller;

import com.capitec.aggregation.dto.CategoryTotalResponse;
import com.capitec.aggregation.dto.SyncResponse;
import com.capitec.aggregation.dto.TransactionResponse;
import com.capitec.aggregation.domain.TransactionCategory;
import com.capitec.aggregation.repository.TransactionRepository;
import com.capitec.aggregation.service.TransactionSyncService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1")
@SecurityRequirement(name = "basicAuth")
public class TransactionController {
    private final TransactionRepository repository;
    private final TransactionSyncService syncService;

    public TransactionController(TransactionRepository repository, TransactionSyncService syncService) {
        this.repository = repository;
        this.syncService = syncService;
    }

    @PostMapping("/sync")
    @ResponseStatus(HttpStatus.OK)
    public SyncResponse sync() { return syncService.synchronize(); }

    @GetMapping("/transactions")
    public Page<TransactionResponse> transactions(@RequestParam(required = false) String customerId,
                                                   @RequestParam(required = false) TransactionCategory category,
                                                   @PageableDefault(size = 20, sort = "occurredAt") Pageable pageable) {
        return repository.search(customerId, category, pageable).map(TransactionResponse::from);
    }

    @GetMapping("/aggregations")
    public List<CategoryTotalResponse> aggregations(@RequestParam @NotBlank String customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {
        if (!from.isBefore(to)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from must be earlier than to");
        return repository.aggregate(customerId, from, to).stream()
                .map(total -> new CategoryTotalResponse(total.getCategory(), total.getCurrency(),
                        total.getTransactionCount(), total.getTotalAmount())).toList();
    }
}