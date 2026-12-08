/**
 * Batch analyses — verdict rules and display labels (MP-689).
 *
 * Pure functions, no React, no I/O. This is the single implementation of "is this parameter a
 * Pass?" — the write dialog calls it on every keystroke to show the live verdict, and
 * `api/batch-analyses.ts` calls it on save to persist the analysis verdict. Two implementations
 * would be two chances to disagree.
 */

import type {
  AnalysisType,
  AnalysisVerdict,
  BatchAnalysis,
  BatchAnalysisRow,
  ParameterVerdict,
} from "@/domains/raw-materials/types/batch-analyses"
import type { BatchStatusId } from "@/domains/raw-materials/types/batches"
import {
  STATUS_QUARANTINE,
} from "@/domains/raw-materials/lib/batches-reference-data"

/**
 * Everything the verdict rules need from a result row, minus the two fields the server owns: the
 * persisted id and the derived `verdict`.
 *
 * Widened deliberately: the write dialog computes the live verdict from unsaved form rows, which
 * have neither yet. A saved `BatchAnalysisRow` satisfies this too, so both paths run exactly the
 * same code.
 */
export type AnalysisRowValues = Omit<BatchAnalysisRow, "id" | "verdict">

// ---------------------------------------------------------------------------
// Labels (fixed English strings — the frontend has no i18n)
// ---------------------------------------------------------------------------

export const PARAMETER_VERDICT_LABELS: Record<ParameterVerdict, string> = {
  PASS: "Pass",
  FAIL: "Fail",
  NOT_APPLICABLE: "—",
}

export const ANALYSIS_VERDICT_LABELS: Record<AnalysisVerdict, string> = {
  CONFORMING: "Conforming",
  NON_CONFORMING: "Non-conforming",
  INCOMPLETE: "Incomplete",
}

/** Shown for a specified parameter that has not been measured yet. */
export const AWAITING_RESULT_LABEL = "Awaiting result"

/**
 * Shown in the Specification column for a parameter absent from the pinned specification version.
 * Deliberately NOT "out of specification" — that phrase means non-conformity in quality control.
 */
export const NOT_SPECIFIED_LABEL = "Not specified"

export const UNDER_CONCESSION_LABEL = "Under concession"

// ---------------------------------------------------------------------------
// Verdict computation
// ---------------------------------------------------------------------------

/**
 * Verdict of one parameter, or `null` when the parameter is specified but not measured yet
 * ("Awaiting result").
 *
 * A parameter that is not in the pinned specification version is always `NOT_APPLICABLE`,
 * whatever value it is given — it can never make an analysis non-conforming.
 */
export function computeRowVerdict(row: AnalysisRowValues): ParameterVerdict | null {
  if (!row.specified) return "NOT_APPLICABLE"

  switch (row.resultType) {
    case "NUMERIC": {
      if (row.numericValue === null) return null
      if (row.specNumericValue !== null) {
        return row.numericValue === row.specNumericValue ? "PASS" : "FAIL"
      }
      if (row.specMinValue === null && row.specMaxValue === null) {
        // Specified, but the spec row carries no comparable criterion — nothing to fail against.
        return "NOT_APPLICABLE"
      }
      const aboveMin = row.specMinValue === null || row.numericValue >= row.specMinValue
      const belowMax = row.specMaxValue === null || row.numericValue <= row.specMaxValue
      return aboveMin && belowMax ? "PASS" : "FAIL"
    }
    case "TEXT_CONTROLLED": {
      const value = row.textValue?.trim() ?? ""
      if (!value) return null
      // An equality check over the row's own pinned vocabulary — an enum match, not free-text
      // matching. The spec row's `textValue` is the value the lab is expected to observe.
      if (!row.specTextValue) return "NOT_APPLICABLE"
      return value === row.specTextValue ? "PASS" : "FAIL"
    }
    case "TEXT_FREE":
      // The only manually judged type: the user picks Pass or Fail, and no comparison is ever
      // performed between the entered text and the expected text. The manual verdict counts only
      // once a result has actually been recorded — with no text the parameter is still awaiting a
      // result, so a Pass on an empty cell can never make the analysis conforming.
      return row.textValue?.trim() ? row.manualVerdict : null
  }
}

/**
 * Verdict of the whole analysis.
 *
 * Incomplete wins over Non-conforming: an analysis with a failure *and* a missing measurement is
 * not finished, so it stays editable rather than freezing on a partial picture.
 */
