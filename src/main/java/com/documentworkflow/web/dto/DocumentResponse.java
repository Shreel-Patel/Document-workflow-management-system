package com.documentworkflow.web.dto;

import com.documentworkflow.domain.DocumentStatus;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String fileName,
        String contentType,
        DocumentStatus status,
        Map<String, String> metadata,
        Instant createdAt,
        Instant updatedAt
) {
}
