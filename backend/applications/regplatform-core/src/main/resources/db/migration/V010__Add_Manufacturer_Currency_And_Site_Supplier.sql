-- ============================================================================
-- V009: Add Manufacturer junction table, Currency reference data,
--       and Supplier + Currency columns on rawmaterial_site
-- ============================================================================

-- 1. New junction table: rawmaterial_manufacturer
--    One-to-one relationship between raw material and manufacturer company.
--    Follows the same pattern as rawmaterial_supplier.
CREATE TABLE rawmaterial_manufacturer (
    id                        UUID PRIMARY KEY,
    rawmaterial_id            UUID         NOT NULL,
    manufacturer_company_id   UUID         NOT NULL,
    manufacturer_site_id      UUID,
    created_date              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date             TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by                VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by               VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uk_rawmaterial_manufacturer_rawmaterial
        UNIQUE (rawmaterial_id),
    CONSTRAINT fk_rawmaterial_manufacturer_rawmaterial
        FOREIGN KEY (rawmaterial_id) REFERENCES rawmaterial (id),
    CONSTRAINT fk_rawmaterial_manufacturer_company
        FOREIGN KEY (manufacturer_company_id) REFERENCES company (id),
    CONSTRAINT fk_rawmaterial_manufacturer_site
        FOREIGN KEY (manufacturer_site_id) REFERENCES company_site (id)
);

CREATE INDEX idx_rawmaterial_manufacturer_rawmaterial
    ON rawmaterial_manufacturer (rawmaterial_id);
CREATE INDEX idx_rawmaterial_manufacturer_company
    ON rawmaterial_manufacturer (manufacturer_company_id);

-- 2. Currency reference data table (text PK = ISO 4217 code)
CREATE TABLE currency (
    code          VARCHAR(3)   PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT true,
    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system'
);

-- Seed common currencies
INSERT INTO currency (code, name) VALUES
    ('EUR', 'Euro'),
    ('USD', 'US Dollar'),
    ('GBP', 'British Pound'),
    ('CHF', 'Swiss Franc'),
    ('JPY', 'Japanese Yen'),
    ('CNY', 'Chinese Yuan'),
    ('CAD', 'Canadian Dollar'),
    ('AUD', 'Australian Dollar'),
    ('KRW', 'South Korean Won'),
    ('BRL', 'Brazilian Real');

-- 3. Add supplier company column to rawmaterial_site
ALTER TABLE rawmaterial_site ADD COLUMN supplier_company_id UUID;
ALTER TABLE rawmaterial_site ADD CONSTRAINT fk_rawmaterial_site_supplier_company
    FOREIGN KEY (supplier_company_id) REFERENCES company (id);

-- 4. Add currency column to rawmaterial_site
ALTER TABLE rawmaterial_site ADD COLUMN currency_code VARCHAR(3);
ALTER TABLE rawmaterial_site ADD CONSTRAINT fk_rawmaterial_site_currency
    FOREIGN KEY (currency_code) REFERENCES currency (code);
