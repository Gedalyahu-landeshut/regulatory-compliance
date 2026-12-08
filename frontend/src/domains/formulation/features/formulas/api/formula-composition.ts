// src/domains/formulation/features/formulas/api/formula-composition.ts
//
// MP-690 composition grid — data layer, on the real backend.
//
// The backend stores a formula's composition as PHASES (a table) holding
// ordered LINES, and serves it flat — `FormulaCompositionResponse.lines`,
// ordered by phase then line. This file maps that onto the flat,
// phase-contiguous `FormulaComposition` / `FormulaLine` the grid works on,
// so the hook and the components do not see the storage shape.
//
// Two rules the server owns and this file does NOT re-assert: the phase
// contiguity of the order (lines of one phase stay together, because a phase is
// a table row of its own), and every write rule — one QSP line per formula, a
// percentage within 0–100, the 255-character bounds, formula eligibility (the
// raw material's internal status must be "Usable in formulas", MP-706), the
// raw-material<->site association and the §4.4 composition lock. Their messages come from the server and are shown as they are.
//
// SINCE MP-691 THAT LIST ALSO HOLDS EVERY PRE-MIX RULE: never both references on
// one line, the referenced formula must carry the pre-mix flag whatever its
// status, no formula containing itself, at most five levels of nesting, no
// picked batch on a pre-mix line, and §5.3's exclusion level required on a
// pre-mix formula's ticked line and forbidden anywhere else. NONE of them is
// previewed or enforced client-side: each refusal's own localized message is
// shown as it is, through the error contract below.
//
// ---------------------------------------------------------------------------
// ERROR CONTRACT — applies to EVERY call below.
// ---------------------------------------------------------------------------
//
// `useFormulaComposition` catches every rejection from this file and toasts the
// rejection's own `problemDetail.detail` when it carries one, falling back to a
// generic line. So every call passes `{ suppressToast: true }` — otherwise the
// `apiClient` interceptor would toast as well, and every failure would show
// twice — and each function owns its own error mapping:
//
//   * 400 OR 409 -> `{ outcome: "refused", message: problemDetail.detail }` on
//            the two functions that HAVE a refusal outcome
//            (`updateFormulaLine`, `updateCompositionReferenceWeight`), so
//            the grid shows the server's own, localized message.
//   * anything else -> rethrow, and let the hook's catch toast it.
//
// Both statuses, because `GlobalExceptionHandler` maps `BusinessRuleException`
// (every rule above) to 400 and `ResourceInUseException` to 409.
//
// Errors reject as the shared `ApiError` (`{ status, message, problemDetail }`),
// never as a plain `Error` — narrow with `(err as { status?: number })?.status`.

import apiClient from "@/shared/lib/api-client"
import { getAliasTypes } from "@/domains/substances/api/alias-types"
import type { Batch } from "@/domains/raw-materials/types/batches"
import { BUILT_IN_INCI_NAME_TYPES } from "../lib/inci-names"
import type {
  FormulaComposition,
  FormulaLine,
  InciEntry,
  InciNameTypeOption,
  FormulaLineBatch,
  NotIncludedLevel,
  RawMaterialCandidate,
  RawMaterialOriginShare,
  RawMaterialSiteData,
  UpdateFormulaLinePatch,
  UpdateFormulaLineResult,
  UpdateReferenceWeightResult,
} from "../types"

// ---------------------------------------------------------------------------
// Response / request shapes
// ---------------------------------------------------------------------------

/**
 * Numeric columns arrive as JSON numbers from a `BigDecimal`, but Jackson can
 * serialise a `BigDecimal` as a string depending on configuration — the same
 * defensive coercion `api/formulas.ts#toFormula` applies to `referenceWeightG`.
 */
type Decimal = number | string

interface LineBatchResponse {
  id: string
  supplierLotNo: string
  internalLotNo: string
  siteId: string
  statusId: string
  statusCode: string
  statusLabel: string
  statusColor: string
}

