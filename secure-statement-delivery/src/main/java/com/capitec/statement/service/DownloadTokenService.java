package com.capitec.statement.service;

import static com.capitec.statement.service.StatementExceptions.ExpiredDownloadTokenException;
import static com.capitec.statement.service.StatementExceptions.InvalidDownloadTokenException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DownloadTokenService {
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private final byte[] signingKey;

    public DownloadTokenService(@Value("${statement.signing-secret}") String secret) {
        if (secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("Statement signing secret must be at least 32 bytes");
        }
        this.signingKey = secret.getBytes(StandardCharsets.UTF_8);
    }

    public String issue(UUID statementId, Instant expiresAt) {
        String payload = statementId + ":" + expiresAt.getEpochSecond();
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return encodedPayload + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(sign(encodedPayload));
    }

    public UUID verify(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 2 || !MessageDigest.isEqual(sign(parts[0]), Base64.getUrlDecoder().decode(parts[1]))) {
                throw new InvalidDownloadTokenException();
            }
            String[] claims = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8).split(":", -1);
            if (claims.length != 2) throw new InvalidDownloadTokenException();
            UUID statementId = UUID.fromString(claims[0]);
            long expiryEpoch = Long.parseLong(claims[1]);
            if (expiryEpoch <= Instant.now().getEpochSecond()) throw new ExpiredDownloadTokenException();
            return statementId;
        } catch (ExpiredDownloadTokenException | InvalidDownloadTokenException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new InvalidDownloadTokenException();
        }
    }

    private byte[] sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (java.security.GeneralSecurityException exception) {
            throw new IllegalStateException("HMAC is unavailable", exception);
        }
    }
}