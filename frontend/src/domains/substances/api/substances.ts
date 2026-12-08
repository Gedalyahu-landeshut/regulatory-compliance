/**
 * Substances API Layer
 *
 * This module handles all backend communication for substance entries.
 * Uses axios to call backend API directly (via apiClient).
 */

import apiClient from "@/shared/lib/api-client"
import type { Substance, SubstanceSearchRequest, SubstanceIdentifier } from "@/domains/substances/types"
import type { SortingState } from "@tanstack/react-table"

export interface SubstanceSearchCriteria {
  text?: string                 // Text search across euName, usName, CAS
  textOperator?: "STARTS_WITH" | "CONTAINS"  // Search operator mode (default: STARTS_WITH)
  classificationIds?: string[]  // Filter by classification UUIDs
  functionIds?: string[]        // Filter by function UUIDs
  familyIds?: string[]          // Filter by family UUIDs
  allergens26?: boolean         // Filter by allergen status
  sorting?: SortingState        // TanStack table sorting
  page?: number                 // Page number (0-indexed)
  size?: number                 // Page size
}

export interface CreateSubstanceRequest {
  euName: string           // Required: EU INCI
  usName: string           // Required: US INCI
  allergens26: boolean     // Required: Contains 26 allergens
  regulatoryNotes?: string // Optional: Regulatory notes
  identifiers?: SubstanceIdentifier[] // Optional: CAS/EINECS identifiers
}

export interface UpdateSubstanceRequest extends Partial<CreateSubstanceRequest> {}

