-- V3: Document types catalog and checklist document items

CREATE TABLE document_types (
    id UUID PRIMARY KEY,
    code VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(160) NOT NULL,
    category VARCHAR(80) NOT NULL,
    description TEXT,
    supported_formats VARCHAR(120) NOT NULL DEFAULT 'PDF,JPG,PNG',
    default_max_file_size_mb INTEGER NOT NULL DEFAULT 10,
    default_expiry_required BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_id UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE checklist_documents (
    id UUID PRIMARY KEY,
    checklist_version_id UUID NOT NULL REFERENCES checklist_versions(id) ON DELETE CASCADE,
    document_type_id UUID NOT NULL REFERENCES document_types(id),
    document_name VARCHAR(180) NOT NULL,
    document_type_label VARCHAR(120) NOT NULL,
    description TEXT,
    requirement VARCHAR(30) NOT NULL DEFAULT 'REQUIRED',
    required BOOLEAN NOT NULL DEFAULT TRUE,
    accepted_formats VARCHAR(120) NOT NULL DEFAULT 'PDF,JPG,PNG',
    max_file_size_mb INTEGER NOT NULL DEFAULT 10,
    expiry_required BOOLEAN NOT NULL DEFAULT FALSE,
    applicable_country_id UUID REFERENCES countries(id),
    applicable_role_id UUID REFERENCES roles(id),
    display_order INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX idx_checklist_docs_version ON checklist_documents (checklist_version_id, display_order);
CREATE INDEX idx_document_types_category ON document_types (category, active);
