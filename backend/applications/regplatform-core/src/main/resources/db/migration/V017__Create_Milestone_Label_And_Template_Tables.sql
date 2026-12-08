-- ============================================
-- V017: Create Milestone Label And Template Tables
-- ============================================
-- Creates the milestone_label, milestone_template, and milestone_template_step
-- tables (MP-642). Milestone labels are a shared text library: both Admin
-- (template configuration) and standard users (project milestone table) can
-- create entries. Template steps store the label as plain text (label_name),
-- not a foreign key to milestone_label - renaming a label propagates to
-- templates via a service-level string rewrite, and never retroactively
-- touches already-created project milestones (added in V019).

CREATE TABLE IF NOT EXISTS milestone_label (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100)
);

-- Case-insensitive uniqueness is enforced at the service layer (existsByNameIgnoreCase),
-- not via a DB constraint, since a plain UNIQUE constraint on Postgres is case-sensitive.
CREATE INDEX IF NOT EXISTS idx_milestone_label_name ON milestone_label (LOWER(name));

CREATE TABLE IF NOT EXISTS milestone_template (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_milestone_template_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_milestone_template_name ON milestone_template (name);
CREATE INDEX IF NOT EXISTS idx_milestone_template_active ON milestone_template (active);

CREATE TABLE IF NOT EXISTS milestone_template_step (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    milestone_template_id UUID NOT NULL,
    label_name           VARCHAR(255) NOT NULL,
    sort_order           INT NOT NULL,

    CONSTRAINT fk_milestone_template_step_template FOREIGN KEY (milestone_template_id)
        REFERENCES milestone_template(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_milestone_template_step_template_sort
    ON milestone_template_step (milestone_template_id, sort_order);
