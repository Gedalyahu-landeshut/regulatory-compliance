-- MP-691: add_premix_reference_and_not_included_to_formula_phase_line
-- Created by ./scripts/new-migration at 2026-10-23T04:57:13Z (UTC).
-- Write the SQL below. Never rename this file. Once it has been pushed it is immutable:
-- correct it with a new migration from ./scripts/new-migration (docs/FLYWAY-AND-PR-PREVIEWS.md).
-- ============================================
-- V035: Pre-mix reference and "Not included" on a composition line
-- ============================================
-- MP-691. A composition line (V032 formula_phase_line) can reference ONE raw material or ONE
-- pre-mix formula, and carries the "weighed in the lab, excluded from regulatory documents" flag
-- with the level at which that exclusion applies. Approved design:
-- docs/superpowers/specs/2026-10-13-MP-691-db-schema.md (sections 3, 4, 10).
--
-- THREE COLUMNS:
--   * premix_formula_id  - the pre-mix formula this line points at; NULL on a raw-material line
--                          and on the empty line MP-690 creates before a material is picked.
--                          RESTRICT: a pre-mix used by a formula line cannot be deleted. There is
--                          no formula-delete path today, so this is a backstop; whoever builds one
--                          should name the consuming formulas first, the way the raw-material
--                          delete guard does, rather than let the FK refuse opaquely.
--   * not_included       - the per-line exclusion flag. NOT NULL is safe on this populated table
--                          because a constant DEFAULT is supplied: from PostgreSQL 11 a constant
--                          default is stored in the catalog and no row is rewritten.
--   * not_included_level - THIS_PREMIX or FINAL_FORMULA; NULL whenever not_included is FALSE, and
--                          NULL on a formula that is not itself a pre-mix, where the question has
--                          no meaning. VARCHAR(20) + CHECK: the set is fixed by the code, and the
--                          two values are the two positions a composition hierarchy has. The
--                          entity ties the width to FormulaPhaseLine.MAX_NOT_INCLUDED_LEVEL_LENGTH.
--
-- DELIBERATELY NOT A COLUMN: a line-kind DISCRIMINATOR. premix_formula_id already says what a
-- line points at - non-NULL is a pre-mix line, NULL a raw-material or an empty one - so a stored
-- copy would be a derivable column with two writers, and would need a backfill of every existing
-- row. There is no discriminator in the API contract either: FormulaLineResponse.kind and
-- FormulaCompositionMapper.LINE_KIND_RAW_MATERIAL are removed at the Backend stage.
--
-- WHAT THIS MIGRATION DOES NOT ENFORCE, because none of it is expressible as a table CHECK -
-- each is a service rule with its own message (see the design document, section 6):
--   * "a FILLED line references exactly one of the two" - the empty line (both references NULL)
--     must stay legal, which is why the CHECK below says "never both" and not "exactly one";
--   * the 5-level nesting ceiling and any INDIRECT cycle - both span arbitrarily many rows, the
--     same reason V028 gives for the depth limit it could not express either;
--   * "the referenced formula must carry is_premix" (whatever its status) - another table;
--   * "not_included_level is required when the edited formula is itself a pre-mix, and NULL
--     otherwise" - depends on formula.is_premix, another table.
--
-- Re-run safety (repo convention, V015/V021/V022/V034): ADD COLUMN is not guarded - a schema that
-- already has these columns has drifted from its history and should fail loudly here. The index
-- uses IF NOT EXISTS. No data step: the DEFAULT covers every existing row and nothing is
-- backfilled.
-- Multi-tenant: names are unqualified; Flyway runs this once per tenant schema.

ALTER TABLE formula_phase_line
    ADD COLUMN premix_formula_id  UUID,
    ADD COLUMN not_included       BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN not_included_level VARCHAR(20),

    ADD CONSTRAINT fk_formula_phase_line_premix FOREIGN KEY (premix_formula_id)
        REFERENCES formula(id) ON DELETE RESTRICT,

    -- AC7, the half every row can keep: never both references. "Never NEITHER on a filled line"
    -- is a service rule - both NULL is the empty line.
    ADD CONSTRAINT chk_formula_phase_line_single_reference
        CHECK (rawmaterial_id IS NULL OR premix_formula_id IS NULL),

    -- AC6, the direct half of "a formula cannot contain itself". formula_id is pinned to the
    -- phase's formula by the composite FK, so this compares the right two values on one row.
    -- Mirrors chk_formula_premix_use_not_self (V028).
    ADD CONSTRAINT chk_formula_phase_line_premix_not_self
        CHECK (premix_formula_id IS NULL OR premix_formula_id <> formula_id),

    -- A pre-mix line's Lot is TYPED free text only; batch suggestions are raw-material only.
    -- Logically implied by chk_formula_phase_line_batch_needs_rawmaterial (V032) +
    -- chk_formula_phase_line_single_reference above: a batch forces a raw material, and a raw
    -- material forbids a pre-mix. Kept deliberately so the rule is stated LOCALLY and BY NAME -
    -- a reader of the table, and the error a bad write produces, sees "no batch on a pre-mix
    -- line" instead of having to derive it from two other constraints - and so it survives any
    -- future relaxation of batch_needs_rawmaterial. It costs one boolean evaluation per write on
    -- a table written one row at a time by a formulator.
    ADD CONSTRAINT chk_formula_phase_line_premix_no_batch
        CHECK (premix_formula_id IS NULL OR rawmaterial_batch_id IS NULL),

    -- The closed code set. The IS NULL guard is explicit: without it the expression is NULL for a
    -- NULL level, and a NULL CHECK PASSES - "no level" must be a deliberate TRUE, not an accident.
    ADD CONSTRAINT chk_formula_phase_line_not_included_level
        CHECK (not_included_level IS NULL
               OR not_included_level IN ('THIS_PREMIX', 'FINAL_FORMULA')),

    -- A level only ever qualifies a ticked line. not_included is NOT NULL, so the right-hand side
    -- can never be NULL.
    ADD CONSTRAINT chk_formula_phase_line_not_included_level_needs_flag
        CHECK (not_included_level IS NULL OR not_included = TRUE);

-- Backs the RESTRICT check on deleting a pre-mix formula, and "which formulas use this pre-mix" -
-- the query that rebuilds formula_premix_use from the lines. PostgreSQL indexes no referencing side
-- automatically, and no existing index on this table contains this column. Same reason V032 indexes
-- rawmaterial_id and rawmaterial_batch_id: neither delete is hot either.
CREATE INDEX IF NOT EXISTS idx_formula_phase_line_premix_formula_id
    ON formula_phase_line (premix_formula_id);
