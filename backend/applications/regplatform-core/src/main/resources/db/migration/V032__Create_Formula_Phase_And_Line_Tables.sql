-- ============================================
-- V032: Formula composition - phases and lines
-- ============================================
-- Schema for MP-690 (Formulation module - Formulas - Ticket 2: composition grid). A formula's
-- composition is a list of PHASES, each holding an ordered list of LINES. Two tables:
--   1. formula_phase      - a named phase of one formula, ordered within it.
--   2. formula_phase_line - one line of a phase: raw material, percentage, QSP flag, lot.
--
-- Phases are a table rather than a label repeated on every line, so "the lines of a phase stay
-- together" is a property of the shape instead of a renumbering rule the service has to uphold:
-- moving a line to another phase changes its formula_phase_id, reordering phases changes one
-- formula_phase.sort_order, renaming a phase is one UPDATE.
--
-- Deliberately NOT stored, because each is derived on read:
--   * the raw material's commercial name, site code, price, currency and unit - they depend on
--     the formula's CURRENT industrial site (AC7, AC9) and come from rawmaterial / rawmaterial_site;
--   * a QSP line's percentage - it is 100 minus the sum of the other lines (AC4);
--   * the estimated cost and its currency - computed for display, never stored (ticket scope);
--   * "lot from another site" (AC23) - the linked batch's site_id compared with formula.site_id.
-- The reference weight already lives on formula.reference_weight_g (V028); no change here.
--
-- Deletion policy: CASCADE downward (a formula takes its phases, a phase its lines), RESTRICT
-- outward (a raw material or a batch still used by a formula line cannot be deleted out from under
-- it - a formula is the regulatory unit of record).

-- ── formula_phase ───────────────────────────────────────────────────────
-- `label` is free text; '' is a legal label (lines entered without a phase). It is unique per
-- formula because the grid groups by label: two phases with the same label would be one group on
-- screen and two in the data. The service trims the label before writing, so "Phase A" and
-- "Phase A " cannot both exist.
--
-- uq_formula_phase_formula_sort_order is DEFERRABLE INITIALLY DEFERRED so a reorder can rewrite
-- every sort_order in one transaction without colliding mid-way; it is checked at commit.
--
-- uq_formula_phase_id_formula is redundant as a uniqueness rule (id is already the primary key).
-- It exists only as the target of formula_phase_line's composite foreign key below, which needs a
-- non-deferrable unique constraint on exactly (id, formula_id).
CREATE TABLE IF NOT EXISTS formula_phase (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    formula_id    UUID NOT NULL,
    label         VARCHAR(255) NOT NULL DEFAULT '',
    sort_order    INTEGER NOT NULL,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT fk_formula_phase_formula FOREIGN KEY (formula_id)
        REFERENCES formula(id) ON DELETE CASCADE,
    CONSTRAINT uq_formula_phase_formula_label UNIQUE (formula_id, label),
    CONSTRAINT uq_formula_phase_formula_sort_order UNIQUE (formula_id, sort_order)
        DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT uq_formula_phase_id_formula UNIQUE (id, formula_id),
    CONSTRAINT chk_formula_phase_sort_order_non_negative CHECK (sort_order >= 0)
);

-- No separate index on formula_id: uq_formula_phase_formula_label leads with it.

