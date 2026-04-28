package com.documentworkflow.repository;

import com.documentworkflow.domain.Document;
import com.documentworkflow.domain.DocumentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentRepository extends JpaRepository<Document, UUID> {
    Page<Document> findByStatus(DocumentStatus status, Pageable pageable);
}
