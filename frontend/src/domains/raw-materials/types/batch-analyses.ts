/**
 * Batch analyses — Types (MP-689, flipped to the real backend)
 *
 * Contracts for recording the results of an **internally performed** analysis on a raw-material
 * batch. A batch carries 0..N analyses; each analysis pins one specification version and holds one
 * result row per parameter.
 *
 * Two deliberate design points:
 *
 * 1. **`PASS_FAIL` is absent on purpose.** `AnalysisResultType` mirrors the backend enum
 *    `AnalysisResultType.java`, which lost `PASS_FAIL` in 4.3 (MP-594): migration V025 remapped
 *    every `PASS_FAIL` row to `TEXT_FREE` on both `analysis_definition.result_type` and the
 *    stamped `rawmaterial_specification_row.type`, then added the
 *    `chk_analysis_definition_result_type` CHECK that rejects it at the database layer. The
 *    pass/fail affordance survives as the manual verdict on `TEXT_FREE` (see `manualVerdict`).
 *
 * 2. **The specification limits are snapshotted onto each result row.** Pinning only
 *    `specVersionId` would not make a verdict durable: rows of the *latest* version stay editable
 *    in the Specifications tab, so an existing analysis's verdict could shift underneath it.
 *    Copying the limits onto the row at record time is what makes "creating a later spec version
 *    never retroactively changes an existing verdict" true — and it mirrors what the backend
 *    already does by stamping `rawmaterial_specification_row.type`.
 */

/** Result type of an analysis parameter. Mirrors the backend `AnalysisResultType` enum exactly. */
export type AnalysisResultType = "NUMERIC" | "TEXT_FREE" | "TEXT_CONTROLLED"

/**
 * The two kinds of analysis event seeded by migration V030. Kept as literals because
 * `deriveBatchProposal` branches on the code `RETEST` to offer a new retest date.
 */
export type StandardAnalysisType = "INCOMING_CONTROL" | "RETEST"

/**
 * The `batch_analysis_type` **code** an analysis was recorded under.
 *
 * `batch_analysis_type` is admin-managed reference data, so a customer may add types beyond the
 * two seeded ones — the same widening `BatchStatusId` already uses in `types/batches.ts`. Never
 * index a hardcoded label map with this: render the server-projected `BatchAnalysis.typeLabel`,
 * and read the picker's options from `/v1/reference-data/raw-materials/batch-analysis-types`.
 */
export type AnalysisType = StandardAnalysisType | string

/** Overall verdict of an analysis. Labels: "Conforming" / "Non-conforming" / "Incomplete". */
export type AnalysisVerdict = "CONFORMING" | "NON_CONFORMING" | "INCOMPLETE"

/**
 * Verdict of a single parameter. Labels: "Pass" / "Fail" / "—".
 *
 * `NOT_APPLICABLE` ("—") covers a parameter that is absent from the pinned specification version,
 * or one whose specification row carries no comparable criterion. It is never rendered as "out of
 * specification": in quality control that phrase means non-conformity, so reusing it for "not in
 * the list" would be a contresens.
 *
 * A `null` verdict (not part of this union) means "Awaiting result" — the parameter is specified
 * but has not been measured yet.
 */
export type ParameterVerdict = "PASS" | "FAIL" | "NOT_APPLICABLE"

/**
 * One measured parameter inside an analysis, carrying both the pinned specification snapshot
 * (`spec*`) and the measured result.
 */
