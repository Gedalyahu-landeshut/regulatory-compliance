-- ============================================
-- V025: MP-594 / MP-650 — Analysis Definition corrections + spec-row vocabulary & unit
-- ============================================
-- Implements docs/superpowers/specs/2026-08-18-mp-594-mp-650-db-schema.md (Revision 3).
--
-- 1. unit_type: new reference-data table; unit.type (VARCHAR + CHECK) becomes
--    unit.unit_type_id (FK), so unit types are admin-managed instead of hardcoded.
-- 2. analysis_definition: drop the master-level controlled_values vocabulary, add the
--    has_unit checkbox, and add a real domain CHECK on result_type that excludes PASS_FAIL.
-- 3. spec_row_controlled_value: new per-row vocabulary table (MP-650 Change 1), backfilled
--    from the master controlled_values BEFORE that column is dropped.
-- 4. rawmaterial_specification_row: add unit_id. Unit *type* is a UI-only filter for the
--    unit dropdown and is deliberately NOT persisted on the row — the chosen unit already
--    implies its type via unit.unit_type_id.
--
-- Execution order below is dictated by data dependencies, not by the design doc's section
-- numbering: unit_type must exist before unit is backfilled, and spec_row_controlled_value
-- must exist and be backfilled before analysis_definition.controlled_values is dropped.

-- ── 1. unit_type: new reference-data table ──────────────────────────────
CREATE TABLE IF NOT EXISTS unit_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50) NOT NULL,
    name          VARCHAR(200) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_unit_type_code UNIQUE (code)
);

CREATE INDEX IF NOT EXISTS idx_unit_type_code ON unit_type (code);

-- Carries the two values previously enforced by unit_type_check forward. These rows are NOT
-- optional: they are the backfill source for unit.unit_type_id below, and unit_type_check
-- guarantees every existing unit.type value is exactly one of these two codes.
INSERT INTO unit_type (id, code, name, active)
VALUES
    (gen_random_uuid(), 'WEIGHT', 'Weight', TRUE),
    (gen_random_uuid(), 'VOLUME', 'Volume', TRUE);

-- ── 2. unit: type VARCHAR -> unit_type_id FK ────────────────────────────
-- unit is a populated table, so: add nullable -> backfill -> SET NOT NULL -> add FK.
ALTER TABLE unit ADD COLUMN unit_type_id UUID;

UPDATE unit u
SET unit_type_id = ut.id
FROM unit_type ut
WHERE ut.code = u.type;

ALTER TABLE unit ALTER COLUMN unit_type_id SET NOT NULL;

ALTER TABLE unit ADD CONSTRAINT fk_unit_unit_type
    FOREIGN KEY (unit_type_id) REFERENCES unit_type(id) ON DELETE RESTRICT;

-- Replaces idx_unit_type (which indexed the old VARCHAR column) with the same query shape
-- ("units of this type") now expressed through the FK, which is what the spec-row dialog's
-- cascading unit dropdown filters on.
DROP INDEX IF EXISTS idx_unit_type;
CREATE INDEX IF NOT EXISTS idx_unit_unit_type_id ON unit (unit_type_id);

ALTER TABLE unit DROP CONSTRAINT unit_type_check;
ALTER TABLE unit DROP COLUMN type;

-- ── 3. Remap existing PASS_FAIL rows ────────────────────────────────────
-- TEXT_FREE is the closest semantic fit (free text, no extra validation).
-- Two separate statements are required: rawmaterial_specification_row.type is a *stamped
-- historical copy* of the definition's result_type at row-creation time, not a live
-- projection, so remapping analysis_definition does not touch already-stamped spec rows.
UPDATE analysis_definition SET result_type = 'TEXT_FREE' WHERE result_type = 'PASS_FAIL';
UPDATE rawmaterial_specification_row SET type = 'TEXT_FREE' WHERE type = 'PASS_FAIL';

-- ── 4. spec_row_controlled_value: per-row vocabulary (MP-650 Change 1) ──
-- Created here, before analysis_definition.controlled_values is dropped below, so the
-- backfill has both tables available.
CREATE TABLE IF NOT EXISTS spec_row_controlled_value (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    specification_row_id UUID NOT NULL,
    value                VARCHAR(500) NOT NULL,
    created_date         TIMESTAMP WITH TIME ZONE,
    modified_date        TIMESTAMP WITH TIME ZONE,
    created_by           VARCHAR(100),
    modified_by          VARCHAR(100),

    CONSTRAINT fk_spec_row_controlled_value_row
        FOREIGN KEY (specification_row_id)
        REFERENCES rawmaterial_specification_row(id) ON DELETE CASCADE,
    CONSTRAINT uq_spec_row_controlled_value UNIQUE (specification_row_id, value)
);

-- uq_spec_row_controlled_value's leading column (specification_row_id) already serves the
-- only stated query ("fetch a row's vocabulary"), so no separate index is added.

-- Backfill: every existing spec row referencing a TEXT_CONTROLLED definition inherits that
-- definition's master vocabulary as its own per-row vocabulary. Without this, such rows
-- would have zero values and would fail MP-650's "at least one value required" rule on
-- their next edit. jsonb_array_elements_text unnests the array to one row per value.
INSERT INTO spec_row_controlled_value (id, specification_row_id, value)
SELECT gen_random_uuid(), r.id, v.value
FROM rawmaterial_specification_row r
JOIN analysis_definition d ON d.id = r.analysis_definition_id
CROSS JOIN LATERAL jsonb_array_elements_text(d.controlled_values) AS v(value)
WHERE d.result_type = 'TEXT_CONTROLLED' AND d.controlled_values IS NOT NULL;

-- ── 5. analysis_definition: drop master vocabulary, add has_unit, lock down result_type ──
ALTER TABLE analysis_definition DROP CONSTRAINT chk_controlled_values;
ALTER TABLE analysis_definition DROP COLUMN controlled_values;

ALTER TABLE analysis_definition ADD COLUMN has_unit BOOLEAN NOT NULL DEFAULT FALSE;

-- result_type had no DB-level domain before this change (service-layer validation only).
-- This CHECK is what makes "PASS_FAIL is no longer valid" durable at the DB layer. It is
-- added after the PASS_FAIL remap above, which is a hard ordering requirement.
ALTER TABLE analysis_definition ADD CONSTRAINT chk_analysis_definition_result_type
    CHECK (result_type IN ('NUMERIC', 'TEXT_FREE', 'TEXT_CONTROLLED'));

-- ── 6. rawmaterial_specification_row: unit selection ────────────────────
-- Nullable: only meaningful when the row's analysis definition has has_unit = true, which
-- is a cross-row rule enforced by RawMaterialSpecificationService, not a CHECK.
ALTER TABLE rawmaterial_specification_row ADD COLUMN unit_id UUID;

ALTER TABLE rawmaterial_specification_row ADD CONSTRAINT fk_rm_spec_row_unit
    FOREIGN KEY (unit_id) REFERENCES unit(id) ON DELETE RESTRICT;

CREATE INDEX IF NOT EXISTS idx_rm_spec_row_unit_id ON rawmaterial_specification_row (unit_id);
