// src/domains/formulation/features/formulas/api/formulas.ts
//
// MP-612: flipped from the mock store to the real backend. Every function here
// calls `/v1/formulas*` or the reference-data endpoints that back it; the
// in-memory store and its seeding machinery are gone.
//
// Two shapes changed at the flip and are worth knowing:
//   - The acting user is resolved from the JWT server-side, so no `actor`
//     parameter is passed on any write.
//   - The audit trail is paginated (`GET /v1/formulas/{id}/audit-events`), so
//     `listFormulaAuditEvents` takes `(page, size)` and returns a page.
import { toast } from "sonner"
import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/shared/types"
import type {
  CreateFormulaInput,
  CreateFormulaResult,
  Formula,
  FormulaAuditEvent,
  FormulaFilters,
  FormulaStatus,
  FormulaStatusRef,
  IndustrialSite,
  UpdateFormulaInput,
  UpdateFormulaResult,
} from "../types"

/**
 * Page size for the reference-catalog reads in this file (the industrial sites
 * list). It is NOT a formula-list cap: the formulas list is paginated
 * server-side by `searchFormulas`.
 */
const REFERENCE_PAGE_SIZE = 500

interface FormulaResponseDto {
  id: string
  variantId: string
  variantCode: string | null
  code: string
  externalCode: string | null
  name: string | null
  industrialSiteId: string
  industrialSiteName: string | null
  formulatorId: string
  formulatorName: string | null
  statusId: string
  statusCode: string
  statusLabel: string
  locksComposition: boolean
  referenceWeightG: number | string
  versionReason: string | null
  notes: string | null
  isPremix: boolean
  duplicatedFromCode: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string | null
  modifiedBy: string | null
}

interface FormulaAuditEventResponseDto {
  id: string
  formulaId: string
  type: string
  typeLabel: string
  at: string
  by: string | null
  fromStatus: string | null
  toStatus: string | null
  attribute: string | null
  previousValue: string | null
  newValue: string | null
  reason: string | null
  detail: string | null
}

interface FormulaStatusResponseDto {
  id: string
  code: string
  label: string
  color: string
  locksComposition: boolean
  displayOrder: number
  standard: boolean
  active: boolean
}

interface SiteResponseDto {
  id: string
  code: string
  name: string
  active: boolean
}

/**
 * Maps a `FormulaResponse` to the frontend `Formula`. Nullable strings normalize
 * to `""` (the frontend convention for "unset"), and the backend's
 * `createdDate` / `modifiedDate` audit fields are renamed to `createdAt` /
 * `updatedAt`; `createdBy` / `modifiedBy` keep their names.
 *
 * `referenceWeightG` arrives as a JSON number from a `BigDecimal`, but Jackson
 * can serialize a `BigDecimal` as a string depending on configuration, so it is
 * coerced defensively rather than cast.
 */
function toFormula(dto: FormulaResponseDto): Formula {
  return {
    id: dto.id,
    variantId: dto.variantId,
    variantCode: dto.variantCode ?? "",
    code: dto.code,
    externalCode: dto.externalCode ?? "",
    name: dto.name ?? "",
    industrialSiteId: dto.industrialSiteId,
    industrialSiteName: dto.industrialSiteName ?? "",
    formulatorId: dto.formulatorId,
    formulatorName: dto.formulatorName ?? "",
    status: dto.statusCode,
    statusId: dto.statusId,
    statusLabel: dto.statusLabel,
    locksComposition: dto.locksComposition,
    referenceWeightG: Number(dto.referenceWeightG),
    versionReason: dto.versionReason ?? "",
    notes: dto.notes ?? "",
    isPremix: dto.isPremix,
    duplicatedFromCode: dto.duplicatedFromCode,
    createdAt: dto.createdDate,
    createdBy: dto.createdBy ?? "",
    updatedAt: dto.modifiedDate,
    updatedBy: dto.modifiedBy ?? "",
  }
}

