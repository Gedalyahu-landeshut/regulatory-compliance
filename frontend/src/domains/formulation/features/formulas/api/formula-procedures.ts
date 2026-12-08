// src/domains/formulation/features/formulas/api/formula-procedures.ts
//
// MP-723 OPERATING PROCEDURES — DATA LAYER, ON THE REAL BACKEND.
//
// The five endpoints below are served by `FormulaCompositionController`. This
// file was written mock-first with these exact signatures, so the flip replaced
// the five BODIES and `lib/mock-data.ts` — the store, the demo seed and the
// display-only rename overlay — was deleted with it.
//
// ONE SIGNATURE DID NOT SURVIVE THE FLIP, and the cost is recorded here rather
// than hidden: `renameFormulaPhase` now RETURNS the composition the PATCH
// already answers with, where the mock answered `{ outcome }` alone and the hook
// held the new name in a display-only overlay. An overlay works only while
// nothing else writes the label; against the real backend the label lives on the
// composition's line rows and the line endpoint is a full replacement that
// resends it, so an overlay is a stale label waiting to be sent back — see
// `renameFormulaPhase` below. The other four signatures are untouched.
//
//   GET   /v1/formulas/{formulaId}/procedures                 -> procedures
//   PUT   /v1/formulas/{formulaId}/procedures/general         { text } -> procedures
//   PUT   /v1/formulas/{formulaId}/phases/{phaseId}/procedure { text } -> procedures
//   PUT   /v1/formulas/{formulaId}/lines/{lineId}/instruction { text } -> procedures
//   PATCH /v1/formulas/{formulaId}/phases/{phaseId}           { label } -> the composition
//
// THE SERVER OWNS EVERY RULE, AND THIS FILE RE-ASSERTS NONE OF THEM. The §4.4
// composition lock (AC9), the rename's empty-label and already-used-label
// refusals (AC7), the trimming that comparison applies and the storing of a
// blank text as "not set" are all decided server-side. That is why the two reads
// the mock used as scaffolding are gone: nothing here reads the formula to learn
// whether it is locked, and nothing reads the composition to learn its labels —
// there is no per-save GET and no per-rename GET.
//
// Texts are UNBOUNDED (AC13) and are sent exactly as typed. `""` means not set:
// the server stores a blank text as NULL, serves the general procedure as `""`
// when unset, and OMITS a phase or a line that has no text from its object —
// which is what the grid's "has a procedure" styling reads, with no second flag.
//
// ---------------------------------------------------------------------------
// ERROR CONTRACT — applies to EVERY call below, and is `api/formula-composition.ts`'s.
// ---------------------------------------------------------------------------
//
// `useFormulaProcedures` is the single toast surface for procedure failures, so
// every call passes `{ suppressToast: true }` — otherwise the `apiClient`
// interceptor would toast as well and every failure would show twice. Each
// function then maps its own refusals:
//
//   * 400 OR 409 -> the function's own refusal value: `false` for the three
//            saves (the editor keeps its draft and stays in edit mode) and
//            `{ outcome: "refused", message }` for the rename (the phase header
//            shows the server's own localized message beside its open input).
//   * anything else -> rethrow, and let the hook's catch toast it.
//
// Both statuses, because `GlobalExceptionHandler` maps the locked-composition
// `BusinessRuleException` and the blank-label validation failure to 400, and the
// duplicate-label refusal to 409.
//
// Errors reject as the shared `ApiError` (`{ status, message, problemDetail }`),
// never as a plain `Error` — narrow with `(err as { status?: number })?.status`.

import apiClient from "@/shared/lib/api-client"
import { toComposition } from "./formula-composition"
import type { FormulaCompositionResponse } from "./formula-composition"
import type { FormulaProcedures, PhaseRenameResult } from "../types"

/**
 * Wire shape of `FormulaProceduresResponse`. The two maps arrive as plain
 * objects keyed by phase id and line id, which is exactly `FormulaProcedures`'s
 * `Record<string, string>`, so they are passed through rather than converted.
 *
 * Every field is read defensively: a server that answers without `general` or
 * without one of the two objects must still produce the "nothing set" state the
 * surfaces render, never an `undefined` the readers would have to guard.
 */
interface FormulaProceduresResponse {
  formulaId: string
  general: string | null
  byPhaseId: Record<string, string> | null
  byLineId: Record<string, string> | null
}

function toProcedures(dto: FormulaProceduresResponse): FormulaProcedures {
  return {
    formulaId: dto.formulaId,
    general: dto.general ?? "",
    byPhaseId: dto.byPhaseId ?? {},
    byLineId: dto.byLineId ?? {},
  }
}

/** True for the two statuses a procedure rule is refused with (file header). */
function isRefused(err: unknown): boolean {
  const status = (err as { status?: number })?.status
  return status === 400 || status === 409
}

