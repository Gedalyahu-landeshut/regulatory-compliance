/**
 * The composition percentage rule, in one place.
 *
 * MP-731: the "% used" is required as soon as a minimum or a maximum percentage is entered, and
 * when they are filled the three values must read `min <= used <= max` (with `min <= max`). The
 * server is authoritative — a shared validator runs on every add and every edit of an ingredient
 * or an allergen, including the move-between-tables path, and answers with a 400 carrying one of
 * `exception.composition.percentage.used.{required,below.min,above.max}` or
 * `exception.composition.invalid.percentage.range`. This module exists so the screen refuses the
 * same entries before the round trip, with the message on the field at fault.
 *
 * **The checks are ordered exactly as the server orders them** — range first, then required, then
 * below-min, then above-max — so that an entry breaking two rules reports the same one on both
 * sides. At most one violation is reported per pass, for the same reason.
 *
 * An entry with no min, no max and no % used is valid (AC3): the percentages are optional as a
 * block, and only become required as a block once any one of them is filled.
 *
 * Nothing here repairs or clears anything (AC5). An existing row that already breaches the rule
 * opens showing exactly what is stored; the rule speaks when the user saves.
 *
 * Lives in the composition feature's `lib/` because only the composition dialogs consume it. It
 * deliberately does NOT import zod: the three React Hook Form dialogs feed it from a
 * `superRefine`, and the allergen entry dialog — a grid of rows, not an RHF form — feeds it from
 * a plain per-row call. See `PercentageIssueCollector` for how the former stays type-safe without
 * the dependency.
 */

/**
 * The three percentage fields as the dialogs hold them.
 *
 * Every dialog keeps them as form strings, where `""` means "not entered"; the allergen entry
 * dialog additionally carries the stored min/max as numbers, straight off
 * `AllergenCompositionResponse`. Both are accepted so one rule serves both shapes.
 */
export interface PercentageValues {
  percentageUsed?: string | number | null
  percentageMin?: string | number | null
  percentageMax?: string | number | null
}

/** The fields a violation can land on. `percentageMin` is never used — see `findPercentageRuleViolation`. */
export type PercentageField = "percentageUsed" | "percentageMax"

export interface PercentageRuleViolation {
  /** The form field the message belongs under. */
  field: PercentageField
  /** The user-facing message, naming the rule that was broken. */
  message: string
}

/** `min > max`. Mirrors `exception.composition.invalid.percentage.range`. */
export const PERCENTAGE_RANGE_MESSAGE = "% Min cannot be greater than % Max"

/** A min or a max without a % used. Mirrors `exception.composition.percentage.used.required`. */
export const PERCENTAGE_USED_REQUIRED_MESSAGE =
  "% Used is required as soon as % Min or % Max is entered"

/** `used < min`. Mirrors `exception.composition.percentage.used.below.min`. */
export const PERCENTAGE_USED_BELOW_MIN_MESSAGE = "% Used must be greater than or equal to % Min"

/** `used > max`. Mirrors `exception.composition.percentage.used.above.max`. */
export const PERCENTAGE_USED_ABOVE_MAX_MESSAGE = "% Used must be less than or equal to % Max"

/**
 * Read one percentage field the way the dialogs already read them.
 *
 * `""`, whitespace, `null` and `undefined` all mean "not entered", and so does anything
 * `parseFloat` cannot make a finite number of — the per-field "Must be a number between 0 and 100"
 * check each dialog already carries is what reports a malformed value, so this rule stays quiet
 * about it rather than adding a second message to the same field.
 */
function readPercentage(value: string | number | null | undefined): number | null {
  if (value === null || value === undefined) return null
  if (typeof value === "number") return Number.isFinite(value) ? value : null

  const trimmed = value.trim()
  if (trimmed === "") return null

  const parsed = parseFloat(trimmed)
  return Number.isFinite(parsed) ? parsed : null
}

