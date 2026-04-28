package com.documentworkflow.config;

import com.documentworkflow.service.WorkflowTransitionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class WorkflowEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(WorkflowEventPublisher.class);

    @EventListener
    public void onTransition(WorkflowTransitionEvent event) {
        log.info("Workflow changed documentId={} action={} status={}", event.documentId(), event.action(), event.status());
    }
}
