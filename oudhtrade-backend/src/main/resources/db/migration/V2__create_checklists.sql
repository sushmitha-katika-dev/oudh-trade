-- V2: Checklists, immutable versions, approvals, and audit trail

CREATE TABLE checklists (
    id UUID PRIMARY KEY,
    country_id UUID NOT NULL REFERENCES countries(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    region_id UUID REFERENCES regions(id),
    condition_id UUID REFERENCES business_conditions(id),
    status VARCHAR(40) NOT NULL,
    current_published_version_id UUID,
    active_draft_version_id UUID,
    open_cases_on_older_versions INTEGER NOT NULL DEFAULT 0,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    created_by_id UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_active_checklist_scope
    ON checklists (
        country_id,
        role_id,
        COALESCE(region_id, '00000000-0000-0000-0000-000000000000'::uuid),
        COALESCE(condition_id, '00000000-0000-0000-0000-000000000000'::uuid)
    )
    WHERE deleted = FALSE;

CREATE TABLE checklist_versions (
    id UUID PRIMARY KEY,
    checklist_id UUID NOT NULL REFERENCES checklists(id),
    version_number INTEGER NOT NULL,
    status VARCHAR(40) NOT NULL,
    change_summary TEXT,
    affected_cases_count INTEGER NOT NULL DEFAULT 0,
    previous_version_id UUID REFERENCES checklist_versions(id),
    created_by_id UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    submitted_by_id UUID REFERENCES users(id),
    submitted_at TIMESTAMPTZ,
    published_by_id UUID REFERENCES users(id),
    published_at TIMESTAMPTZ,
    CONSTRAINT uq_checklist_version_num UNIQUE (checklist_id, version_number)
);

ALTER TABLE checklists
    ADD CONSTRAINT fk_checklist_published_version
        FOREIGN KEY (current_published_version_id) REFERENCES checklist_versions(id),
    ADD CONSTRAINT fk_checklist_draft_version
        FOREIGN KEY (active_draft_version_id) REFERENCES checklist_versions(id);

CREATE TABLE approvals (
    id UUID PRIMARY KEY,
    checklist_id UUID NOT NULL REFERENCES checklists(id),
    checklist_version_id UUID NOT NULL REFERENCES checklist_versions(id),
    requested_by_id UUID NOT NULL REFERENCES users(id),
    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    reviewer_id UUID REFERENCES users(id),
    reviewed_at TIMESTAMPTZ,
    decision VARCHAR(30) NOT NULL,
    comments TEXT
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    entity_type VARCHAR(60) NOT NULL,
    entity_id UUID NOT NULL,
    checklist_id UUID,
    actor_id UUID REFERENCES users(id),
    actor_name VARCHAR(120) NOT NULL,
    action VARCHAR(80) NOT NULL,
    previous_version INTEGER,
    new_version INTEGER,
    changes_summary TEXT NOT NULL,
    details_json TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_checklists_filters ON checklists (country_id, role_id, condition_id, region_id, status) WHERE deleted = FALSE;
CREATE INDEX idx_versions_checklist_id ON checklist_versions (checklist_id, version_number DESC);
CREATE INDEX idx_approvals_checklist ON approvals (checklist_id, requested_at DESC);
CREATE INDEX idx_audit_logs_created ON audit_logs (created_at DESC);
CREATE INDEX idx_audit_logs_checklist ON audit_logs (checklist_id, created_at DESC);
