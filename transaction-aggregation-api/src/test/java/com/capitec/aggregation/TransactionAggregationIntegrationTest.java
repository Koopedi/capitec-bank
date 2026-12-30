package com.capitec.aggregation;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.capitec.aggregation.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionAggregationIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private TransactionRepository repository;

    @Test
    void exposesOpenApiWithBasicAuthentication() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/api/v1/sync'].post.security[0].basicAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/transactions'].get.security[0].basicAuth").isArray());
    }

    @BeforeEach
    void cleanDatabase() { repository.deleteAll(); }

    @Test
    void synchronizesSourcesIdempotentlyAndAggregatesByCategoryAndCurrency() throws Exception {
        mockMvc.perform(post("/api/v1/sync").with(httpBasic("aggregation-api", "local-api-password")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.importedCount").value(4));
        mockMvc.perform(post("/api/v1/sync").with(httpBasic("aggregation-api", "local-api-password")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.importedCount").value(0))
                .andExpect(jsonPath("$.skippedCount").value(4));

        mockMvc.perform(get("/api/v1/aggregations").with(httpBasic("aggregation-api", "local-api-password"))
                        .param("customerId", "customer-100")
                        .param("from", "2000-01-01T00:00:00Z").param("to", "2099-01-01T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.category == 'FOOD')].totalAmount").value(org.hamcrest.Matchers.contains(42.75)))
                .andExpect(jsonPath("$[?(@.category == 'INCOME')].currency").value(org.hamcrest.Matchers.contains("ZAR")));
    }

    @Test
    void protectsApiAndRejectsInvalidAggregationWindow() throws Exception {
        mockMvc.perform(get("/api/v1/transactions")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/v1/aggregations").with(httpBasic("aggregation-api", "local-api-password"))
                        .param("customerId", "customer-100")
                        .param("from", "2026-01-02T00:00:00Z").param("to", "2026-01-01T00:00:00Z"))
                .andExpect(status().isBadRequest());
    }
}