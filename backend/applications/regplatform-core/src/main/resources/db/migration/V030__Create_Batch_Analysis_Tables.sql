-- ============================================
-- V030: Batch analyses — analysis type reference data, analysis events, result rows,
--       pinned vocabulary, and batch concession
-- ============================================
-- Implements docs/superpowers/specs/2026-09-02-mp-689-db-schema.md (MP-689), approved at the
-- DB Review gate. Four new tables, two new columns on the existing rawmaterial_batch, and three
-- new batch_audit_event_type rows:
--   1. batch_analysis_type                - admin-managed reference data (§3.1): the kind of
--                                           analysis event (Incoming control / Retest).
--   2. rawmaterial_batch_analysis         - the dated analysis event pinned to one specification
--                                           version (§3.2).
--   3. rawmaterial_batch_analysis_row     - one measured parameter, carrying a snapshot of the
--                                           criterion it was judged against (§3.3).
--   4. batch_analysis_row_controlled_value- the pinned controlled vocabulary of a TEXT_CONTROLLED
--                                           result row (§3.4).
--
-- The load-bearing decision (§2): each result row SNAPSHOTS the specification criterion
-- (spec_text_value / spec_numeric_value / spec_min_value / spec_max_value / unit_id / the
-- controlled vocabulary) instead of reading it live through the pinned version. A specification
-- version's rows stay editable after the version exists (PUT/DELETE .../rows/{rowId}), so a live
-- read would let an edit to a min_value silently flip a six-month-old verdict. This extends the
-- stamping V025 already documents for rawmaterial_specification_row.type one level down, to the
-- criterion values. Those spec* columns are written once, by the create/update service, and are
-- never updated afterwards.
--
-- DDL FORM — a deliberate, reviewed divergence from house style. V009-V029 write
-- `CREATE TABLE IF NOT EXISTS` / `CREATE INDEX IF NOT EXISTS`; this migration does not. Flyway
-- never re-runs a versioned migration, so the only state IF NOT EXISTS covers is "the object
-- unexpectedly already exists" — which a new-table migration should fail loudly on rather than
-- skip silently, leaving a half-built schema that Hibernate's `validate` would then reject with a
-- far less informative message. Design doc §4 makes the bare form binding on this migration.

-- ── 1. batch_analysis_type: reference data (Incoming control / Retest) ──
-- Reference data, not a Java enum: "which kinds of analysis do we perform?" is a lab-process
-- list, and the two nearest precedents in this feature area (batch_status, batch_audit_event_type)
-- are both reference data. The CODE 'RETEST' is load-bearing — deriveBatchProposal branches on it
-- to offer a new retest date — while its label, its active flag and any admin-added types are
-- free; an unknown type simply produces no retest proposal.
CREATE TABLE batch_analysis_type (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code          VARCHAR(50) NOT NULL,
    label         VARCHAR(150) NOT NULL,
    active        BOOLEAN NOT NULL DEFAULT TRUE,
    created_date  TIMESTAMP WITH TIME ZONE,
    modified_date TIMESTAMP WITH TIME ZONE,
    created_by    VARCHAR(100),
    modified_by   VARCHAR(100),

    CONSTRAINT uq_batch_analysis_type_code UNIQUE (code)
);
-- No separate index on (code): uq_batch_analysis_type_code already creates one. (V027's
-- idx_batch_audit_event_type_code duplicates its own UNIQUE; that is not reproduced here.)

INSERT INTO batch_analysis_type (code, label, active)
VALUES ('INCOMING_CONTROL', 'Incoming control', TRUE),
       ('RETEST',           'Retest',           TRUE);

