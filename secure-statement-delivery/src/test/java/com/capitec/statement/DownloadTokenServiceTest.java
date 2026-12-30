package com.capitec.statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.capitec.statement.service.DownloadTokenService;
import com.capitec.statement.service.StatementExceptions.ExpiredDownloadTokenException;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class DownloadTokenServiceTest {
    private final DownloadTokenService tokenService = new DownloadTokenService(
            "unit-test-signing-secret-with-at-least-thirty-two-bytes");

    @Test
    void signsAndVerifiesStatementIdAndRejectsTampering() {
        UUID id = UUID.randomUUID();
        String token = tokenService.issue(id, Instant.now().plusSeconds(60));
        assertThat(tokenService.verify(token)).isEqualTo(id);
        assertThatThrownBy(() -> tokenService.verify(token + "x"))
                .isInstanceOf(com.capitec.statement.service.StatementExceptions.InvalidDownloadTokenException.class);
    }

    @Test
    void rejectsExpiredTokens() {
        String token = tokenService.issue(UUID.randomUUID(), Instant.now().minusSeconds(1));
        assertThatThrownBy(() -> tokenService.verify(token)).isInstanceOf(ExpiredDownloadTokenException.class);
    }
}