interface FormulaLineResponse {
  id: string
  phaseId: string
  /** The phase's label. */
  phase: string
  phaseSortOrder: number
  /** Position WITHIN the phase. */
  sortOrder: number
  rawMaterialId: string | null
  commercialName: string
  /** The referenced pre-mix formula (MP-691); null on a raw-material or empty line. */
  premixFormulaId: string | null
  /** Derived server-side from `premixFormulaId`; "" when the line holds no pre-mix. */
  premixCode: string
  /** Derived server-side from `premixFormulaId`; "" when absent or the pre-mix has no name. */
  premixName: string
  percentage: Decimal | null
  isQsp: boolean
  /** The TYPED lot only; a picked lot is `batch`. */
  lot: string | null
  batch: LineBatchResponse | null
  notIncluded: boolean
  /**
   * The exclusion level as its stored CODE, or null. A plain `string` because
   * that is what the server serves; `notIncludedLevelFromResponse` is the one
   * place it becomes the `NotIncludedLevel` union.
   */
  notIncludedLevel: string | null
}

/**
 * Exported alongside `toComposition` below, because MP-723's phase rename
 * answers with this very shape from a different api module.
 */
export interface FormulaCompositionResponse {
  formulaId: string
  referenceWeightG: Decimal
  /** Flat, ordered by phase then line. */
  lines: FormulaLineResponse[]
}

interface AddFormulaLineResponse {
  createdLineId: string
  composition: FormulaCompositionResponse
}

/**
 * `PUT /v1/formulas/{id}/lines/{lineId}` — a FULL replacement of the line.
 *
 * MP-691 added the last three members. The server owns the AC7 swap — naming
 * `premixFormulaId` clears the raw material and the picked batch, naming
 * `rawMaterialId` clears the pre-mix — and refuses a body naming BOTH
 * references, which is why `updateFormulaLine` sends each one merged from the
 * line as last loaded rather than deriving the swap a second time here.
 */
interface UpdateFormulaLineRequest {
  phase: string
  rawMaterialId: string | null
  premixFormulaId: string | null
  percentage: number | null
  isQsp: boolean
  lot: string | null
  batchId: string | null
  notIncluded: boolean
  /** `"THIS_PREMIX"`, `"FINAL_FORMULA"` or null — the code, as the server stores it. */
  notIncludedLevel: NotIncludedLevel | null
}

interface InciEntryResponse extends Omit<InciEntry, "percentageUsed"> {
  percentageUsed: Decimal
}

interface RawMaterialOriginShareResponse extends Omit<RawMaterialOriginShare, "percentage"> {
  percentage: Decimal | null
}

/**
 * `RawmaterialSiteDataResponse` — the `RawMaterialSiteData` shape, decimals aside.
 *
 * MP-733's four fields are OPTIONAL here: a backend deployed before MP-733 does
 * not send them, and `toSiteData` maps their absence to the "nothing to show"
 * value so the grid renders "—" instead of crashing on `undefined.length`.
 */
interface RawmaterialSiteDataResponse
  extends Omit<
    RawMaterialSiteData,
    | "inci"
    | "pricePerUnit"
    | "manufacturerName"
    | "manufacturerSiteName"
    | "functions"
    | "origins"
  > {
  inci: InciEntryResponse[]
  pricePerUnit: Decimal | null
  manufacturerName?: string | null
  manufacturerSiteName?: string | null
  functions?: string[] | null
  origins?: RawMaterialOriginShareResponse[] | null
}

// ---------------------------------------------------------------------------
// Mapping
// ---------------------------------------------------------------------------

/**
 * THE ONE PLACE the typed lot crosses between the server's `null` and the
 * grid's `""`. Read with `lotFromResponse`, written with `lotToRequest`; nothing
 * else in the feature converts it.
 */
function lotFromResponse(lot: string | null): string {
  return lot ?? ""
}

function lotToRequest(lot: string): string | null {
  return lot.length === 0 ? null : lot
}

function toNumberOrNull(value: Decimal | null): number | null {
  return value === null ? null : Number(value)
}

/** The two exclusion levels §5.3 admits, as the server's stored codes. */
const NOT_INCLUDED_LEVELS: readonly NotIncludedLevel[] = ["THIS_PREMIX", "FINAL_FORMULA"]

/**
 * THE ONE PLACE the server's exclusion-level CODE becomes the `NotIncludedLevel`
 * union — on a composition line here, and on a pre-mix tree node in
 * `api/formula-premix.ts`, which imports this rather than repeating the
 * narrowing (MP-691 §5.3, AC-E2).
 *
 * It NARROWS rather than casts: anything the union does not contain — including
 * a level an older row carries under a code this build does not know — reads as
 * null, so the grid falls back to the plain "Yes" it already renders for a
 * ticked line with no level instead of printing an undefined label.
 */
