-- ============================================
-- V018: Create Formulation Reference Data Tables
-- ============================================
-- Creates project_status, lab, and formulation_product_type reference data
-- tables for the Formulation Projects module (MP-605/606/607).
--
-- formulation_product_type is deliberately distinct from the existing
-- product_type table (raw-material classification, unrelated domain
-- concept with no galenic_code) to avoid conflating the two.

CREATE TABLE IF NOT EXISTS project_status (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_project_status_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_project_status_name ON project_status (name);

INSERT INTO project_status (id, name, active)
VALUES
    (gen_random_uuid(), 'In Progress', TRUE),
    (gen_random_uuid(), 'On Hold', TRUE),
    (gen_random_uuid(), 'Completed', TRUE),
    (gen_random_uuid(), 'Cancelled', TRUE);

CREATE TABLE IF NOT EXISTS lab (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_lab_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_lab_name ON lab (name);

CREATE TABLE IF NOT EXISTS formulation_product_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    galenic_code  VARCHAR(10),
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_formulation_product_type_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_formulation_product_type_name ON formulation_product_type (name);

INSERT INTO formulation_product_type (id, name, galenic_code, active)
VALUES
    (gen_random_uuid(), 'Mascara', 'MA', TRUE),
    (gen_random_uuid(), 'Lip Liner', 'LL', TRUE),
    (gen_random_uuid(), 'Foundation', 'FD', TRUE),
    (gen_random_uuid(), 'Shampoo', 'SH', TRUE);
