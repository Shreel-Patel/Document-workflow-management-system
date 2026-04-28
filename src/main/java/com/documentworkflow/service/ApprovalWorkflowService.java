package com.documentworkflow.service;

import com.documentworkflow.domain.ApprovalEvent;
import com.documentworkflow.domain.Document;
import com.documentworkflow.domain.DocumentStatus;
import com.documentworkflow.domain.WorkflowAction;
import com.documentworkflow.exception.NotFoundException;
import com.documentworkflow.repository.ApprovalEventRepository;
import com.documentworkflow.repository.DocumentRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ApprovalWorkflowService {

    private final DocumentRepository documentRepository;
    private final ApprovalEventRepository approvalEventRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ApprovalWorkflowService(DocumentRepository documentRepository,
                                   ApprovalEventRepository approvalEventRepository,
                                   ApplicationEventPublisher eventPublisher) {
        this.documentRepository = documentRepository;
        this.approvalEventRepository = approvalEventRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Document submit(UUID documentId, String actorRole) {
        return transition(documentId, WorkflowAction.SUBMIT, actorRole);
    }

    @Transactional
    public Document approve(UUID documentId, String actorRole) {
        if (!"APPROVER".equalsIgnoreCase(actorRole) && !"ADMIN".equalsIgnoreCase(actorRole)) {
            throw new IllegalArgumentException("Only APPROVER or ADMIN can approve");
        }
        return transition(documentId, WorkflowAction.APPROVE, actorRole);
    }

    @Transactional
    public Document reject(UUID documentId, String actorRole) {
        if (!"REVIEWER".equalsIgnoreCase(actorRole) && !"APPROVER".equalsIgnoreCase(actorRole) && !"ADMIN".equalsIgnoreCase(actorRole)) {
            throw new IllegalArgumentException("Invalid reviewer role");
        }
        return transition(documentId, WorkflowAction.REJECT, actorRole);
    }

    private Document transition(UUID documentId, WorkflowAction action, String actorRole) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new NotFoundException("Document not found: " + documentId));

        DocumentStatus next = switch (action) {
            case SUBMIT -> DocumentStatus.PENDING_REVIEW;
            case APPROVE -> DocumentStatus.APPROVED;
            case REJECT -> DocumentStatus.REJECTED;
            case ARCHIVE -> DocumentStatus.ARCHIVED;
        };

        document.setStatus(next);
        approvalEventRepository.save(new ApprovalEvent(document, action, actorRole));
        Document saved = documentRepository.save(document);
        eventPublisher.publishEvent(new WorkflowTransitionEvent(saved.getId(), action.name(), next.name()));
        return saved;
    }
}