export function notIncludedLevelFromResponse(code: string | null): NotIncludedLevel | null {
  return NOT_INCLUDED_LEVELS.find((level) => level === code) ?? null
}

function toBatchFromLine(batch: LineBatchResponse): FormulaLineBatch {
  return {
    id: batch.id,
    supplierLotNo: batch.supplierLotNo,
    internalLotNo: batch.internalLotNo,
    siteId: batch.siteId,
    status: {
      id: batch.statusId,
      code: batch.statusCode,
      label: batch.statusLabel,
      color: batch.statusColor,
    },
  }
}

function toLine(
  line: FormulaLineResponse,
  formulaId: string,
  index: number,
): FormulaLine {
  return {
    id: line.id,
    formulaId,
    rawMaterialId: line.rawMaterialId,
    commercialName: line.commercialName ?? "",
    // The phase's IDENTITY and its LABEL are both carried (MP-723): the
    // operating procedures and the phase rename key on the id, while the grid
    // still groups and writes by the label. The id was served all along and
    // dropped here.
    phaseId: line.phaseId,
    // MP-691's five fields, SERVED ON EVERY LINE. `premixCode` / `premixName`
    // are derived server-side from `premixFormulaId`, exactly as
    // `commercialName` is derived from `rawMaterialId`, so nothing resolves them
    // client-side. There is no discriminator to map: what a line points at is
    // its reference fields, and `lib/composition-math.ts#isPremixLine` is the
    // one place that question is answered.
    //
    // `?? null` because that check is `!== null`: a backend that omits the
    // field (one deployed before MP-691) would otherwise hand up `undefined`,
    // turn EVERY line into a pre-mix and request `/v1/formulas/undefined/...`.
    premixFormulaId: line.premixFormulaId ?? null,
    premixCode: line.premixCode ?? "",
    premixName: line.premixName ?? "",
    phase: line.phase,
    percentage: toNumberOrNull(line.percentage),
    isQsp: line.isQsp,
    lot: lotFromResponse(line.lot),
    batch: line.batch === null ? null : toBatchFromLine(line.batch),
    notIncluded: line.notIncluded,
    notIncludedLevel: notIncludedLevelFromResponse(line.notIncludedLevel),
    // The served list is already ordered by phase then line, so the flat
    // position IS the index — the per-phase `sortOrder` is not needed here.
    sortOrder: index,
  }
}

/**
 * `FormulaCompositionResponse` -> `FormulaComposition`, the ONE place that
 * mapping lives. Exported for `api/formula-procedures.ts`'s phase rename, which
 * answers with this same response (MP-723 AC6): a second copy of the mapping
 * there would be a second place the phase id, the lot's `null` and the decimal
 * coercion could drift.
 */
export function toComposition(dto: FormulaCompositionResponse): FormulaComposition {
  return {
    formulaId: dto.formulaId,
    referenceWeightG: Number(dto.referenceWeightG),
    lines: dto.lines.map((line, index) => toLine(line, dto.formulaId, index)),
  }
}

function toSiteData(dto: RawmaterialSiteDataResponse): RawMaterialSiteData {
  return {
    ...dto,
    pricePerUnit: toNumberOrNull(dto.pricePerUnit),
    inci: dto.inci.map((entry) => ({ ...entry, percentageUsed: Number(entry.percentageUsed) })),
    // MP-733 — `?? null` / `?? []` for a backend that predates these fields.
    manufacturerName: dto.manufacturerName ?? null,
    manufacturerSiteName: dto.manufacturerSiteName ?? null,
    functions: dto.functions ?? [],
    origins: (dto.origins ?? []).map((origin) => ({
      name: origin.name,
      percentage: toNumberOrNull(origin.percentage ?? null),
    })),
  }
}

/**
 * A server refusal's message, for the functions with a `refused` outcome: the
 * `detail` of a 400 or 409 ProblemDetail. Null for anything else — including a
 * 400/409 with no detail, which is rethrown rather than given a message the
 * server did not send.
 */
