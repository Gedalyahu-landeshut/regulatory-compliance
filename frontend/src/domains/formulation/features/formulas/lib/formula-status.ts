// src/domains/formulation/features/formulas/lib/formula-status.ts
import { FORMULA_STATUS_CODES } from "../types"
import type { Formula, FormulaStatus, FormulaStatusRef } from "../types"

export interface FormulaStatusMeta {
  code: FormulaStatus
  label: string
  /** Admin-settable hex background (FormulaStatus.color), applied as an inline style. */
  color: string
  /** Black or white, computed for contrast against `color`. */
  textColor: string
}

/**
 * Rendered for a status code that is not in the loaded reference list — an
 * inactive status still carried by an old formula, or a list that failed to
 * load. The raw code is shown rather than a fabricated label, so the mismatch is
 * visible instead of silently wrong.
 */
function fallbackMeta(code: FormulaStatus): FormulaStatusMeta {
  return { code, label: code, color: "#E2E8F0", textColor: "#000000" }
}

/**
 * Resolves a status code against the loaded reference-data list (§4.1). Statuses
 * are admin-managed, so label and colour come from the server — there is no
 * hardcoded map and no hardcoded Tailwind class. Mirrors
 * `features/projects/lib/project-status.ts#projectStatusMeta`.
 */
export function formulaStatusMeta(
  code: FormulaStatus,
  statuses: readonly FormulaStatusRef[],
): FormulaStatusMeta {
  const status = statuses.find((s) => s.code === code)
  if (!status) return fallbackMeta(code)
  return {
    code: status.code,
    label: status.label,
    color: status.color,
    textColor: getContrastColor(status.color),
  }
}

/** The status's display label, or the raw code when it is not in the loaded list. */
export function formulaStatusLabel(
  code: FormulaStatus | null,
  statuses: readonly FormulaStatusRef[],
): string {
  if (!code) return "—"
  return statuses.find((s) => s.code === code)?.label ?? code
}

/**
 * Whether a formula's composition is locked (§4.4).
 *
 * The flag is read from the formula itself, which the backend populates from its
 * status's `locksComposition` reference column. It is deliberately NOT derived
 * from the status code: an admin can create a custom status with any lock
 * behaviour, and a code-string check would silently mis-handle it.
 */
export function isCompositionLocked(formula: Pick<Formula, "locksComposition">): boolean {
  return formula.locksComposition
}

/**
 * A warning the Change-status dialog shows once a transition is selected (§4.3).
 * `kind` lets the dialog add context it alone holds — the code of the formula
 * that `archives-active-formula` will archive.
 */
export interface FormulaTransitionWarning {
  kind: "archives-active-formula" | "locks-composition"
  message: string
}

export interface FormulaTransition {
  to: FormulaStatus
  /** Reason is mandatory before the transition can be confirmed. */
  requiresReason: boolean
  /** Warnings shown once this transition is selected, in display order. Often empty. */
  warnings: readonly FormulaTransitionWarning[]
}

const ARCHIVES_ACTIVE_FORMULA_WARNING: FormulaTransitionWarning = {
  kind: "archives-active-formula",
  message:
    "Setting this formula to Validated - Active will archive the currently active formula for this Variant.",
}

const LOCKS_COMPOSITION_WARNING: FormulaTransitionWarning = {
  kind: "locks-composition",
  message:
    "This status locks the composition. No raw material can be added, removed or modified, and no percentage can be changed, until it is unlocked.",
}

/**
 * The statuses the Change-status dialog offers from a formula's current status
 * (MP-709). There is no fixed workflow: every ACTIVE status in `statuses` —
 * standard or admin-created — is offered, except
 *  - the current status itself, and
 *  - an UNLOCKED status when the current status locks the composition. Leaving a
 *    lock for an unlocked status is the §4.4 Unlock action's job (system administrator,
 *    mandatory reason, always back to Development), so it is not offered here.
 *
 * Both locks are read from served data, never from a code: the current one from
 * the formula's own `locksComposition` (so a formula whose status is missing from
 * the loaded list still behaves), the target's from its status row. The backend
 * applies the same rule and refuses anything else; this function only decides
 * what the dialog offers.
 *
 * Per transition: a reason is required only for Submission rejected; Validated -
 * Active warns that the Variant's active formula will be archived; moving from an
 * unlocked status to a locking one warns about the lock. Both warnings can apply
 * to the same transition (e.g. Development -> Validated - Active).
 *
 * Ordered by the status rows' `displayOrder`; ties keep the served order. An
 * empty list (no other eligible status, or a status list that failed to load)
 * makes the dialog render its "no other status" note.
 */
export function allowedTransitions(
  from: Pick<Formula, "status" | "locksComposition">,
  statuses: readonly FormulaStatusRef[],
): FormulaTransition[] {
  const fromLocks = isCompositionLocked(from)
  return statuses
    .filter((s) => s.active && s.code !== from.status && (!fromLocks || s.locksComposition))
    .sort((a, b) => a.displayOrder - b.displayOrder)
    .map((s) => {
      const warnings: FormulaTransitionWarning[] = []
      if (s.code === FORMULA_STATUS_CODES.VALIDATED_ACTIVE) warnings.push(ARCHIVES_ACTIVE_FORMULA_WARNING)
      if (!fromLocks && s.locksComposition) warnings.push(LOCKS_COMPOSITION_WARNING)
      return {
        to: s.code,
        requiresReason: s.code === FORMULA_STATUS_CODES.SUBMISSION_REJECTED,
        warnings,
      }
    })
}

/**
 * Calculate contrasting text color (black or white) for a hex background, using
 * the WCAG relative-luminance formula. Duplicated locally (rather than
 * cross-imported) for the same reason `features/projects/lib/project-status.ts`
 * duplicates it: one small pure function is not worth a cross-feature dependency.
 *
 * EXPORTED WITHIN THIS FEATURE, though. The composition grid's suggestion list
 * renders a raw material's internal status the same way — an admin-set hex with
 * a contrasting foreground — and a third copy inside `features/formulas` would
 * be duplication rather than the deliberate feature boundary above.
 */
export function getContrastColor(hexColor: string): string {
  let hex = hexColor.replace("#", "")
  if (hex.length === 3) {
    hex = hex.split("").map((c) => c + c).join("")
  }
  const r = parseInt(hex.substring(0, 2), 16)
  const g = parseInt(hex.substring(2, 4), 16)
  const b = parseInt(hex.substring(4, 6), 16)
  if ([r, g, b].some((v) => Number.isNaN(v))) return "#000000"
  const [rs, gs, bs] = [r, g, b].map((v) => {
    const n = v / 255
    return n <= 0.03928 ? n / 12.92 : Math.pow((n + 0.055) / 1.055, 2.4)
  })
  const luminance = 0.2126 * rs + 0.7152 * gs + 0.0722 * bs
  return luminance > 0.5 ? "#000000" : "#FFFFFF"
}
