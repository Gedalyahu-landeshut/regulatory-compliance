-- ============================================
-- V026: One analysis definition per specification version
-- ============================================
-- Implements the addendum to docs/superpowers/specs/2026-08-18-mp-594-mp-650-db-schema.md.
--
-- Within a single rawmaterial_specification_version, the same analysis_definition may appear at
-- most once: a version states one result for "pH", not two. Nothing enforced this before —
-- V007 created both FK columns but no composite uniqueness — so a second row for the same
-- definition was silently accepted and produced a version with two conflicting answers for the
-- same analysis.
--
-- No de-duplication step precedes the constraint. Both writers of this table insert one row per
-- (version, definition) pair by construction: RawMaterialSpecificationService.addRow creates a
-- single row, and createVersion's copy loop copies each source row exactly once into a fresh
-- version, so it can only reproduce a duplicate that already existed upstream. If any
-- environment does hold pre-existing duplicates, this statement fails loudly at startup with
-- the offending constraint named, which is the correct signal that a data fix is needed — it is
-- not silently worked around here.
--
-- The constraint's implicit index leads with version_id, which is the same leading column as the
-- existing idx_rm_spec_row_version. That index is deliberately left in place: dropping it is a
-- separate change with its own query-plan risk, and it is not what this migration is about.

ALTER TABLE rawmaterial_specification_row
    ADD CONSTRAINT uq_rm_spec_row_version_analysis UNIQUE (version_id, analysis_definition_id);