export function computeAnalysisVerdict(rows: AnalysisRowValues[]): AnalysisVerdict {
  const specified = rows.filter((row) => row.specified)
  const verdicts = specified.map(computeRowVerdict)
  if (verdicts.some((verdict) => verdict === null)) return "INCOMPLETE"
  if (verdicts.some((verdict) => verdict === "FAIL")) return "NON_CONFORMING"
  // Conforming is a positive claim: it needs at least one parameter that was actually judged.
  // Zero specified rows (an empty specification version — the state every V1 starts in, since
  // `createVersion`'s `copyFromVersionId` is optional and rows are added afterwards) and rows
  // that carry no comparable criterion (NOT_APPLICABLE) judge nothing, so such an analysis stays
  // Incomplete: editable, not frozen, and never offered as grounds to release a quarantined
  // batch on which nothing was measured.
  return verdicts.some((verdict) => verdict === "PASS" || verdict === "FAIL")
    ? "CONFORMING"
    : "INCOMPLETE"
}

/**
 * Number of parameters that failed, read from the verdicts the write side stored on the rows and
 * never recomputed — so this count can never disagree with the verdicts rendered beside it. Only
 * specified parameters can fail.
 */
export function countFailedRows(rows: BatchAnalysisRow[]): number {
  return rows.filter((row) => row.verdict === "FAIL").length
}

/**
 * A frozen analysis is read-only: it carries a Conforming / Non-conforming verdict, so its
 * evidence is settled. It can still be cancelled (with a mandatory reason).
 */
export function isAnalysisFrozen(analysis: BatchAnalysis): boolean {
  return !analysis.cancelled && analysis.verdict !== "INCOMPLETE"
}

/** The newest non-cancelled analysis, or null. Cancelled analyses are excluded from every count. */
export function findLatestActiveAnalysis(analyses: BatchAnalysis[]): BatchAnalysis | null {
  const active = analyses.filter((analysis) => !analysis.cancelled)
  if (active.length === 0) return null
  return active.reduce((newest, candidate) =>
    compareByRecency(candidate, newest) < 0 ? candidate : newest
  )
}

/** Sort comparator: newest first, by analysis date then by record creation. */
export function compareByRecency(a: BatchAnalysis, b: BatchAnalysis): number {
  if (a.analysisDate !== b.analysisDate) return a.analysisDate < b.analysisDate ? 1 : -1
  if (a.createdDate !== b.createdDate) return a.createdDate < b.createdDate ? 1 : -1
  return 0
}

// ---------------------------------------------------------------------------
// Display helpers
// ---------------------------------------------------------------------------

/** Human form of the pinned specification for a row, for the Specification column. */
export function formatSpecification(row: AnalysisRowValues): string {
  if (!row.specified) return NOT_SPECIFIED_LABEL

  const unit = row.unitCode ? ` ${row.unitCode}` : ""
  if (row.specNumericValue !== null) return `${row.specNumericValue}${unit}`
  if (row.specMinValue !== null && row.specMaxValue !== null) {
    return `${row.specMinValue} – ${row.specMaxValue}${unit}`
  }
  if (row.specMinValue !== null) return `≥ ${row.specMinValue}${unit}`
  if (row.specMaxValue !== null) return `≤ ${row.specMaxValue}${unit}`
  if (row.specTextValue) return row.specTextValue
  return "—"
}

/** The measured result as shown in read mode. */
export function formatResult(row: AnalysisRowValues): string {
  if (row.numericValue !== null) {
    return row.unitCode ? `${row.numericValue} ${row.unitCode}` : `${row.numericValue}`
  }
  const text = row.textValue?.trim()
  if (text) return text
  return row.specified ? AWAITING_RESULT_LABEL : "—"
}

// ---------------------------------------------------------------------------
// Batch status proposals (§8) — proposed, never applied automatically
// ---------------------------------------------------------------------------

export interface BatchProposal {
  /** Conforming analysis on a batch still in quarantine → propose RELEASED. */
  release: boolean
  /** Non-conforming analysis on a batch still in quarantine → propose REJECTED or a concession. */
  rejectOrConcede: boolean
  /** Conforming retest → propose a new retest date. */
  retestDate: boolean
}

/**
 * What to propose to the user after saving an analysis. Returns `null` when there is nothing to
 * propose, so the caller can skip the dialog entirely.
 *
 * `type` is a `batch_analysis_type` code, and the retest branch matches the literal `RETEST`: an
 * admin-created type is simply not a retest, so it produces no retest proposal.
 */
export function deriveBatchProposal(
  verdict: AnalysisVerdict,
  type: AnalysisType,
  batchStatus: BatchStatusId
): BatchProposal | null {
  const inQuarantine = batchStatus === STATUS_QUARANTINE
  const proposal: BatchProposal = {
    release: verdict === "CONFORMING" && inQuarantine,
    rejectOrConcede: verdict === "NON_CONFORMING" && inQuarantine,
    retestDate: verdict === "CONFORMING" && type === "RETEST",
  }
  if (!proposal.release && !proposal.rejectOrConcede && !proposal.retestDate) return null
  return proposal
}