/**
 * A refusal's message, for the rename — the only function with a `refused`
 * outcome. Null for anything else, including a 400/409 carrying no text, which
 * is rethrown rather than given a message the server did not send.
 *
 * A FIELD ERROR WINS OVER `detail`. The blank-label refusal is raised by
 * `@NotBlank` on the request DTO, and `GlobalExceptionHandler` puts the
 * localized rule message in `errors[0].detail` while `detail` carries its
 * generic "validation failed" line. AC7 needs the rule's own wording ("A phase
 * name cannot be empty."), so the field error is read first; the locked-
 * composition and duplicate-label refusals have no `errors` and fall through to
 * `detail`.
 */
function refusalMessage(err: unknown): string | null {
  if (!isRefused(err)) return null
  const problem = (
    err as {
      problemDetail?: { detail?: unknown; errors?: readonly { detail?: unknown }[] }
    }
  )?.problemDetail
  const candidates = [problem?.errors?.[0]?.detail, problem?.detail]
  for (const candidate of candidates) {
    if (typeof candidate === "string" && candidate.trim().length > 0) return candidate
  }
  return null
}

/**
 * Every operating procedure of one formula, in ONE read: the general text, the
 * text of each phase and the instruction of each line. Served on a locked
 * formula too — the procedures are shown when locked, they just cannot be
 * edited (AC9).
 */
export async function getFormulaProcedures(formulaId: string): Promise<FormulaProcedures> {
  const response = await apiClient.get<FormulaProceduresResponse>(
    `/v1/formulas/${formulaId}/procedures`,
    { suppressToast: true },
  )
  return toProcedures(response.data)
}

/**
 * Saves the formula's general procedure (AC1). Resolves FALSE when the write was
 * refused — the composition lock (AC9) — so the editor keeps its draft and shows
 * no success.
 *
 * The endpoint answers with the whole procedures object; the boolean contract
 * discards it, because the hook applies the text it just sent and never needs a
 * second read.
 */
export async function saveGeneralProcedure(formulaId: string, text: string): Promise<boolean> {
  try {
    await apiClient.put<FormulaProceduresResponse>(
      `/v1/formulas/${formulaId}/procedures/general`,
      { text },
      { suppressToast: true },
    )
    return true
  } catch (err: unknown) {
    if (isRefused(err)) return false
    throw err
  }
}

/**
 * Saves one phase's procedure (AC2), keyed by the phase's ID so AC6's rename
 * keeps it. Resolves FALSE on a refusal, like the general procedure above.
 */
export async function savePhaseProcedure(
  formulaId: string,
  phaseId: string,
  text: string,
): Promise<boolean> {
  try {
    await apiClient.put<FormulaProceduresResponse>(
      `/v1/formulas/${formulaId}/phases/${phaseId}/procedure`,
      { text },
      { suppressToast: true },
    )
    return true
  } catch (err: unknown) {
    if (isRefused(err)) return false
    throw err
  }
}

/**
 * Saves one line's instruction (AC3), keyed by the LINE's id — which is why a
 * reorder, a move to another phase (phase cell or drag) and a phase rename all
 * leave the instruction on its line with no extra work. Resolves FALSE on a
 * refusal.
 */
export async function saveLineInstruction(
  formulaId: string,
  lineId: string,
  text: string,
): Promise<boolean> {
  try {
    await apiClient.put<FormulaProceduresResponse>(
      `/v1/formulas/${formulaId}/lines/${lineId}/instruction`,
      { text },
      { suppressToast: true },
    )
    return true
  } catch (err: unknown) {
    if (isRefused(err)) return false
    throw err
  }
}

/**
 * Renames one phase in a single action (AC6), keeping the phase itself, its
 * position and its procedure — which is exactly what retyping the label on every
 * line cannot do. The label is sent AS TYPED: the server trims it, and the
 * rename is a phase-level write, never a loop of per-line relabels.
 *
 * IT REFUSES (AC7) an empty label with 400 and a label another phase of the same
 * formula already uses with 409 — compared trimmed and CASE-SENSITIVELY, the
 * same comparison the server applies when a line's phase cell is set. Both
 * arrive here as `{ outcome: "refused", message }` carrying the server's own
 * localized text, which the phase header shows beside its still-open input; a
 * locked composition is refused the same way.
 *
 * THE ANSWER IS THE WHOLE COMPOSITION, AND IT IS RETURNED, not discarded. A
 * rename changes `FormulaLine.phase` on every line of the phase, and the line
 * endpoint is a FULL replacement that resends that label — a client still
 * holding the pre-rename label would send it with the next percentage or
 * material edit, and the server would then find or create a phase under the old
 * label, move the line there and delete the emptied renamed phase, taking its
 * operating procedure with it. So the label has ONE source of truth, the
 * composition, and the caller adopts this one.
 */
export async function renameFormulaPhase(
  formulaId: string,
  phaseId: string,
  label: string,
): Promise<PhaseRenameResult> {
  try {
    const response = await apiClient.patch<FormulaCompositionResponse>(
      `/v1/formulas/${formulaId}/phases/${phaseId}`,
      { label },
      { suppressToast: true },
    )
    return { outcome: "renamed", composition: toComposition(response.data) }
  } catch (err: unknown) {
    const message = refusalMessage(err)
    if (message !== null) return { outcome: "refused", message }
    throw err
  }
}
