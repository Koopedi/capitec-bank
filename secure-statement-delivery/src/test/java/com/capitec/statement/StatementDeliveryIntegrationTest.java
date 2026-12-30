package com.capitec.statement;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitec.statement.repository.StatementRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.jayway.jsonpath.JsonPath;

@SpringBootTest(properties = {
        "statement.storage-directory=target/test-statements",
        "statement.signing-secret=integration-test-signing-secret-with-enough-bytes"
})
@AutoConfigureMockMvc
class StatementDeliveryIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private StatementRepository repository;

    @Test
    void exposesOpenApiWithBasicAuthenticationAndPublicDownloads() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/api/v1/statements'].post.security[0].basicAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/statements'].get.security[0].basicAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/statements/{statementId}/links'].post.security[0].basicAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/downloads/{token}'].get.security").doesNotExist());
    }

    @BeforeEach
    void cleanDatabase() throws Exception {
        repository.deleteAll();
        java.nio.file.Path root = java.nio.file.Path.of("target/test-statements");
        if (java.nio.file.Files.exists(root)) {
            try (var files = java.nio.file.Files.list(root)) {
                for (var file : files.toList()) java.nio.file.Files.deleteIfExists(file);
            }
        }
    }

    @Test
    void uploadsPdfIssuesPublicExpiringLinkAndDownloadsContent() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile("file", "../july statement.pdf", "application/pdf",
                "%PDF-1.4\nmock statement".getBytes(StandardCharsets.UTF_8));
        MvcResult uploadResult = mockMvc.perform(multipart("/api/v1/statements").file(pdf)
                        .param("customerId", "customer-44").param("accountId", "account-10").param("period", "2026-07")
                        .with(httpBasic("statement-api", "local-api-password")))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.originalFilename").value("july_statement.pdf"))
                .andReturn();
        String statementId = JsonPath.read(uploadResult.getResponse().getContentAsString(), "$.id");

        MvcResult linkResult = mockMvc.perform(post("/api/v1/statements/{id}/links", statementId)
                        .with(httpBasic("statement-api", "local-api-password"))
                        .contentType("application/json").content("{\"expiresInSeconds\":300}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.expiresAt").exists()).andReturn();
        String downloadUrl = JsonPath.read(linkResult.getResponse().getContentAsString(), "$.downloadUrl");

        mockMvc.perform(get(downloadUrl))
                .andExpect(status().isOk()).andExpect(content().contentType("application/pdf"))
                .andExpect(content().bytes("%PDF-1.4\nmock statement".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void requiresAuthenticationAndRejectsNonPdfFiles() throws Exception {
        MockMultipartFile textFile = new MockMultipartFile("file", "note.txt", "text/plain", "not a pdf".getBytes());
        mockMvc.perform(multipart("/api/v1/statements").file(textFile).param("customerId", "customer-44")
                        .param("accountId", "account-10").param("period", "2026-07"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(multipart("/api/v1/statements").file(textFile).param("customerId", "customer-44")
                        .param("accountId", "account-10").param("period", "2026-07")
                        .with(httpBasic("statement-api", "local-api-password")))
                .andExpect(status().isBadRequest());
    }
}