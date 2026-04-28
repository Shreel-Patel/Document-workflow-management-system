package com.documentworkflow.web.dto;

import jakarta.validation.constraints.NotBlank;

public record WorkflowRequest(
        @NotBlank String actorRole
) {
}
