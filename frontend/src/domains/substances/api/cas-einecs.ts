/**
 * CAS/EINECS API Functions
 *
 * Handles API calls for CAS/EINECS identifier data using dedicated identifier endpoints.
 * Uses axios apiClient to call backend API directly (via /v1/substances/{id}/identifiers endpoints)
 *
 * Backend Endpoints:
 * - GET    /v1/substances/{substanceId}/identifiers       - Get all identifiers
 * - POST   /v1/substances/{substanceId}/identifiers       - Create new identifier
 * - PUT    /v1/substances/{substanceId}/identifiers/{id}  - Update specific identifier
 * - DELETE /v1/substances/{substanceId}/identifiers       - Delete all identifiers
 * - DELETE /v1/substances/{substanceId}/identifiers/{id}  - Delete specific identifier
 */

import apiClient from "@/shared/lib/api-client"

/**
 * Backend SubstanceIdentifierResponse DTO
 * Returned from dedicated identifier endpoints
 */
export interface BackendSubstanceIdentifier {
  id: string
  casNumbers: string[]
  einecsNumbers: string[]
  source?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Frontend CAS/EINECS Identifier
 * Represents a CAS or EINECS number pair for a substance
 */
export interface SubstanceIdentifier {
  id: string
  casNumbers: string[]
  einecsNumbers?: string[]
  source?: string
}

/**
 * Audit information from identifier response
 */
export interface AuditInfo {
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

/**
 * Create/Update identifier request structure for backend
 * Matches SubstanceIdentifierRequest with Set<String> for CAS/EINECS
 */
export interface CreateIdentifierRequest {
  casNumbers: string[]
  einecsNumbers: string[]
  source?: string
}

/**
 * CAS/EINECS data response structure
 */
export interface CasEinecsData {
  casEinecsPairs: SubstanceIdentifier[]
}

/**
 * Full CAS/EINECS API response
 */
export interface CasEinecsResponse {
  data: CasEinecsData
  audit: AuditInfo | null
}

/**
 * Get all CAS/EINECS identifiers for a substance
 * Fetches from /v1/substances/{substanceId}/identifiers
 *
 * @param substanceId - UUID of the substance
 * @returns Object containing identifiers array and audit info from latest identifier
 */
export async function getCasEinecs(substanceId: string): Promise<CasEinecsResponse> {
  const response = await apiClient.get<BackendSubstanceIdentifier[]>(
    `/v1/substances/${substanceId}/identifiers`
  )

  const identifiers = response.data || []

  // Map backend response to frontend format
  const casEinecsPairs: SubstanceIdentifier[] = identifiers.map((id) => ({
    id: id.id,
    casNumbers: id.casNumbers,
    einecsNumbers: id.einecsNumbers,
    source: id.source,
  }))

  // Get audit info from the most recently modified identifier
  const latestIdentifier = identifiers.length > 0 ? identifiers[0] : null
  const audit = latestIdentifier
    ? {
        createdAt: latestIdentifier.createdDate,
        createdBy: latestIdentifier.createdBy,
        updatedAt: latestIdentifier.modifiedDate,
        updatedBy: latestIdentifier.modifiedBy,
      }
    : null

  return {
    data: {
      casEinecsPairs,
    },
    audit,
  }
}

/**
 * Create a new identifier for a substance
 * POST /v1/substances/{substanceId}/identifiers
 *
 * @param substanceId - UUID of the substance
 * @param data - Identifier data with casNumbers, einecsNumbers, and optional source
 * @param suppressToast - Whether to suppress automatic error toast (default: false)
 * @returns Created identifier with audit info
 */
export async function createIdentifier(
  substanceId: string,
  data: CreateIdentifierRequest,
  suppressToast: boolean = false
): Promise<BackendSubstanceIdentifier> {
  const response = await apiClient.post<BackendSubstanceIdentifier>(
    `/v1/substances/${substanceId}/identifiers`,
    data,
    { suppressToast }
  )

  return response.data
}

/**
 * Update a specific identifier
 * PUT /v1/substances/{substanceId}/identifiers/{identifierId}
 *
 * @param substanceId - UUID of the substance
 * @param identifierId - UUID of the identifier to update
 * @param data - Updated identifier data
 * @param suppressToast - Whether to suppress automatic error toast (default: false)
 * @returns Updated identifier with audit info
 */
export async function updateIdentifier(
  substanceId: string,
  identifierId: string,
  data: CreateIdentifierRequest,
  suppressToast: boolean = false
): Promise<BackendSubstanceIdentifier> {
  const response = await apiClient.put<BackendSubstanceIdentifier>(
    `/v1/substances/${substanceId}/identifiers/${identifierId}`,
    data,
    { suppressToast }
  )

  return response.data
}

/**
 * Delete a specific identifier
 * DELETE /v1/substances/{substanceId}/identifiers/{identifierId}
 *
 * @param substanceId - UUID of the substance
 * @param identifierId - UUID of the identifier to delete
 */
export async function deleteIdentifier(substanceId: string, identifierId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/identifiers/${identifierId}`)
}

/**
 * Delete all identifiers for a substance
 * DELETE /v1/substances/{substanceId}/identifiers
 *
 * @param substanceId - UUID of the substance
 */
export async function deleteAllIdentifiers(substanceId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/identifiers`)
}

/**
 * Validation response from backend for CAS/EINECS numbers
 * Matches SubstanceIdentifierValidationResponse DTO from backend
 *
 * Backend handles all validation logic internally:
 * - Checks format against regex pattern
 * - Checks database existence (for legacy data support)
 * - Returns single 'valid' boolean as final verdict
 */
export interface SubstanceIdentifierValidationResponse {
  value: string // Normalized value (trimmed, uppercase)
  valid: boolean // Overall validation result (true if acceptable, false if rejected)
  message: string // Localized user-friendly message
}

/**
 * Validate CAS number format using backend API
 * Calls GET /v1/reference-data/shared/cas-numbers/validate?value={value}
 *
 * @param value - The CAS number to validate
 * @returns Validation response with format validity and message
 */
export async function validateCasNumber(
  value: string
): Promise<SubstanceIdentifierValidationResponse> {
  const response = await apiClient.get<SubstanceIdentifierValidationResponse>(
    `/v1/reference-data/shared/cas-numbers/validate`,
    {
      params: { value },  // axios handles encoding automatically
      suppressToast: true
    }
  )
  return response.data
}

/**
 * Validate EINECS number format using backend API
 * Calls GET /v1/reference-data/shared/einecs-numbers/validate?value={value}
 *
 * @param value - The EINECS number to validate
 * @returns Validation response with format validity and message
 */
export async function validateEinecsNumber(
  value: string
): Promise<SubstanceIdentifierValidationResponse> {
  const response = await apiClient.get<SubstanceIdentifierValidationResponse>(
    `/v1/reference-data/shared/einecs-numbers/validate`,
    {
      params: { value },  // axios handles encoding automatically
      suppressToast: true
    }
  )
  return response.data
}

/**
 * Update CAS/EINECS data for a substance (smart batch operation)
 *
 * Intelligently handles updates by:
 * 1. UPDATING existing identifiers (preserves audit trail)
 * 2. CREATING new identifier pairs (generates new audit trail)
 * 3. DELETING removed pairs (if any)
 *
 * This preserves the original createdDate and createdBy for edited identifiers,
 * while only creating new records for truly new identifier pairs.
 *
 * @param substanceId - UUID of the substance
 * @param pairs - Array of identifier pairs (with IDs from original fetch or new UUIDs)
 * @param originalIds - Set of original identifier IDs from the fetch (to detect new pairs)
 * @returns Object containing updated identifiers array and audit info
 *
 * @example
 * // User fetched one identifier with ID "abc-123" containing CAS "50-50-0"
 * // User edited it to add CAS "40-40-0" (same ID) + new EINECS pair
 * updateCasEinecs(substanceId, [
 *   { id: "abc-123", casNumbers: ["50-50-0", "40-40-0"], einecsNumbers: [...] }, // UPDATE
 *   { id: "xyz-789", casNumbers: ["60-60-0"], einecsNumbers: [...] }  // CREATE (new UUID)
 * ], new Set(["abc-123"]))
 */
export async function updateCasEinecs(
  substanceId: string,
  pairs: SubstanceIdentifier[],
  originalIds: Set<string> = new Set()
): Promise<CasEinecsResponse> {
  const updatedIdentifiers: BackendSubstanceIdentifier[] = []

  // Separate pairs into: existing (update), new (create), and removed (delete)
  const pairsToUpdate = pairs.filter((p) => originalIds.has(p.id))
  const pairsToCreate = pairs.filter((p) => !originalIds.has(p.id))
  const idsToDelete = Array.from(originalIds).filter((id) => !pairs.find((p) => p.id === id))

  // 1. UPDATE existing identifiers (preserves original audit trail)
  // Suppress automatic toast so we can handle errors with field-specific details
  for (const pair of pairsToUpdate) {
    const updated = await updateIdentifier(
      substanceId,
      pair.id,
      {
        casNumbers: pair.casNumbers || [],
        einecsNumbers: pair.einecsNumbers || [],
        source: pair.source,
      },
      true // suppressToast
    )
    updatedIdentifiers.push(updated)
  }

  // 2. CREATE new identifier pairs (only for truly new pairs)
  // Suppress automatic toast so we can handle errors with field-specific details
  for (const pair of pairsToCreate) {
    const created = await createIdentifier(
      substanceId,
      {
        casNumbers: pair.casNumbers || [],
        einecsNumbers: pair.einecsNumbers || [],
        source: pair.source,
      },
      true // suppressToast
    )
    updatedIdentifiers.push(created)
  }

  // 3. DELETE removed pairs (if user removed any existing identifiers)
  for (const id of idsToDelete) {
    await deleteIdentifier(substanceId, id)
  }

  // Map all results back to frontend format
  const casEinecsPairs: SubstanceIdentifier[] = updatedIdentifiers.map((id) => ({
    id: id.id,
    casNumbers: id.casNumbers,
    einecsNumbers: id.einecsNumbers,
    source: id.source,
  }))

  // Get audit from most recently modified identifier
  const latestIdentifier = updatedIdentifiers.length > 0 ? updatedIdentifiers[0] : null
  const audit = latestIdentifier
    ? {
        createdAt: latestIdentifier.createdDate,
        createdBy: latestIdentifier.createdBy,
        updatedAt: latestIdentifier.modifiedDate,
        updatedBy: latestIdentifier.modifiedBy,
      }
    : null

  return {
    data: {
      casEinecsPairs,
    },
    audit,
  }
}