-- ── 2. rawmaterial_batch_analysis: the dated analysis event ─────────────
CREATE TABLE rawmaterial_batch_analysis (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    batch_id            UUID NOT NULL,
    analysis_date       DATE NOT NULL,
    performed_by        VARCHAR(200) NOT NULL,
    analysis_type_id    UUID NOT NULL,
    spec_version_id     UUID,
    spec_version_number INTEGER NOT NULL,
    verdict             VARCHAR(50) NOT NULL,
    cancelled           BOOLEAN NOT NULL DEFAULT FALSE,
    cancellation_reason TEXT,
    created_date        TIMESTAMP WITH TIME ZONE,
    modified_date       TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(100),
    modified_by         VARCHAR(100),

    -- CASCADE: an analysis has no meaning without its batch, and rawmaterial -> rawmaterial_batch
    -- is already ON DELETE CASCADE (V027), so anything weaker here would make deleting a raw
    -- material fail.
    CONSTRAINT fk_rm_batch_analysis_batch FOREIGN KEY (batch_id)
        REFERENCES rawmaterial_batch(id) ON DELETE CASCADE,
    CONSTRAINT fk_rm_batch_analysis_type FOREIGN KEY (analysis_type_id)
        REFERENCES batch_analysis_type(id) ON DELETE RESTRICT,
    -- SET NULL, not RESTRICT: deleting a raw material cascades to its specification versions and
    -- to its batches at the same time, and RESTRICT is checked immediately (PostgreSQL 17), so it
    -- would abort that delete depending on cascade order. The verdict does not depend on this
    -- link — every criterion is snapshotted on the rows below, and spec_version_number is
    -- snapshotted here. An analysis whose pin has been nulled is read-only (cancellable, not
    -- editable); that rule lives in BatchAnalysisService, which returns 409 on update.
    CONSTRAINT fk_rm_batch_analysis_spec_version FOREIGN KEY (spec_version_id)
        REFERENCES rawmaterial_specification_version(id) ON DELETE SET NULL,
    CONSTRAINT chk_rm_batch_analysis_verdict
        CHECK (verdict IN ('CONFORMING', 'NON_CONFORMING', 'INCOMPLETE')),
    -- A cancelled analysis always carries a non-blank reason, and only a cancelled one carries a
    -- reason (AC7). The IS NOT NULL guard is required: a CHECK that evaluates to NULL passes, so
    -- a bare `cancelled = FALSE OR btrim(cancellation_reason) <> ''` would accept (TRUE, NULL).
    CONSTRAINT chk_rm_batch_analysis_cancellation CHECK (
        (cancelled = FALSE AND cancellation_reason IS NULL)
        OR (cancelled = TRUE AND cancellation_reason IS NOT NULL AND btrim(cancellation_reason) <> '')
    )
);

-- "This batch's analyses, newest first" (detail panel) and "latest non-cancelled analysis per
-- batch" (the list's Analyses column). Same shape as V027's audit-entry index.
CREATE INDEX idx_rm_batch_analysis_batch_date
    ON rawmaterial_batch_analysis (batch_id, analysis_date DESC);
-- Backs the SET NULL fix-up when a specification version is deleted; without it every version
-- delete sequentially scans this table.
CREATE INDEX idx_rm_batch_analysis_spec_version
    ON rawmaterial_batch_analysis (spec_version_id);
-- Backs the RESTRICT check when an admin deletes an analysis type (cf. idx_rawmaterial_batch_status_id).
CREATE INDEX idx_rm_batch_analysis_type
    ON rawmaterial_batch_analysis (analysis_type_id);

