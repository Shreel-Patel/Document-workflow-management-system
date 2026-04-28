package com.documentworkflow.web;

import com.documentworkflow.domain.Document;
import com.documentworkflow.domain.DocumentStatus;
import com.documentworkflow.exception.NotFoundException;
import com.documentworkflow.repository.DocumentRepository;
import com.documentworkflow.service.ApprovalWorkflowService;
import com.documentworkflow.service.DocumentIngestionService;
import com.documentworkflow.service.MetadataTaggingService;
import com.documentworkflow.web.dto.DocumentResponse;
import com.documentworkflow.web.dto.MetadataPatchRequest;
import com.documentworkflow.web.dto.WorkflowRequest;
import com.documentworkflow.web.mapper.DocumentMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentIngestionService ingestionService;
    private final MetadataTaggingService metadataTaggingService;
    private final ApprovalWorkflowService workflowService;
    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;

    public DocumentController(DocumentIngestionService ingestionService,
                              MetadataTaggingService metadataTaggingService,
                              ApprovalWorkflowService workflowService,
                              DocumentRepository documentRepository,
                              DocumentMapper documentMapper) {
        this.ingestionService = ingestionService;
        this.metadataTaggingService = metadataTaggingService;
        this.workflowService = workflowService;
        this.documentRepository = documentRepository;
        this.documentMapper = documentMapper;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse upload(@RequestPart("file") MultipartFile file,
                                   @RequestPart(required = false) Map<String, String> tags) throws IOException {
        Document doc = ingestionService.ingest(file, tags == null ? Map.of() : tags);
        return documentMapper.toResponse(doc);
    }

    @GetMapping("/{id}")
    public DocumentResponse get(@PathVariable UUID id) {
        return documentMapper.toResponse(documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id)));
    }

    @PatchMapping("/{id}/metadata")
    public DocumentResponse patchMetadata(@PathVariable UUID id, @Valid @org.springframework.web.bind.annotation.RequestBody MetadataPatchRequest request) {
        return documentMapper.toResponse(metadataTaggingService.updateTags(id, request.tags()));
    }

    @GetMapping
    public Page<DocumentResponse> list(@RequestParam(required = false) DocumentStatus status,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        Page<Document> documents = status == null
                ? documentRepository.findAll(PageRequest.of(page, size))
                : documentRepository.findByStatus(status, PageRequest.of(page, size));
        return documents.map(documentMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    public DocumentResponse softDelete(@PathVariable UUID id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));
        document.setStatus(DocumentStatus.DELETED);
        return documentMapper.toResponse(documentRepository.save(document));
    }

    @PostMapping("/{id}/submit")
    public DocumentResponse submit(@PathVariable UUID id, @Valid @org.springframework.web.bind.annotation.RequestBody WorkflowRequest request) {
        return documentMapper.toResponse(workflowService.submit(id, request.actorRole()));
    }

    @PostMapping("/{id}/approve")
    public DocumentResponse approve(@PathVariable UUID id, @Valid @org.springframework.web.bind.annotation.RequestBody WorkflowRequest request) {
        return documentMapper.toResponse(workflowService.approve(id, request.actorRole()));
    }

    @PostMapping("/{id}/reject")
    public DocumentResponse reject(@PathVariable UUID id, @Valid @org.springframework.web.bind.annotation.RequestBody WorkflowRequest request) {
        return documentMapper.toResponse(workflowService.reject(id, request.actorRole()));
    }
}
