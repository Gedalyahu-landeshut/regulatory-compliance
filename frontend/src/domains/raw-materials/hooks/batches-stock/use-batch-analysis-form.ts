"use client"

/**
 * useBatchAnalysisForm — form state for the batch analysis dialog (MP-689).
 *
 * RHF 7 + zod 4 + `useFieldArray`, matching `use-new-batch-form.ts`.
 *
 * Two things this hook is careful about:
 *
 * - **The pinned version is local state, not a form field.** Changing it re-seeds the row array,
 *   which would be an effect writing back into the form it reads from. Keeping the selection
 *   outside RHF makes the re-seed a one-way synchronisation guarded by a ref, so it runs exactly
 *   once per selected version and is StrictMode-safe. When the re-seed would throw away results
 *   the user already typed, the switch is held in `pendingVersionChange` until the form confirms
 *   it (design §10).
 * - **Row limits are snapshotted, never re-read.** Editing an existing analysis keeps the
 *   snapshot its verdict was computed from; the rows are only re-seeded when the user actively
 *   picks a different version.
 */

import { useCallback, useEffect, useMemo, useRef, useState } from "react"
import { useFieldArray, useForm, useWatch } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { format } from "date-fns"

import type { SpecVersionResponse } from "@/domains/raw-materials/api/specification-versions"
import type { AnalysisDefinitionResponse } from "@/domains/raw-materials/api/analysis-definitions"
import type { BatchAnalysisTypeResponse } from "@/domains/raw-materials/api/batch-analysis-types"
import type {
  AnalysisResultType,
  AnalysisVerdict,
  BatchAnalysis,
  UpdateBatchAnalysisRequest,
  ParameterVerdict,
} from "@/domains/raw-materials/types/batch-analyses"
import {
  computeAnalysisVerdict,
  computeRowVerdict,
} from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { useSpecificationVersions } from "@/domains/raw-materials/hooks/use-specification-versions"
import { useAnalysisDefinitionsReference } from "@/domains/raw-materials/hooks/use-analysis-definitions-reference"
import { useBatchAnalysisTypesReference } from "@/domains/raw-materials/hooks/use-batch-analysis-types-reference"

// ---------------------------------------------------------------------------
// Schema
// ---------------------------------------------------------------------------

const batchAnalysisRowSchema = z.object({
  analysisDefinitionId: z.string(),
  analysisDefinitionName: z.string(),
  resultType: z.enum(["NUMERIC", "TEXT_FREE", "TEXT_CONTROLLED"]),
  specified: z.boolean(),
  specTextValue: z.string().nullable(),
  specNumericValue: z.number().nullable(),
  specMinValue: z.number().nullable(),
  specMaxValue: z.number().nullable(),
  specControlledValues: z.array(z.string()),
  unitCode: z.string().nullable(),
  numericValue: z.number().nullable(),
  textValue: z.string().nullable(),
  manualVerdict: z.enum(["PASS", "FAIL"]).nullable(),
  comment: z.string().nullable(),
})

export const batchAnalysisSchema = z.object({
  analysisDate: z.string().min(1, "Analysis date is required."),
  performedBy: z.string().trim().min(1, "Performed by is required."),
  // A `batch_analysis_type` code, not an enum: the table is admin-managed, so a customer-created
  // type must pass validation here just as the two seeded ones do.
  type: z.string().min(1, "Analysis type is required."),
  // No per-row requirement: leaving a specified parameter empty is legal and yields Incomplete.
  rows: z.array(batchAnalysisRowSchema),
})

export type BatchAnalysisFormRow = z.infer<typeof batchAnalysisRowSchema>
export type BatchAnalysisFormValues = z.infer<typeof batchAnalysisSchema>

// ---------------------------------------------------------------------------
// Seeding helpers
// ---------------------------------------------------------------------------

const RESULT_TYPES: readonly AnalysisResultType[] = ["NUMERIC", "TEXT_FREE", "TEXT_CONTROLLED"]

/**
 * Narrow the specification row's stamped `type` (typed `string` by the api layer). Anything
 * unrecognised falls back to free text, which is the only type a human can still judge by hand.
 */
function toResultType(value: string): AnalysisResultType {
  return RESULT_TYPES.find((candidate) => candidate === value) ?? "TEXT_FREE"
}

function emptyRowValues(): Pick<
  BatchAnalysisFormRow,
  "numericValue" | "textValue" | "manualVerdict" | "comment"
> {
  return { numericValue: null, textValue: null, manualVerdict: null, comment: null }
}

/**
 * One form row per row of the selected specification version, plus any parameters the user added
 * by hand. Results already typed are carried across a version change, keyed by parameter — except
 * a text result the target version's controlled vocabulary does not contain, which is dropped (see
 * below).
 */
