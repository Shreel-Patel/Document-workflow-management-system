package com.documentworkflow.service;

import com.documentworkflow.domain.Document;
import com.documentworkflow.domain.Metadata;
import com.documentworkflow.exception.NotFoundException;
import com.documentworkflow.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class MetadataTaggingService {

    private final DocumentRepository documentRepository;

    public MetadataTaggingService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Transactional
    public Document updateTags(UUID documentId, Map<String, String> tags) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new NotFoundException("Document not found: " + documentId));

        document.getMetadata().clear();
        tags.forEach((k, v) -> document.getMetadata().add(new Metadata(document, k, v)));
        document.touch();
        return documentRepository.save(document);
    }
}
