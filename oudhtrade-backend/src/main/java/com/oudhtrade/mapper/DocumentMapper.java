package com.oudhtrade.mapper;

import com.oudhtrade.dto.response.DocumentResponse;
import com.oudhtrade.dto.response.DocumentTypeResponse;
import com.oudhtrade.entity.ChecklistDocument;
import com.oudhtrade.entity.DocumentType;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    public DocumentTypeResponse toDocumentTypeResponse(DocumentType entity, boolean inUse) {
        return new DocumentTypeResponse(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getCategory(),
                entity.getDescription(),
                entity.getSupportedFormats(),
                entity.getDefaultMaxFileSizeMb(),
                entity.isDefaultExpiryRequired(),
                entity.getStatus(),
                entity.isActive(),
                inUse,
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public DocumentResponse toDocumentResponse(ChecklistDocument doc) {
        return new DocumentResponse(
                doc.getId(),
                doc.getDocumentType().getId(),
                doc.getDocumentName(),
                doc.getDocumentTypeLabel(),
                doc.getDescription(),
                doc.getRequirement(),
                doc.isRequired(),
                doc.getAcceptedFormats(),
                doc.getMaxFileSizeMb(),
                doc.isExpiryRequired(),
                doc.getApplicableCountry() != null ? doc.getApplicableCountry().getId() : null,
                doc.getApplicableCountry() != null ? doc.getApplicableCountry().getName() : null,
                doc.getApplicableRole() != null ? doc.getApplicableRole().getId() : null,
                doc.getApplicableRole() != null ? doc.getApplicableRole().getName() : null,
                doc.getDisplayOrder());
    }
}
