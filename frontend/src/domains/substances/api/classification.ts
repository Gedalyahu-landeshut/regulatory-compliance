/**
 * Substance Class API Functions
 *
 * Handles API calls for substance class data
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * Backend Implementation:
 * - GET /v1/reference-data/substance/class - List all available substance classes (reference data)
 * - GET /v1/substances/{substanceId}/class - Get substance's current class
 * - PUT /v1/substances/{substanceId}/class/{classId} - Assign class to substance
 * - DELETE /v1/substances/{substanceId}/class - Remove substance's class
 *
 * Note: One-to-One relationship - Each substance can have at most ONE class
 * Note: "substanceClass" is used to avoid TypeScript keyword conflict with "class"
 */

import apiClient from "@/shared/lib/api-client"

/**
 * Substance Class reference data (from /v1/reference-data/substance/class)
 * Note: Backend endpoint uses "class" but this represents substance class
 */
export interface SubstanceClass {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string | null
  createdBy: string
  modifiedBy: string | null
}

/**
 * Substance's current class assignment (response from GET /v1/substances/{substanceId}/class)
 * Matches backend SubstanceClassAssignmentResponse
 */
export interface SubstanceClassAssignmentResponse {
  substanceId: string
  substanceClassId: string
  substanceClass: SubstanceClass
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Get list of available substance classes (reference data)
 * Fetches from /v1/reference-data/substance/class with pagination
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 for all items)
 * @returns List of available substance classes
 */
export async function getAvailableSubstanceClasses(page: number = 0, size: number = 100) {
  const response = await apiClient.get("/v1/reference-data/substance/class", {
    params: { page, size, sort: "name,asc" },
  })

  // Backend returns paginated response with .content array
  return response.data.content as SubstanceClass[]
}

/**
 * Get substance's current class
 * Fetches from /v1/substances/{substanceId}/class
 *
 * @param substanceId - UUID of the substance
 * @returns Substance's current class or null if not set
 * @throws Error if substance not found or other errors
 *
 * Note: A 404 response is expected when no class is assigned to the substance.
 * We suppress the toast notification for this specific case.
 */
export async function getSubstanceClass(
  substanceId: string
): Promise<SubstanceClassAssignmentResponse | null> {
  const response = await apiClient.get(`/v1/substances/${substanceId}/class`, {
    // Suppress toast notification - caller will handle 404
    suppressToast: true,
  })
  return response.data
}

/**
 * Assign a class to a substance (also used for update since it's one-to-one)
 * Assigns a class via PUT with classId in path
 *
 * Note: If substance already has a class, it will be replaced (one-to-one)
 *
 * @param substanceId - UUID of the substance
 * @param substanceClassId - UUID of the substance class to assign
 * @returns The created/updated substance class assignment
 */
export async function assignSubstanceClass(
  substanceId: string,
  substanceClassId: string
): Promise<SubstanceClassAssignmentResponse> {
  const response = await apiClient.put(
    `/v1/substances/${substanceId}/class/${substanceClassId}`
  )

  return response.data
}

/**
 * Remove class from a substance
 * Deletes the substance-class association via DELETE
 *
 * @param substanceId - UUID of the substance
 */
