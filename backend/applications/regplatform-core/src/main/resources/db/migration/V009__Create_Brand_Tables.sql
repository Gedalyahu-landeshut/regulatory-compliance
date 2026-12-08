-- ============================================
-- V009: Create Brand Module Tables
-- ============================================
-- Creates the brand, brand_contact, brand_company_link, brand_type, and
-- brand_status tables for the formulation brand management domain.

-- Brand type reference data table
CREATE TABLE IF NOT EXISTS brand_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_brand_type_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_brand_type_name ON brand_type (name);

-- Brand status reference data table
CREATE TABLE IF NOT EXISTS brand_status (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_brand_status_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_brand_status_name ON brand_status (name);

-- Brand table
CREATE TABLE IF NOT EXISTS brand (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name              VARCHAR(255) NOT NULL,
    brand_code        VARCHAR(100),
    brand_type_id     UUID NOT NULL,
    brand_status_id   UUID NOT NULL,
    address_street    VARCHAR(500),
    address_city      VARCHAR(255),
    address_postcode  VARCHAR(20),
    address_country   VARCHAR(100),
    comment           TEXT,
    logo_document_id  UUID,
    created_date      TIMESTAMP WITH TIME ZONE,
    modified_date     TIMESTAMP WITH TIME ZONE,
    created_by        VARCHAR(100),
    modified_by       VARCHAR(100),

    CONSTRAINT uq_brand_name UNIQUE (name),
    CONSTRAINT uq_brand_code UNIQUE (brand_code),
    CONSTRAINT fk_brand_brand_type FOREIGN KEY (brand_type_id)
        REFERENCES brand_type(id),
    CONSTRAINT fk_brand_brand_status FOREIGN KEY (brand_status_id)
        REFERENCES brand_status(id)
);

CREATE INDEX IF NOT EXISTS idx_brand_name ON brand (name);
CREATE INDEX IF NOT EXISTS idx_brand_code ON brand (brand_code);
CREATE INDEX IF NOT EXISTS idx_brand_brand_type_id ON brand (brand_type_id);
CREATE INDEX IF NOT EXISTS idx_brand_brand_status_id ON brand (brand_status_id);

-- Brand contact table
CREATE TABLE IF NOT EXISTS brand_contact (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    brand_id      UUID NOT NULL,
    first_name    VARCHAR(255) NOT NULL,
    last_name     VARCHAR(255) NOT NULL,
    role          VARCHAR(255),
    email         VARCHAR(255),
    phone         VARCHAR(50),
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT fk_brand_contact_brand FOREIGN KEY (brand_id)
        REFERENCES brand(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_brand_contact_brand_id ON brand_contact (brand_id);

-- Brand <-> Company junction table (many-to-many)
CREATE TABLE IF NOT EXISTS brand_company_link (
    brand_id   UUID NOT NULL,
    company_id UUID NOT NULL,

    CONSTRAINT pk_brand_company_link PRIMARY KEY (brand_id, company_id),
    CONSTRAINT fk_bcl_brand FOREIGN KEY (brand_id)
        REFERENCES brand(id) ON DELETE CASCADE,
    CONSTRAINT fk_bcl_company FOREIGN KEY (company_id)
        REFERENCES company(id)
);

CREATE INDEX IF NOT EXISTS idx_bcl_brand_id ON brand_company_link (brand_id);
CREATE INDEX IF NOT EXISTS idx_bcl_company_id ON brand_company_link (company_id);

-- Seed default brand types
INSERT INTO brand_type (id, name, active)
VALUES
    (gen_random_uuid(), 'External Client', TRUE),
    (gen_random_uuid(), 'Internal', TRUE),
    (gen_random_uuid(), 'Event', TRUE);

-- Seed default brand statuses
INSERT INTO brand_status (id, name, active)
VALUES
    (gen_random_uuid(), 'Active', TRUE),
    (gen_random_uuid(), 'Archived', TRUE);