function seedRows(
  version: SpecVersionResponse | null,
  previous: BatchAnalysisFormRow[]
): BatchAnalysisFormRow[] {
  const carried = new Map(previous.map((row) => [row.analysisDefinitionId, row]))
  const specified: BatchAnalysisFormRow[] = (version?.rows ?? []).map((specRow) => {
    const previousRow = carried.get(specRow.analysisDefinitionId)
    const resultType = toResultType(specRow.type)
    const controlledValues = specRow.controlledValues ?? []
    const carriedText = previousRow?.textValue ?? null
    // A value carried from a row the target version constrains to a vocabulary is dropped unless
    // that vocabulary contains it — otherwise the select renders blank while the form still holds
    // (and would persist) the old value. Reachable by free-typing on a hand-added parameter and
    // then switching to a version that specifies it.
    const keepsCarriedText =
      resultType !== "TEXT_CONTROLLED" ||
      controlledValues.length === 0 ||
      carriedText === null ||
      controlledValues.includes(carriedText)
    return {
      analysisDefinitionId: specRow.analysisDefinitionId,
      analysisDefinitionName: specRow.analysisDefinitionName,
      resultType,
      specified: true,
      specTextValue: specRow.textValue,
      specNumericValue: specRow.numericValue,
      specMinValue: specRow.minValue,
      specMaxValue: specRow.maxValue,
      specControlledValues: controlledValues,
      unitCode: specRow.unitCode,
      numericValue: previousRow?.numericValue ?? null,
      textValue: keepsCarriedText ? carriedText : null,
      manualVerdict: previousRow?.manualVerdict ?? null,
      comment: previousRow?.comment ?? null,
    }
  })
  // A parameter the newly selected version specifies is rebuilt above, carrying across whatever
  // result was typed for it. Keeping the hand-added row for that same parameter as well would list
  // it twice and persist two rows under one analysis definition, so it is dropped here.
  const specifiedIds = new Set((version?.rows ?? []).map((row) => row.analysisDefinitionId))
  const addedByHand = previous.filter(
    (row) => !row.specified && !specifiedIds.has(row.analysisDefinitionId)
  )
  return [...specified, ...addedByHand]
}

/** True when the user has entered something for this row that a re-seed would throw away. */
function hasResult(row: BatchAnalysisFormRow): boolean {
  return row.numericValue !== null || !!row.textValue?.trim() || row.manualVerdict !== null
}

/**
 * Names of the parameters whose typed results switching to `target` would discard: rows the form
 * currently holds as specified, carrying a result, that `target` does not specify. Hand-added rows
 * survive every re-seed, so they are never at risk.
 */
function discardedParameters(
  target: SpecVersionResponse,
  current: BatchAnalysisFormRow[]
): string[] {
  const kept = new Set(target.rows.map((row) => row.analysisDefinitionId))
  return current
    .filter((row) => row.specified && hasResult(row) && !kept.has(row.analysisDefinitionId))
    .map((row) => row.analysisDefinitionName)
}

/**
 * Response rows → form rows, field by field. Explicit rather than a rest-spread: the response
 * carries fields the form has no use for (the row id, the stored verdict, the row's own audit
 * columns), and none of them belongs in RHF state.
 */
function toFormRows(analysis: BatchAnalysis): BatchAnalysisFormRow[] {
  return analysis.rows.map((row) => ({
    analysisDefinitionId: row.analysisDefinitionId,
    analysisDefinitionName: row.analysisDefinitionName,
    resultType: row.resultType,
    specified: row.specified,
    specTextValue: row.specTextValue,
    specNumericValue: row.specNumericValue,
    specMinValue: row.specMinValue,
    specMaxValue: row.specMaxValue,
    specControlledValues: row.specControlledValues,
    unitCode: row.unitCode,
    numericValue: row.numericValue,
    textValue: row.textValue,
    manualVerdict: row.manualVerdict,
    comment: row.comment,
  }))
}

/**
 * `INCOMING_CONTROL` is the code migration V030 seeds and the ordinary case for a received lot, so
 * it stays the default even though the list is admin-managed. Should an administrator deactivate
 * it, the picker simply shows no selection until the user chooses one of the active types.
 */
const DEFAULT_ANALYSIS_TYPE = "INCOMING_CONTROL"

function defaultValues(performedBy: string): BatchAnalysisFormValues {
  return {
    analysisDate: format(new Date(), "yyyy-MM-dd"),
    performedBy,
    type: DEFAULT_ANALYSIS_TYPE,
    rows: [],
  }
}

/**
 * Project a form row onto the write request: results only. Every other field the form carries —
 * the stamped result type, `specified` and the whole specification snapshot — is derived
 * server-side from the pinned version and would be ignored on input.
 */
