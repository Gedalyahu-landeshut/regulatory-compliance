// src/domains/formulation/features/variants/api/variants.ts
//
// Every field this layer returns now comes from one request per call site.
// MP-610 flipped the Variant's own fields to the real backend (id, projectId,
// name, code, shade, description, texture, fragrance, audit fields); MP-631
// added `color`; MP-693 section E added the formula-derived pair
// `totalFormulas` / `latestFormula`, which `VariantResponse` computes at read
// time from the formula table. Both are read straight off the DTO — the
// client-side join that stood in for them (and with it the "count unknown"
// state it had to report) was deleted at that flip. MP-729 added
// `estCostPerKg` / `estCostCurrencyCode`, also computed by the server at read
// time.
//
// Still stubbed, with no server source: `batchCount` (lab-batch level) and
// `regAlertMarket`. `rejectedFormulas` and
// `formulatorId` were stubbed here too until MP-693 deleted both from `Variant`
// — every surface reading them was dead code (see the note in `types/index.ts`).
import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/shared/types"
import type {
  CreateVariantInput,
  UpdateVariantInput,
  Variant,
  VariantLatestFormula,
} from "../types"

/**
 * `LatestFormulaResponse` — the formula-derived half of `VariantResponse`,
 * computed at read time and backed by no column.
 *
 * `name` and `createdDate` are nullable on the wire: `name` is an optional
 * free-text formula name, and the audit columns are nullable by design (a row
 * written by a system operation carries no `createdDate`).
 */
interface LatestFormulaResponseDto {
  id: string
  code: string
  name: string | null
  /** Raw `formula_status.code` (e.g. "VALIDATED_ACTIVE") — carried verbatim for display. */
  status: string
  createdDate: string | null
}

interface VariantResponseDto {
  id: string
  projectId: string
  name: string
  code: string
  shade: string | null
  description: string | null
  texture: string | null
  fragrance: string | null
  color: string | null
  totalFormulas: number
  latestFormula: LatestFormulaResponseDto | null
  estCostPerKg: number | null
  estCostCurrencyCode: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string | null
  modifiedBy: string | null
}

/**
 * Maps the served `LatestFormulaResponse` onto the frontend
 * `VariantLatestFormula`, or `null` when the variant has no formula.
 *
 * Two normalisations, both the repo's standing DTO conventions: the audit field
 * `createdDate` is renamed to `createdAt` (as `formulas/api/formulas.ts#toFormula`
 * does), and nullable strings become `""` for "unset". `createdAt` is `""` only
 * for a formula row written by a system operation, which is why the one surface
 * that renders the date (`description/.../latest-formula-card.tsx`) checks for
 * it rather than formatting blindly.
 */
function toLatestFormula(dto: LatestFormulaResponseDto | null): VariantLatestFormula | null {
  if (!dto) return null
  return {
    id: dto.id,
    code: dto.code,
    name: dto.name ?? "",
    status: dto.status,
    createdAt: dto.createdDate ?? "",
  }
}

/**
 * Maps a real `VariantResponse` onto the frontend `Variant`, laying the
 * still-stubbed fields on top.
 *
 * `colourHex` (MP-631) is a REAL mapping, not a stub: backend `color` is
 * `string | null` (nullable hex, e.g. "#1a1a1a"); the frontend convention is
 * `""` = no colour, so `null` maps to `""` and any hex string passes through.
 */
function toVariant(dto: VariantResponseDto): Variant {
  return {
    id: dto.id,
    projectId: dto.projectId,
    code: dto.code,
    name: dto.name,
    description: dto.description ?? "",
    shade: dto.shade ?? "",
    colourHex: dto.color ?? "",
    texture: dto.texture ?? "",
    fragrance: dto.fragrance ?? "",
    // Formula-derived, computed by the server at read time (MP-693 section E).
    totalFormulas: dto.totalFormulas,
    latestFormula: toLatestFormula(dto.latestFormula),
    // Computed by the server at read time (MP-729).
    estCostPerKg: dto.estCostPerKg,
    estCostCurrencyCode: dto.estCostCurrencyCode,
    // Stubbed — no server source.
    batchCount: 0,
    regAlertMarket: null,
    createdAt: dto.createdDate,
    createdBy: dto.createdBy ?? "",
    updatedAt: dto.modifiedDate,
    updatedBy: dto.modifiedBy ?? "",
  }
}

