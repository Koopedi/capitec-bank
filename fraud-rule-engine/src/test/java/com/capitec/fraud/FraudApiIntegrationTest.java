package com.capitec.fraud;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitec.fraud.domain.AlertSeverity;
import com.capitec.fraud.domain.FraudAlert;
import com.capitec.fraud.domain.TransactionCategory;
import com.capitec.fraud.domain.TransactionRecord;
import com.capitec.fraud.repository.FraudAlertRepository;
import com.capitec.fraud.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class FraudApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private FraudAlertRepository fraudAlertRepository;

    @Test
    void exposesOpenApiWithBasicAuthentication() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/api/v1/transactions/analyze'].post.security[0].basicAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/alerts'].get.security[0].basicAuth").isArray());
    }

    @BeforeEach
    void cleanDatabase() {
        fraudAlertRepository.deleteAll();
        transactionRepository.deleteAll();
    }

    @Test
    void analyzesAndPersistsTransactionAndRejectsDuplicate() throws Exception {
        String request = """
                {
                  "externalTransactionId": "integration-tx-1",
                  "customerId": "customer-42",
                  "accountId": "account-9",
                  "amount": 12500.00,
                  "currency": "ZAR",
                  "category": "TRANSFER",
                  "occurredAt": "2026-12-14T12:00:00Z"
                }
                """;

        mockMvc.perform(post("/api/v1/transactions/analyze")
                        .with(httpBasic("fraud-api", "local-api-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.flagged").value(true))
                .andExpect(jsonPath("$.alerts[0].ruleCode").value("HIGH_AMOUNT"));

        mockMvc.perform(post("/api/v1/transactions/analyze")
                        .with(httpBasic("fraud-api", "local-api-password"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict());

        org.assertj.core.api.Assertions.assertThat(transactionRepository.count()).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(fraudAlertRepository.count()).isEqualTo(1);
    }

    @Test
    void requiresAuthenticationAndFiltersPersistedAlerts() throws Exception {
        TransactionRecord transaction = transactionRepository.saveAndFlush(new TransactionRecord("integration-tx-2",
                "customer-42", "account-9", new BigDecimal("200.00"), "ZAR", TransactionCategory.PURCHASE,
                Instant.parse("2026-12-14T12:00:00Z")));
        fraudAlertRepository.saveAndFlush(new FraudAlert(transaction, "MANUAL_REVIEW", AlertSeverity.HIGH,
                "Test alert"));

        mockMvc.perform(get("/api/v1/alerts"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/alerts")
                        .with(httpBasic("fraud-api", "local-api-password"))
                        .param("customerId", "customer-42")
                        .param("severity", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].ruleCode").value("MANUAL_REVIEW"));
    }
}