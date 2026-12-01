CREATE TABLE checklists (
    id BINARY(16) PRIMARY KEY,
    country VARCHAR(160) NOT NULL,
    role_name VARCHAR(100) NOT NULL,
    role_category VARCHAR(80) NOT NULL,
    condition_name VARCHAR(160) NOT NULL,
    region VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('PUBLISHED', 'WAITING', 'DRAFT', 'FALLBACK')),
    version_number INTEGER NOT NULL DEFAULT 0 CHECK (version_number >= 0),
    published_version INTEGER,
    last_published TIMESTAMP(6),
    open_cases VARCHAR(160) NOT NULL,
    has_draft BOOLEAN NOT NULL DEFAULT FALSE,
    submitted BOOLEAN NOT NULL DEFAULT FALSE,
    lock_version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    created_by BINARY(16)
);

CREATE INDEX idx_checklists_country ON checklists(country);
CREATE INDEX idx_checklists_role_category ON checklists(role_category);
CREATE INDEX idx_checklists_status ON checklists(status);

CREATE TABLE checklist_documents (
    id BINARY(16) PRIMARY KEY,
    checklist_id BINARY(16) NOT NULL,
    name VARCHAR(100) NOT NULL,
    display_order INTEGER NOT NULL,
    CONSTRAINT fk_checklist_documents_checklist
        FOREIGN KEY (checklist_id) REFERENCES checklists(id) ON DELETE CASCADE,
    CONSTRAINT uq_checklist_document_order UNIQUE (checklist_id, display_order)
);

CREATE INDEX idx_checklist_documents_checklist ON checklist_documents(checklist_id);

CREATE TABLE draft_documents (
    id BINARY(16) PRIMARY KEY,
    checklist_id BINARY(16) NOT NULL,
    name VARCHAR(100) NOT NULL,
    display_order INTEGER NOT NULL,
    CONSTRAINT fk_draft_documents_checklist
        FOREIGN KEY (checklist_id) REFERENCES checklists(id) ON DELETE CASCADE,
    CONSTRAINT uq_draft_document_order UNIQUE (checklist_id, display_order)
);

CREATE INDEX idx_draft_documents_checklist ON draft_documents(checklist_id);

CREATE TABLE history (
    id BINARY(16) PRIMARY KEY,
    occurred_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actor VARCHAR(120) NOT NULL,
    message VARCHAR(500) NOT NULL
);

CREATE INDEX idx_history_occurred_at ON history(occurred_at DESC);
CREATE INDEX idx_history_actor ON history(actor);
