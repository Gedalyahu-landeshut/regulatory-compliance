-- ============================================
-- V034: Add usable_in_formula and default_for_new_raw_material to internal_status
-- ============================================
-- MP-706 moves two rules about raw-material internal statuses out of code and into the
-- reference data, so an admin decides them in the admin console:
--   * usable_in_formula            - a raw material with this status may be used in a formula
--                                    composition. Replaces the hardcoded ACTIVE/EXPERIMENTAL list
--                                    in RawMaterialFormulaEligibility.
--   * default_for_new_raw_material - the status a new raw material gets when it is created.
--                                    Replaces the hardcoded "Experimental" code in RawMaterialService.
-- Both are BOOLEAN NOT NULL DEFAULT FALSE, mirroring `active` (V006). The ADD COLUMN with a constant
-- default needs no backfill: every existing row reads FALSE until the first setup below.
--
-- Invariants owned by the database:
--   * AC6 - at most one default status: partial unique index uq_internal_status_single_default.
--     Indexing the boolean itself with WHERE <flag> admits exactly one TRUE row; FALSE rows are not
--     in the index at all.
--   * The default status must be active: internal_status_default_for_new_raw_material_check.
--     Both columns are NOT NULL, so the CHECK has no NULL hole. The service checks this too (to give a
--     readable error when an admin deactivates the default status, or makes an inactive status the
--     default); the CHECK is the guarantee for writes that bypass the service.
-- "No default" (zero TRUE rows) is allowed: a tenant may have no matching status below, and an
-- admin may clear the default. Creating a raw material is then refused by RawMaterialService
-- until an administrator chooses a default, so a new raw material never ends up with no status.
--
-- !! FIRST SETUP (AC9) IS A GUESS FROM EDITABLE NAMES - A PERSON MUST CHECK IT AFTER RELEASE !!
-- internal_status.code is free text that admins can edit. So the first setup below matches
-- statuses by NAME, case-insensitively, and copies the behaviour the code had before this ticket:
--   * usable_in_formula = TRUE for codes ACTIVE and EXPERIMENTAL (any letter case), matching
--     RawMaterialFormulaEligibility.ELIGIBLE_INTERNAL_STATUS_CODES;
--   * default_for_new_raw_material = TRUE for ONE active status whose code is EXPERIMENTAL in
--     any letter case. internal_status.code is unique only case-sensitively, so 'EXPERIMENTAL' and
--     'Experimental' can both exist. The choice is deterministic, so the unique index cannot fail:
--     exact 'Experimental' first (the code RawMaterialService assigned before this migration, so
--     a tenant's default does not change), then exact 'EXPERIMENTAL', then the lowest id.
-- A tenant whose statuses were renamed, translated or spelled differently gets no flag set and no
-- default. After this migration runs, a person must open Admin > Internal statuses for EVERY
-- tenant and confirm (1) which statuses are usable in formulas and (2) which status is the
-- default for new raw materials. Nothing in the application flags a wrong guess.
--
-- Existing raw materials with no status (no row in rawmaterial_internal_status) get the chosen
-- default. A raw material's status is not a column on `rawmaterial`. It is the one row per raw material
-- in rawmaterial_internal_status (uk_rawmaterial_internal_status_unique on rawmaterial_id), so
-- the backfill INSERTs those rows. That is the shape RawMaterialService#create writes. Audit
-- columns are left NULL, which is how the auditing listener records a system operation. If the
-- tenant has no default, nothing is inserted. Raw materials that already have a status are not
-- changed.
--
-- Re-run safety (repo convention, V015/V021/V022): ADD COLUMN is not guarded, because a schema
-- that already has these columns has drifted from its history and should fail loudly. The index
-- uses IF NOT EXISTS. Each data step is guarded by its own WHERE / NOT EXISTS, so running it again
-- does not change the result.
-- Multi-tenant: names are unqualified. Flyway runs this once per tenant schema, and each tenant's
-- first setup is worked out from that tenant's own statuses.

ALTER TABLE internal_status
    ADD COLUMN usable_in_formula            BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN default_for_new_raw_material BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT internal_status_default_for_new_raw_material_check
        CHECK (NOT default_for_new_raw_material OR active);

-- AC6: at most one default status.
CREATE UNIQUE INDEX IF NOT EXISTS uq_internal_status_single_default
    ON internal_status (default_for_new_raw_material)
    WHERE default_for_new_raw_material;

-- First setup (AC9) - name-based guess, see header. Must be checked by a person after release.
UPDATE internal_status
SET usable_in_formula = TRUE
WHERE UPPER(code) IN ('ACTIVE', 'EXPERIMENTAL')
  AND NOT usable_in_formula;

-- The NOT EXISTS keeps this from choosing a second default if this runs again; the
-- deterministic ORDER BY ... LIMIT 1 keeps the unique index from failing when several codes
-- match ignoring case. `AND active` satisfies internal_status_default_for_new_raw_material_check.
UPDATE internal_status
SET default_for_new_raw_material = TRUE
WHERE id = (SELECT candidate.id
            FROM internal_status candidate
            WHERE UPPER(candidate.code) = 'EXPERIMENTAL'
              AND candidate.active
            ORDER BY (candidate.code = 'Experimental') DESC,
                     (candidate.code = 'EXPERIMENTAL') DESC,
                     candidate.id
            LIMIT 1)
  AND NOT EXISTS (SELECT 1 FROM internal_status existing WHERE existing.default_for_new_raw_material);

-- Raw materials with no status get the default (no-op when the tenant has no default).
INSERT INTO rawmaterial_internal_status (id, rawmaterial_id, internal_status_id)
SELECT gen_random_uuid(), rm.id, default_status.id
FROM rawmaterial rm
CROSS JOIN internal_status default_status
WHERE default_status.default_for_new_raw_material
  AND NOT EXISTS (SELECT 1
                  FROM rawmaterial_internal_status rmis
                  WHERE rmis.rawmaterial_id = rm.id);
