// src/domains/formulation/features/formulas/lib/formula-audit.ts
import { formulaStatusLabel } from "./formula-status"
import { FORMULA_AUDIT_EVENT_CODES } from "../types"
import type { FormulaAuditEvent, FormulaStatusRef, UpdateFormulaInput } from "../types"

/**
 * §6.2 event label for the History tab's Event column.
 *
 * Event types are admin-managed reference data, so the backend serves a
 * ready-to-render `typeLabel` on every entry and that is used verbatim. The raw
 * code is the fallback for the (currently impossible) case of a missing label,
 * so an unknown type still renders something traceable rather than blank.
 */
export function auditEventLabel(event: FormulaAuditEvent): string {
  return event.typeLabel || event.type
}

/**
 * MP-723's four audited attribute keys, which are NOT fields of
 * `UpdateFormulaInput`: an operating procedure is written through its own
 * endpoint, and two of the four describe a phase or a line rather than the
 * formula itself. They are fixed and short by design — the SUBJECT ("phase A",
 * the line's raw material) travels in the event's `detail`, which
 * `describeAuditEvent` already appends, so one label serves every phase and
 * every line.
 */
type ProcedureAuditAttribute =
  | "operatingProcedure"
  | "phaseProcedure"
  | "lineInstruction"
  | "phaseLabel"

/** Every attribute key this feature labels: the §6.2 eight plus MP-723's four. */
type AuditAttribute = keyof UpdateFormulaInput | ProcedureAuditAttribute

/**
 * §6.2 attribute labels. `FormulaAuditEvent.attribute` carries the **field key**
 * (`code`, `versionReason`, `notes`, …) — the backend persists the key, not a
 * label, precisely so a stored value never silently changes meaning. The display
 * string is therefore applied here at render time.
 *
 * `versionReason` and `notes` are two different fields and must read as two
 * different things in the trail: the first is the one-line reason this version
 * exists, the second the formulator's running lab notebook.
 *
 * This is the one field the backend does NOT pre-resolve: `typeLabel`,
 * `previousValue` and `newValue` all arrive display-ready.
 *
 * KEYED BY `AuditAttribute`, NOT BY `keyof UpdateFormulaInput`: MP-723 audits
 * four keys that no formula-attribute request carries, and the `Record` stays
 * exhaustive over both sets, so a new audited key cannot be added without a
 * label.
 */
const ATTRIBUTE_LABELS: Record<AuditAttribute, string> = {
  code: "Formula code",
  externalCode: "External code",
  name: "Name",
  industrialSiteId: "Industrial site",
  formulatorId: "Formulator",
  versionReason: "Reason for this version",
  notes: "Lab notes",
  isPremix: "Pre-mix",
  operatingProcedure: "General procedure",
  phaseProcedure: "Phase procedure",
  lineInstruction: "Line instruction",
  phaseLabel: "Phase name",
}

/**
 * Display label for a stored attribute key. Falls back to the raw key so an
 * attribute the backend audits but the UI does not know yet still renders.
 */
function auditAttributeLabel(key: string): string {
  return ATTRIBUTE_LABELS[key as AuditAttribute] ?? key
}

/**
 * Composes the History tab's Detail column text for one event: a status arrow
 * for status changes, a `field: before -> after` line for attribute changes
 * (the stored field key rendered through `ATTRIBUTE_LABELS`), and the event's
 * own free-form detail otherwise. A recorded reason is appended in quotes.
 */
export function describeAuditEvent(
  event: FormulaAuditEvent,
  statuses: readonly FormulaStatusRef[],
): string {
  const parts: string[] = []

  if (event.type === FORMULA_AUDIT_EVENT_CODES.STATUS_CHANGED && event.toStatus) {
    // fromStatus / toStatus are status CODES; resolve them against the loaded
    // reference rows so a renamed status reads with its current label.
    const to = formulaStatusLabel(event.toStatus, statuses)
    parts.push(
      event.fromStatus ? `${formulaStatusLabel(event.fromStatus, statuses)} → ${to}` : to,
    )
  } else if (event.type === FORMULA_AUDIT_EVENT_CODES.ATTRIBUTE_MODIFIED && event.attribute) {
    parts.push(
      `${auditAttributeLabel(event.attribute)}: ${event.previousValue || "—"} → ${event.newValue || "—"}`,
    )
  }

  if (event.detail) parts.push(event.detail)
  if (event.reason && event.reason.trim().length > 0) parts.push(`“${event.reason.trim()}”`)

  return parts.join(" · ")
}
