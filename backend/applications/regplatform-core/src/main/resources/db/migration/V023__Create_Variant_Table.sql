-- ============================================
-- V023: Create Variant Table
-- ============================================
-- Creates the variant table - the Formulation Variants module schema (MP-610).
-- A Variant is level 2 in the formulation hierarchy (Project -> Variant -> Formula -> Batch):
-- a lightweight declination container living under a Project.

CREATE TABLE IF NOT EXISTS variant (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id    UUID NOT NULL,
    name          VARCHAR(255) NOT NULL,
    code          VARCHAR(20) NOT NULL,
    shade         VARCHAR(255),
    description   TEXT,
    texture       VARCHAR(255),
    fragrance     VARCHAR(255),
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_variant_code UNIQUE (code),
    CONSTRAINT uq_variant_project_name UNIQUE (project_id, name),
    CONSTRAINT fk_variant_project FOREIGN KEY (project_id)
        REFERENCES project(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_variant_project_id ON variant (project_id);
CREATE INDEX IF NOT EXISTS idx_variant_code ON variant (code);
CREATE INDEX IF NOT EXISTS idx_variant_name ON variant (name);
