/**
 * Multisourcing — contracts (MP-701)
 *
 * A **Multisourcing group** holds raw materials that are genuinely interchangeable: the same
 * substances at the same percentages, produced by different manufacturers. Swapping one member
 * for another must change nothing about a product's compliance, which is why membership is
 * decided by the composition and never by a name or a label.
 *
 * Invariants these types encode:
 *  - a raw material belongs to **at most one** group (there is no array of groups anywhere);
 *  - a group's identity is the composition its members share (`CompositionFingerprint`);
 *  - a group survives losing all of its members — it becomes `active: false`, it is never deleted;
 *  - **no ordering between members.** Sourcing priority arrives with the comparative table
 *    (next ticket); nothing here reads or writes a rank, so nothing here records one.
 */

// ============================================================================
// Composition fingerprint
// ============================================================================

/**
 * One substance of a composition, reduced to the only two facts that decide interchangeability.
 *
 * The substance is identified by **id**. A substance carries several names (EU, US, and alias
 * types such as Mixed or Brazil), all of them editable, so comparing names would give a different
 * answer depending on which one you looked at.
 */
export interface CompositionFingerprintEntry {
  substanceId: string
  /** `percentageUsed`, rounded to the backend's 6-decimal BigDecimal scale. */
  percentage: number
}

/**
 * A composition reduced to its identity: ingredients and allergens merged, one entry per
 * substance.
 *
 * `buildCompositionFingerprint` emits them sorted by substance id, but **order carries no
 * meaning**: two compositions are identical when they hold the same entries in any order, which is
 * how the server compares them. Nothing client-side compares two fingerprints.
 */
export type CompositionFingerprint = CompositionFingerprintEntry[]

/**
 * Why a composition cannot be used to decide interchangeability — `null` means it can.
 *
 * A group's promise is that **any member can replace any other**. That promise can only be made
 * from a composition that is complete: an active one, holding at least one substance, every entry
 * carrying a known percentage. Each value below is a way that promise cannot be made, and all
 * three refuse grouping. Refusing is the safe failure direction — the alternative is minting a
 * group identity that is either unmatchable or quietly wrong.
 *
 * This is derived in **exactly one place** (`buildCompositionFingerprint`). A second derivation —
 * a boolean beside the reason, a status check in a component — is how the two got out of step
 * before: an ACTIVE composition with zero entries read as "groupable" while its fingerprint was
 * empty, and an empty fingerprint matches nothing.
 */
export type CompositionGroupingBlocker =
  /** No composition at all, or one whose status is not `ACTIVE`. */
  | "NO_ACTIVE_COMPOSITION"
  /** Active, but holding neither an ingredient nor an allergen — nothing to compare. */
  | "EMPTY_COMPOSITION"
  /**
   * At least one entry has no percentage recorded. `percentage_used` is nullable in the schema
   * (`V004__Make_Percentage_Used_Optional.sql`), so "not recorded" is a supported state and is
   * **not** the same fact as 0%. Treating it as 0 would declare a material with a blank
   * percentage interchangeable with one explicitly recorded at zero.
   */
  | "UNKNOWN_PERCENTAGE"

// ============================================================================
// Groups
// ============================================================================

/**
 * **There is no member shape here.** A `MultisourcingGroupMember` interface lived at this spot
 * through the mock stage as the `member` argument of `createGroup` / `joinGroup`; the server now
 * resolves the member from the request's raw material id and records its code and manufacturer
 * itself, which left the declaration with no importer anywhere in `frontend/src`. It is deleted
 * rather than kept as a forward declaration, per the house rule that an export arrives with its
 * consumer: the only surface that reads a member *row* is the comparative member table, and that
 * is MP-703 — which introduces the shape alongside it. Every type below carries `memberCount` and
 * never a member list, because nothing at this head renders one and no ordering exists to render
 * it in.
 */

/** A group as rendered in the "assign to existing group" candidate list. */
export interface MultisourcingGroupSummary {
  id: string
  /** Mandatory, unique across all groups. */
  code: string
  /** Optional — render nothing in its place when unset. */
  name: string | null
  /** Optional free text captured at creation. */
  comment: string | null
  memberCount: number
}

/**
 * A group as rendered on the identity card of one of its members.
 *
 * **`active`, `createdDate` and `createdBy` are declared because this type mirrors the group
 * response shape**, as roughly twenty other response interfaces in this domain's `api/` layer do,
 * whether a surface reads the audit fields or not — which is what made the mock→real flip a body
 * swap and not a type change. The server's response is a superset (it also carries `modifiedDate`
 * and `modifiedBy`); none of the three declared here has a reader at this head: the status a user
 * sees comes from `MultisourcingGroupCatalogEntry.active` on the catalog row, and the identity card
 * renders no status (its comment says so, and no criterion asks for one). `active` here is what a
 * card-level status badge would read if one is ever asked for; the audit pair is the response
 * mirror and nothing more.
 */
