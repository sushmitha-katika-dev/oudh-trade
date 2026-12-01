package com.oudhtrade.service.impl;

import com.oudhtrade.dto.request.DocumentTypeRequest;
import com.oudhtrade.dto.response.DocumentTypeResponse;
import com.oudhtrade.dto.response.PagedResponse;
import com.oudhtrade.entity.DocumentType;
import com.oudhtrade.entity.User;
import com.oudhtrade.enums.DocumentStatus;
import com.oudhtrade.enums.UserRole;
import com.oudhtrade.exception.DuplicateResourceException;
import com.oudhtrade.exception.ResourceNotFoundException;
import com.oudhtrade.exception.UnauthorizedException;
import com.oudhtrade.mapper.DocumentMapper;
import com.oudhtrade.repository.ChecklistDocumentRepository;
import com.oudhtrade.repository.DocumentTypeRepository;
import com.oudhtrade.service.AuditService;
import com.oudhtrade.service.DocumentService;
import com.oudhtrade.service.UserService;
import com.oudhtrade.util.ValidationUtil;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentTypeRepository documentTypeRepository;
    private final ChecklistDocumentRepository checklistDocumentRepository;
    private final DocumentMapper documentMapper;
    private final AuditService auditService;
    private final UserService userService;

    public DocumentServiceImpl(
            DocumentTypeRepository documentTypeRepository,
            ChecklistDocumentRepository checklistDocumentRepository,
            DocumentMapper documentMapper,
            AuditService auditService,
            UserService userService) {
        this.documentTypeRepository = documentTypeRepository;
        this.checklistDocumentRepository = checklistDocumentRepository;
        this.documentMapper = documentMapper;
        this.auditService = auditService;
        this.userService = userService;
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DocumentTypeResponse> listDocumentTypes(
            String category,
            Boolean active,
            String search,
            int page,
            int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.ASC, "name"));
        Page<DocumentTypeResponse> results = documentTypeRepository
                .searchDocumentTypes(category, active, search, pageable)
                .map(doc -> documentMapper.toDocumentTypeResponse(
                        doc,
                        checklistDocumentRepository.existsByDocumentTypeId(doc.getId())));
        return PagedResponse.from(results);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentTypeResponse getDocumentType(UUID id) {
        DocumentType entity = documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + id));
        boolean inUse = checklistDocumentRepository.existsByDocumentTypeId(entity.getId());
        return documentMapper.toDocumentTypeResponse(entity, inUse);
    }

    @Override
    @Transactional
    public DocumentTypeResponse createDocumentType(DocumentTypeRequest request) {
        User actor = requireEditor();
        String code = request.code().trim().toUpperCase();
        if (documentTypeRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Document type with code '" + code + "' already exists.");
        }

        DocumentType entity = new DocumentType();
        applyRequest(entity, request, code);
        entity.setCreatedBy(actor);
        entity = documentTypeRepository.save(entity);

        auditService.record(
                "DOCUMENT_TYPE",
                entity.getId(),
                null,
                actor,
                "CREATED_DOCUMENT_TYPE",
                null,
                null,
                "Created document type '" + entity.getName() + "' (" + entity.getCode() + ").");
        return documentMapper.toDocumentTypeResponse(entity, false);
    }

    @Override
    @Transactional
    public DocumentTypeResponse updateDocumentType(UUID id, DocumentTypeRequest request) {
        User actor = requireEditor();
        DocumentType entity = documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + id));

        String code = request.code().trim().toUpperCase();
        documentTypeRepository.findByCodeIgnoreCase(code)
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Document type with code '" + code + "' already exists.");
                });

        applyRequest(entity, request, code);
        entity = documentTypeRepository.save(entity);

        auditService.record(
                "DOCUMENT_TYPE",
                entity.getId(),
                null,
                actor,
                "UPDATED_DOCUMENT_TYPE",
                null,
                null,
                "Updated document type '" + entity.getName() + "' (" + entity.getCode() + ").");
        boolean inUse = checklistDocumentRepository.existsByDocumentTypeId(entity.getId());
        return documentMapper.toDocumentTypeResponse(entity, inUse);
    }

    @Override
    @Transactional
    public void deleteDocumentType(UUID id) {
        User actor = requireEditor();
        DocumentType entity = documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found: " + id));

        if (checklistDocumentRepository.existsByDocumentTypeId(id)) {
            throw new DuplicateResourceException(
                    "Cannot delete '" + entity.getName() + "' because it is referenced by existing checklists. Set it inactive instead.");
        }

        String name = entity.getName();
        String code = entity.getCode();
        documentTypeRepository.delete(entity);

        auditService.record(
                "DOCUMENT_TYPE",
                id,
                null,
                actor,
                "DELETED_DOCUMENT_TYPE",
                null,
                null,
                "Deleted unused document type '" + name + "' (" + code + ").");
    }

    private void applyRequest(DocumentType entity, DocumentTypeRequest request, String code) {
        entity.setCode(code);
        entity.setName(request.name().trim());
        entity.setCategory(request.category().trim());
        entity.setDescription(ValidationUtil.hasText(request.description()) ? request.description().trim() : null);
        entity.setSupportedFormats(ValidationUtil.normalizeFormats(request.supportedFormats()));
        entity.setDefaultMaxFileSizeMb(request.defaultMaxFileSizeMb());
        entity.setDefaultExpiryRequired(request.defaultExpiryRequired());
        entity.setActive(request.active());
        entity.setStatus(request.active() ? DocumentStatus.ACTIVE : DocumentStatus.INACTIVE);
    }

    private User requireEditor() {
        User actor = userService.getCurrentAuthenticatedUser();
        if (actor.getRole() == UserRole.VIEWER) {
            throw new UnauthorizedException("Viewer accounts cannot create, edit, or delete document types.");
        }
        return actor;
    }
}