function refusalMessage(err: unknown): string | null {
  const status = (err as { status?: number })?.status
  if (status !== 400 && status !== 409) return null
  const detail = (err as { problemDetail?: { detail?: unknown } })?.problemDetail?.detail
  return typeof detail === "string" && detail.trim().length > 0 ? detail : null
}

// ---------------------------------------------------------------------------
// Reads
// ---------------------------------------------------------------------------

/** The composition of one formula: its lines plus the reference weight they are weighed against. */
export async function getFormulaComposition(formulaId: string): Promise<FormulaComposition> {
  const response = await apiClient.get<FormulaCompositionResponse>(
    `/v1/formulas/${formulaId}/composition`,
    { suppressToast: true },
  )
  return toComposition(response.data)
}

/**
 * Autocomplete over raw materials for ONE industrial site. The server matches
 * the commercial name and the material's code at that site ONLY — not the
 * supplier, INCI or CAS (decision of 2026-10-04) — returns only materials whose
 * internal status is "Usable in formulas" (MP-706), and ranks them: exact
 * match, then starts with the term, then contains it (code before name). Each result
 * already carries the site's code and price, so selecting one fills the row
 * without a second round trip. Every match is returned — there is no result
 * limit; the suggestion panel scrolls.
 *
 * A failure rethrows; the cell's suggestion list simply stays empty.
 */
export async function searchRawMaterialCandidates(
  query: string,
  industrialSiteId: string,
): Promise<RawMaterialCandidate[]> {
  if (industrialSiteId.length === 0) return []
  const response = await apiClient.get<RawmaterialSiteDataResponse[]>(
    "/v1/raw-materials/formula-candidates",
    { params: { q: query, siteId: industrialSiteId }, suppressToast: true },
  )
  return response.data.map(toSiteData)
}

/**
 * The raw-material<->site association data for a set of materials at one site,
 * in one batched call: the material's code AT THAT SITE (null when it has
 * none — AC9), the price with its currency and unit, the internal status code
 * and colour, the aggregated INCI list (AC17), and MP-733's supplier, CAS,
 * manufacturer, functions and origins.
 *
 * A failure rethrows into the hook's load or mutation catch, which toasts once.
 */
export async function resolveRawMaterialSiteData(
  rawMaterialIds: readonly string[],
  industrialSiteId: string,
): Promise<RawMaterialSiteData[]> {
  if (industrialSiteId.length === 0 || rawMaterialIds.length === 0) return []
  const response = await apiClient.post<RawmaterialSiteDataResponse[]>(
    "/v1/raw-materials/site-data",
    { rawMaterialIds, siteId: industrialSiteId },
    { suppressToast: true },
  )
  return response.data.map(toSiteData)
}

/**
 * The options the INCI column's header selector offers (AC18): the two
 * built-ins, EU and US, followed by every substance alias type from the
 * existing reference-data endpoint. An alias type added in the admin console
 * appears with no code change.
 *
 * IT NEVER REJECTS AND NEVER TOASTS: a reference list that did not load is a
 * degraded selector, not a broken grid, so a failure resolves to the built-ins.
 */
export async function listInciNameTypes(): Promise<InciNameTypeOption[]> {
  try {
    const aliasTypes = await getAliasTypes({ suppressToast: true })
    return [
      ...BUILT_IN_INCI_NAME_TYPES,
      ...aliasTypes.map((type) => ({ id: type.id, label: type.name })),
    ]
  } catch {
    return [...BUILT_IN_INCI_NAME_TYPES]
  }
}

/**
 * Lot suggestions for one line (AC20): every batch of `rawMaterialId` held at
 * the formula's industrial site, whatever its status, narrowed server-side by
 * `query` against the supplier and internal lot numbers.
 *
 * Calls `GET /v1/raw-materials/{id}/batches` directly rather than
 * `raw-materials/api/batches.ts#listBatches`, which fetches an audit trail per
 * batch to build a `BatchView` this list has no use for.
 *
 * A failure rethrows; the Lot cell's suggestion list stays empty and free text
 * is still accepted.
 */
