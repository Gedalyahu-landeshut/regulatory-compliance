-- MP-724: create_equipment_type_action_and_equipment_tables
-- Created by ./scripts/new-migration at 2026-10-28T19:11:12Z (UTC).
-- Write the SQL below. Never rename this file. Once it has been pushed it is immutable:
-- correct it with a new migration from ./scripts/new-migration (docs/FLYWAY-AND-PR-PREVIEWS.md).

-- ============================================
-- MP-724: Equipment types, actions and equipment (three admin-maintained reference lists)
-- ============================================
-- Approved at DB Review:
-- docs/superpowers/specs/2026-10-25-MP-724-equipment-reference-data-db-schema.md (§4, §5, §11).
-- The SQL is the design's §5, plus the three name CHECKs the reviewer accepted under OQ6.
-- Review decisions applied: OQ1 - the table name stays `action`; OQ2 - no functional (LOWER) unique
-- index, the plain UNIQUE constraints below are the guarantee and case-insensitivity is the
-- service pre-check's job; OQ6 - each name column carries a trimmed / non-empty CHECK.
--
-- Nothing is schema-qualified: Flyway points itself at the schema to migrate, one per tenant, and
-- these statements are correct run once per schema.
--
-- No existing table is altered. site is an FK target only and gains no column.
-- No INSERT anywhere: the three lists are empty after this migration (AC7). Every list is
-- company-specific, so nothing is seeded by default.
--
-- The name CHECKs (OQ6) make "stored names are trimmed and non-blank" a property of the DATA, so the
-- UNIQUE constraints - the only durable enforcement of AC1, AC2 and AC4 - cannot be sidestepped by
-- a writer that is not the service ("Tank 1 " beside "Tank 1"). The character class is enumerated on
-- purpose, exactly as chk_multisourcing_group_code_trimmed (V20261023_092228_701_01) does: a bare
-- BTRIM(name) strips spaces only, and Java's String.strip() does not remove U+00A0, U+2007 or
-- U+202F. Class: space, tab, LF, CR, form feed, vertical tab (\u000B - \v is not a PostgreSQL
-- escape) and the three no-break spaces. The \u escapes require a UTF-8 server encoding. `name` is
-- NOT NULL in all three tables, so the CHECKs have no NULL hole.

-- ── equipment_type ──────────────────────────────────────────────────────
-- Name-only reference data, shaped like lab (V018). Uniqueness is on the NAME, not on a code: the
-- ticket's field list is a name and an active flag, and AC1's duplicate rule is a duplicate name.
-- The uniqueness is case-SENSITIVE here; the service refuses a case-different duplicate first.
CREATE TABLE IF NOT EXISTS equipment_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_equipment_type_name UNIQUE (name),
    CONSTRAINT chk_equipment_type_name_trimmed
        CHECK (name = BTRIM(name, E' \t\n\r\f\u000B\u00A0\u2007\u202F') AND name <> '')
);

-- No idx_equipment_type_name: uq_equipment_type_name is already backed by a btree index on name.
-- V018's extra idx_lab_name beside uq_lab_name is not copied.

-- ── action ──────────────────────────────────────────────────────────────
-- Identical to equipment_type (AC2: "the same fields and the same duplicate rule as AC1").
-- ACTION is a non-reserved key word in PostgreSQL (allowed as a table name unquoted) and is not in
-- H2's key word list, so the name needs no quoting on either engine.
-- action.name is unique globally, not per site: the ticket scopes only equipment to a site.
CREATE TABLE IF NOT EXISTS action (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(255) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_action_name UNIQUE (name),
    CONSTRAINT chk_action_name_trimmed
        CHECK (name = BTRIM(name, E' \t\n\r\f\u000B\u00A0\u2007\u202F') AND name <> '')
);

-- ── equipment ───────────────────────────────────────────────────────────
-- One named piece of equipment, of one type, on one site, with an optional free-text description.
--
-- description is TEXT, not VARCHAR(n): no business length limit is stated. Nullable with no
-- DEFAULT - NULL is the single spelling of "not set".
--
-- Both FKs are ON DELETE RESTRICT (AC5): a type or site still in use is deactivated, never deleted.
-- This mirrors fk_unit_unit_type (V025) and the two FKs that already point at site from
-- rawmaterial_batch (V027) and formula (V028).
--
-- uq_equipment_site_name is AC4: the same name twice on one site is refused, the same name on two
-- different sites is accepted. There is deliberately NO global UNIQUE (name) - it would refuse what
-- AC4 accepts. Same shape as uq_formula_phase_formula_label (V032).
--
-- AC6 ("an inactive type cannot be chosen") is NOT a CHECK: a CHECK on equipment cannot read
-- equipment_type.active. It is a service rule reusing exception.reference.data.inactive.
CREATE TABLE IF NOT EXISTS equipment (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name              VARCHAR(255) NOT NULL,
    equipment_type_id UUID NOT NULL,
    site_id           UUID NOT NULL,
    description       TEXT,
    active            BOOLEAN NOT NULL DEFAULT TRUE,
    created_date      TIMESTAMP WITH TIME ZONE,
    modified_date     TIMESTAMP WITH TIME ZONE,
    created_by        VARCHAR(100),
    modified_by       VARCHAR(100),

    CONSTRAINT fk_equipment_equipment_type FOREIGN KEY (equipment_type_id)
        REFERENCES equipment_type(id) ON DELETE RESTRICT,
    CONSTRAINT fk_equipment_site FOREIGN KEY (site_id)
        REFERENCES site(id) ON DELETE RESTRICT,
    CONSTRAINT uq_equipment_site_name UNIQUE (site_id, name),
    CONSTRAINT chk_equipment_name_trimmed
        CHECK (name = BTRIM(name, E' \t\n\r\f\u000B\u00A0\u2007\u202F') AND name <> '')
);

-- One named query: equipmentRepository.existsByEquipmentTypeId(id), the pre-check behind AC5's
-- first refusal. Mirrors idx_unit_unit_type_id (V025).
CREATE INDEX IF NOT EXISTS idx_equipment_equipment_type_id ON equipment (equipment_type_id);

-- No idx_equipment_site_id: uq_equipment_site_name leads with site_id and already serves
-- "the equipment on this site" - the existsBySiteId pre-check behind AC5's second refusal.
