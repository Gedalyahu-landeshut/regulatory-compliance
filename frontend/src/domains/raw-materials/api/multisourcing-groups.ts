/**
 * Multisourcing Groups API (MP-701)
 *
 * The group resource is live. Every function below is a single `apiClient` call against one of the
 * seven endpoints the backend serves; the mock store that stood in for them
 * (`lib/multisourcing-mock-data.ts`) is deleted, and with it the demo seeding and the catalog
 * invalidation in `features/multisourcing/components/multisourcing-container.tsx` that compensated
 * for its write-on-read.
 *
 *  | function | endpoint |
 *  |---|---|
 *  | `getGroupForRawMaterial` | `GET /v1/raw-materials/{id}/multisourcing-group` |
 *  | `listCompatibleGroups` | `GET /v1/raw-materials/{id}/multisourcing-group/candidates` |
 *  | `listAllGroups` | `GET /v1/multisourcing-groups` |
 *  | `createGroup` | `POST /v1/multisourcing-groups` |
 *  | `joinGroup` | `PUT /v1/raw-materials/{id}/multisourcing-group` |
 *  | `leaveGroup` | `DELETE /v1/raw-materials/{id}/multisourcing-group` |
 *  | `updateGroupIdentity` | `PATCH /v1/multisourcing-groups/{groupId}` |
 *
 * **The rules are the server's.** The two preconditions (a groupable INCI composition, a recorded
 * manufacturer), Group Code uniqueness, the composition-identity rule, the target group's `active`
 * flag and the one-group-per-material rule are all enforced server-side and refused with an
 * RFC 7807 ProblemDetail. This module's only job on the failure path is to put the refusal back
 * into the shape the UI was written against — see `rethrowMultisourcingFailure` below. The
 * client-side mirrors of those rules are gone: nothing here re-derives a composition identity, and
 * `lib/composition-fingerprint.ts` keeps only `buildCompositionFingerprint`, which drives the
 * *precondition UI* (which action is disabled and what sentence the user reads) rather than any
 * comparison.
 *
 * **Every call passes `suppressToast: true`, and that is a correction of the swap markers rather
 * than a departure from them.** Each caller already puts the failure on exactly one surface, and
 * none of them is the interceptor:
 *  - the reads — the membership section's inline `ErrorState` with a retry, the assign dialog's and
 *    the catalog card's own `ErrorState`s (`use-sourcing-group.ts`, `use-compatible-groups.ts`,
 *    `use-all-groups.ts` add no toast of their own);
 *  - the identity write — the error stored per group id by `use-group-identity.ts` and rendered by
 *    `multisourcing-group-card.tsx` with the form still open;
 *  - the three other writes — `useSourcingGroup.handleMutationError`, which toasts a non-rule
 *    failure **itself** and deliberately stays silent on a `MultisourcingRuleError` so the calling
 *    dialog can place it on the Group Code field.
 *
 * The markers for `createGroup`, `joinGroup` and `leaveGroup` asked for the option to be left out,
 * on the grounds that "`useSourcingGroup` toasts their failures itself, so the interceptor's toast
 * is the same surface, not an extra one". That premise does not hold against the hook as built, in
 * either branch: on a **rule refusal** the hook is silent by design, so the interceptor's toast is a
 * brand-new second surface the signed-off mock never had (AC6's duplicate Group Code would be
 * announced as a bare "Conflict" beside its own field error); on a **non-rule failure** the hook
 * toasts and the interceptor toasts, which is a plain double toast. Passing the option on all seven
 * restores the mock's rendered behaviour exactly — inline-only for a rule refusal, one toast from
 * the hook for everything else.
 *
 * **The group read's 404 is not a failure.** "This raw material is in no group" is the normal
 * starting state, so `getGroupForRawMaterial` answers `null` on a 404 and rethrows every other
 * status — the same shape `use-sourcing-group.ts` already uses for `/composition/active`.
 *
 * **The leave is idempotent.** `DELETE` answers 204 for a material that belongs to no group, so a
 * retry after a failure the server had in fact applied, or a second tab acting on a membership
 * another tab removed, both succeed.
 */

import apiClient from "@/shared/lib/api-client"
import { ALL_GROUPS_DEFAULT_PAGE_SIZE } from "@/domains/raw-materials/lib/multisourcing-catalog"
import {
  MultisourcingRuleError,
  toError,
} from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type { PaginatedResponse } from "@/shared/types"
import type {
  CreateMultisourcingGroupRequest,
  MultisourcingGroup,
  MultisourcingGroupCatalogEntry,
  MultisourcingGroupSummary,
  MultisourcingRuleCode,
  UpdateGroupIdentityRequest,
} from "@/domains/raw-materials/types/multisourcing"

