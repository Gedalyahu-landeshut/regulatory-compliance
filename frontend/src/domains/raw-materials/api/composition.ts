import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"
import type { SubstanceIdentifier } from "@/domains/substances/types"

// ============================================================================
// Types & Interfaces - Aligned with Backend DTOs
// ============================================================================

/**
 * Composition status enum matching backend CompositionStatus
 */
export type CompositionStatus = "DRAFT" | "ACTIVE" | "SUPERSEDED"

/**
 * Response DTO for a composition version
 * Matches CompositionResponse from backend
 */
export interface CompositionResponse {
  id: string
  rawMaterialId: string
  versionNumber: number
  effectiveDate: string // LocalDate format: YYYY-MM-DD
  versionComment: string
  status: CompositionStatus
  ingredients: IngredientCompositionResponse[]
  allergens: AllergenCompositionResponse[]
  allergenGroups: AllergenGroupConcentrationResponse[] // Aggregated from both tables by backend
  validationSummary: ValidationSummaryResponse
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Response DTO for an ingredient composition entry
 * Matches IngredientCompositionResponse from backend
 */
export interface IngredientCompositionResponse {
  id: string
  substanceId: string
  inciNameEu: string
  inciNameUs: string
  identifiers: SubstanceIdentifier[] // All identifiers from the substance
  selectedIdentifierId: string | null // User-selected identifier ID
  percentageUsed: number // BigDecimal with up to 6 decimals
  percentageMin?: number
  percentageMax?: number
  origins?: string
  reachRegistrationNumber?: string
  isAllergenSubstance: boolean // Flag indicating if substance has allergen classification
  includeInMainIngredients?: boolean // True if allergen substance explicitly included in main ingredients
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Response DTO for an allergen composition entry
 * Matches AllergenCompositionResponse from backend
 */
export interface AllergenCompositionResponse {
  id: string
  substanceId: string
  inciNameEu: string
  inciNameUs: string
  identifiers: SubstanceIdentifier[] // All identifiers from the substance
  selectedIdentifierId: string | null // User-selected identifier ID
  percentageUsed: number
  percentageMin?: number
  percentageMax?: number
  origins?: string
  reachRegistrationNumber?: string
  allergenGroupNames: string[] // e.g., "26 Allergens"
  includeInMainIngredients: boolean // Override flag to include in main table
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Validation summary for a composition
 */
export interface ValidationSummaryResponse {
  totalPercentage: number
  isValid: boolean
  warnings: string[]
  errors: string[]
}

/**
 * Response DTO for allergen group concentration summary
 * Matches AllergenGroupConcentrationResponse from backend
 *
 * Backend aggregates this from BOTH ingredient and allergen tables
 * based on substances that have allergen group assignments
 */
export interface AllergenGroupConcentrationResponse {
  name: string                    // e.g., "26 Allergens"
  totalConcentration: number      // sum of % from substances in this group
}

/**
 * Composition version history item
 * Matches CompositionVersionHistoryResponse from backend
 */
export interface CompositionVersionHistoryResponse {
  id: string
  versionNumber: number
  effectiveDate: string
  versionComment: string
  status: CompositionStatus
  ingredientCount: number
  allergenCount: number
  totalPercentage: number
  createdDate: string
  createdBy: string
}

/**
 * Request DTO for creating a new composition
 * Matches CreateCompositionRequest from backend
 */
export interface CreateCompositionRequest {
  versionComment: string // Mandatory comment explaining the change
}

/**
 * Request DTO for adding a substance to composition
 * Backend auto-routes to ingredient or allergen table based on substance flags
 * Matches AddSubstanceRequest from backend
 */
export interface AddSubstanceRequest {
  substanceId: string
  selectedIdentifierId?: string
  percentageUsed?: number
  percentageMin?: number
  percentageMax?: number
  origins?: string
  reachRegistrationNumber?: string
  includeInMainIngredients?: boolean // For allergens: override to include in main table
}

/**
 * Request DTO for updating an ingredient
 * Matches UpdateIngredientRequest from backend
 *
 * **The three percentages are a replacement, not a partial update (MP-731).** Server-side
 * `percentageUsed`, `percentageMin` and `percentageMax` are plain nullable `BigDecimal` components
 * that `IngredientCompositionMapper.updateEntity` assigns unconditionally: the value sent is the
 * value stored, and `null` — or an omitted key — sets the column to `NULL`. That is what makes
 * "clear a percentage" actually clear, and it is why all three are **required** here: a caller that
 * sends two of them silently wipes the third. Send the entry's current value for the ones you are
 * not changing.
 *
 * Every other field keeps the house partial-update contract (`Optional` server-side, applied
 * through `ifPresent`): omit it and the column is left unchanged.
 */
export interface UpdateIngredientRequest {
  selectedIdentifierId?: string
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageUsed: number | null
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageMin: number | null
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageMax: number | null
  origins?: string | null
  reachRegistrationNumber?: string | null
  includeInAllergens?: boolean
}

/**
 * Request DTO for updating an allergen
 * Matches UpdateAllergenRequest from backend
 *
 * **The three percentages are a replacement, not a partial update (MP-731).** Server-side
 * `percentageUsed`, `percentageMin` and `percentageMax` are plain nullable `BigDecimal` components
 * that `AllergenCompositionMapper.updateEntity` assigns unconditionally: the value sent is the
 * value stored, and `null` — or an omitted key — sets the column to `NULL`. That is what makes
 * "clear a percentage" actually clear, and it is why all three are **required** here: a caller that
 * sends two of them silently wipes the third. Send the entry's current value for the ones you are
 * not changing — including on the `includeInMainIngredients` move, which is otherwise a wipe.
 *
 * Every other field keeps the house partial-update contract (`Optional` server-side, applied
 * through `ifPresent`): omit it and the column is left unchanged.
 */
export interface UpdateAllergenRequest {
  selectedIdentifierId?: string
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageUsed: number | null
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageMin: number | null
  /** Replacement: the value stored. `null` clears the column. Always send it. */
  percentageMax: number | null
  origins?: string | null
  reachRegistrationNumber?: string | null
  includeInMainIngredients?: boolean // Toggle to switch between allergen and ingredient tables
}

// ============================================================================
// Composition Version Management API
// ============================================================================

/**
 * Creates a new composition for a raw material (initial version)
 * POST /v1/raw-materials/{rawMaterialId}/composition
 *
 * @param rawMaterialId - The ID of the raw material
 * @param data - Request with mandatory version comment
 * @returns The created composition (status: DRAFT)
 */
export async function createComposition(
  rawMaterialId: string,
  data: CreateCompositionRequest
): Promise<CompositionResponse> {
  const response = await apiClient.post<CompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition`,
    data
  )
  return response.data
}

/**
 * Gets the active composition for a raw material
 * GET /v1/raw-materials/{rawMaterialId}/composition/active
 *
 * @param rawMaterialId - The ID of the raw material
 * @returns The active composition, or 404 if none exists
 */
export async function getActiveComposition(
  rawMaterialId: string
): Promise<CompositionResponse> {
  const response = await apiClient.get<CompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/active`,
    { suppressToast: true } // Handle 404 gracefully in hook
  )
  return response.data
}

/**
 * Gets a specific composition version by ID
 * GET /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition version
 * @returns The specific composition version
 */
export async function getCompositionVersion(
  rawMaterialId: string,
  compositionId: string
): Promise<CompositionResponse> {
  const response = await apiClient.get<CompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}`
  )
  return response.data
}

/**
 * Gets the version history for a raw material's composition
 * GET /v1/raw-materials/{rawMaterialId}/composition/versions
 *
 * @param rawMaterialId - The ID of the raw material
 * @param page - Page number (0-based)
 * @param size - Page size (default: 20)
 * @returns Paginated list of composition versions
 */
export async function getCompositionVersionHistory(
  rawMaterialId: string,
  page: number = 0,
  size: number = 20
): Promise<SpringPageResponse<CompositionVersionHistoryResponse>> {
  const response = await apiClient.get<SpringPageResponse<CompositionVersionHistoryResponse>>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions`,
    {
      params: { page, size, sort: "versionNumber,desc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Creates a new version from an existing composition
 * POST /v1/raw-materials/{rawMaterialId}/composition/versions/{sourceCompositionId}/new
 *
 * This copies the source composition's entries to a new DRAFT version
 *
 * @param rawMaterialId - The ID of the raw material
 * @param sourceCompositionId - The ID of the source composition to copy from
 * @param data - Request with mandatory version comment
 * @returns The new composition version (status: DRAFT)
 */
export async function createNewVersionFromExisting(
  rawMaterialId: string,
  sourceCompositionId: string,
  data: CreateCompositionRequest
): Promise<CompositionResponse> {
  const response = await apiClient.post<CompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${sourceCompositionId}/new`,
    data
  )
  return response.data
}

/**
 * Activates a draft composition (DRAFT → ACTIVE)
 * PUT /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}/activate
 *
 * This sets the composition to ACTIVE and supersedes any previous active version
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition to activate
 * @returns The activated composition (status: ACTIVE)
 */
export async function activateComposition(
  rawMaterialId: string,
  compositionId: string
): Promise<CompositionResponse> {
  const response = await apiClient.put<CompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}/activate`
  )
  return response.data
}

/**
 * Deletes a draft composition
 * DELETE /v1/raw-materials/{rawMaterialId}/composition/versions/{compositionId}
 *
 * Only DRAFT compositions can be deleted
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition to delete
 */
export async function deleteComposition(
  rawMaterialId: string,
  compositionId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/composition/versions/${compositionId}`
  )
}

// ============================================================================
// Substance Management API (Ingredient & Allergen)
// ============================================================================

/**
 * Adds a substance to the composition
 * POST /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/substances
 *
 * Backend auto-routes the substance based on allergens26 flag:
 * - Non-allergen substances → ingredient table
 * - Allergen substances + includeInMainIngredients=true → ingredient table
 * - Allergen substances + includeInMainIngredients=false/null → allergen table
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @param data - Substance data to add
 * @returns The created entry (ingredient or allergen response)
 */
export async function addSubstance(
  rawMaterialId: string,
  compositionId: string,
  data: AddSubstanceRequest
): Promise<IngredientCompositionResponse | AllergenCompositionResponse> {
  const response = await apiClient.post<IngredientCompositionResponse | AllergenCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/substances`,
    data
  )
  return response.data
}

/**
 * Gets all ingredients in a composition
 * GET /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @returns List of ingredient entries
 */
export async function getIngredients(
  rawMaterialId: string,
  compositionId: string
): Promise<IngredientCompositionResponse[]> {
  const response = await apiClient.get<IngredientCompositionResponse[]>(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/ingredients`
  )
  return response.data
}

/**
 * Updates an ingredient entry
 * PUT /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients/{ingredientId}
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @param ingredientId - The ID of the ingredient to update
 * @param data - Fields to update
 * @returns The updated ingredient
 */
export async function updateIngredient(
  rawMaterialId: string,
  compositionId: string,
  ingredientId: string,
  data: UpdateIngredientRequest
): Promise<IngredientCompositionResponse> {
  const response = await apiClient.put<IngredientCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/ingredients/${ingredientId}`,
    data
  )
  return response.data
}

/**
 * Deletes an ingredient from the composition
 * DELETE /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/ingredients/{ingredientId}
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @param ingredientId - The ID of the ingredient to delete
 */
export async function deleteIngredient(
  rawMaterialId: string,
  compositionId: string,
  ingredientId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/ingredients/${ingredientId}`
  )
}

/**
 * Gets all allergens in a composition
 * GET /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @returns List of allergen entries
 */
export async function getAllergens(
  rawMaterialId: string,
  compositionId: string
): Promise<AllergenCompositionResponse[]> {
  const response = await apiClient.get<AllergenCompositionResponse[]>(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/allergens`
  )
  return response.data
}

/**
 * Updates an allergen entry
 * PUT /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens/{allergenId}
 *
 * Important: Setting includeInMainIngredients=true will move the substance
 * to the ingredient table on the next API call
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @param allergenId - The ID of the allergen to update
 * @param data - Fields to update
 * @returns The updated allergen
 */
export async function updateAllergen(
  rawMaterialId: string,
  compositionId: string,
  allergenId: string,
  data: UpdateAllergenRequest
): Promise<AllergenCompositionResponse> {
  const response = await apiClient.put<AllergenCompositionResponse>(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/allergens/${allergenId}`,
    data
  )
  return response.data
}

/**
 * Deletes an allergen from the composition
 * DELETE /v1/raw-materials/{rawMaterialId}/composition/{compositionId}/allergens/{allergenId}
 *
 * @param rawMaterialId - The ID of the raw material
 * @param compositionId - The ID of the composition
 * @param allergenId - The ID of the allergen to delete
 */
export async function deleteAllergen(
  rawMaterialId: string,
  compositionId: string,
  allergenId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/composition/${compositionId}/allergens/${allergenId}`
  )
}

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Type guard to check if a response is an allergen
 */
export function isAllergenResponse(
  response: IngredientCompositionResponse | AllergenCompositionResponse
): response is AllergenCompositionResponse {
  return "allergenGroupNames" in response
}

/**
 * Calculates total percentage from ingredients (excluding allergens unless overridden)
 */
export function calculateTotalPercentage(
  ingredients: IngredientCompositionResponse[]
): number {
  return ingredients.reduce((sum, ing) => sum + (ing.percentageUsed || 0), 0)
}

/**
 * Calculates allergen total percentage
 */
export function calculateAllergenTotalPercentage(
  allergens: AllergenCompositionResponse[]
): number {
  return allergens
    .filter(a => !a.includeInMainIngredients) // Only count allergens NOT in main table
    .reduce((sum, a) => sum + (a.percentageUsed || 0), 0)
}
