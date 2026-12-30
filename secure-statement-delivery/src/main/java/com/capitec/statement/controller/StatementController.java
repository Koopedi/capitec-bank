package com.capitec.statement.controller;

import com.capitec.statement.dto.CreateDownloadLinkRequest;
import com.capitec.statement.dto.DownloadLinkResponse;
import com.capitec.statement.dto.StatementResponse;
import com.capitec.statement.service.StatementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1")
public class StatementController {
    private final StatementService service;

    public StatementController(StatementService service) { this.service = service; }

    @PostMapping(value = "/statements", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "basicAuth")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public StatementResponse upload(@RequestParam String customerId, @RequestParam String accountId,
                                    @RequestParam String period, @RequestPart("file") MultipartFile file) {
        return StatementResponse.from(service.upload(customerId, accountId, period, file));
    }

    @GetMapping("/statements")
    @SecurityRequirement(name = "basicAuth")
    public List<StatementResponse> list(@RequestParam String customerId) {
        return service.list(customerId).stream().map(StatementResponse::from).toList();
    }

    @PostMapping("/statements/{statementId}/links")
    @SecurityRequirement(name = "basicAuth")
    public DownloadLinkResponse createLink(@PathVariable UUID statementId,
                                           @Valid @org.springframework.web.bind.annotation.RequestBody
                                           CreateDownloadLinkRequest request) {
        return service.createLink(statementId, request.expiresInSeconds());
    }

    @GetMapping("/downloads/{token}")
    public ResponseEntity<Resource> download(@PathVariable String token) {
        StatementService.DownloadedStatement download = service.download(token);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
            .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(download.statement().getOriginalFilename()).build().toString())
                .body(new FileSystemResource(download.file()));
    }
}