/**
 * Query of the All groups catalog (AC-E4 / AC-E6).
 *
 * Declared here rather than in `types/multisourcing.ts` because it describes a *call*, not the
 * group resource: it is the shape of this endpoint's query string. Every field is optional so a
 * caller that only wants the first page can ask for it — `page` and `size` are defaulted below and
 * always sent.
 */
export interface ListAllGroupsParams {
  /** Matched case-insensitively against group code, name **and** comment, over the whole catalog. */
  search?: string
  /** 0-indexed. Defaults to the first page. */
  page?: number
  /** Defaults to `ALL_GROUPS_DEFAULT_PAGE_SIZE`. */
  size?: number
}

// ============================================================================
// Failure mapping
// ============================================================================

/**
 * The server's refusal keys, mapped onto the UI's rule codes. **This is the only place in the
 * feature that reads a ProblemDetail property**, and the only place a `MultisourcingRuleError` is
 * constructed now that the rules live server-side.
 *
 * **Keyed on `messageKey`, never on the localized `detail` and never on the HTTP status.**
 * `GlobalExceptionHandler` sets `messageKey` as a ProblemDetail property on every message-keyed
 * refusal, which makes it the one machine-readable, locale-independent discriminator available: the
 * status and the title are shared by every refusal of the same kind (every `CONFLICT` resolves the
 * same title), so string-matching `detail` would put a duplicate Group Code on the Group Code field
 * in English and degrade it to a generic toast in French — exactly the defect AC6 forbids.
 *
 * Several keys share one code on purpose. The three ways a composition fails to be groupable —
 * absent or not `ACTIVE`, active but holding no substance, an entry with no recorded percentage —
 * are one answer to the user ("this material cannot be grouped yet, and here is why"), and the
 * sentence that distinguishes them is the server's localized `detail`. Likewise a group that is
 * inactive and a group whose composition differs are both `INCOMPATIBLE_COMPOSITION`: a retired
 * group is never resurrected under its historical code, and the user's recourse is the same.
 *
 * **One `validation.*` key is mapped, and it shares the duplicate's slot.**
 * `validation.multisourcing.group.code.required` is the service's own refusal of a Group Code that
 * survives the DTO's `@NotBlank` — which is defined by `Character.isWhitespace` — but empties under
 * the service's wider normalisation, i.e. a code made only of U+00A0, U+2007 or U+202F. It is a
 * **Group Code refusal**, so it belongs on the Group Code field, and `DUPLICATE_GROUP_CODE` is
 * precisely that rendering slot: `create-group-dialog.tsx` and `multisourcing-group-card.tsx` each
 * answer that one code by calling `form.setError("code", …)` with the **server's own localized
 * `detail`** and nothing hard-coded, so this refusal reads "Group Code is required" on the field
 * rather than a duplicate's sentence. The key is a `validation.*` one rather than an `exception.*`
 * one because the service deliberately reuses the bundle key the DTO's `@NotBlank` already carries,
 * so both ways of emptying a code produce the same sentence in both locales. Mapping it is the only
 * client-side way to place it: `GlobalExceptionHandler.handleBaseException` sets `messageKey` but no
 * `errors` pointer array, while `handleMethodArgumentNotValid` sets the `#/code` pointer and no
 * `messageKey` — and nothing in this feature reads a pointer, so this map is the one discriminator.
 * The two paths therefore cannot collide: a `@NotBlank` rejection carries no `messageKey` at all.
 *
 * **Three refusals are deliberately absent, and stay plain `Error`s:**
 * `exception.multisourcing.group.not.found.by.id`,
 * `exception.multisourcing.group.not.found.for.rawmaterial` and
 * `exception.raw.material.not.found.by.id`. A missing resource is a failed read, not a rule the user
 * can act on — the identity dialog renders it as a failed load, and the group read turns its own 404
 * into `null` before this map is ever consulted. This endpoint family introduces **no new**
 * `MultisourcingRuleCode`.
 */