export interface BatchAnalysisRow {
  id: string
  analysisDefinitionId: string
  analysisDefinitionName: string
  resultType: AnalysisResultType
  /** False for a parameter added via "+ Add parameter" (absent from the pinned spec version). */
  specified: boolean
  /** Expected text, pinned from the spec row. Never string-compared for `TEXT_FREE`. */
  specTextValue: string | null
  /** Exact expected value, pinned from the spec row (mutually exclusive with min/max). */
  specNumericValue: number | null
  specMinValue: number | null
  specMaxValue: number | null
  /** The spec row's own controlled vocabulary (`TEXT_CONTROLLED` only). */
  specControlledValues: string[]
  /** Short unit form (e.g. "kg"), pinned from the spec row. */
  unitCode: string | null
  /** Measured numeric result (`NUMERIC` only). */
  numericValue: number | null
  /** Measured text result (`TEXT_FREE` / `TEXT_CONTROLLED`). */
  textValue: string | null
  /** User-set verdict — `TEXT_FREE` only, the single manually judged result type. */
  manualVerdict: "PASS" | "FAIL" | null
  comment: string | null
  /**
   * The verdict of this parameter, computed once by the write side and stored. `null` means the
   * parameter is specified but has not been measured yet ("Awaiting result").
   *
   * The read side renders this stored value instead of recomputing it, so the per-row verdicts,
   * the failed count and the analysis-level `verdict` are all one evaluation of the rules. At the
   * backend stage that evaluation belongs to the Java service; recomputing it client-side would be
   * a second implementation of a single QC rule. Deliberately absent from the write requests — the
   * server derives it (see `CreateBatchAnalysisRowRequest`).
   */
  verdict: ParameterVerdict | null
}

/**
 * A dated analysis event on a batch. `verdict` is stored, but is always exactly what
 * `computeAnalysisVerdict(rows)` derives — the api layer recomputes it on every write so the two
 * can never drift.
 */
export interface BatchAnalysis {
  id: string
  batchId: string
  /** ISO date (yyyy-MM-dd). */
  analysisDate: string
  performedBy: string
  type: AnalysisType
  /** Display label of `type`, projected server-side — render this, never a client-side map. */
  typeLabel: string
  /**
   * The pinned specification version this analysis was run against, or `null` once that version
   * has been deleted (the FK is `ON DELETE SET NULL`).
   *
   * A null pin makes the analysis read-only: the server refuses an update with a `409`, because
   * re-deriving the specification snapshot would re-stamp criteria the analysis was never judged
   * against. `specVersionNumber` survives the delete and stays what the UI renders.
   */
  specVersionId: string | null
  specVersionNumber: number
  verdict: AnalysisVerdict
  /** A cancelled analysis stays listed, struck through, and is excluded from every count. */
  cancelled: boolean
  cancellationReason: string | null
  rows: BatchAnalysisRow[]
  createdDate: string
  modifiedDate: string
  /** Null for system operations — `AuditableEntity`'s listener leaves the actor unset. */
  createdBy: string | null
  modifiedBy: string | null
}

/**
 * A result row on the write path — **results only**.
 *
 * Everything else on `BatchAnalysisRow` is server-owned and would be ignored on input: the row id
 * and its `verdict`, the stamped `resultType`/`specified`, and the whole specification snapshot
 * (`spec*`, `unitCode`), which the server derives from the analysis's pinned `specVersionId`. A
 * client that could send its own limits could pin an analysis to criteria the specification never
 * contained — precisely the durability the snapshot exists to provide. Those fields stay on the
 * response, because a verdict must remain reproducible from the row alone.
 */
export type CreateBatchAnalysisRowRequest = Pick<
  BatchAnalysisRow,
  "analysisDefinitionId" | "numericValue" | "textValue" | "manualVerdict" | "comment"
>

/**
 * `batchId` is the path segment of `POST /v1/batches/{batchId}/analyses`, not a body field — it
 * travels here so the api layer takes a single argument. `specVersionNumber` is deliberately
 * absent: the server reads it from the pinned version, so the stored number can never disagree
 * with the version it names.
 */
export interface CreateBatchAnalysisRequest {
  batchId: string
  analysisDate: string
  performedBy: string
  /** A `batch_analysis_type` code; must be active or the server rejects it. */
  type: AnalysisType
  specVersionId: string
  rows: CreateBatchAnalysisRowRequest[]
}

/** Full replacement of an Incomplete analysis — `rows` replaces the stored rows wholesale. */
export type UpdateBatchAnalysisRequest = Omit<CreateBatchAnalysisRequest, "batchId">

export interface CancelBatchAnalysisRequest {
  reason: string
}

export interface ReleaseUnderConcessionRequest {
  reason: string
}
