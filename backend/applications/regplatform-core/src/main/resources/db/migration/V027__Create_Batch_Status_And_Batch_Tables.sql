-- ============================================
-- V027: Batch Status reference data + Raw Material Batches & Stock
-- ============================================
-- Schema for MP-604 (Raw Material Batches & Stock tab) and MP-647 (admin-managed Batch Status
-- reference data). Four tables:
--   1. batch_status            - admin-managed reference data (MP-647), replaces the mock's
--                                 static BATCH_STATUSES list. Standard statuses (Quarantine,
--                                 Released, Rejected, Expired) are seeded and system/standard-
--                                 flagged; admins can add further custom statuses via the usual
--                                 reference-data admin console.
--   2. batch_audit_event_type  - admin-manageable reference data for the batch audit trail's
--                                 event kinds (§7/§8.1/§8.3). Per backend/CLAUDE.md's "Enums vs.
--                                 Reference Data" rule, this is reference data rather than a
--                                 fixed enum: batch statuses looked just as fixed until MP-647
--                                 asked for admin-managed custom ones, so a closed VARCHAR/Java
--                                 enum set is not assumed here either.
--   3. rawmaterial_batch       - the core batch entity: one physical lot of a raw material
--                                 received at one site (§1-§6).
--   4. rawmaterial_batch_audit_entry - the read-only audit trail per batch (§7).
--
-- rawmaterial_batch matches the existing `rawmaterial`, `site`, `company` and `unit` reference
-- tables (already real backend entities — see RawMaterial, Site, Company, Unit). Quantity unit
-- (kg/g/L/mL/lb/oz/gallon per §5.2) is an FK to `unit.id`, not a free string — `unit` already
-- exists precisely for this (see RawmaterialSite.unit_id for the identical pattern), so it is
-- reused rather than re-encoding the same closed value set as a second, disconnected list.
--
-- Batch supplier is an FK to `company.id` (filtered client/service-side to CompanyType=Supplier),
-- NOT the older `supplier` reference-data table. Since MP-600 ("revamping of code price screen —
-- new manufacturer card"), this codebase's current model for organizations — including suppliers
-- — is `Company` + the admin-managed `company_type` reference data, and RawmaterialSite's own
-- §5.3 "SiteCode.supplier_id" (supplier_company_id) already uses `company.id`, not `supplier.id`.
-- The older `supplier` table still exists and is still used by RawmaterialSupplier/
-- AlternativeSupplier (pre-MP-600 code not yet migrated), but new work must follow the current
-- convention — rawmaterial_batch originally pointed at `supplier` by mistake; corrected here
-- before merge. The §5.3/§8.3 "SiteCode" supplier pre-fill/coherence-suggestion behaviour uses
-- the existing rawmaterial_site.supplier_company_id column; no further schema change is needed
-- for that part, and it is now consistent with rawmaterial_batch.supplier_id (both `company.id`).

-- ── batch_status (MP-647) ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS batch_status (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50) NOT NULL,
    label         VARCHAR(100) NOT NULL,
    color         VARCHAR(7) NOT NULL,
    standard      BOOLEAN NOT NULL DEFAULT FALSE,
    system        BOOLEAN NOT NULL DEFAULT FALSE,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_batch_status_code UNIQUE (code),
    CONSTRAINT chk_batch_status_color CHECK (color ~ '^#[0-9A-Fa-f]{6}$')
);

CREATE INDEX IF NOT EXISTS idx_batch_status_code ON batch_status (code);

INSERT INTO batch_status (code, label, color, standard, system, active)
VALUES
    ('QUARANTINE', 'Quarantine', '#FDE68A', TRUE, FALSE, TRUE),
    ('RELEASED',   'Released',   '#BBF7D0', TRUE, FALSE, TRUE),
    ('REJECTED',   'Rejected',   '#FECACA', TRUE, FALSE, TRUE),
    ('EXPIRED',    'Expired',    '#E2E8F0', TRUE, TRUE,  TRUE);

-- ── batch_audit_event_type (reference data, not an enum) ────────────────
CREATE TABLE IF NOT EXISTS batch_audit_event_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50) NOT NULL,
    label         VARCHAR(150) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_batch_audit_event_type_code UNIQUE (code)
);

