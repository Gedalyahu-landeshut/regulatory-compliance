/**
 * Multisourcing precondition messages — the single source (MP-701)
 *
 * The three sentences a blocked raw material is shown, and the `blocker → sentence` mapping, live
 * here and **nowhere else**. Both surfaces import them:
 *
 *  - `features/multisourcing/components/multisourcing-empty-state.tsx` renders the sentence in an
 *    `Alert` beside the two disabled actions;
 *  - `api/multisourcing-groups.ts` throws it as the message of a `COMPOSITION_REQUIRED` /
 *    `MANUFACTURER_REQUIRED` refusal, for the case the write is reached anyway.
 *
 * They were duplicated once and had already drifted: the api layer's manufacturer sentence had
 * lost the "Supply & Pricing" hint the UI's version carried, so the same refusal read differently
 * depending on which path produced it. The *reason* (`CompositionGroupingBlocker`) is derived in
 * one place; the sentence it maps to has to be single-sourced the same way.
 *
 * This module survives the mock→real flip: the preconditions are permanent UI, and the server's
 * own localized `detail` replaces only the thrown copies, not the rendered ones.
 */

import type { CompositionGroupingBlocker } from "@/domains/raw-materials/types/multisourcing"

/**
 * Exact wording required by the ticket (AC2) — do not reword.
 *
 * Module-local, like the percentage sentence below it: both are reached only through
 * `compositionMessageFor`, which is what the two surfaces import. An export with no importer is a
 * wiring placeholder (root `CLAUDE.md`); `MANUFACTURER_REQUIRED_MESSAGE` is exported because it has
 * no mapping function in front of it and both surfaces do read it directly.
 */
const COMPOSITION_REQUIRED_MESSAGE =
  "INCI composition must be defined before assigning a Multisourcing group."

/**
 * A composition that exists and *is* filled in but leaves a percentage blank is a different
 * situation and needs its own sentence: the ticket's wording would tell that user the composition
 * "must be defined" when it plainly is, naming nothing they could act on.
 */
const UNKNOWN_PERCENTAGE_MESSAGE =
  "Every substance in the INCI composition must have a percentage before this raw material can join or create a Multisourcing group."

/**
 * One string, one place. The "Supply & Pricing" hint is part of it: that is the tab where a
 * manufacturer is recorded, so naming it is the difference between a refusal and an instruction.
 */
export const MANUFACTURER_REQUIRED_MESSAGE =
  "A manufacturer must be recorded on this raw material before it can join or create a Multisourcing group. Add one on the Supply & Pricing tab."

/**
 * The sentence for a given blocker.
 *
 * An **active composition holding no substance** is, to the user, a composition that has not been
 * defined — so `EMPTY_COMPOSITION` gets the ticket's exact AC2 string, not a fourth wording.
 */
export function compositionMessageFor(blocker: CompositionGroupingBlocker): string {
  return blocker === "UNKNOWN_PERCENTAGE" ? UNKNOWN_PERCENTAGE_MESSAGE : COMPOSITION_REQUIRED_MESSAGE
}
