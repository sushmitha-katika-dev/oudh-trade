package com.oudhtrade.service;

import com.oudhtrade.dto.request.DocumentTypeRequest;
import com.oudhtrade.dto.response.DocumentTypeResponse;
import com.oudhtrade.dto.response.PagedResponse;
import java.util.UUID;

public interface DocumentService {
    PagedResponse<DocumentTypeResponse> listDocumentTypes(
            String category,
            Boolean active,
            String search,
            int page,
            int size);

    DocumentTypeResponse getDocumentType(UUID id);
    DocumentTypeResponse createDocumentType(DocumentTypeRequest request);
    DocumentTypeResponse updateDocumentType(UUID id, DocumentTypeRequest request);
    void deleteDocumentType(UUID id);
}