export async function listFormulaLineLotOptions(
  rawMaterialId: string,
  industrialSiteId: string,
  query: string,
): Promise<FormulaLineBatch[]> {
  if (rawMaterialId.length === 0 || industrialSiteId.length === 0) return []
  const search = query.trim()
  const response = await apiClient.get<Batch[]>(`/v1/raw-materials/${rawMaterialId}/batches`, {
    params: search.length > 0 ? { siteId: industrialSiteId, search } : { siteId: industrialSiteId },
    suppressToast: true,
  })
  return response.data.map((batch) => ({
    id: batch.id,
    supplierLotNo: batch.supplierLotNo,
    internalLotNo: batch.internalLotNo,
    siteId: batch.siteId,
    status: {
      id: batch.statusId,
      code: batch.statusCode,
      label: batch.statusLabel,
      color: batch.statusColor,
    },
  }))
}

// ---------------------------------------------------------------------------
// Writes — each responds with the whole composition, because a write can
// re-order other lines.
// ---------------------------------------------------------------------------

/**
 * Inserts an empty line after `afterLineId` (or at the end when null), in the
 * phase labelled `phase`, so a formulator typing down the grid stays in the
 * same phase. Has no refusal outcome: a lock refusal rethrows.
 */
export async function addFormulaLine(
  formulaId: string,
  afterLineId: string | null,
  phase: string,
): Promise<{ composition: FormulaComposition; createdId: string }> {
  const response = await apiClient.post<AddFormulaLineResponse>(
    `/v1/formulas/${formulaId}/lines`,
    { afterLineId, phase },
    { suppressToast: true },
  )
  return {
    composition: toComposition(response.data.composition),
    createdId: response.data.createdLineId,
  }
}

/**
 * Applies a partial edit to one line.
 *
 * THE ENDPOINT REPLACES THE WHOLE LINE, so the patch is merged into
 * `currentLine` — the line as last loaded — and every field is sent. The caller
 * must therefore pass the line as the server last returned it; the hook
 * serialises its writes so that is always true.
 *
 * The lot pair follows `UpdateFormulaLinePatch`'s rule: a patch naming `lot` or
 * `batchId` replaces both (a link wins over typed text); a patch that changes
 * the line's REFERENCE — its raw material or its pre-mix — and names neither
 * clears both, because a lot belongs to one raw material and carrying it across
 * would be a traceability record that is wrong rather than absent. The server
 * clears the batch on a reference change as well, and arms the rule on EITHER
 * reference for the same reason: `FormulaCompositionService#referenceChanged`
 * says verbatim that "pre-mix -> raw material, raw material -> pre-mix and
 * pre-mix -> another pre-mix are the same mistake", so this expression mirrors
 * it rather than implementing two of the three cases. No gesture in the grid can
 * reach the third one today — a pre-mix line's Raw material cell renders no
 * input, so its reference cannot be changed from the UI — which is exactly why
 * the client half must not be the one that quietly disagrees with the server.
 *
 * MP-691 PUTS THREE MORE FIELDS THROUGH THIS ONE WRITE, which is why the feature
 * has no second line write anywhere: `premixFormulaId` is what makes a line a
 * pre-mix line, and `notIncluded` / `notIncludedLevel` are §5.3's pair. The AC7
 * swap is therefore ONE call — the caller names both references (as
 * `CompositionTab` does) and the server clears the one it was not given, while a
 * body naming both non-null is refused with the server's own sentence, shown as
 * it is.
 *
 * `notIncluded` AND `notIncludedLevel` ARE ONE PAIR, like `lot` / `batchId`
 * above: the level only means anything while the flag is on, so clearing the
 * flag sends a null level rather than resending a stored one the server would
 * have to refuse.
 *
 * 400 and 409 resolve as `refused` with the server's message (file header) —
 * every MP-691 rule refusal included, so a refused pre-mix pick reverts exactly
 * one cell through the path a refused percentage already takes.
 */