/**
 * Maps a `FormulaAuditEventResponse`. `previousValue` / `newValue` arrive
 * already resolved to display strings — the backend resolves ids to names when
 * the entry is written, so a historical entry keeps the name that was current at
 * the time of the change. No client-side resolution happens here.
 */
function toAuditEvent(dto: FormulaAuditEventResponseDto): FormulaAuditEvent {
  return {
    id: dto.id,
    formulaId: dto.formulaId,
    type: dto.type,
    typeLabel: dto.typeLabel,
    at: dto.at,
    by: dto.by ?? "",
    fromStatus: dto.fromStatus,
    toStatus: dto.toStatus,
    attribute: dto.attribute,
    previousValue: dto.previousValue,
    newValue: dto.newValue,
    reason: dto.reason,
    detail: dto.detail,
  }
}

function toStatusRef(dto: FormulaStatusResponseDto): FormulaStatusRef {
  return {
    id: dto.id,
    code: dto.code,
    label: dto.label,
    color: dto.color,
    locksComposition: dto.locksComposition,
    displayOrder: dto.displayOrder,
    standard: dto.standard,
    active: dto.active,
  }
}

/** One page of a formula search, plus the totals its pagination controls need. */
export interface FormulaSearchResult {
  items: Formula[]
  totalElements: number
  totalPages: number
}

/**
 * Query params for `GET /v1/formulas/search`. Mirrors
 * `projects/api/projects.ts#buildSearchParams`: an empty or null filter is
 * OMITTED rather than sent, because the backend wraps each criterion in an
 * `Optional` and an absent param contributes no predicate at all — whereas a
 * blank `search=` or `brandId=` would be a filter the user did not ask for.
 *
 * `premixOnly` is only sent when true: the backend treats `false` as "no
 * restriction", matching the UI's one-way "Pre-mix only" toggle, so sending it
 * is pure noise.
 *
 * `sort` takes the FRONTEND COLUMN ID (`code`, `variant`, `status`, …), not an
 * entity property path — the server maps it (`FormulaSortKey`) and safely
 * ignores a key it does not know.
 */
function buildSearchParams(
  filters: FormulaFilters,
  page: number,
  size: number,
  sort: string,
): Record<string, unknown> {
  const params: Record<string, unknown> = { page, size, sort }
  const search = filters.search.trim()
  if (search) params.search = search
  if (filters.variantId) params.variantId = filters.variantId
  if (filters.projectId) params.projectId = filters.projectId
  if (filters.brandId) params.brandId = filters.brandId
  if (filters.status) params.status = filters.status
  if (filters.industrialSiteId) params.industrialSiteId = filters.industrialSiteId
  if (filters.formulatorId) params.formulatorId = filters.formulatorId
  if (filters.premixOnly) params.premixOnly = true
  return params
}

/**
 * One page of formulas, filtered and sorted SERVER-SIDE (MP-682).
 *
 * Every §3.1 filter is a request param, including the three that walk the
 * ancestry the Formula row does not carry — `projectId` and `brandId` follow
 * `formula -> variant -> project -> brand` server-side, and `search` also
 * matches the parent variant's code and the grandparent project's code and
 * name. Nothing is filtered in the browser.
 *
 * `sort` defaults to newest first, which matches the endpoint's own default.
 */
export async function searchFormulas(
  filters: FormulaFilters,
  page: number,
  size: number,
  sort = "createdDate,DESC",
): Promise<FormulaSearchResult> {
  const response = await apiClient.get<PaginatedResponse<FormulaResponseDto>>(
    "/v1/formulas/search",
    { params: buildSearchParams(filters, page, size, sort) },
  )
  return {
    items: response.data.content.map(toFormula),
    totalElements: response.data.page.totalElements,
    totalPages: response.data.page.totalPages,
  }
}

