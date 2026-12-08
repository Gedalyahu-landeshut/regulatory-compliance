-- ============================================
-- V019: Create Project Tables
-- ============================================
-- Creates the project, project_team_member, project_milestone,
-- project_status_history, and project_activity_event tables - the core
-- Formulation Projects module schema (MP-605/606/607).

CREATE TABLE IF NOT EXISTS project (
    id                            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                          VARCHAR(255) NOT NULL,
    code                          VARCHAR(20) NOT NULL,
    rinse_status                  VARCHAR(20) NOT NULL,
    project_status_id             UUID NOT NULL,
    status_reason                 TEXT,
    brand_id                      UUID,
    formulation_product_type_id   UUID,
    lab_id                        UUID,
    subcontractor_company_id      UUID,
    target_launch_date            DATE,
    source_template_id            UUID,
    comment                       TEXT,
    created_date                  TIMESTAMP WITH TIME ZONE,
    modified_date                 TIMESTAMP WITH TIME ZONE,
    created_by                    VARCHAR(100),
    modified_by                   VARCHAR(100),

    CONSTRAINT uq_project_name UNIQUE (name),
    CONSTRAINT uq_project_code UNIQUE (code),
    CONSTRAINT fk_project_project_status FOREIGN KEY (project_status_id)
        REFERENCES project_status(id),
    CONSTRAINT fk_project_brand FOREIGN KEY (brand_id)
        REFERENCES brand(id),
    CONSTRAINT fk_project_formulation_product_type FOREIGN KEY (formulation_product_type_id)
        REFERENCES formulation_product_type(id),
    CONSTRAINT fk_project_lab FOREIGN KEY (lab_id)
        REFERENCES lab(id),
    CONSTRAINT fk_project_subcontractor_company FOREIGN KEY (subcontractor_company_id)
        REFERENCES company(id),
    CONSTRAINT fk_project_source_template FOREIGN KEY (source_template_id)
        REFERENCES milestone_template(id)
);

CREATE INDEX IF NOT EXISTS idx_project_name ON project (name);
CREATE INDEX IF NOT EXISTS idx_project_code ON project (code);
CREATE INDEX IF NOT EXISTS idx_project_project_status_id ON project (project_status_id);
CREATE INDEX IF NOT EXISTS idx_project_brand_id ON project (brand_id);
CREATE INDEX IF NOT EXISTS idx_project_formulation_product_type_id ON project (formulation_product_type_id);
CREATE INDEX IF NOT EXISTS idx_project_lab_id ON project (lab_id);
CREATE INDEX IF NOT EXISTS idx_project_subcontractor_company_id ON project (subcontractor_company_id);
CREATE INDEX IF NOT EXISTS idx_project_target_launch_date ON project (target_launch_date);
CREATE INDEX IF NOT EXISTS idx_project_source_template_id ON project (source_template_id);

-- Project <-> TeamMember join table with a per-project free-text role
CREATE TABLE IF NOT EXISTS project_team_member (
    project_id      UUID NOT NULL,
    team_member_id  UUID NOT NULL,
    role            VARCHAR(255),

    CONSTRAINT pk_project_team_member PRIMARY KEY (project_id, team_member_id),
    CONSTRAINT fk_ptm_project FOREIGN KEY (project_id)
        REFERENCES project(id) ON DELETE CASCADE,
    CONSTRAINT fk_ptm_team_member FOREIGN KEY (team_member_id)
        REFERENCES team_member(id)
);

CREATE INDEX IF NOT EXISTS idx_ptm_project_id ON project_team_member (project_id);
CREATE INDEX IF NOT EXISTS idx_ptm_team_member_id ON project_team_member (team_member_id);

-- Project milestone table row. 'label' is a plain-text copy of a MilestoneLabel
-- name at creation time, never a foreign key - see V017 comment for rationale.
CREATE TABLE IF NOT EXISTS project_milestone (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id    UUID NOT NULL,
    label         VARCHAR(255) NOT NULL,
    target_date   DATE,
    status        VARCHAR(20) NOT NULL DEFAULT 'pending',
    notes         TEXT,
    sort_order    INT NOT NULL,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT fk_project_milestone_project FOREIGN KEY (project_id)
        REFERENCES project(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_project_milestone_project_sort
    ON project_milestone (project_id, sort_order);

-- Append-only project status change audit trail.
CREATE TABLE IF NOT EXISTS project_status_history (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id     UUID NOT NULL,
    from_status_id UUID,
    to_status_id   UUID NOT NULL,
    reason         TEXT,
    changed_at     TIMESTAMP WITH TIME ZONE NOT NULL,
    changed_by     VARCHAR(100) NOT NULL,

    CONSTRAINT fk_psh_project FOREIGN KEY (project_id)
        REFERENCES project(id) ON DELETE CASCADE,
    CONSTRAINT fk_psh_from_status FOREIGN KEY (from_status_id)
        REFERENCES project_status(id),
    CONSTRAINT fk_psh_to_status FOREIGN KEY (to_status_id)
        REFERENCES project_status(id)
);

CREATE INDEX IF NOT EXISTS idx_psh_project_id ON project_status_history (project_id);

-- Entity-agnostic activity feed (entity_type/entity_id, not project_id-only)
-- so it can support Variant/Formula/Batch-level events in future versions
-- without a schema change, per the frontend mock's provider-registry design.
CREATE TABLE IF NOT EXISTS project_activity_event (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    entity_type     VARCHAR(50) NOT NULL,
    entity_id       UUID NOT NULL,
    icon_kind       VARCHAR(20) NOT NULL,
    title           VARCHAR(500) NOT NULL,
    subtitle        VARCHAR(500),
    author_username VARCHAR(100),
    occurred_at     TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_project_activity_event_entity
    ON project_activity_event (entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_project_activity_event_occurred_at
    ON project_activity_event (occurred_at);
