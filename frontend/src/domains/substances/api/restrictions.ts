/**
 * Restrictions API Functions
 *
 * Handles API calls for substance regulatory restrictions
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * Backend Implementation:
 * - GET /v1/substances/{substanceId}/restrictions - List with pagination
 * - POST /v1/substances/{substanceId}/restrictions - Create new restriction
 * - GET /v1/substances/{substanceId}/restrictions/{restrictionId} - Get single restriction
 * - PUT /v1/substances/{substanceId}/restrictions/{restrictionId} - Update restriction
 * - DELETE /v1/substances/{substanceId}/restrictions/{restrictionId} - Delete restriction
 * - POST /v1/substances/{substanceId}/restrictions/validate-duplicate - Validate duplicate
 * - POST /v1/substances/{substanceId}/restrictions/copy - Copy restrictions to other substances
 */

import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/domains/substances/types"

/**
 * Country response from backend
 */
export interface CountryResponse {
  id: string
  code: string
  name: string
}

/**
 * Application and Use response from backend
 */
export interface SubstanceApplicationAndUseResponse {
  id: string
  name: string
}

/**
 * Substance restriction response from backend
 * Represents a regulatory restriction on a substance
 */
export interface SubstanceRestrictionResponse {
  id: string
  substanceId: string
  substanceName: string
  country: CountryResponse
  substanceRestrictionType: string
  maximumPercentage: number | null
  applications: SubstanceApplicationAndUseResponse[]
  applicationAndUseNotes: string | null
  observations: string | null
  internalComment: string | null
  labelingRequirements: string | null
  regulatoryReference: string | null
  dateOfRevision: string | null
  source: string | null
  regulatoryCategory: string | null
  safetyConcern: string | null
  initialListingDate: string | null
  allowedUntil: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Create restriction request payload
 * Required fields: countryCode, substanceRestrictionType
 *
 * IMPORTANT: All date fields must be in ISO-8601 format: YYYY-MM-DD
 * Backend Type: java.time.LocalDate (no custom @JsonFormat)
 * Examples: "2025-11-12", "2025-01-01"
 *
 * @example
 * {
 *   countryCode: "US",
 *   substanceRestrictionType: "REGULATED",
 *   maximumPercentage: 10,
 *   applicationIds: ["id1", "id2"],
 *   dateOfRevision: "2025-11-12"  // ISO-8601 format required
 * }
 */
export interface CreateSubstanceRestrictionRequest {
  countryCode: string
  substanceRestrictionType: string
  maximumPercentage: number | null
  applicationIds: string[]
  applicationAndUseNotes: string | null
  observations: string | null
  internalComment: string | null
  labelingRequirements: string | null
  regulatoryReference: string | null
  /** ISO-8601 date format: YYYY-MM-DD (e.g., "2025-11-12") - maps to java.time.LocalDate */
  dateOfRevision?: string | null
  source: string | null
  regulatoryCategory: string | null
  safetyConcern: string | null
  /** ISO-8601 date format: YYYY-MM-DD (e.g., "2025-11-12") - maps to java.time.LocalDate */
  initialListingDate?: string | null
  /** ISO-8601 date format: YYYY-MM-DD (e.g., "2025-11-12") - maps to java.time.LocalDate */
  allowedUntil?: string | null
}

/**
 * Update restriction request payload (partial)
 */
export interface UpdateSubstanceRestrictionRequest extends Partial<CreateSubstanceRestrictionRequest> {}

/**
 * Validate duplicate response
 */
export interface ValidateDuplicateSubstanceRestrictionResponse {
  isDuplicate: boolean
  duplicateDetail?: string
}

/**
 * Copy restrictions request payload
 */
export interface CopySubstanceRestrictionsRequest {
  sourceRestrictionIds: string[]
  targetSubstanceIds: string[]
}

/**
 * Copy restrictions response
 */
export interface CopySubstanceRestrictionResponse {
  createdRestrictionIds: string[]
}

/**
 * Type alias for backward compatibility - RestrictionData is SubstanceRestrictionResponse
 */
export type RestrictionData = SubstanceRestrictionResponse

/**
 * Get all restrictions for a substance with pagination
 * Fetches from /v1/substances/{substanceId}/restrictions
 *
 * @param substanceId - UUID of the substance
 * @param page - Page number (0-indexed, default: 0)
 * @param size - Page size (default: 20)
 * @param country - Optional country code filter
 * @param substanceRestrictionType - Optional restriction type filter
 * @returns Paginated list of restrictions
 */
export async function getSubstanceRestrictions(
  substanceId: string,
  page: number = 0,
  size: number = 20,
  country?: string,
  substanceRestrictionType?: string
): Promise<SpringPageResponse<SubstanceRestrictionResponse>> {
  const params: Record<string, any> = {
    page,
    size,
    sort: "createdDate,desc",
  }

  if (country) params.country = country
  if (substanceRestrictionType) params.substanceRestrictionType = substanceRestrictionType

  const response = await apiClient.get(
    `/v1/substances/${substanceId}/restrictions`,
    { params }
  )

  return response.data
}

/**
 * Get a single restriction by ID
 * Fetches from /v1/substances/{substanceId}/restrictions/{restrictionId}
 *
 * @param substanceId - UUID of the substance
 * @param restrictionId - UUID of the restriction
 * @returns The restriction data
 */
export async function getSubstanceRestrictionById(
  substanceId: string,
  restrictionId: string
): Promise<SubstanceRestrictionResponse> {
  const response = await apiClient.get(
    `/v1/substances/${substanceId}/restrictions/${restrictionId}`
  )

  return response.data
}

/**
 * Create a new restriction for a substance
 * Posts to /v1/substances/{substanceId}/restrictions
 *
 * @param substanceId - UUID of the substance
 * @param data - Restriction creation request data (matches backend API exactly)
 * @returns The created restriction response
 */
export async function createSubstanceRestriction(
  substanceId: string,
  data: CreateSubstanceRestrictionRequest
): Promise<SubstanceRestrictionResponse> {
  const response = await apiClient.post(
    `/v1/substances/${substanceId}/restrictions`,
    data
  )

  return response.data
}

/**
 * Update an existing restriction
 * Puts to /v1/substances/{substanceId}/restrictions/{restrictionId}
 *
 * @param substanceId - UUID of the substance
 * @param restrictionId - UUID of the restriction
 * @param data - Restriction update request data (partial fields allowed, matches backend API exactly)
 * @returns The updated restriction response
 */
export async function updateSubstanceRestriction(
  substanceId: string,
  restrictionId: string,
  data: UpdateSubstanceRestrictionRequest
): Promise<SubstanceRestrictionResponse> {
  const response = await apiClient.put(
    `/v1/substances/${substanceId}/restrictions/${restrictionId}`,
    data
  )

  return response.data
}

/**
 * Delete a restriction
 * Deletes via /v1/substances/{substanceId}/restrictions/{restrictionId}
 *
 * @param substanceId - UUID of the substance
 * @param restrictionId - UUID of the restriction
 */
export async function deleteSubstanceRestriction(
  substanceId: string,
  restrictionId: string
): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/restrictions/${restrictionId}`)
}

/**
 * Validate if a restriction would be a duplicate
 * Posts to /v1/substances/{substanceId}/restrictions/validate-duplicate
 *
 * @param substanceId - UUID of the substance
 * @param data - Restriction data to validate (matches backend API exactly)
 * @returns Validation result indicating if it's a duplicate
 */
export async function validateDuplicateSubstanceRestriction(
  substanceId: string,
  data: CreateSubstanceRestrictionRequest
): Promise<ValidateDuplicateSubstanceRestrictionResponse> {
  const response = await apiClient.post(
    `/v1/substances/${substanceId}/restrictions/validate-duplicate`,
    data
  )

  return response.data
}

/**
 * Copy restrictions from source substance to multiple target substances
 * Posts to /v1/substances/{substanceId}/restrictions/copy
 *
 * @param substanceId - UUID of the source substance
 * @param data - Copy request with source restriction IDs and target substance IDs
 * @returns List of created restriction IDs
 */
export async function copySubstanceRestrictions(
  substanceId: string,
  data: CopySubstanceRestrictionsRequest
): Promise<CopySubstanceRestrictionResponse> {
  // Map field names if needed
  const payload = {
    sourceRestrictionIds: data.sourceRestrictionIds,
    targetSubstanceIds: data.targetSubstanceIds,
  }

  const response = await apiClient.post(
    `/v1/substances/${substanceId}/restrictions/copy`,
    payload
  )

  return response.data
}
