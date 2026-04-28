package com.documentworkflow.service;

import com.documentworkflow.validation.ValidationEngine;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidationEngineTest {

    private final ValidationEngine validationEngine = new ValidationEngine();

    @Test
    void shouldRejectUnsupportedMimeType() {
        MockMultipartFile file = new MockMultipartFile("file", "a.exe", "application/octet-stream", "x".getBytes());
        assertThrows(IllegalArgumentException.class, () -> validationEngine.validateUpload(file));
    }
}