/**
 * True when the field holds text that is not a number — "entered, but unreadable".
 *
 * Distinguished from "not entered" so a malformed % used is not reported as missing: the per-field
 * check already refuses it in its own words, and saying "required" about a field the user has
 * typed in would contradict it. Every control bound to these fields is `<Input type="number">`,
 * which sanitises its value to `""` or a valid float, so this is a guard rather than a live case.
 */
function isUnreadable(value: string | number | null | undefined): boolean {
  if (typeof value !== "string") return false
  const trimmed = value.trim()
  return trimmed !== "" && !Number.isFinite(parseFloat(trimmed))
}

/**
 * The rule itself: the first violation in the three values, or `null` when they are consistent.
 *
 * The range breach is reported on `percentageMax` — one field, consistently, so the message never
 * appears twice — while every % used breach is reported on `percentageUsed`, which AC1 requires
 * for the "required" case and which is the field the user has to act on in the other two.
 */
export function findPercentageRuleViolation(
  values: PercentageValues
): PercentageRuleViolation | null {
  const used = readPercentage(values.percentageUsed)
  const min = readPercentage(values.percentageMin)
  const max = readPercentage(values.percentageMax)

  // All three absent: a composition entry with no percentage at all stays saveable (AC3).
  if (used === null && min === null && max === null) return null

  if (min !== null && max !== null && min > max) {
    return { field: "percentageMax", message: PERCENTAGE_RANGE_MESSAGE }
  }

  if (used === null) {
    // Reached only when a min or a max is filled: the all-absent case returned above. A % used
    // that was typed but cannot be read is left to the per-field "Must be a number between 0 and
    // 100" check, which refuses the save in words that fit what the user actually did.
    if (isUnreadable(values.percentageUsed)) return null
    return { field: "percentageUsed", message: PERCENTAGE_USED_REQUIRED_MESSAGE }
  }

  if (min !== null && used < min) {
    return { field: "percentageUsed", message: PERCENTAGE_USED_BELOW_MIN_MESSAGE }
  }

  if (max !== null && used > max) {
    return { field: "percentageUsed", message: PERCENTAGE_USED_ABOVE_MAX_MESSAGE }
  }

  return null
}

/**
 * The slice of zod's refinement context this rule needs.
 *
 * Typed structurally rather than as `z.core.$RefinementCtx<T>` so the module needs no zod import:
 * that generic carries the parsed value, so naming it here would tie this rule to each dialog's
 * own form type. A real `superRefine` context satisfies this interface as-is.
 */
export interface PercentageIssueCollector {
  addIssue(issue: { code: "custom"; path: string[]; message: string }): void
}

/**
 * Apply the rule inside a zod `superRefine`, putting the message on the field at fault.
 *
 * ```ts
 * }).superRefine((data, ctx) => {
 *   addPercentageRuleIssues(data, ctx)
 * })
 * ```
 *
 * Adds at most one issue, and none at all for a consistent entry — including the entry with no
 * percentage at all, which keeps `percentageUsed` optional in the schema rather than required.
 */
export function addPercentageRuleIssues(
  values: PercentageValues,
  ctx: PercentageIssueCollector
): void {
  const violation = findPercentageRuleViolation(values)
  if (!violation) return

  ctx.addIssue({
    code: "custom",
    path: [violation.field],
    message: violation.message,
  })
}

/**
 * The allergen entry dialog's variant of the rule, for one row of its grid.
 *
 * That dialog edits a single "% used" column against a min and a max it cannot change, so the only
 * way it can breach the rule is against values already stored on an existing allergen row.
 *
 * A row whose % used is empty or zero is **deleted** on save by `getChangesToSave`, not written —
 * so it cannot breach anything and reports nothing, however inconsistent the stored min/max are.
 * That is the AC5 escape hatch in this dialog: emptying the row is a way out, not a refusal.
 */
export function findAllergenRowViolation(row: {
  percentageUsed: string
  percentageMin?: number | null
  percentageMax?: number | null
}): PercentageRuleViolation | null {
  const used = readPercentage(row.percentageUsed)
  if (used === null || used <= 0) return null

  return findPercentageRuleViolation({
    percentageUsed: used,
    percentageMin: row.percentageMin,
    percentageMax: row.percentageMax,
  })
}
