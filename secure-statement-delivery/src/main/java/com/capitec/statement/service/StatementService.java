package com.capitec.statement.service;

import static com.capitec.statement.service.StatementExceptions.InvalidStatementException;
import static com.capitec.statement.service.StatementExceptions.StatementTooLargeException;

import com.capitec.statement.api.DownloadLinkResponse;
import com.capitec.statement.domain.StatementRecord;
import com.capitec.statement.repository.StatementRepository;
import com.capitec.statement.storage.StatementFileStore;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

@Service
public class StatementService {
    private static final byte[] PDF_HEADER = "%PDF-".getBytes(StandardCharsets.US_ASCII);
    private final StatementRepository repository;
    private final StatementFileStore fileStore;
    private final DownloadTokenService tokenService;
    private final long maxUploadBytes;

    public StatementService(StatementRepository repository, StatementFileStore fileStore,
                            DownloadTokenService tokenService,
                            @Value("${statement.max-upload-bytes:10485760}") long maxUploadBytes) {
        this.repository = repository;
        this.fileStore = fileStore;
        this.tokenService = tokenService;
        this.maxUploadBytes = maxUploadBytes;
    }

    @Transactional
    public StatementRecord upload(String customerId, String accountId, String period, MultipartFile file) {
        if (customerId == null || customerId.isBlank() || accountId == null || accountId.isBlank()
                || period == null || !period.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            throw new InvalidStatementException("Customer, account, and a YYYY-MM period are required.");
        }
        if (file == null || file.isEmpty()) throw new InvalidStatementException("A non-empty PDF file is required.");
        if (file.getSize() > maxUploadBytes) throw new StatementTooLargeException("PDF exceeds the configured size limit.");
        validatePdfHeader(file);

        UUID id = UUID.randomUUID();
        String filename = sanitizeFilename(file.getOriginalFilename());
        try (InputStream input = file.getInputStream()) {
            fileStore.store(id, input);
            StatementRecord statement = new StatementRecord(id, customerId.trim(), accountId.trim(), period,
                    filename, file.getSize());
            return repository.saveAndFlush(statement);
        } catch (IOException | RuntimeException exception) {
            try { fileStore.delete(id); } catch (IOException ignored) { }
            if (exception instanceof RuntimeException runtimeException) throw runtimeException;
            throw new IllegalStateException("Could not store statement", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<StatementRecord> list(String customerId) {
        if (customerId == null || customerId.isBlank()) throw new InvalidStatementException("customerId is required.");
        return repository.findByCustomerIdOrderByUploadedAtDesc(customerId.trim());
    }

    @Transactional(readOnly = true)
    public StatementRecord get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                "Statement not found"));
    }

    public DownloadLinkResponse createLink(UUID id, long expiresInSeconds) {
        if (expiresInSeconds < 1 || expiresInSeconds > 3600) {
            throw new InvalidStatementException("Link lifetime must be between 1 and 3600 seconds.");
        }
        StatementRecord statement = get(id);
        Instant expiresAt = Instant.now().plusSeconds(expiresInSeconds);
        String token = tokenService.issue(statement.getId(), expiresAt);
        return new DownloadLinkResponse("/api/v1/downloads/" + token, expiresAt);
    }

    public DownloadedStatement download(String token) {
        UUID id = tokenService.verify(token);
        StatementRecord statement = get(id);
        try {
            Path file = fileStore.resolve(id);
            return new DownloadedStatement(statement, file);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Statement file not found", exception);
        }
    }

    private void validatePdfHeader(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(PDF_HEADER.length);
            if (!java.util.Arrays.equals(header, PDF_HEADER)) {
                throw new InvalidStatementException("Uploaded file is not a PDF.");
            }
        } catch (IOException exception) {
            throw new InvalidStatementException("Could not read uploaded PDF.");
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) return "statement.pdf";
        String portable = filename.replace('\\', '/');
        String base = portable.substring(portable.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._-]", "_");
        if (base.isBlank() || base.equals(".") || base.equals("..")) return "statement.pdf";
        return base.substring(0, Math.min(base.length(), 120));
    }

    public record DownloadedStatement(StatementRecord statement, Path file) { }
}