CREATE INDEX IF NOT EXISTS idx_batch_audit_event_type_code ON batch_audit_event_type (code);

INSERT INTO batch_audit_event_type (code, label, active)
VALUES
    ('CREATED',                  'Batch created',                 TRUE),
    ('STATUS_CHANGED',           'Status changed',                TRUE),
    ('QUANTITY_UPDATED',         'Quantity updated',              TRUE),
    ('EXPIRATION_UPDATED',       'Expiration date modified',      TRUE),
    ('RETEST_UPDATED',           'Retest date modified',          TRUE),
    ('NOTES_UPDATED',            'Notes modified',                TRUE),
    ('IDENTIFICATION_UPDATED',   'Identification updated',        TRUE),
    ('SITECODE_SUPPLIER_UPDATED','Default site supplier updated', TRUE);

-- ── rawmaterial_batch (MP-604) ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS rawmaterial_batch (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    rawmaterial_id    UUID NOT NULL,
    site_id           UUID NOT NULL,
    supplier_id       UUID NOT NULL,
    batch_status_id   UUID NOT NULL,
    supplier_lot_no   VARCHAR(100) NOT NULL,
    internal_lot_no   VARCHAR(100) NOT NULL,
    qty_initial       NUMERIC(12,3),
    qty_available     NUMERIC(12,3),
    unit_id           UUID,
    receipt_date      DATE NOT NULL,
    expiration_date   DATE,
    retest_date       DATE,
    notes             TEXT,
    created_date      TIMESTAMP WITH TIME ZONE,
    modified_date     TIMESTAMP WITH TIME ZONE,
    created_by        VARCHAR(100),
    modified_by       VARCHAR(100),

    CONSTRAINT fk_rawmaterial_batch_rawmaterial FOREIGN KEY (rawmaterial_id)
        REFERENCES rawmaterial(id) ON DELETE CASCADE,
    CONSTRAINT fk_rawmaterial_batch_site FOREIGN KEY (site_id)
        REFERENCES site(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rawmaterial_batch_supplier FOREIGN KEY (supplier_id)
        REFERENCES company(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rawmaterial_batch_status FOREIGN KEY (batch_status_id)
        REFERENCES batch_status(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rawmaterial_batch_unit FOREIGN KEY (unit_id)
        REFERENCES unit(id) ON DELETE RESTRICT,
    CONSTRAINT chk_rawmaterial_batch_qty_available_non_negative
        CHECK (qty_available IS NULL OR qty_available >= 0),
    CONSTRAINT chk_rawmaterial_batch_qty_initial_non_negative
        CHECK (qty_initial IS NULL OR qty_initial >= 0)
);

CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_rawmaterial_id ON rawmaterial_batch (rawmaterial_id);
CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_site_id ON rawmaterial_batch (site_id);
CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_status_id ON rawmaterial_batch (batch_status_id);
CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_unit_id ON rawmaterial_batch (unit_id);
-- Backs the §8.1 daily scheduled job's scan for batches whose expiration_date has passed.
CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_expiration_date ON rawmaterial_batch (expiration_date);

-- ── rawmaterial_batch_audit_entry (MP-604 §7) ────────────────────────────
CREATE TABLE IF NOT EXISTS rawmaterial_batch_audit_entry (
    id             UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id       UUID NOT NULL,
    event_type_id  UUID NOT NULL,
    event_date     TIMESTAMP WITH TIME ZONE NOT NULL,
    user_id        VARCHAR(100),
    description    TEXT NOT NULL,

    CONSTRAINT fk_rawmaterial_batch_audit_entry_batch FOREIGN KEY (batch_id)
        REFERENCES rawmaterial_batch(id) ON DELETE CASCADE,
    CONSTRAINT fk_rawmaterial_batch_audit_entry_event_type FOREIGN KEY (event_type_id)
        REFERENCES batch_audit_event_type(id) ON DELETE RESTRICT
);

-- Leads with batch_id to serve "history for this batch, most recent first" (§7).
CREATE INDEX IF NOT EXISTS idx_rawmaterial_batch_audit_entry_batch_id_date
    ON rawmaterial_batch_audit_entry (batch_id, event_date DESC);
