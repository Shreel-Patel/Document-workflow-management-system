package com.documentworkflow.web.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.Map;

public record MetadataPatchRequest(
        @NotEmpty Map<String, String> tags
) {
}