/**
 * The next unused formula code under a Variant, as `${variantCode}.${NN}`
 * (§2.1) — computed server-side against every existing formula, not against a
 * client-side snapshot.
 *
 * A pure read that reserves nothing, so `createFormula` re-validates and may
 * still reject the code with 409.
 *
 * Returns `""` for EVERY failure, and never throws. The suggestion is a
 * convenience on a field the user may type themselves, so no failure mode here
 * should block creation or raise an alarm: a 404 means the variant is unknown,
 * and any other error is a transient read the caller can simply do without. The
 * interceptor's toast is suppressed for the same reason — an un-actionable
 * "couldn't suggest a code" is noise while the field still works.
 */
export async function suggestFormulaCode(variantId: string): Promise<string> {
  try {
    const response = await apiClient.get<{ code: string }>("/v1/formulas/suggest-code", {
      params: { variantId },
      suppressToast: true,
    })
    return response.data.code
  } catch {
    return ""
  }
}

/**
 * Whether a formula code is currently free, CASE-INSENSITIVELY — the same
 * comparison `POST /v1/formulas` makes, so a code this reports as taken would
 * genuinely be refused.
 *
 * A pure read that reserves nothing: an available answer is "free right now",
 * not "still free when you save". `createFormula` / `updateFormula` remain the
 * authority and may still return 409, which the forms map back onto the `code`
 * field.
 *
 * The interceptor's toast is suppressed because this fires as the user types: a
 * failing check would otherwise stack a toast per debounced keystroke. The
 * caller treats a rejection as "don't know" rather than "taken", so a check that
 * cannot run never blocks a legitimate code.
 */
export async function isFormulaCodeAvailable(code: string): Promise<boolean> {
  const response = await apiClient.get<{ code: string; available: boolean }>(
    "/v1/formulas/code-available",
    { params: { code }, suppressToast: true },
  )
  return response.data.available
}

/**
 * A single formula, or null when it does not exist. A missing formula is "not
 * found", not an error — the caller renders an empty state, never a toast.
 */
