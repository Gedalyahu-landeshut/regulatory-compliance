// src/domains/formulation/features/formulas/lib/composition-bounds.ts
//
// The numeric bounds a composition cell checks BEFORE it writes, and the exact
// message each one is rejected with.
//
// THE SERVER OWNS THESE RULES and refuses a write that breaks them; its message
// is what the grid shows then. The cells keep a copy only as input UX: to cap
// what can be typed, and to reject an impossible value without a round trip.
// One declaration per bound, so the cells cannot drift from each other.
//
// Pure constants only: no React, no api layer, nothing to import back.

/**
 * The longest a phase label or a lot number may be — the `VARCHAR(255)` of
 * `formula_phase.label` and `formula_phase_line.lot`, and the repo's standing
 * bound for a single-line free-text field.
 */
export const MAX_TEXT_LENGTH = 255

/** The message shown when a typed percentage is not a finite number within 0–100. */
export const PERCENTAGE_RANGE_MESSAGE =
  "A percentage must be a number between 0 and 100."

/** One tonne, in grams: the largest trial size a reference weight may take. */
export const MAX_REFERENCE_WEIGHT_G = 1_000_000

/** The message shown when a reference weight falls outside its bound. */
export const REFERENCE_WEIGHT_RANGE_MESSAGE =
  "A reference weight must be a number of grams above 0 and at most 1 000 000."
