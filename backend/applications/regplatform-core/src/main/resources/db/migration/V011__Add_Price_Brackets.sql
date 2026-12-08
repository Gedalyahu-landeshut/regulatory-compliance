-- ============================================================================
-- V011: Detailed Pricing Grid — 3-level hierarchy
--
-- Structure:
--   rawmaterial_site (existing)
--     └── rawmaterial_site_offer      (1 per site — currency, price unit, validity)
--           └── rawmaterial_site_packaging  (N per offer — packaging type + pack size)
--                 └── rawmaterial_site_price_bracket  (N per packaging — qty range + price)
--
-- MOQ is automatically derived from the pack size; not stored on brackets.
-- Pricing data is consumed by the Cost Planning module (not Formulation).
-- ============================================================================

-- ----------------------------------------------------------------------------
-- 1. packaging_type reference table
-- ----------------------------------------------------------------------------

CREATE TABLE packaging_type (
    id            UUID         PRIMARY KEY,
    code          VARCHAR(50)  NOT NULL,
    label         VARCHAR(100) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT uq_packaging_type_code UNIQUE (code)
);

-- Seed standard packaging types
INSERT INTO packaging_type (id, code, label) VALUES
    (gen_random_uuid(), 'BAG',      'Bag'),
    (gen_random_uuid(), 'DRUM',     'Drum'),
    (gen_random_uuid(), 'IBC',      'IBC'),
    (gen_random_uuid(), 'BULK',     'Bulk / Tanker'),
    (gen_random_uuid(), 'CANISTER', 'Canister / Jerry Can'),
    (gen_random_uuid(), 'OTHER',    'Other');

-- ----------------------------------------------------------------------------
-- 2. rawmaterial_site_offer — one per rawmaterial_site
--    Carries invariant data for all packagings: currency, price unit, validity.
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_site_offer (
    id                  UUID         PRIMARY KEY,
    rawmaterial_site_id UUID         NOT NULL,
    currency_code       VARCHAR(3)   NOT NULL,
    price_unit_id       UUID         NOT NULL,
    lead_time           VARCHAR(100),
    valid_from          DATE,
    valid_to            DATE,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT fk_offer_site     FOREIGN KEY (rawmaterial_site_id) REFERENCES rawmaterial_site (id) ON DELETE CASCADE,
    CONSTRAINT fk_offer_currency FOREIGN KEY (currency_code)       REFERENCES currency (code),
    CONSTRAINT fk_offer_unit     FOREIGN KEY (price_unit_id)       REFERENCES unit (id),
    CONSTRAINT uq_offer_per_site UNIQUE (rawmaterial_site_id)
);

CREATE INDEX idx_offer_rawmaterial_site ON rawmaterial_site_offer (rawmaterial_site_id);

-- ----------------------------------------------------------------------------
-- 3. rawmaterial_site_packaging — packaging format per offer
--    pack_size determines the MOQ automatically.
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_site_packaging (
    id                UUID           PRIMARY KEY,
    offer_id          UUID           NOT NULL,
    packaging_type_id UUID           NOT NULL,
    pack_size         NUMERIC(18, 4) NOT NULL,
    pack_size_unit_id UUID           NOT NULL,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT fk_pkg_offer      FOREIGN KEY (offer_id)           REFERENCES rawmaterial_site_offer (id) ON DELETE CASCADE,
    CONSTRAINT fk_pkg_type       FOREIGN KEY (packaging_type_id)  REFERENCES packaging_type (id),
    CONSTRAINT fk_pkg_size_unit  FOREIGN KEY (pack_size_unit_id)  REFERENCES unit (id),
    CONSTRAINT chk_pkg_pack_size CHECK (pack_size > 0)
);

CREATE INDEX idx_packaging_offer ON rawmaterial_site_packaging (offer_id);

-- ----------------------------------------------------------------------------
-- 4. rawmaterial_site_price_bracket — simplified: qty range + price only
--    qty_from is auto-derived (= pack_size for first, = prev qty_to for subsequent).
--    Currency, price unit, lead time are on the parent offer.
-- ----------------------------------------------------------------------------

CREATE TABLE rawmaterial_site_price_bracket (
    id           UUID           PRIMARY KEY,
    packaging_id UUID           NOT NULL,
    qty_from     NUMERIC(18, 4) NOT NULL,
    qty_to       NUMERIC(18, 4),
    price        NUMERIC(18, 6) NOT NULL,

    created_date  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    modified_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(255) NOT NULL DEFAULT 'system',
    modified_by   VARCHAR(255) NOT NULL DEFAULT 'system',

    CONSTRAINT fk_bracket_packaging FOREIGN KEY (packaging_id) REFERENCES rawmaterial_site_packaging (id) ON DELETE CASCADE,
    CONSTRAINT chk_bracket_price    CHECK (price > 0),
    CONSTRAINT chk_bracket_qty      CHECK (qty_to IS NULL OR qty_to > qty_from)
);

CREATE INDEX idx_bracket_packaging ON rawmaterial_site_price_bracket (packaging_id);
