package com.documentworkflow.web.mapper;

import com.documentworkflow.domain.Document;
import com.documentworkflow.web.dto.DocumentResponse;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class DocumentMapper {

    public DocumentResponse toResponse(Document document) {
        return new DocumentResponse(
                document.getId(),
                document.getFileName(),
                document.getContentType(),
                document.getStatus(),
                document.getMetadata().stream().collect(Collectors.toMap(m -> m.getTagKey(), m -> m.getTagValue(), (a, b) -> b)),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }
}