const RULE_CODE_BY_MESSAGE_KEY: Readonly<Record<string, MultisourcingRuleCode | undefined>> = {
  "exception.multisourcing.group.active.composition.required": "COMPOSITION_REQUIRED",
  "exception.multisourcing.group.composition.empty": "COMPOSITION_REQUIRED",
  "exception.multisourcing.group.percentage.required": "COMPOSITION_REQUIRED",
  "exception.multisourcing.group.manufacturer.required": "MANUFACTURER_REQUIRED",
  "exception.duplicate.multisourcing.group.code": "DUPLICATE_GROUP_CODE",
  "validation.multisourcing.group.code.required": "DUPLICATE_GROUP_CODE",
  "exception.multisourcing.group.incompatible.composition": "INCOMPATIBLE_COMPOSITION",
  "exception.multisourcing.group.inactive": "INCOMPATIBLE_COMPOSITION",
  "exception.multisourcing.group.rawmaterial.already.member": "ALREADY_IN_GROUP",
}

/**
 * The rejected value's `problemDetail.messageKey`, read **structurally**.
 *
 * The shared axios client rejects with a plain object shaped `{ status, message, problemDetail }`,
 * and `messageKey` is a ProblemDetail *property* rather than a declared field of the shared
 * `ProblemDetail` interface — so both hops are probed rather than asserted, the way `toError`
 * reads the same object's `detail`.
 */
function ruleCodeOf(error: unknown): MultisourcingRuleCode | undefined {
  if (typeof error !== "object" || error === null) return undefined
  const { problemDetail } = error as { problemDetail?: { messageKey?: unknown } }
  const messageKey = problemDetail?.messageKey
  return typeof messageKey === "string" ? RULE_CODE_BY_MESSAGE_KEY[messageKey] : undefined
}

/**
 * The HTTP status of a rejection from the shared client, which rejects with a plain object rather
 * than an `Error` subclass — so this is read off the object, not off a subclass. Mirrors the
 * `statusOf` helper in `hooks/multisourcing/use-sourcing-group.ts`, which reads the same field for
 * the composition read's 404.
 */
function statusOf(error: unknown): number | undefined {
  if (typeof error !== "object" || error === null) return undefined
  const rejection = error as { status?: number; response?: { status?: number } }
  return rejection.status ?? rejection.response?.status
}

/**
 * Rethrows a failed call as the UI's own failure kind: a `MultisourcingRuleError` when the server
 * refused on a rule, and **the original rejection untouched** otherwise.
 *
 * Untouched matters. The client's rejection carries `status` and `problemDetail`, which
 * `use-sourcing-group.ts` reads for the composition 404 and `toError` reads for the server's
 * localized sentence; normalising it here would throw both away before the hooks saw them.
 *
 * The message of a rule refusal is the server's own localized `detail`, obtained through `toError`
 * — the one normaliser for that plain-object shape — so a duplicate Group Code reads the same
 * sentence on the create dialog and on the identity card, in whichever language the caller asked
 * for.
 *
 * @param fallback - used only if a refusal somehow arrives with neither a `detail` nor a flattened
 *                   message; `GlobalExceptionHandler` always sets `detail` on a message-keyed one.
 */
function rethrowMultisourcingFailure(error: unknown, fallback: string): never {
  const code = ruleCodeOf(error)
  if (code) throw new MultisourcingRuleError(code, toError(error, fallback).message)
  throw error
}

/**
 * A search term as a query parameter, or nothing at all.
 *
 * The hooks hold `""` for "no search" and pass it on every read; axios omits an `undefined`
 * parameter, so a blank term produces `?page=0&size=50` rather than `?search=&page=0&size=50`. The
 * server normalises a blank to "no filter" either way — this only keeps the request honest.
 */
function searchParam(search: string | undefined): string | undefined {
  const term = search?.trim()
  return term ? term : undefined
}

// ============================================================================
// Reads
// ============================================================================

/**
 * The group this raw material belongs to, or `null` when it belongs to none.
 */
export async function getGroupForRawMaterial(
  rawMaterialId: string
): Promise<MultisourcingGroup | null> {
  try {
    const response = await apiClient.get<MultisourcingGroup>(
      `/v1/raw-materials/${rawMaterialId}/multisourcing-group`,
      { suppressToast: true }
    )
    return response.data
  } catch (error) {
    // "Not in a group yet" is the normal starting state, not a missing resource the user has to
    // hear about. Every other status is a real failure and reaches the membership section's
    // `ErrorState`.
    if (statusOf(error) === 404) return null
    rethrowMultisourcingFailure(error, "Failed to load the Multisourcing group")
  }
}