-- ── 3. rawmaterial_batch_analysis_row: one measured parameter ───────────
-- result_type is a stamped copy, for the same reason V025 gives for
-- rawmaterial_specification_row.type: it decides which widget rendered the result and which
-- branch judged it, so editing an analysis_definition from NUMERIC to TEXT_FREE must not
-- reinterpret a measurement already taken.
CREATE TABLE rawmaterial_batch_analysis_row (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    analysis_id            UUID NOT NULL,
    analysis_definition_id UUID NOT NULL,
    result_type            VARCHAR(50) NOT NULL,
    specified              BOOLEAN NOT NULL,
    spec_text_value        VARCHAR(500),
    spec_numeric_value     NUMERIC(20, 6),
    spec_min_value         NUMERIC(20, 6),
    spec_max_value         NUMERIC(20, 6),
    unit_id                UUID,
    numeric_value          NUMERIC(20, 6),
    text_value             VARCHAR(500),
    manual_verdict         VARCHAR(50),
    comment                TEXT,
    verdict                VARCHAR(50),
    created_date           TIMESTAMP WITH TIME ZONE,
    modified_date          TIMESTAMP WITH TIME ZONE,
    created_by             VARCHAR(100),
    modified_by            VARCHAR(100),

    CONSTRAINT fk_rm_batch_analysis_row_analysis FOREIGN KEY (analysis_id)
        REFERENCES rawmaterial_batch_analysis(id) ON DELETE CASCADE,
    -- RESTRICT: a definition used by a recorded analysis is deactivated, never deleted. The
    -- parameter's display name is read through this FK, which only stays safe because of it.
    CONSTRAINT fk_rm_batch_analysis_row_definition FOREIGN KEY (analysis_definition_id)
        REFERENCES analysis_definition(id) ON DELETE RESTRICT,
    CONSTRAINT fk_rm_batch_analysis_row_unit FOREIGN KEY (unit_id)
        REFERENCES unit(id) ON DELETE RESTRICT,
    -- One row per parameter per analysis — the rule V026 added one level up
    -- (uq_rm_spec_row_version_analysis). Two rows for "pH" is two conflicting answers.
    CONSTRAINT uq_rm_batch_analysis_row_definition UNIQUE (analysis_id, analysis_definition_id),
    -- Mirrors chk_analysis_definition_result_type (V025): PASS_FAIL is not a valid value.
    CONSTRAINT chk_rm_batch_analysis_row_result_type
        CHECK (result_type IN ('NUMERIC', 'TEXT_FREE', 'TEXT_CONTROLLED')),
    -- NULL verdict = "Awaiting result" and is allowed.
    CONSTRAINT chk_rm_batch_analysis_row_verdict
        CHECK (verdict IS NULL OR verdict IN ('PASS', 'FAIL', 'NOT_APPLICABLE')),
    -- TEXT_FREE is the only manually judged type (AC4).
    CONSTRAINT chk_rm_batch_analysis_row_manual_verdict CHECK (
        manual_verdict IS NULL
        OR (result_type = 'TEXT_FREE' AND manual_verdict IN ('PASS', 'FAIL'))
    ),
    -- A numeric parameter's result is numeric, a text parameter's is text. Both NULL passes:
    -- that is a specified parameter still awaiting its result.
    CONSTRAINT chk_rm_batch_analysis_row_result_by_type CHECK (
        (result_type = 'NUMERIC' AND text_value IS NULL)
        OR (result_type <> 'NUMERIC' AND numeric_value IS NULL)
    ),
    -- The two invariants V007 puts on rawmaterial_specification_row, carried onto the snapshot so
    -- a snapshot cannot be less consistent than its source.
    CONSTRAINT chk_rm_batch_analysis_row_spec_exclusivity
        CHECK (NOT (spec_text_value IS NOT NULL AND spec_numeric_value IS NOT NULL)),
    CONSTRAINT chk_rm_batch_analysis_row_spec_min_max
        CHECK (spec_min_value IS NULL OR spec_max_value IS NULL OR spec_min_value <= spec_max_value),
    -- AC6 at the database layer: a parameter absent from the pinned version carries no criterion
    -- and is always NOT_APPLICABLE, so no value it is given can move the analysis verdict.
    -- Written in the `X IS NOT NULL AND X = ...` form the CLAUDE.md invariant rule mandates,
    -- because a bare `verdict = 'NOT_APPLICABLE'` evaluates to NULL — and therefore passes — when
    -- verdict is NULL.
    CONSTRAINT chk_rm_batch_analysis_row_unspecified CHECK (
        specified = TRUE
        OR (verdict IS NOT NULL AND verdict = 'NOT_APPLICABLE'
            AND spec_text_value IS NULL AND spec_numeric_value IS NULL
            AND spec_min_value IS NULL AND spec_max_value IS NULL)
    )
);