export async function removeSubstanceClass(substanceId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/class`)
}

/**
 * Family reference data (from /v1/reference-data/substances/families)
 */
export interface SubstanceFamily {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string | null
  createdBy: string
  modifiedBy: string | null
}

/**
 * Substance's current family assignment (response from GET /v1/substances/{substanceId}/family)
 */
export interface SubstanceFamilyAssignmentResponse {
  id: string
  substanceId: string
  familyId: string
  substanceFamily: SubstanceFamily
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Get list of available families (reference data)
 * Fetches from /v1/reference-data/substance/family with pagination
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 for all items)
 * @returns List of available families
 */
export async function getAvailableFamilies(page: number = 0, size: number = 100) {
  const response = await apiClient.get("/v1/reference-data/substance/family", {
    params: { page, size, sort: "name,asc" },
  })

  // Backend returns paginated response with .content array
  return response.data.content as SubstanceFamily[]
}

/**
 * Update all family assignments for a substance (bulk upsert)
 * Replaces all existing family assignments with the provided list via PUT
 *
 * This endpoint follows a "replace all" pattern:
 * - Assigns new families from the list
 * - Removes any existing families not in the list
 * - If empty array provided, removes all assignments
 *
 * @param substanceId - UUID of the substance
 * @param familyIds - Array of family UUIDs to assign (empty array removes all)
 * @returns Array of created/updated family assignments
 */
export async function updateFamilyAssignments(
  substanceId: string,
  familyIds: string[]
): Promise<SubstanceFamilyAssignmentResponse[]> {
  const response = await apiClient.put(`/v1/substances/${substanceId}/family`, {
    familyIds,
  })

  return response.data
}

/**
 * Get all family assignments for a substance
 * Fetches from /v1/substances/{substanceId}/family
 *
 * @param substanceId - UUID of the substance
 * @returns Array of family assignments (empty array if none assigned)
 */
export async function getSubstanceFamilyAssignments(
  substanceId: string
): Promise<SubstanceFamilyAssignmentResponse[]> {
  const response = await apiClient.get(`/v1/substances/${substanceId}/family`, {
    suppressToast: true,
  })
  // If 404, return empty array (no assignments)
  return response.data || []
}

/**
 * Allergen group reference data (from /v1/reference-data/substances/allergen-groups)
 */
export interface AllergenGroup {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string | null
  createdBy: string
  modifiedBy: string | null
}

/**
 * Substance's allergen group assignment (response from /v1/substances/{substanceId}/allergen-group-assignments)
 */
export interface SubstanceAllergenGroupAssignmentResponse {
  id: string
  substanceId: string
  groupId: string
  allergenGroup: AllergenGroup
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Get list of available allergen groups (reference data)
 * Fetches from /v1/reference-data/substance/allergen-group with pagination
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 100 for all items)
 * @returns List of available allergen groups
 */
export async function getAvailableAllergenGroups(page: number = 0, size: number = 100) {
  const response = await apiClient.get("/v1/reference-data/substance/allergen-group", {
    params: { page, size, sort: "name,asc" },
  })

  // Backend returns paginated response with .content array
  return response.data.content as AllergenGroup[]
}

/**
 * Get allergen group assignment for a substance
 * Fetches from /v1/substances/{substanceId}/allergen-group
 *
 * @param substanceId - UUID of the substance
 * @returns Single allergen group assignment (as array for hook compatibility)
 * @throws Error if substance not found or other errors
 *
 * Note: A 404 response is expected when no allergen group is assigned to the substance.
 * We suppress the toast notification for this specific case.
 */
export async function getSubstanceAllergenGroups(
  substanceId: string
): Promise<SubstanceAllergenGroupAssignmentResponse[]> {
  const response = await apiClient.get(`/v1/substances/${substanceId}/allergen-group`, {
    // Suppress toast notification - caller will handle 404
    suppressToast: true,
  })

  // Backend returns single assignment or null - normalize to array for hook
  return response.data ? [response.data] : []
}

/**
 * Assign an allergen group to a substance
 * Assigns an allergen group via PUT with groupId in path
 *
 * Note: This is a 1-to-1 relationship (only one group can be assigned)
 *
 * @param substanceId - UUID of the substance
 * @param groupId - UUID of the allergen group to assign
 * @returns The created allergen group assignment
 */
export async function assignAllergenGroup(
  substanceId: string,
  groupId: string
): Promise<SubstanceAllergenGroupAssignmentResponse> {
  const response = await apiClient.put(
    `/v1/substances/${substanceId}/allergen-group/${groupId}`
  )

  return response.data
}

/**
 * Update allergen group for a substance
 * Replaces the current allergen group assignment with a new one via PUT
 *
 * @param substanceId - UUID of the substance
 * @param groupId - UUID of the new allergen group
 * @returns The updated allergen group assignment
 */
export async function updateAllergenGroup(
  substanceId: string,
  groupId: string
): Promise<SubstanceAllergenGroupAssignmentResponse> {
  const response = await apiClient.put(
    `/v1/substances/${substanceId}/allergen-group/${groupId}`
  )

  return response.data
}

/**
 * Remove allergen group assignment from a substance
 * Deletes the substance-allergen group association via DELETE
 *
 * @param substanceId - UUID of the substance
 */
export async function removeAllergenGroup(substanceId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/allergen-group`)
}