export async function updateFormulaLine(
  formulaId: string,
  currentLine: FormulaLine,
  patch: UpdateFormulaLinePatch,
): Promise<UpdateFormulaLineResult> {
  const rawMaterialId =
    patch.rawMaterialId !== undefined ? patch.rawMaterialId : currentLine.rawMaterialId
  const premixFormulaId =
    patch.premixFormulaId !== undefined ? patch.premixFormulaId : currentLine.premixFormulaId
  const materialChanged = rawMaterialId !== currentLine.rawMaterialId
  const premixChanged = premixFormulaId !== currentLine.premixFormulaId
  const lotTouched = patch.lot !== undefined || patch.batchId !== undefined
  const notIncluded = patch.notIncluded ?? currentLine.notIncluded

  let lot: string | null
  let batchId: string | null
  if (lotTouched) {
    batchId = patch.batchId ?? null
    lot = batchId !== null ? null : lotToRequest(patch.lot ?? "")
  } else if (materialChanged || premixChanged) {
    // EITHER REFERENCE, exactly as the server's own `referenceChanged` reads:
    // the swap that keeps a lot is the same mistake whichever direction it goes
    // in, and a rule the client implements for two of three cases is a rule the
    // two halves disagree about.
    batchId = null
    lot = null
  } else {
    batchId = currentLine.batch?.id ?? null
    lot = lotToRequest(currentLine.lot)
  }

  const body: UpdateFormulaLineRequest = {
    phase: patch.phase ?? currentLine.phase,
    rawMaterialId,
    premixFormulaId,
    percentage: patch.percentage !== undefined ? patch.percentage : currentLine.percentage,
    isQsp: patch.isQsp ?? currentLine.isQsp,
    lot,
    batchId,
    notIncluded,
    notIncludedLevel: notIncluded
      ? patch.notIncludedLevel !== undefined
        ? patch.notIncludedLevel
        : currentLine.notIncludedLevel
      : null,
  }

  try {
    const response = await apiClient.put<FormulaCompositionResponse>(
      `/v1/formulas/${formulaId}/lines/${currentLine.id}`,
      body,
      { suppressToast: true },
    )
    return { outcome: "updated", composition: toComposition(response.data) }
  } catch (err: unknown) {
    const message = refusalMessage(err)
    if (message !== null) return { outcome: "refused", message }
    throw err
  }
}

/**
 * Moves one line into `phase`, directly after `afterLineId` — or first in that
 * phase when null. ONE call for the whole drag gesture, cross-phase or not, so
 * a refusal (the composition lock) can never half-apply it. Has no refusal
 * outcome: a refusal rethrows and the hook toasts it.
 */
export async function moveFormulaLine(
  formulaId: string,
  lineId: string,
  phase: string,
  afterLineId: string | null,
): Promise<FormulaComposition> {
  const response = await apiClient.patch<FormulaCompositionResponse>(
    `/v1/formulas/${formulaId}/lines/${lineId}/position`,
    { phase, afterLineId },
    { suppressToast: true },
  )
  return toComposition(response.data)
}

/**
 * Removes a line, then reads the composition back (the delete answers 204).
 * Has no refusal outcome: a lock refusal rethrows, and the hook's boolean keeps
 * the confirmation dialog open.
 */
export async function removeFormulaLine(
  formulaId: string,
  lineId: string,
): Promise<FormulaComposition> {
  await apiClient.delete(`/v1/formulas/${formulaId}/lines/${lineId}`, { suppressToast: true })
  return getFormulaComposition(formulaId)
}

/**
 * Rewrites the line order — the row ↑/↓ buttons and the phase header's ↑/↓.
 * The server keeps each phase's lines together whatever order is submitted.
 * Has no refusal outcome: a refusal rethrows.
 */
export async function reorderFormulaLines(
  formulaId: string,
  orderedLineIds: readonly string[],
): Promise<FormulaComposition> {
  const response = await apiClient.put<FormulaCompositionResponse>(
    `/v1/formulas/${formulaId}/lines/order`,
    { orderedLineIds },
    { suppressToast: true },
  )
  return toComposition(response.data)
}

/**
 * Sets the trial size every "Qty to weigh" is computed against. The server
 * enforces the bound (finite, > 0, <= 1 000 000 g) and the composition lock;
 * 400 and 409 resolve as `refused` with its message (file header).
 */
export async function updateCompositionReferenceWeight(
  formulaId: string,
  referenceWeightG: number,
): Promise<UpdateReferenceWeightResult> {
  try {
    const response = await apiClient.patch<FormulaCompositionResponse>(
      `/v1/formulas/${formulaId}/reference-weight`,
      { referenceWeightG },
      { suppressToast: true },
    )
    return { outcome: "updated", composition: toComposition(response.data) }
  } catch (err: unknown) {
    const message = refusalMessage(err)
    if (message !== null) return { outcome: "refused", message }
    throw err
  }
}
