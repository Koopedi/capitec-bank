package com.capitec.statement.api;

import java.time.Instant;

public record DownloadLinkResponse(String downloadUrl, Instant expiresAt) { }