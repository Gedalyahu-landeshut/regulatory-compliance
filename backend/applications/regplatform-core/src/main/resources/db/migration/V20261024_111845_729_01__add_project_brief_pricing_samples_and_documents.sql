-- MP-729: add_project_brief_pricing_samples_and_documents
-- Created by ./scripts/new-migration at 2026-10-24T11:18:45Z (UTC).
-- Write the SQL below. Never rename this file. Once it has been pushed it is immutable:
-- correct it with a new migration from ./scripts/new-migration (docs/FLYWAY-AND-PR-PREVIEWS.md).

-- ============================================
-- MP-729: Project brief, regulatory, pricing, samples and attachments
-- ============================================
-- Approved at DB Review on 2026-10-24:
-- docs/superpowers/specs/2026-10-24-mp-729-project-brief-fields-db-schema.md. This migration
-- reproduces its §3 exactly, in the order §8 sets (§3.1, §3.2, §3.3, §3.4, §3.5). O1 was accepted
-- as written (guarded COUNT insert), and the currency column has no default.
--
-- What it adds:
--   1. project: 12 nullable columns - 4 brief texts, the pricing currency + 3 price targets, the
--      sample quantity + its unit and the bulk weight + its unit - with 3 FKs and 5 CHECKs.
--   2. project_application_use - project <-> substance_application_and_use (many-to-many).
--   3. project_target_market   - project <-> country (many-to-many).
--   4. project_document        - a project's attachments, each a link to one document_core row.
--   5. unit_type 'COUNT'       - one reference row, inserted only if the tenant has none yet.
--
-- Compatibility: additive only. No existing column is changed, no existing row is updated, and
-- there is no backfill (the mock store this replaces is per-tab browser memory). Every new project
-- column is nullable with no default, so existing rows hold NULL in all 12. Every CHECK below is
-- true when its columns are NULL, so every existing row passes it. Nothing narrows an existing
-- column and no UNIQUE is imposed over existing data.
--
-- MULTI-TENANCY - every name is unqualified. Flyway runs this file once per tenant schema
-- (HybridFlywayConfig under the `multitenant` profile, `schemas: public` otherwise). The COUNT
-- seed is inserted once per tenant, with a generated id, and is guarded because a tenant's admin
-- may already have created a COUNT unit type through UnitTypeController.
--
-- DDL FORM - unguarded (no IF NOT EXISTS), following the MP-701 migration's reasoning: a versioned
-- migration never re-runs, so an object that already exists means drift, which should fail here.
-- Only the data step (§3.5) is guarded, because a hand-made COUNT row is normal admin use, not
-- drift.
--
-- Invariants owned by the database:
--   * A price target needs a currency - chk_project_price_target_currency. A currency alone is
--     allowed (the user may pick it before typing a price).
--   * A sample quantity and its unit are both set or both empty - chk_project_sample_quantity_unit.
--   * A bulk weight and its unit are both set or both empty - chk_project_bulk_weight_unit.
--   * No negative price target, sample quantity or bulk weight -
--     chk_project_price_targets_non_negative, chk_project_sample_amounts_non_negative.
--   * Every currency, unit, application/use and country a project references exists, and cannot
--     be deleted while referenced - the ON DELETE RESTRICT FKs.
--   * A project links each application/use and each country at most once - the composite PKs.
--   * One file belongs to exactly one project attachment - uq_project_document_document_core.
--   * Deleting a project removes its link rows and attachment rows - ON DELETE CASCADE.
--
-- Invariants the DATABASE DOES NOT OWN - service obligations (design doc §5). Each needs service
-- code so the failure is a readable 4xx with an i18n message instead of a raw constraint error:
--   1. Active on write: each newly referenced currency, unit, application/use and country must
--      exist (ResourceNotFoundException) and be active
--      (BusinessRuleException("exception.reference.data.inactive", name)). A value already saved
--      on the project is not re-checked when another field is saved.
--   2. Unit type: sample_quantity_unit_id must be a unit whose unit_type.code = 'COUNT', and
--      bulk_weight_unit_id one whose code is 'WEIGHT'. Matched on the code, never the name. A CHECK
--      cannot read another table, and this schema has no triggers.
--   3. Project delete removes attachment files. The project_id cascade removes the
--      project_document rows but NOT the document_core rows (or their bytes): the FK points from
--      the link to the file. ProjectService.delete must collect the document_core ids AND their
--      storage keys BEFORE deleteById, then delete those document_core rows and stored files.
--      DocumentCoreService.deleteFileOnly(id) silently skips the file once its row is gone.
--   4. Attachment delete removes the project_document row, then its document_core row
--      (uq_project_document_document_core makes that safe).
--   5. Paired values: check the pairings above in the service and return a readable error; the
--      CHECKs are the backstop for any other writer.
--   6. Many-to-many writes replace the whole set, with duplicate ids collapsed before insert (the
--      composite PKs would otherwise refuse them).
--   7. Clearing a scalar: the new scalars are written per card as whole groups (brief, pricing,
--      samples), so a quantity and its unit are always cleared in the same write.
--
-- Variant cost per kg (ticket §3) is derived on read and needs no schema (design doc §6).