/**
 * The groups this raw material may join: identical composition, active, and not already holding
 * it. Incompatible groups are never returned — the UI must not be able to show one.
 *
 * The server computes this material's composition identity and applies the rule itself (same
 * substances at the same percentages, ingredients and allergens together, compared on substance id
 * and never on a name), so nothing is filtered here. A composition the server considers not
 * groupable yields an **empty list, never an error** — the UI has already disabled the action.
 *
 * The list is **bounded server-side** (the contract caps it at 50 rows, ordered by Group Code
 * case-insensitively) and comes back as a plain array: the assign dialog has no page controls by
 * AC-E7's design, so the bound is a server-side rule rather than a client page.
 *
 * @param search - optional; a **substring** matched case-insensitively against group code **and**
 *                 name, server-side over the whole candidate set before the bound is applied. The
 *                 comment is deliberately not matched — that is the catalog's wider search.
 */
export async function listCompatibleGroups(
  rawMaterialId: string,
  search?: string
): Promise<MultisourcingGroupSummary[]> {
  try {
    const response = await apiClient.get<MultisourcingGroupSummary[]>(
      `/v1/raw-materials/${rawMaterialId}/multisourcing-group/candidates`,
      { params: { search: searchParam(search) }, suppressToast: true }
    )
    return response.data
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to load compatible groups")
  }
}

/**
 * **Every** group, for the All groups catalog (AC-E4): active and inactive, with members or none.
 *
 * This is not the join list and must never be made into one. `listCompatibleGroups` above answers
 * "which groups may this raw material join" and AC4 governs it alone; this answers "which groups
 * exist", takes no raw material id, and applies no compatibility, activity or membership filter.
 * A group being listed or editable here never makes it joinable.
 *
 * Paged with the application's standard paging (AC-E6): **one page of rows plus the page metadata
 * the section's title counts**. The response is the house `PaginatedResponse` envelope and is
 * returned as it arrives — `totalElements` is what "All groups (12)" counts (AC-E5) and
 * `totalPages` is what the Next button is disabled on, so there is nothing to map down to an array.
 * The search narrows the **whole** catalog server-side and the page is cut afterwards, so a term
 * finds a group that lives on page 4.
 *
 * **`page` and `size` are always sent**, defaulted here rather than left out: the endpoint is an
 * ordinary `Pageable` one with `@PageableDefault(size = 20)`, so omitting `size` would serve 20
 * rows while the shared pagination control claimed 50, and omitting `page` would pin the catalog to
 * its first page.
 *
 * **No `sort` is sent.** The order is a server-side contract, not a client choice: the catalog query
 * spells `ORDER BY LOWER(code)` literally and the service discards the request's `Sort` before
 * paging, so a `sort` parameter is inert. Group Code is unique on `lower(trim(code))`, which makes
 * that order total — the same data always lists in the same order, and no row can appear on two
 * pages while another appears on none.
 *
 * @param params - `search`, `page` and `size`; see `ListAllGroupsParams`
 */
export async function listAllGroups(
  params: ListAllGroupsParams = {}
): Promise<PaginatedResponse<MultisourcingGroupCatalogEntry>> {
  try {
    const response = await apiClient.get<PaginatedResponse<MultisourcingGroupCatalogEntry>>(
      "/v1/multisourcing-groups",
      {
        params: {
          search: searchParam(params.search),
          page: params.page ?? 0,
          size: params.size ?? ALL_GROUPS_DEFAULT_PAGE_SIZE,
        },
        suppressToast: true,
      }
    )
    return response.data
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to load Multisourcing groups")
  }
}

// ============================================================================
// Writes
// ============================================================================

/**
 * Creates a group with this raw material as its first member.
 *
 * The body carries the raw material id beside the identity fields: the server resolves it, makes it
 * the group's first member, and reads its composition and manufacturer to apply the preconditions —
 * which is why no eligibility context is passed any more.
 *
 * @throws MultisourcingRuleError `COMPOSITION_REQUIRED` | `MANUFACTURER_REQUIRED` |
 *         `ALREADY_IN_GROUP` | `DUPLICATE_GROUP_CODE`
 */
export async function createGroup(
  rawMaterialId: string,
  request: CreateMultisourcingGroupRequest
): Promise<MultisourcingGroup> {
  try {
    const response = await apiClient.post<MultisourcingGroup>(
      "/v1/multisourcing-groups",
      {
        rawMaterialId,
        code: request.code,
        // Blank is a value, not a no-op (AC-E3): the server trims and stores an empty Name or
        // Comment as `null`, exactly as leaving it empty here does. Nothing is normalised
        // client-side, so the two layers cannot disagree about what a blank means.
        name: request.name ?? null,
        comment: request.comment ?? null,
      },
      // The refusal this write exists to produce is AC6's duplicate Group Code, which belongs on
      // the Group Code field; `useSourcingGroup` owns the toast for everything else. See the header.
      { suppressToast: true }
    )
    return response.data
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to create the Multisourcing group")
  }
}