-- No index on (analysis_id): uq_rm_batch_analysis_row_definition already leads with it, and
-- "fetch this analysis's rows" is the only access path, so a separate index would be write cost
-- with no read behind it — the reasoning V025 and V026 both give for their own composite
-- constraints.
-- Back the RESTRICT checks when an admin deletes a unit or an analysis definition — the two
-- delete endpoints §6 names (cf. idx_rm_spec_row_unit_id in V025).
CREATE INDEX idx_rm_batch_analysis_row_unit_id
    ON rawmaterial_batch_analysis_row (unit_id);
CREATE INDEX idx_rm_batch_analysis_row_analysis_definition_id
    ON rawmaterial_batch_analysis_row (analysis_definition_id);

-- ── 4. batch_analysis_row_controlled_value: pinned vocabulary snapshot ──
-- A child table rather than a jsonb column: V007 stored a vocabulary as
-- analysis_definition.controlled_values jsonb and V025 deliberately moved it to the
-- spec_row_controlled_value child table. Reintroducing jsonb for the same kind of list, in the
-- same domain, would put the schema back where the repository just moved it from. The snapshot
-- exists because DELETE .../rows/{rowId} and the version delete both exist: a live read can
-- return nothing for an analysis recorded against a real vocabulary, and reopening an Incomplete
-- analysis would then render an empty select.
CREATE TABLE batch_analysis_row_controlled_value (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    analysis_row_id UUID NOT NULL,
    value           VARCHAR(500) NOT NULL,
    created_date    TIMESTAMP WITH TIME ZONE,
    modified_date   TIMESTAMP WITH TIME ZONE,
    created_by      VARCHAR(100),
    modified_by     VARCHAR(100),

    CONSTRAINT fk_batch_analysis_row_controlled_value_row FOREIGN KEY (analysis_row_id)
        REFERENCES rawmaterial_batch_analysis_row(id) ON DELETE CASCADE,
    CONSTRAINT uq_batch_analysis_row_controlled_value UNIQUE (analysis_row_id, value)
);
-- uq_batch_analysis_row_controlled_value leads with analysis_row_id, which serves the only query
-- ("this row's vocabulary"), so no separate index is added.

-- ── 5. rawmaterial_batch: concession is an attribute, not a fifth status ─
-- AC8. batch_status gains no row and the status filter's options are unchanged.
-- NOT NULL with a DEFAULT, so it is safe on the populated table: without a default the statement
-- would abort outright, and db-sync.yml restores production-shaped data into PR previews.
ALTER TABLE rawmaterial_batch
    ADD COLUMN released_under_concession BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE rawmaterial_batch
    ADD COLUMN concession_reason TEXT;

-- Every pre-existing row is (FALSE, NULL) and satisfies the first branch, so no backfill and no
-- de-duplication step is needed. The IS NOT NULL guard is required for the same reason as
-- chk_rm_batch_analysis_cancellation above.
ALTER TABLE rawmaterial_batch ADD CONSTRAINT chk_rawmaterial_batch_concession CHECK (
    (released_under_concession = FALSE AND concession_reason IS NULL)
    OR (released_under_concession = TRUE AND concession_reason IS NOT NULL
        AND btrim(concession_reason) <> '')
);
-- No new index: nothing filters or sorts on concession; the badge is rendered from the row the
-- list already fetches.
-- The CHECK forbids clearing only the reason, so the status-change service clears BOTH columns in
-- the same UPDATE whenever the new status is neither RELEASED nor EXPIRED (§3.5). Expiry does not
-- revoke a concession — "Expired · Under concession" is the truth about that lot — so the
-- scheduled expiry job is deliberately unchanged.

-- ── 6. batch_audit_event_type: the three event codes the ticket scopes ──
-- Inserts, not schema changes: rawmaterial_batch_audit_entry already carries description TEXT
-- NOT NULL, which is where each reason is written.
INSERT INTO batch_audit_event_type (code, label, active)
VALUES ('ANALYSIS_RECORDED',        'Analysis recorded',        TRUE),
       ('ANALYSIS_CANCELLED',       'Analysis cancelled',       TRUE),
       ('RELEASED_UNDER_CONCESSION','Released under concession', TRUE);
