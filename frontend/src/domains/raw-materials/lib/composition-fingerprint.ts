/**
 * Composition fingerprint (MP-701)
 *
 * The identity rule behind Multisourcing groups: two raw materials may share a group **if and
 * only if** their active compositions contain the same substances at the same percentages —
 * ingredients and allergens taken together, in any order.
 *
 * Two properties of this module are load-bearing:
 *
 *  1. **Ingredients and allergens are merged.** An allergen entry weighs exactly as much as an
 *     ingredient entry; a group differing by one allergen is not a match.
 *  2. **The comparison is on the substance itself, never on any of its names.** A substance
 *     carries several names (EU, US, and alias types such as Mixed or Brazil), all of them
 *     editable, so comparing names would give a different answer depending on which one you
 *     looked at. Nothing in this file reads `inciNameEu`, `inciNameUs` or any alias.
 *  3. **Groupability is decided here, once.** A composition yields a fingerprint only when it is
 *     active, non-empty, and complete (every entry has a recorded percentage); otherwise it
 *     yields an empty fingerprint and the reason. Callers read the reason, they never re-derive
 *     it — the two getting out of step is exactly how an empty composition once presented itself
 *     as groupable.
 *
 * **What this module is for now that the group resource is live, stated because the comparison
 * moved and the question did not.** The server owns the *comparison*: which groups a material may
 * join, and whether a write still satisfies the identity rule, are answered by
 * `GET …/multisourcing-group/candidates` and re-checked on `PUT`. What is still the client's, and
 * permanently, is the **precondition**: whether this material can be grouped at all, and the
 * sentence that says why not. That is `buildCompositionFingerprint`'s `blocker`, which disables the
 * two actions and feeds `lib/multisourcing-messages.ts`.
 *
 * So this module has exactly **one** export with a reader, and that is the whole of it. The three
 * that existed only for the mock stage went with the mock store at the flip: `fingerprintsMatch`
 * and `fingerprintKey` (nothing client-side compares or keys two fingerprints now) and
 * `buildAllergenContribution`, whose one consumer was the store's demo seeder. The `fingerprint`
 * half of the result is still **built** — it is the evidence the blocker is derived from, and
 * splitting the two is what once let an empty composition read as groupable — it is simply no
 * longer read by a caller.
 */

import type { CompositionResponse } from "@/domains/raw-materials/api/composition"
import type {
  CompositionFingerprint,
  CompositionFingerprintEntry,
  CompositionGroupingBlocker,
} from "@/domains/raw-materials/types/multisourcing"

/** The backend stores percentages as BigDecimal with up to 6 decimals. */
const PERCENTAGE_SCALE = 6

function roundToScale(value: number): number {
  const factor = 10 ** PERCENTAGE_SCALE
  return Math.round(value * factor) / factor
}

/**
 * The outcome of looking at one composition: its identity, and — when it has none that can be
 * grouped on — the single reason why.
 *
 * Both halves come out of one call on purpose. Deriving "is this groupable?" anywhere else, from
 * anything else, is the defect this shape exists to prevent.
 */
export interface CompositionFingerprintResult {
  /** `[]` whenever `blocker !== null`, and non-empty whenever it is `null`. */
  fingerprint: CompositionFingerprint
  blocker: CompositionGroupingBlocker | null
}

/**
 * `percentageUsed` is declared `number` (non-optional) on both
 * `IngredientCompositionResponse` and `AllergenCompositionResponse`
 * (`api/composition.ts`). **That declaration is wrong against the schema**:
 * `V004__Make_Percentage_Used_Optional.sql` drops `NOT NULL` from `percentage_used` in both
 * composition tables, so the API genuinely serves `null` for "not recorded yet". Correcting the
 * shared types is pre-existing work with 60+ call sites behind it and is deliberately outside
 * MP-701; here the value is re-widened locally and checked honestly, because treating a missing
 * percentage as `0` would silently declare two different materials interchangeable.
 */
function readPercentage(entry: { percentageUsed: number }): number | null {
  const value = entry.percentageUsed as number | null | undefined
  if (value === null || value === undefined || Number.isNaN(value)) return null
  return value
}

/**
 * Reduces a composition to its identity: one entry per substance, percentages summed, sorted by
 * substance id so that two fingerprints compare pairwise.
 *
 * A composition is groupable only when it is **active**, holds **at least one substance**, and
 * every entry carries a **known percentage**. Anything else yields an empty fingerprint and the
 * blocker that says which of the three failed — an empty fingerprint matches nothing, so a
 * material in any of those states can neither join a group nor create one.
 *
 * @param composition - the raw material's composition as served by `/composition/active`, or
 *                      `null` when it has none. The `ACTIVE` status check lives here and nowhere
 *                      else, so callers pass what they read without pre-filtering.
 */
export function buildCompositionFingerprint(
  composition: CompositionResponse | null
): CompositionFingerprintResult {
  if (!composition || composition.status !== "ACTIVE") {
    return { fingerprint: [], blocker: "NO_ACTIVE_COMPOSITION" }
  }

  const entries = [...composition.ingredients, ...composition.allergens]
  if (entries.length === 0) {
    return { fingerprint: [], blocker: "EMPTY_COMPOSITION" }
  }

  const totals = new Map<string, number>()

  for (const entry of entries) {
    const percentage = readPercentage(entry)
    if (percentage === null) {
      return { fingerprint: [], blocker: "UNKNOWN_PERCENTAGE" }
    }
    const current = totals.get(entry.substanceId) ?? 0
    totals.set(entry.substanceId, current + percentage)
  }

  const fingerprint = Array.from(totals.entries())
    .map<CompositionFingerprintEntry>(([substanceId, percentage]) => ({
      substanceId,
      percentage: roundToScale(percentage),
    }))
    .sort((a, b) => a.substanceId.localeCompare(b.substanceId))

  return { fingerprint, blocker: null }
}