export interface MultisourcingGroup extends MultisourcingGroupSummary {
  /** `false` once the last member has left. The record still exists. */
  active: boolean
  createdDate: string
  createdBy: string
}

/**
 * One row of the **All groups catalog** (AC-E4).
 *
 * The catalog is a consultation/edit view over *every* group — active and inactive, with members or
 * none — and is deliberately **not** the join-candidate list: AC4 governs `listCompatibleGroups`
 * alone. That separation is why this is its own type rather than an `active` flag bolted onto
 * `MultisourcingGroupSummary`; a summary that carried one would let the candidate path start
 * answering catalog questions.
 *
 * Structurally this is a `MultisourcingGroupSummary` plus `active`, which is what lets the identity
 * card take the *summary* shape and render either a membership group or a catalog row without a
 * mapping step or an invented field.
 *
 * `memberCount`, never a member list: member ordering and comparison are MP-703, so nothing here
 * records a rank.
 */
export interface MultisourcingGroupCatalogEntry {
  id: string
  code: string
  /** Optional — render nothing in its place when unset. */
  name: string | null
  comment: string | null
  /** `false` once the last member left. Listed and openable all the same — never deleted. */
  active: boolean
  memberCount: number
}

/** Payload of "Create new group" — the material issuing it becomes the group's first member. */
export interface CreateMultisourcingGroupRequest {
  code: string
  name?: string
  comment?: string
}

/**
 * Payload of an identity edit: **Group Code, Group Name and Comment** (AC-E1, AC-E2 as replaced by
 * the PO decision of 2026-10-10).
 *
 * `code` is **not** nullable, and that is the one asymmetry in this type: a group always has a Group
 * Code, so an edit can change it but never clear it. Its bounds and its uniqueness rule are
 * unchanged by becoming editable — mandatory, no imposed format, at most 50 characters, unique
 * case- and whitespace-insensitively across **active and inactive** groups — and a duplicate comes
 * back as the same `DUPLICATE_GROUP_CODE` refusal, with the same sentence, as at creation.
 * (Earlier revisions of this ticket made the code immutable and deliberately left it out of this
 * type. The PO replaced that rule; the field is here, and the uniqueness check in
 * `updateGroupIdentity` is what keeps it safe.)
 *
 * Name and Comment are nullable because **blank is a real value** (AC-E3): clearing the Name is
 * allowed, exactly as leaving it empty at creation is, and a cleared field is stored as `null` and
 * rendered as nothing in its place.
 */
export interface UpdateGroupIdentityRequest {
  code: string
  name: string | null
  comment: string | null
}

// ============================================================================
// Eligibility
// ============================================================================

/**
 * What the tab decides its **precondition UI** on, for one raw material: which action is disabled
 * and which sentence says why (AC2 / AC5).
 *
 * It is no longer an argument to anything. The rules are enforced server-side now — the server
 * reads the composition, the percentages and the manufacturer itself — so this type crosses no
 * `api/` boundary; `useSourcingGroup` assembles it from the composition and manufacturer reads and
 * returns it for the empty state to render.
 *
 * **Two fields went with the `context` argument at the mock→real flip:** `fingerprint` and
 * `allergenContribution`, the composition identity the mock `api/` layer compared and the allergen
 * slice its demo seeder subtracted. Neither was ever read by a rule or by a component, and the
 * server owns the comparison now. What is left is the UI half, and only that: the *blocker* is still
 * derived once by `buildCompositionFingerprint` — `compositionBlocker` carries the reason and never
 * a boolean beside it, so nothing re-derives groupability (see `CompositionGroupingBlocker`).
 */
export interface MultisourcingEligibility {
  /**
   * AC2 precondition: non-`null` ⇒ the section is disabled, and the value says why.
   * `null` ⇒ the composition is complete enough to decide interchangeability on.
   */
  compositionBlocker: CompositionGroupingBlocker | null
  /** AC5 eligibility: no manufacturer ⇒ the material may neither join nor create. */
  hasManufacturer: boolean
}

// ============================================================================
// Rule violations
// ============================================================================

/**
 * The grouping rules, as refusal codes. Every one of them is enforced server-side in the real
 * system and cannot be overridden by anyone — the promise of a group is that any member can
 * replace any other.
 */
export type MultisourcingRuleCode =
  /** The raw material has no active INCI composition. */
  | "COMPOSITION_REQUIRED"
  /** The raw material has no manufacturer recorded. */
  | "MANUFACTURER_REQUIRED"
  /** Group Code is already taken (compared across all groups, active or not). */
  | "DUPLICATE_GROUP_CODE"
  /** The target group's composition is not identical to this material's. */
  | "INCOMPATIBLE_COMPOSITION"
  /** The raw material already belongs to a group; it must leave that one first. */
  | "ALREADY_IN_GROUP"
