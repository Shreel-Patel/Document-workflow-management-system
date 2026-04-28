package com.documentworkflow.service;

import java.util.UUID;

public record WorkflowTransitionEvent(
        UUID documentId,
        String action,
        String status
) {
}