function toRowRequest(row: BatchAnalysisFormRow): UpdateBatchAnalysisRequest["rows"][number] {
  return {
    analysisDefinitionId: row.analysisDefinitionId,
    numericValue: row.numericValue,
    textValue: row.textValue?.trim() || null,
    manualVerdict: row.manualVerdict,
    comment: row.comment?.trim() || null,
  }
}

// ---------------------------------------------------------------------------
// Hook
// ---------------------------------------------------------------------------

interface UseBatchAnalysisFormParams {
  open: boolean
  rawMaterialId: string
  /** The analysis being edited, or null when recording a new one. */
  existing: BatchAnalysis | null
  /** Pre-fills "Performed by" — the signed-in user's display name when there is one. */
  defaultPerformedBy: string
}

/**
 * A version switch held back for confirmation because re-seeding the rows would discard results
 * the user already typed (design §10).
 */
export interface PendingVersionChange {
  versionId: string
  versionNumber: number
  /** Parameters whose typed results the re-seed would drop — listed in the confirmation. */
  parameterNames: string[]
}

export interface UseBatchAnalysisFormResult {
  form: ReturnType<typeof useForm<BatchAnalysisFormValues>>
  /** Field-array entries — render these for stable React keys. */
  fields: ReturnType<typeof useFieldArray<BatchAnalysisFormValues, "rows">>["fields"]
  rows: BatchAnalysisFormRow[]
  /** Per-row verdict, index-aligned with `rows`. `null` means "Awaiting result". */
  rowVerdicts: (ParameterVerdict | null)[]
  liveVerdict: AnalysisVerdict
  versions: SpecVersionResponse[]
  versionsLoading: boolean
  selectedVersion: SpecVersionResponse | null
  selectedVersionId: string
  /**
   * Pick a specification version. Applies immediately unless the re-seed would discard results
   * already typed, in which case it populates `pendingVersionChange` instead and waits for
   * `confirmVersionChange`.
   */
  selectVersion: (versionId: string) => void
  /** The switch awaiting confirmation, or null when there is none. */
  pendingVersionChange: PendingVersionChange | null
  /** Apply the pending switch, discarding the listed results. */
  confirmVersionChange: () => void
  /** Drop the pending switch and keep the current version. */
  cancelVersionChange: () => void
  /** Active analysis types — the Type picker's options, from the admin-managed reference data. */
  analysisTypes: BatchAnalysisTypeResponse[]
  analysisTypesLoading: boolean
  /** Active definitions that are not already a row — the "+ Add parameter" options. */
  addableDefinitions: AnalysisDefinitionResponse[]
  addParameter: (definitionId: string) => void
  removeParameter: (index: number) => void
  submitting: boolean
  buildSubmitHandler: (
    onValid: (values: UpdateBatchAnalysisRequest) => Promise<void>
  ) => (event?: React.BaseSyntheticEvent) => Promise<void>
}

