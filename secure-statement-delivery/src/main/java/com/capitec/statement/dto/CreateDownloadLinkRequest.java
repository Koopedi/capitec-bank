package com.capitec.statement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CreateDownloadLinkRequest(@Min(1) @Max(3600) long expiresInSeconds) { }