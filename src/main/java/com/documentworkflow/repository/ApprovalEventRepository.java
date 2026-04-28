package com.documentworkflow.repository;

import com.documentworkflow.domain.ApprovalEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApprovalEventRepository extends JpaRepository<ApprovalEvent, UUID> {
}