export function useBatchAnalysisForm({
  open,
  rawMaterialId,
  existing,
  defaultPerformedBy,
}: UseBatchAnalysisFormParams): UseBatchAnalysisFormResult {
  const form = useForm<BatchAnalysisFormValues>({
    resolver: zodResolver(batchAnalysisSchema),
    defaultValues: defaultValues(defaultPerformedBy),
  })
  const { fields, append, remove, replace } = useFieldArray({
    control: form.control,
    name: "rows",
  })

  const [submitting, setSubmitting] = useState(false)
  const [selectedVersionId, setSelectedVersionId] = useState("")
  const [pendingVersionChange, setPendingVersionChange] = useState<PendingVersionChange | null>(
    null
  )
  // Read inside the open-reset effect rather than depended on: it arrives from the session, which
  // can resolve from "" to the user's name while the dialog is already open, and re-running the
  // reset then would wipe every result typed so far.
  const defaultPerformedByRef = useRef(defaultPerformedBy)
  // The version whose rows are currently seeded into the form — guards the re-seed effect so it
  // never re-runs for the same selection (and never clobbers an edited analysis's snapshot).
  const seededVersionId = useRef("")

  // Both fetches are gated on `open`: a closed dialog costs nothing.
  const { versions, loading: versionsLoading } = useSpecificationVersions(rawMaterialId, open)
  const { definitions } = useAnalysisDefinitionsReference(open)
  const { types: analysisTypes, loading: analysisTypesLoading } =
    useBatchAnalysisTypesReference(open)

  useEffect(() => {
    defaultPerformedByRef.current = defaultPerformedBy
  }, [defaultPerformedBy])

  // Reset whenever the dialog opens, for a new analysis or an existing one.
  useEffect(() => {
    if (!open) return
    setPendingVersionChange(null)
    if (existing) {
      form.reset({
        analysisDate: existing.analysisDate,
        performedBy: existing.performedBy,
        type: existing.type,
        rows: toFormRows(existing),
      })
      // A deleted specification version nulls the pin. Such an analysis is read-only, so the
      // caller does not offer Edit for it; the fallback only keeps this reset total.
      setSelectedVersionId(existing.specVersionId ?? "")
      seededVersionId.current = existing.specVersionId ?? ""
    } else {
      form.reset(defaultValues(defaultPerformedByRef.current))
      setSelectedVersionId("")
      seededVersionId.current = ""
    }
  }, [open, existing, form])

  // Default the selector to the latest version once the list has loaded.
  useEffect(() => {
    if (!open || selectedVersionId || versions.length === 0) return
    setSelectedVersionId(versions[versions.length - 1].id)
  }, [open, selectedVersionId, versions])

  const selectedVersion = useMemo(
    () => versions.find((version) => version.id === selectedVersionId) ?? null,
    [versions, selectedVersionId]
  )

  // Seed (or re-seed) the rows from the pinned version. Runs once per selection.
  useEffect(() => {
    if (!open || !selectedVersion) return
    if (seededVersionId.current === selectedVersion.id) return
    seededVersionId.current = selectedVersion.id
    replace(seedRows(selectedVersion, form.getValues("rows")))
  }, [open, selectedVersion, replace, form])

  // Live verdicts — derived during render from the watched rows, never stored in state.
  const watchedRows = useWatch({ control: form.control, name: "rows" })
  const rows = useMemo<BatchAnalysisFormRow[]>(() => watchedRows ?? [], [watchedRows])
  const rowVerdicts = useMemo(() => rows.map((row) => computeRowVerdict(row)), [rows])
  const liveVerdict = useMemo(() => computeAnalysisVerdict(rows), [rows])

  const addableDefinitions = useMemo(() => {
    const used = new Set(rows.map((row) => row.analysisDefinitionId))
    return definitions.filter((definition) => !used.has(definition.id))
  }, [definitions, rows])

  const addParameter = useCallback(
    (definitionId: string) => {
      const definition = definitions.find((candidate) => candidate.id === definitionId)
      if (!definition) return
      append({
        analysisDefinitionId: definition.id,
        analysisDefinitionName: definition.name,
        resultType: toResultType(definition.resultType),
        // Absent from the pinned version: shown as "Not specified", verdict "—", and it can never
        // change the analysis verdict.
        specified: false,
        specTextValue: null,
        specNumericValue: null,
        specMinValue: null,
        specMaxValue: null,
        specControlledValues: [],
        unitCode: null,
        ...emptyRowValues(),
      })
    },
    [definitions, append]
  )

  const removeParameter = useCallback((index: number) => remove(index), [remove])

  const selectVersion = useCallback(
    (versionId: string) => {
      if (versionId === selectedVersionId) return
      const target = versions.find((version) => version.id === versionId)
      if (!target) return
      const parameterNames = discardedParameters(target, form.getValues("rows"))
      if (parameterNames.length === 0) {
        setSelectedVersionId(versionId)
        return
      }
      // Results would be lost: hold the switch and let the form ask first (design §10).
      setPendingVersionChange({
        versionId,
        versionNumber: target.versionNumber,
        parameterNames,
      })
    },
    [selectedVersionId, versions, form]
  )

  const confirmVersionChange = useCallback(() => {
    if (!pendingVersionChange) return
    setSelectedVersionId(pendingVersionChange.versionId)
    setPendingVersionChange(null)
  }, [pendingVersionChange])

  const cancelVersionChange = useCallback(() => setPendingVersionChange(null), [])

  const buildSubmitHandler = useCallback(
    (onValid: (values: UpdateBatchAnalysisRequest) => Promise<void>) =>
      form.handleSubmit(async (values) => {
        if (!selectedVersion) return
        setSubmitting(true)
        try {
          await onValid({
            analysisDate: values.analysisDate,
            performedBy: values.performedBy.trim(),
            type: values.type,
            specVersionId: selectedVersion.id,
            rows: values.rows.map(toRowRequest),
          })
        } finally {
          setSubmitting(false)
        }
      }),
    [form, selectedVersion]
  )

  return {
    form,
    fields,
    rows,
    rowVerdicts,
    liveVerdict,
    versions,
    versionsLoading,
    selectedVersion,
    selectedVersionId,
    selectVersion,
    pendingVersionChange,
    confirmVersionChange,
    cancelVersionChange,
    analysisTypes,
    analysisTypesLoading,
    addableDefinitions,
    addParameter,
    removeParameter,
    submitting,
    buildSubmitHandler,
  }
}