-- ── formula_phase_line ──────────────────────────────────────────────────
-- `formula_id` is carried on the line, and pinned to the phase's formula by the composite foreign
-- key (formula_phase_id, formula_id) -> formula_phase (id, formula_id). It exists for ONE reason:
-- so the database itself enforces "at most one QSP line per formula" (AC5) with a partial unique
-- index. Without the composite FK a line could claim formula A while sitting in a phase of
-- formula B, and the QSP rule would be checked against the wrong formula. No separate FK to
-- formula is needed: the composite FK already guarantees the formula exists through its phase.
--
-- `rawmaterial_id` is NULL on an empty line - one created before the formulator picks a material.
-- RESTRICT: a raw material used in a formula cannot be deleted; the service turns that refusal
-- into a message naming the formulas.
--
-- `percentage` is NULL on an empty line and is ignored on the QSP line (its value is derived).
-- NUMERIC(8,5): 0-100 with five decimals, enough for trace ingredients at 0.00001 %.
--
-- `lot` is the TYPED free-text lot (AC22). `rawmaterial_batch_id` is set instead when the
-- formulator picks a real batch (AC20-AC21); the lot shown is then read from that batch, so a
-- corrected batch number shows corrected. RESTRICT: a batch used by a formula line cannot be
-- deleted - the refusal names the formulas, and the batch must be unpicked there first (AC24 as
-- amended by the PO). The batch must be a batch OF the line's raw material; that spans another
-- table and is enforced in the service, which also clears the batch whenever the line's raw
-- material changes. Duplicating a formula copies neither the lot nor the batch (AC10).
--
-- `sort_order` is the position WITHIN the phase. Deferrable for the same reason as on formula_phase.
CREATE TABLE IF NOT EXISTS formula_phase_line (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    formula_id           UUID NOT NULL,
    formula_phase_id     UUID NOT NULL,
    rawmaterial_id       UUID,
    percentage           NUMERIC(8,5),
    is_qsp               BOOLEAN NOT NULL DEFAULT FALSE,
    lot                  VARCHAR(255),
    rawmaterial_batch_id UUID,
    sort_order           INTEGER NOT NULL,
    created_date         TIMESTAMP WITH TIME ZONE,
    modified_date        TIMESTAMP WITH TIME ZONE,
    created_by           VARCHAR(100),
    modified_by          VARCHAR(100),

    CONSTRAINT fk_formula_phase_line_phase FOREIGN KEY (formula_phase_id, formula_id)
        REFERENCES formula_phase(id, formula_id) ON DELETE CASCADE,
    CONSTRAINT fk_formula_phase_line_rawmaterial FOREIGN KEY (rawmaterial_id)
        REFERENCES rawmaterial(id) ON DELETE RESTRICT,
    CONSTRAINT fk_formula_phase_line_batch FOREIGN KEY (rawmaterial_batch_id)
        REFERENCES rawmaterial_batch(id) ON DELETE RESTRICT,
    CONSTRAINT uq_formula_phase_line_phase_sort_order UNIQUE (formula_phase_id, sort_order)
        DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT chk_formula_phase_line_percentage_range
        CHECK (percentage IS NULL OR (percentage >= 0 AND percentage <= 100)),
    -- A line links to a batch only once it holds a raw material.
    CONSTRAINT chk_formula_phase_line_batch_needs_rawmaterial
        CHECK (rawmaterial_batch_id IS NULL OR rawmaterial_id IS NOT NULL),
    -- A lot is either typed or picked, never both.
    CONSTRAINT chk_formula_phase_line_lot_typed_or_picked
        CHECK (rawmaterial_batch_id IS NULL OR lot IS NULL),
    CONSTRAINT chk_formula_phase_line_sort_order_non_negative CHECK (sort_order >= 0)
);

-- AC5: at most one QSP line per formula. Only formula_id is indexed - adding phase_id would allow
-- one QSP per phase, and adding the line's id would allow any number.
CREATE UNIQUE INDEX IF NOT EXISTS uq_formula_phase_line_one_qsp_per_formula
    ON formula_phase_line (formula_id) WHERE is_qsp;

-- Reads the whole composition of a formula in one pass.
CREATE INDEX IF NOT EXISTS idx_formula_phase_line_formula_id ON formula_phase_line (formula_id);
-- Backs the RESTRICT check on raw-material delete and "which formulas use this material".
CREATE INDEX IF NOT EXISTS idx_formula_phase_line_rawmaterial_id
    ON formula_phase_line (rawmaterial_id);
-- Backs the RESTRICT check on batch delete and "which formulas use this batch".
CREATE INDEX IF NOT EXISTS idx_formula_phase_line_rawmaterial_batch_id
    ON formula_phase_line (rawmaterial_batch_id);
-- No separate index on (formula_phase_id, formula_id) for the composite FK: the cascade from
-- formula_phase looks lines up by formula_phase_id, which uq_formula_phase_line_phase_sort_order
-- leads with.
