-- MP-723: add_operating_procedures
-- Created by ./scripts/new-migration at 2026-10-23T13:41:24Z (UTC).
-- Write the SQL below. Never rename this file. Once it has been pushed it is immutable:
-- correct it with a new migration from ./scripts/new-migration (docs/FLYWAY-AND-PR-PREVIEWS.md).

-- ============================================
-- MP-723: Operating procedures (general, per phase, per line)
-- ============================================
-- Approved at DB Review:
-- docs/superpowers/specs/2026-10-17-MP-723-operating-procedures-db-schema.md (§4, §5).
-- That document named this migration V035; the integer-numbered sequence is frozen at V034 and a
-- new V<integer>__ file is rejected by CI, so this generator-created timestamped name is used
-- instead. The SQL is unchanged from the approved design.
--
-- The three free-text operating procedures of a formula. One column per table that already owns
-- the row the text describes:
--   * formula.operating_procedure            - the whole formula's procedure (AC1)
--   * formula_phase.operating_procedure      - one named phase's procedure (AC2)
--   * formula_phase_line.instruction         - one composition line's short instruction (AC3)
--
-- Each text belongs to the row it describes, so three criteria come for free rather than needing a
-- rule anyone has to uphold: the instruction rides the line's identity, so a reorder, a phase-cell
-- change, a drag into another phase and a phase rename all leave it in place (AC3) - including on
-- a line that holds NO raw material, since formula_phase_line.rawmaterial_id is nullable by design
-- (V032) and nothing here changes that. A rename writes only the label of an existing
-- formula_phase row, so the phase keeps its id, its sort_order and its procedure (AC6). A phase
-- that loses its last line is deleted by the service and takes its procedure with it, which is
-- exactly what AC8's confirmation warns the user about - no orphan copy and no soft delete.
--
-- TEXT, not VARCHAR(n): AC13 forbids a length limit, and backend/CLAUDE.md reserves VARCHAR(n)
-- for a length limit that is a real business rule. formula.notes TEXT is the precedent on this
-- very table. The general procedure is a separate column from notes on purpose: V029 split this
-- formula's free text BY PURPOSE, notes being the formulator's lab notebook rather than the
-- instructions for making the product.
--
-- All three are added NULLABLE with NO DEFAULT and NO BACKFILL. NULL means "not set" - which is
-- true of every existing row - and the API serves "" for it, the value the UI renders as
-- "Not set". A blank or whitespace-only write is normalised back to NULL by the service, so
-- "not set" has exactly one spelling in the database. A DEFAULT '' would create the second
-- spelling that convention exists to avoid, and adding NOT NULL with no DEFAULT to a populated
-- table aborts the migration (backend/CLAUDE.md) - these columns have no business reason to be
-- NOT NULL anyway.
--
-- Compatibility: ADD COLUMN with no NOT NULL and no DEFAULT is a metadata-only change in
-- PostgreSQL and cannot abort on existing rows - the reasoning V029 already recorded for this
-- repository. Nothing here narrows anything: no shorter length, no tighter type, no new UNIQUE
-- over existing data, no new FK on an existing column, no drop and no rename. There is therefore
-- no "what happens to rows that violate it" case to answer.
--
-- No index: a procedure text is never filtered, joined or sorted on. It is read only as part of
-- the composition read, already served by idx_formula_phase_line_formula_id and by
-- uq_formula_phase_formula_label's leading formula_id column.
--
-- No constraint: there is no integrity the database can assert over free text, and the ones that
-- matter already exist - fk_formula_phase_formula ON DELETE CASCADE takes a phase procedure with
-- its phase, fk_formula_phase_line_phase cascades an instruction with its line, and
-- uq_formula_phase_formula_label (formula_id, label) is AC7's "already used" rule on the trimmed
-- label. In particular NO CHECK (label <> '' OR operating_procedure IS NULL): "the No phase group
-- shows no procedure button" (AC2) is a presentation decision the client already implements, and a
-- CHECK would need a migration to reverse.
--
-- No reference-data row: AC11's History entries reuse the ATTRIBUTE_MODIFIED event type already
-- seeded by V028, so this migration is pure DDL with no data step.
--
-- Nothing is schema-qualified: Flyway points itself at the schema to migrate (one per tenant in
-- the multi-tenant configuration), and these three statements are correct run once per schema.

ALTER TABLE formula
    ADD COLUMN operating_procedure TEXT;

ALTER TABLE formula_phase
    ADD COLUMN operating_procedure TEXT;

ALTER TABLE formula_phase_line
    ADD COLUMN instruction TEXT;
