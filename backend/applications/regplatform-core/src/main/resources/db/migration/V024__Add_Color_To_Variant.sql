-- ============================================
-- V024: Add Color To Variant
-- ============================================
-- Adds an optional colour-swatch value to variant (MP-631, follow-up from MP-610).
-- Nullable: most variants have no colour; NULL renders no swatch. Format/hex
-- validation ("#RRGGBB") is enforced at the Jakarta Validation layer, not here,
-- per backend/CLAUDE.md's "single-field shape" rule. Matches the existing
-- project_status.color VARCHAR(7) precedent (V020).

ALTER TABLE variant
    ADD COLUMN color VARCHAR(7);