-- ── 3.1 New columns on project ────────────────────────────────────────────────
ALTER TABLE project
    -- Brief (free text, unbounded like project.comment and project.status_reason)
    ADD COLUMN target_consumer          TEXT,
    ADD COLUMN claims                   TEXT,
    ADD COLUMN formulation_constraints  TEXT,
    ADD COLUMN packaging_constraints    TEXT,
    -- Pricing
    ADD COLUMN currency_code            VARCHAR(3),
    ADD COLUMN cost_price_target        NUMERIC(14,4),
    ADD COLUMN distributor_price_target NUMERIC(14,4),
    ADD COLUMN retail_price_target      NUMERIC(14,4),
    -- Samples
    ADD COLUMN sample_quantity          NUMERIC(12,3),
    ADD COLUMN sample_quantity_unit_id  UUID,
    ADD COLUMN bulk_weight              NUMERIC(12,3),
    ADD COLUMN bulk_weight_unit_id      UUID,

    ADD CONSTRAINT fk_project_currency FOREIGN KEY (currency_code)
        REFERENCES currency (code) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_project_sample_quantity_unit FOREIGN KEY (sample_quantity_unit_id)
        REFERENCES unit (id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_project_bulk_weight_unit FOREIGN KEY (bulk_weight_unit_id)
        REFERENCES unit (id) ON DELETE RESTRICT,

    -- Decision 4: a price with no currency is meaningless.
    ADD CONSTRAINT chk_project_price_target_currency CHECK (
        currency_code IS NOT NULL
        OR (cost_price_target IS NULL
            AND distributor_price_target IS NULL
            AND retail_price_target IS NULL)),
    -- Decision 4: a quantity and its unit are set together or not at all. Written with IS NULL /
    -- OR / AND only, the operators the MP-691 CHECKs already use on main.
    ADD CONSTRAINT chk_project_sample_quantity_unit CHECK (
        (sample_quantity IS NULL OR sample_quantity_unit_id IS NOT NULL)
        AND (sample_quantity_unit_id IS NULL OR sample_quantity IS NOT NULL)),
    ADD CONSTRAINT chk_project_bulk_weight_unit CHECK (
        (bulk_weight IS NULL OR bulk_weight_unit_id IS NOT NULL)
        AND (bulk_weight_unit_id IS NULL OR bulk_weight IS NOT NULL)),
    -- The mock form refuses negatives (pricing-card-form toNum, samples-card-form).
    ADD CONSTRAINT chk_project_price_targets_non_negative CHECK (
        (cost_price_target IS NULL OR cost_price_target >= 0)
        AND (distributor_price_target IS NULL OR distributor_price_target >= 0)
        AND (retail_price_target IS NULL OR retail_price_target >= 0)),
    ADD CONSTRAINT chk_project_sample_amounts_non_negative CHECK (
        (sample_quantity IS NULL OR sample_quantity >= 0)
        AND (bulk_weight IS NULL OR bulk_weight >= 0));

-- ── 3.2 project_application_use (many-to-many -> substance_application_and_use) ─
CREATE TABLE project_application_use (
    project_id     UUID NOT NULL,
    -- Named application_id, as both existing links to this table spell it
    -- (restriction_applications, impurity_restriction_applications, V002).
    application_id UUID NOT NULL,

    CONSTRAINT pk_project_application_use PRIMARY KEY (project_id, application_id),
    CONSTRAINT fk_project_application_use_project FOREIGN KEY (project_id)
        REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_application_use_application FOREIGN KEY (application_id)
        REFERENCES substance_application_and_use (id) ON DELETE RESTRICT
);

-- The PK's leading project_id serves "the links of this project" and the cascade; this index
-- serves the FK check when an admin deletes a referenced application/use.
CREATE INDEX idx_project_application_use_application
    ON project_application_use (application_id);

-- ── 3.3 project_target_market (many-to-many -> country) ──────────────────────
CREATE TABLE project_target_market (
    project_id   UUID         NOT NULL,
    country_code VARCHAR(100) NOT NULL,

    CONSTRAINT pk_project_target_market PRIMARY KEY (project_id, country_code),
    CONSTRAINT fk_project_target_market_project FOREIGN KEY (project_id)
        REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_target_market_country FOREIGN KEY (country_code)
        REFERENCES country (code) ON DELETE RESTRICT
);

-- Serves the FK check when an admin deletes a referenced country.
CREATE INDEX idx_project_target_market_country
    ON project_target_market (country_code);

-- ── 3.4 project_document (attachments -> document_core) ───────────────────────
-- Uploader and upload date are the audit columns (nullable by design: the auditing listener
-- leaves them NULL for system operations).
CREATE TABLE project_document (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id       UUID NOT NULL,
    document_core_id UUID NOT NULL,
    created_date     TIMESTAMP WITH TIME ZONE,
    modified_date    TIMESTAMP WITH TIME ZONE,
    created_by       VARCHAR(100),
    modified_by      VARCHAR(100),

    -- One file belongs to exactly one project attachment.
    CONSTRAINT uq_project_document_document_core UNIQUE (document_core_id),
    CONSTRAINT fk_project_document_project FOREIGN KEY (project_id)
        REFERENCES project (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_document_document_core FOREIGN KEY (document_core_id)
        REFERENCES document_core (id) ON DELETE RESTRICT
);

CREATE INDEX idx_project_document_project ON project_document (project_id);

-- ── 3.5 Seed the COUNT unit type ──────────────────────────────────────────────
-- Guarded: an admin may already have created COUNT in this tenant; that row is kept as it is,
-- including its name and active flag (design doc O1, accepted at DB Review).
INSERT INTO unit_type (id, code, name, active)
SELECT gen_random_uuid(), 'COUNT', 'Count', TRUE
WHERE NOT EXISTS (SELECT 1 FROM unit_type WHERE code = 'COUNT');