export async function listVariants(): Promise<Variant[]> {
  const response = await apiClient.get<PaginatedResponse<VariantResponseDto>>(
    "/v1/variants/search",
    { params: { size: 500, sort: "createdDate,DESC" } },
  )
  return response.data.content.map(toVariant)
}

export async function listVariantsByProject(projectId: string): Promise<Variant[]> {
  const response = await apiClient.get<PaginatedResponse<VariantResponseDto>>(
    "/v1/variants/search",
    { params: { projectId, size: 500, sort: "createdDate,DESC" } },
  )
  return response.data.content.map(toVariant)
}

export async function getVariantById(id: string): Promise<Variant | null> {
  try {
    const response = await apiClient.get<VariantResponseDto>(`/v1/variants/${id}`, {
      suppressToast: true,
    })
    return toVariant(response.data)
  } catch (err) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

/**
 * The POST response is a `VariantResponse` like any other, so the
 * formula-derived pair comes off it unchanged — `0` / `null` for a variant that
 * was created a moment ago and provably has no formula yet.
 */
export async function createVariant(input: CreateVariantInput): Promise<Variant> {
  const response = await apiClient.post<VariantResponseDto>("/v1/variants", {
    projectId: input.projectId,
    name: input.name,
    code: input.code,
    shade: input.shade,
    description: input.description,
  })
  return toVariant(response.data)
}

/**
 * `UpdateVariantRequest.color` is `Optional<String>` server-side. An
 * **omitted** key leaves the stored colour untouched; an explicit empty
 * string `""` is a sentinel that **clears** it (`^$|^#[0-9A-Fa-f]{6}$`
 * validation, `VariantService#update` maps `""` -> `null`) — this is scoped
 * to `color` only, not a general convention on this DTO. `colourHex` is
 * always sent explicitly here (never omitted) so "Clear" round-trips
 * correctly: `""` clears, a hex string sets.
 *
 * The PUT response is a full `VariantResponse`, so the Variant a caller stores
 * in state (e.g. `useVariantDescription#save`) keeps its formula count and
 * latest formula across an attribute edit without a second request.
 */
export async function updateVariant(id: string, input: UpdateVariantInput): Promise<Variant | null> {
  const response = await apiClient.put<VariantResponseDto>(`/v1/variants/${id}`, {
    name: input.name,
    code: input.code,
    shade: input.shade,
    description: input.description,
    texture: input.texture,
    fragrance: input.fragrance,
    color: input.colourHex,
  })
  return toVariant(response.data)
}

/**
 * Delete. `VariantService#delete` counts the variant's formulas first and
 * refuses with a **409** (`ResourceInUseException`, message
 * `exception.variant.in.use`) while any remain, keeping the
 * `fk_formula_variant ... ON DELETE RESTRICT` constraint only as the backstop
 * for the check-then-act race. So the server-side refusal is precise and
 * carries an actionable `detail`.
 *
 * `delete-variant-dialog.tsx`'s client-side `variant.totalFormulas > 0` check
 * still runs — it turns a round trip into an immediate, non-destructive
 * explanation — and that count is the server's exact, per-variant one, with no
 * page that can truncate it, so the guard has no "could not check" case to
 * fence off. It is now a UX shortcut in front of a real backend rule, not the
 * only thing enforcing it.
 *
 * Nothing is caught here: a refusal propagates as `apiClient`'s `ApiError`
 * (RFC 9457 ProblemDetail, already toasted by the interceptor), and callers
 * should surface `problemDetail?.detail` rather than `Error.message`.
 */
export async function deleteVariant(id: string): Promise<void> {
  await apiClient.delete(`/v1/variants/${id}`)
}