// Backend paginated response type
export interface PaginatedResponse<T> {
  content: T[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

/**
 * Convert TanStack Table SortingState to backend sort parameters
 * Examples:
 *   [{ id: "inciEU", desc: false }] → { sort: ["inciEU,asc"] }
 *   [{ id: "inciEU", desc: true }] → { sort: ["inciEU,desc"] }
 */
function buildSortParams(sorting?: SortingState): Record<string, string[]> {
  if (!sorting || sorting.length === 0) {
    return {}
  }

  return {
    sort: sorting.map(sort => `${sort.id},${sort.desc ? 'desc' : 'asc'}`)
  }
}

/**
 * Get all substances with optional filtering and sorting
 * Uses POST /v1/substances/search with request body for filters
 * Pagination and sorting via query parameters
 * Returns full paginated response with metadata
 */
export async function getSubstances(criteria?: SubstanceSearchCriteria): Promise<PaginatedResponse<Substance>> {
  const sortParams = buildSortParams(criteria?.sorting)

  // Build query parameters for pagination and sorting
  const params: Record<string, any> = {
    page: criteria?.page ?? 0,
    size: criteria?.size ?? 20,
    ...sortParams
  }

  // Build request body with filters (matching backend SubstanceSearchRequest)
  const requestBody: SubstanceSearchRequest = {}

  if (criteria?.text?.trim()) {
    requestBody.text = criteria.text.trim()
    // Include text operator if provided (backend defaults to STARTS_WITH if not specified)
    if (criteria?.textOperator) {
      requestBody.textOperator = criteria.textOperator
    }
  }
  if (criteria?.classificationIds && criteria.classificationIds.length > 0) {
    requestBody.substanceClassIds = criteria.classificationIds
  }
  if (criteria?.functionIds && criteria.functionIds.length > 0) {
    requestBody.functionIds = criteria.functionIds
  }
  if (criteria?.familyIds && criteria.familyIds.length > 0) {
    requestBody.familyIds = criteria.familyIds
  }
  if (criteria?.allergens26 !== undefined) {
    requestBody.allergens26 = criteria.allergens26
  }

  // POST to search endpoint with request body
  const response = await apiClient.post<PaginatedResponse<Substance>>(
    "/v1/substances/search",
    requestBody,
    { params }
  )

  // Return full paginated response
  return response.data
}

/**
 * Get all allergen substances via dedicated backend endpoint
 * GET /v1/substances/allergens (default size 500, sorted by euName)
 */
export async function getAllergenSubstances(): Promise<PaginatedResponse<Substance>> {
  const response = await apiClient.get<PaginatedResponse<Substance>>(
    "/v1/substances/allergens"
  )
  return response.data
}

/**
 * Get substance by ID
 * Returns backend response directly with no field mapping
 */
export async function getSubstanceById(id: string): Promise<Substance> {
  const response = await apiClient.get<Substance>(`/v1/substances/${id}`)
  return response.data
}

/**
 * Create new substance
 */
export async function createSubstance(data: CreateSubstanceRequest): Promise<Substance> {
  const response = await apiClient.post<Substance>("/v1/substances", data)
  return response.data
}

/**
 * Update existing substance
 */
export async function updateSubstance(id: string, data: UpdateSubstanceRequest): Promise<Substance> {
  const response = await apiClient.put<Substance>(`/v1/substances/${id}`, data)
  return response.data
}

/**
 * Delete substance
 */
export async function deleteSubstance(id: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${id}`)
}

/**
 * IDENTIFICATION DATA TYPES AND FUNCTIONS
 * Wraps substance data to provide identification-specific interface
 */

export interface IdentificationData {
  euName: string
  usName: string
  technicalName?: string
  inciMixed?: string
  inciBrazil?: string
  inciChina?: string
  canadianTrivialName?: string
}

export interface AuditInfo {
  updatedBy: string
  updatedAt: string
  createdBy: string
  createdAt: string
}

export interface IdentificationResponse {
  data: IdentificationData
  audit: AuditInfo
  substanceId?: string
}

/**
 * Backend substance response type (matches actual backend response)
 */
interface BackendSubstanceResponse {
  id: string
  euName: string
  usName: string
  modifiedBy: string
  modifiedDate: string
  createdBy: string
  createdDate: string
  [key: string]: any // Allow other properties
}

/**
 * Get identification data for a substance
 * Extracts identification fields from substance response
 */
export async function getIdentification(id: string): Promise<IdentificationResponse> {
  // Fetch directly from API to get backend response format
  const response = await apiClient.get<BackendSubstanceResponse>(`/v1/substances/${id}`)
  const substance = response.data

  return {
    data: {
      euName: substance.euName,
      usName: substance.usName,
      technicalName: substance.technicalName,
      inciMixed: substance.inciMixed,
      inciBrazil: substance.inciBrazil,
      inciChina: substance.inciChina,
      canadianTrivialName: substance.canadianTrivialName,
    },
    audit: {
      updatedBy: substance.modifiedBy,
      updatedAt: substance.modifiedDate,
      createdBy: substance.createdBy,
      createdAt: substance.createdDate,
    }
  }
}

/**
 * Update or create identification data for a substance
 * Maps identification fields to substance request
 * Handles both new substances (creates) and existing substances (updates)
 */
export async function updateIdentification(
  id: string,
  data: Partial<IdentificationData>
): Promise<IdentificationResponse> {
  const isNewSubstance = id === "new"

  const request: CreateSubstanceRequest = {
    euName: data.euName || "",
    usName: data.usName || "",
    allergens26: false, // Default value for new substances
  }

  let updated: BackendSubstanceResponse

  if (isNewSubstance) {
    // Create new substance - fetch backend response directly
    const response = await apiClient.post<BackendSubstanceResponse>("/v1/substances", request)
    updated = response.data
  } else {
    // Update existing substance - fetch backend response directly
    const updateRequest: UpdateSubstanceRequest = {
      euName: data.euName,
      usName: data.usName,
    }
    const response = await apiClient.put<BackendSubstanceResponse>(`/v1/substances/${id}`, updateRequest)
    updated = response.data
  }

  return {
    data: {
      euName: updated.euName,
      usName: updated.usName,
      technicalName: updated.technicalName,
      inciMixed: updated.inciMixed,
      inciBrazil: updated.inciBrazil,
      inciChina: updated.inciChina,
      canadianTrivialName: updated.canadianTrivialName,
    },
    audit: {
      updatedBy: updated.modifiedBy,
      updatedAt: updated.modifiedDate,
      createdBy: updated.createdBy,
      createdAt: updated.createdDate,
    },
    substanceId: updated.id,
  }
}