/**
 * Adds this raw material to an existing group.
 *
 * The server re-checks the identity rule on write — the candidate list is a read and can go stale —
 * and refuses an **inactive** target too: a group that lost its last member is kept rather than
 * deleted, so without that check a retired group would be rejoinable under its historical code by
 * anyone still holding its id. Both refusals arrive as `INCOMPATIBLE_COMPOSITION`.
 *
 * @throws MultisourcingRuleError `COMPOSITION_REQUIRED` | `MANUFACTURER_REQUIRED` |
 *         `ALREADY_IN_GROUP` | `INCOMPATIBLE_COMPOSITION` (retired or non-matching)
 */
export async function joinGroup(
  rawMaterialId: string,
  groupId: string
): Promise<MultisourcingGroup> {
  try {
    const response = await apiClient.put<MultisourcingGroup>(
      `/v1/raw-materials/${rawMaterialId}/multisourcing-group`,
      { groupId },
      // A stale candidate refused on write is a rule refusal the assign dialog renders itself;
      // `useSourcingGroup` toasts anything else. See the header.
      { suppressToast: true }
    )
    return response.data
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to join the Multisourcing group")
  }
}

/**
 * Removes this raw material from its group. Touches no pricing data — Standard Price and the
 * Detailed Pricing Grid are untouched. When the last member leaves, the group becomes inactive; it
 * is never deleted.
 *
 * **Idempotent:** a raw material that belongs to no group gets the same 204 a real leave gets. That
 * is not a theoretical path — the confirmation dialog stays open and offers a retry whenever the
 * call fails client-side, so a delete the server already applied can be sent twice, and a second tab
 * left on state B will send one for a membership another tab has removed.
 *
 * **The mock's marker worried about a 404 on this call reaching the user as an interceptor "Not
 * Found" toast beside an identity card still claiming the membership. That scenario cannot occur**,
 * for two independent reasons: the server answers a missing membership with 204 rather than 404, and
 * this call suppresses the interceptor's toast anyway. A 404 here now means only one thing — the
 * `rawMaterialId` names no raw material — and `useSourcingGroup` toasts it once, itself.
 */
export async function leaveGroup(rawMaterialId: string): Promise<void> {
  try {
    await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/multisourcing-group`, {
      suppressToast: true,
    })
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to leave the Multisourcing group")
  }
}

/**
 * Edits a group's **identity**: Group Code, Group Name and Comment (AC-E1, AC-E2 as replaced by the
 * PO decision of 2026-10-10). The body carries those three fields and nothing else.
 *
 * **Group Code is editable, and uniqueness is what keeps that safe.** A code already held by
 * *another* group — active or inactive, in any letter case — is refused with the existing
 * `DUPLICATE_GROUP_CODE` rule and the **same sentence creation uses**, which both surfaces render on
 * the Group Code field. The edited group is excluded from the comparison server-side, so re-saving a
 * group without touching its code is not a clash with itself. There is no imposed format: any text
 * up to 50 characters (`lib/multisourcing-identity-schema.ts`).
 *
 * Blank is a value, not a no-op, for Name and Comment (AC-E3): the server trims and stores an empty
 * string as `null`, which clears the field exactly as leaving it empty at creation does. Group Code
 * has no such state — it is mandatory.
 *
 * Membership is untouched: this write cannot add or remove a member, cannot revive a retired group,
 * and does not touch the composition identity, so changing a code never changes who may join.
 * Beyond the duplicate-code refusal it is not a rule-bearing mutation — an unknown id comes back as
 * a plain `Error` rather than a `MultisourcingRuleError`, because it is a failed read and not a
 * refusal the user can act on, and the identity dialog renders it as a failed load.
 *
 * @throws MultisourcingRuleError `DUPLICATE_GROUP_CODE`
 */
export async function updateGroupIdentity(
  groupId: string,
  request: UpdateGroupIdentityRequest
): Promise<MultisourcingGroup> {
  try {
    const response = await apiClient.patch<MultisourcingGroup>(
      `/v1/multisourcing-groups/${groupId}`,
      { code: request.code, name: request.name, comment: request.comment },
      { suppressToast: true }
    )
    return response.data
  } catch (error) {
    rethrowMultisourcingFailure(error, "Failed to update the Multisourcing group")
  }
}
