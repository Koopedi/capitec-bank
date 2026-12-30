package com.capitec.statement.dto;

import java.time.Instant;

public record DownloadLinkResponse(String downloadUrl, Instant expiresAt) { }