export async function getFormulaById(id: string): Promise<Formula | null> {
  try {
    const response = await apiClient.get<FormulaResponseDto>(`/v1/formulas/${id}`, {
      suppressToast: true,
    })
    return toFormula(response.data)
  } catch (err) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

/**
 * Creates a formula (§3.2). The backend owns status initialisation (always
 * DEVELOPMENT), the provenance derived from `sourceFormulaId`, and the "Formula
 * created" audit entry — none of them are sent from here. The acting user is
 * resolved from the JWT.
 *
 * `source` is mapped from the UI's kebab-case vocabulary to the backend's
 * `FormulaCreationSource` enum constants.
 *
 * **A 409 is reported as `duplicate-code`, not thrown.** Creation raises 409 for
 * exactly one rule — the code is already taken, case-insensitively — so the
 * attribution is unambiguous, unlike `updateFormula`'s three-way 409. The form
 * renders it on the `code` field, which is where the user can act on it.
 *
 * The interceptor's toast is suppressed because it cannot be scoped to a status
 * ahead of the response, and a 409 must not be reported twice. Every OTHER
 * failure is therefore toasted here explicitly before it is rethrown, so no
 * error goes silent.
 */
export async function createFormula(input: CreateFormulaInput): Promise<CreateFormulaResult> {
  try {
    const response = await apiClient.post<FormulaResponseDto>(
      "/v1/formulas",
      {
        variantId: input.variantId,
        code: input.code,
        externalCode: input.externalCode,
        name: input.name,
        industrialSiteId: input.industrialSiteId,
        formulatorId: input.formulatorId,
        versionReason: input.versionReason,
        source: CREATION_SOURCE_CODES[input.source],
        sourceFormulaId: input.sourceFormulaId,
      },
      { suppressToast: true },
    )
    return { outcome: "created", formula: toFormula(response.data) }
  } catch (err) {
    const status = (err as { status?: number })?.status
    const detail = (err as { problemDetail?: { detail?: string } })?.problemDetail?.detail
    if (status === 409) {
      return {
        outcome: "duplicate-code",
        message: detail ?? "This formula code is already in use",
      }
    }
    toast.error(detail ?? "Couldn't create the formula")
    throw err
  }
}

/** UI creation-source values mapped to the backend `FormulaCreationSource` enum. */
const CREATION_SOURCE_CODES: Record<CreateFormulaInput["source"], string> = {
  "blank": "BLANK",
  "duplicate-last": "DUPLICATE_LAST",
  "duplicate-other": "DUPLICATE_OTHER",
}

/**
 * Updates the eight §6.2-audited attributes. The backend writes one
 * "Formula attribute modified" entry per field that actually changed.
 *
 * §2.1's lock rule is enforced server-side: a change to `industrialSiteId` on a
 * composition-locked formula is refused with **409**, and nothing is written.
 * That 409 is mapped back to `{ outcome: "refused", field: "industrialSiteId" }`
 * so the caller can keep the dialog open and tell the user why, rather than
 * showing a generic error. The message is always the server's own
 * ProblemDetail `detail`, so it stays localized and stays true to whichever rule
 * actually fired.
 *
 * **How the 409 is attributed, and its known limit.** The endpoint raises 409 for
 * three distinct rules — the locked-site refusal, a duplicate formula code, and
 * turning `isPremix` off while daughters still consume the formula — and the
 * response carries no machine-readable discriminator between them (all three
 * share the same ProblemDetail `type` and `title`; only the localized `detail`
 * text differs, which is not safe to match on). This function therefore
 * attributes a 409 to the Industrial Site only when the request actually changed
 * that field, since the lock refusal cannot fire otherwise, and to `code`
 * otherwise. The `code` attribution is the backstop for the check→submit race:
 * `GET /v1/formulas/code-available` reserves nothing, so a code it reported free
 * can be taken before the save lands.
 *
 * The residual imprecision is real and deliberate, and now runs both ways: an
 * update that changes the site AND carries a duplicate code is reported against
 * the site field, and a 409 raised by the pre-mix-with-daughters rule is reported
 * against `code`. Because the message shown is always the server's own `detail`,
 * the user still reads the correct reason — only the field the message hangs
 * under can be off, and the whole update was rejected either way. A
 * discriminating error code would remove this; that is a backend change, not a
 * client one.
 */
export async function updateFormula(
  id: string,
  input: UpdateFormulaInput,
  currentIndustrialSiteId: string,
): Promise<UpdateFormulaResult> {
  const siteChanged = input.industrialSiteId !== currentIndustrialSiteId
  try {
    const response = await apiClient.put<FormulaResponseDto>(
      `/v1/formulas/${id}`,
      {
        code: input.code,
        externalCode: input.externalCode,
        name: input.name,
        industrialSiteId: input.industrialSiteId,
        formulatorId: input.formulatorId,
        versionReason: input.versionReason,
        notes: input.notes,
        isPremix: input.isPremix,
      },
      // Every 409 this endpoint raises is reported by the caller as a field-level
      // message on the open dialog, so the interceptor's generic toast would be a
      // duplicate. Suppression cannot be scoped to a status ahead of the
      // response, so every non-409 failure is toasted explicitly below instead.
      { suppressToast: true },
    )
    return { outcome: "updated", formula: toFormula(response.data) }
  } catch (err) {
    const status = (err as { status?: number })?.status
    const detail = (err as { problemDetail?: { detail?: string } })?.problemDetail?.detail
    if (status === 404) return { outcome: "not-found" }
    if (status === 409) {
      if (siteChanged) {
        return {
          outcome: "refused",
          field: "industrialSiteId",
          message:
            detail ??
            "The Industrial Site can only be changed while the composition is unlocked.",
        }
      }
      return {
        outcome: "refused",
        field: "code",
        message: detail ?? "This formula code is already in use",
      }
    }
    toast.error(detail ?? "Couldn't update the formula")
    throw err
  }
}

/**
 * Applies a status transition (§4.3). The backend owns the transition rules, the
 * auto-archive of the Variant's previously active formula, and both audit
 * entries; it rejects any transition it does not permit. The acting user is
 * resolved from the JWT.
 *
 * `to` is the target status CODE, which is the vocabulary the client already
 * renders.
 */
export async function changeFormulaStatus(
  id: string,
  to: FormulaStatus,
  reason: string | null,
): Promise<Formula | null> {
  try {
    const response = await apiClient.post<FormulaResponseDto>(`/v1/formulas/${id}/status`, {
      status: to,
      reason,
    })
    return toFormula(response.data)
  } catch (err) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

/**
 * Unlocks a locked composition (§4.4): reverts the status to Development and
 * records both a "Composition unlocked" entry (with the mandatory reason) and the
 * resulting status change. The acting user is resolved from the JWT.
 *
 * The server accepts this call only from a user with the `SYSTEM_ADMINISTRATOR`
 * role. Anyone else gets a 403: the `apiClient` interceptor shows it as an
 * "Access Denied" toast with the server's message, and the error is rethrown so
 * the unlock dialog stays open. `useUnlockFormulaPermission()` applies the same
 * role check to decide whether the button is shown. Temporary: this role check
 * will become an app-managed "Unlock a formula" permission, assignable to any
 * role from the admin console.
 */
export async function unlockFormulaComposition(
  id: string,
  reason: string,
): Promise<Formula | null> {
  try {
    const response = await apiClient.post<FormulaResponseDto>(`/v1/formulas/${id}/unlock`, {
      reason,
    })
    return toFormula(response.data)
  } catch (err) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

/**
 * One page of the formula's audit trail, most recent first (§6.3). Read-only.
 *
 * The trail is append-only and unbounded, so it is paginated server-side; the
 * History tab drives `page` / `size` from its own table controls.
 */
export async function listFormulaAuditEvents(
  formulaId: string,
  page = 0,
  size = 20,
): Promise<PaginatedResponse<FormulaAuditEvent>> {
  const response = await apiClient.get<PaginatedResponse<FormulaAuditEventResponseDto>>(
    `/v1/formulas/${formulaId}/audit-events`,
    { params: { page, size, sort: "eventDate,DESC" } },
  )
  return {
    content: response.data.content.map(toAuditEvent),
    page: response.data.page,
  }
}

/** Formulas that consume the given formula as a pre-mix ingredient (§4.5). */
export async function listDaughterFormulas(premixId: string): Promise<Formula[]> {
  const response = await apiClient.get<FormulaResponseDto[]>(`/v1/formulas/${premixId}/daughters`)
  return response.data.map(toFormula)
}

/**
 * The admin-managed formula statuses (§4.1), in workflow order. Backs the status
 * pill's label + colour, the list's status filter, and the §4.4 lock lookup for
 * a status other than the formula's own.
 *
 * The `/active` variant is used deliberately: an inactive status must not be
 * offered as a filter option. A formula still carrying a deactivated status
 * renders via `formulaStatusMeta`'s fallback rather than disappearing.
 */
export async function listFormulaStatuses(): Promise<FormulaStatusRef[]> {
  const response = await apiClient.get<FormulaStatusResponseDto[]>(
    "/v1/reference-data/formulation/formula-statuses/active",
  )
  return response.data.map(toStatusRef)
}

/**
 * Available manufacturing sites (§2.1 "Industrial Site"), served by the SHARED
 * sites reference endpoint — there is no separate formulation-site table, and
 * `SiteResponse` is a field-for-field match for `IndustrialSite`.
 */
export async function listIndustrialSites(): Promise<IndustrialSite[]> {
  const response = await apiClient.get<PaginatedResponse<SiteResponseDto>>(
    "/v1/reference-data/shared/sites",
    { params: { size: REFERENCE_PAGE_SIZE, sort: "name,ASC" } },
  )
  return response.data.content.map((s) => ({
    id: s.id,
    code: s.code,
    name: s.name,
    active: s.active,
  }))
}
