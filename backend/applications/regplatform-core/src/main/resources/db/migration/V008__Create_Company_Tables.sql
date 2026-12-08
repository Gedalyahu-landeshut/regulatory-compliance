-- ============================================
-- V007: Create Company Module Tables
-- ============================================
-- Creates the company, company_site, company_contact, company_type,
-- and company_type_assignment tables for the companies management domain.

-- Company table
CREATE TABLE IF NOT EXISTS company (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                VARCHAR(255) NOT NULL,
    web                 VARCHAR(500),
    total_revenue       VARCHAR(100),
    worldwide_workforce VARCHAR(100),
    company_code        VARCHAR(100),
    is_subsidiary       BOOLEAN NOT NULL DEFAULT FALSE,
    subsidiary_of_id    UUID,
    comment             TEXT,
    created_date        TIMESTAMP WITH TIME ZONE,
    modified_date       TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(100),
    modified_by         VARCHAR(100),

    CONSTRAINT uq_company_name UNIQUE (name),
    CONSTRAINT uq_company_code UNIQUE (company_code),
    CONSTRAINT fk_company_subsidiary_of FOREIGN KEY (subsidiary_of_id)
        REFERENCES company(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_company_name ON company (name);
CREATE INDEX IF NOT EXISTS idx_company_code ON company (company_code);
CREATE INDEX IF NOT EXISTS idx_company_subsidiary_of_id ON company (subsidiary_of_id);

-- Company site table
CREATE TABLE IF NOT EXISTS company_site (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id          UUID NOT NULL,
    site_name           VARCHAR(255),
    country_code        VARCHAR(100) NOT NULL,
    city                VARCHAR(255) NOT NULL,
    address             VARCHAR(500),
    zip_code            VARCHAR(20),
    state_region        VARCHAR(255),
    phone_number        VARCHAR(50),
    email               VARCHAR(255),
    china_manufacturer  VARCHAR(500),
    created_date        TIMESTAMP WITH TIME ZONE,
    modified_date       TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(100),
    modified_by         VARCHAR(100),

    CONSTRAINT fk_company_site_company FOREIGN KEY (company_id)
        REFERENCES company(id) ON DELETE CASCADE,
    CONSTRAINT fk_company_site_country FOREIGN KEY (country_code)
        REFERENCES country(code)
);

CREATE INDEX IF NOT EXISTS idx_company_site_company_id ON company_site (company_id);
CREATE INDEX IF NOT EXISTS idx_company_site_country_code ON company_site (country_code);

-- Company contact table
CREATE TABLE IF NOT EXISTS company_contact (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    site_id             UUID NOT NULL,
    title               VARCHAR(20),
    last_name           VARCHAR(255) NOT NULL,
    first_name          VARCHAR(255),
    job_title           VARCHAR(255),
    phone_number        VARCHAR(50),
    email               VARCHAR(255),
    created_date        TIMESTAMP WITH TIME ZONE,
    modified_date       TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(100),
    modified_by         VARCHAR(100),

    CONSTRAINT fk_company_contact_site FOREIGN KEY (site_id)
        REFERENCES company_site(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_company_contact_site_id ON company_contact (site_id);

-- Company type reference data table
CREATE TABLE IF NOT EXISTS company_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_company_type_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_company_type_name ON company_type (name);

-- Company type assignment join table
CREATE TABLE IF NOT EXISTS company_type_assignment (
    company_id      UUID NOT NULL,
    company_type_id UUID NOT NULL,

    CONSTRAINT pk_company_type_assignment PRIMARY KEY (company_id, company_type_id),
    CONSTRAINT fk_cta_company FOREIGN KEY (company_id)
        REFERENCES company(id) ON DELETE CASCADE,
    CONSTRAINT fk_cta_company_type FOREIGN KEY (company_type_id)
        REFERENCES company_type(id)
);

CREATE INDEX IF NOT EXISTS idx_cta_company_id ON company_type_assignment (company_id);
CREATE INDEX IF NOT EXISTS idx_cta_company_type_id ON company_type_assignment (company_type_id);

-- Seed default company types
INSERT INTO company_type (id, name, active)
VALUES
    (gen_random_uuid(), 'Manufacturer', TRUE),
    (gen_random_uuid(), 'Supplier', TRUE),
    (gen_random_uuid(), 'Subcontractor', TRUE),
    (gen_random_uuid(), 'Packaging', TRUE),
    (gen_random_uuid(), 'Test', TRUE);
