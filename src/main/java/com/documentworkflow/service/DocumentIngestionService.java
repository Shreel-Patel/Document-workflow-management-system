package com.documentworkflow.service;

import com.documentworkflow.domain.Document;
import com.documentworkflow.domain.Metadata;
import com.documentworkflow.repository.DocumentRepository;
import com.documentworkflow.validation.ValidationEngine;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class DocumentIngestionService {

    private final StorageService storageService;
    private final DocumentRepository documentRepository;
    private final ValidationEngine validationEngine;

    public DocumentIngestionService(StorageService storageService, DocumentRepository documentRepository, ValidationEngine validationEngine) {
        this.storageService = storageService;
        this.documentRepository = documentRepository;
        this.validationEngine = validationEngine;
    }

    @Transactional
    public Document ingest(MultipartFile file, Map<String, String> tags) throws IOException {
        validationEngine.validateUpload(file);
        String key = storageService.store(file);
        Document document = new Document(file.getOriginalFilename(), key, file.getContentType());
        tags.forEach((k, v) -> document.getMetadata().add(new Metadata(document, k, v)));
        return documentRepository.save(document);
    }
}
