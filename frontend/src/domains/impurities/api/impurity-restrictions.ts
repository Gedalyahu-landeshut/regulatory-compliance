/**
 * Impurity Restrictions API Layer
 *
 * This module handles all backend communication for Impurity Restrictions.
 * Communicates with Spring Boot backend using REST API.
 *
 * Backend Endpoints:
 * - GET    /v1/impurities/{impurityId}/restrictions - List restrictions for impurity
 * - GET    /v1/impurities/{impurityId}/restrictions/{id} - Get single restriction
 * - POST   /v1/impurities/{impurityId}/restrictions - Create new restriction
 * - PUT    /v1/impurities/{impurityId}/restrictions/{id} - Update restriction
 * - DELETE /v1/impurities/{impurityId}/restrictions/{id} - Delete restriction
 */

import apiClient from "@/shared/lib/api-client"
import type { ImpurityRestriction } from "@/domains/impurities/types"
import type { PaginatedResponse } from "@/shared/types"

export interface ConcentrationValue {
  value: number
  unit: "PPM" | "PPB" | "%"
}

// Backend uses "PERCENT" while frontend uses "%"
type BackendConcentrationUnit = "PPM" | "PPB" | "PERCENT"

/**
 * Transform frontend unit to backend unit
 */
function toBackendUnit(unit: "PPM" | "PPB" | "%"): BackendConcentrationUnit {
  return unit === "%" ? "PERCENT" : unit
}

/**
 * Transform backend unit to frontend unit
 */
function toFrontendUnit(unit: BackendConcentrationUnit): "PPM" | "PPB" | "%" {
  return unit === "PERCENT" ? "%" : unit
}

/**
 * Transform concentration value for backend
 */
function toBackendConcentration(
  concentration: ConcentrationValue | null | undefined
): { value: number; unit: BackendConcentrationUnit } | null {
  if (!concentration) return null
  return {
    value: Number(concentration.value),
    unit: toBackendUnit(concentration.unit)
  }
}

/**
 * Transform concentration value from backend
 */
function toFrontendConcentration(
  concentration: { value: number; unit: BackendConcentrationUnit } | null | undefined
): ConcentrationValue | null {
  if (!concentration) return null
  return {
    value: concentration.value,
    unit: toFrontendUnit(concentration.unit)
  }
}

export interface CreateImpurityRestrictionRequest {
  restrictionListId: string // UUID of the restriction list
  applicationsAndUsesIds?: string[]
  maxConcentration?: ConcentrationValue | null
  comment?: string | null
}

export interface UpdateImpurityRestrictionRequest {
  restrictionListId?: string // UUID of the restriction list
  applicationsAndUsesIds?: string[]
  maxConcentration?: ConcentrationValue | null
  comment?: string | null
}

/**
 * List all restrictions for an impurity with optional filters, sorting, and pagination
 */
export async function getImpurityRestrictions(
  impurityId: string,
  filters?: {
    restrictionListId?: string
    search?: string
  },
  sort?: { field: string; direction: "asc" | "desc" },
  page: number = 0,
  size: number = 20
): Promise<PaginatedResponse<ImpurityRestriction>> {
  const params: Record<string, any> = {
    page,
    size
  }

  if (filters?.restrictionListId) params.restrictionListId = filters.restrictionListId
  if (filters?.search) params.search = filters.search

  // Add sorting parameters (Spring Data format: sort=field,direction)
  if (sort) {
    params.sort = `${sort.field},${sort.direction}`
  }

  const response = await apiClient.get<PaginatedResponse<any>>(
    `/v1/impurities/${impurityId}/restrictions`,
    { params }
  )

  // Transform concentration units from "PERCENT" to "%" for all restrictions
  const transformedContent = response.data.content.map((restriction: any) => ({
    ...restriction,
    maxConcentration: toFrontendConcentration(restriction.maxConcentration)
  }))

  return {
    content: transformedContent,
    page: response.data.page
  }
}

/**
 * Get a specific restriction by ID
 */
export async function getImpurityRestrictionById(
  impurityId: string,
  restrictionId: string
): Promise<ImpurityRestriction> {
  const response = await apiClient.get<any>(
    `/v1/impurities/${impurityId}/restrictions/${restrictionId}`
  )

  // Transform concentration unit from "PERCENT" to "%"
  return {
    ...response.data,
    maxConcentration: toFrontendConcentration(response.data.maxConcentration)
  }
}

/**
 * Create new impurity restriction
 * Supports both simplified and advanced modes based on request fields
 */
export async function createImpurityRestriction(
  impurityId: string,
  data: CreateImpurityRestrictionRequest
): Promise<ImpurityRestriction> {
  // Transform concentration unit from "%" to "PERCENT" for backend
  const backendData = {
    ...data,
    maxConcentration: toBackendConcentration(data.maxConcentration)
  }

  const response = await apiClient.post<any>(
    `/v1/impurities/${impurityId}/restrictions`,
    backendData
  )

  // Transform response concentration unit from "PERCENT" to "%"
  return {
    ...response.data,
    maxConcentration: toFrontendConcentration(response.data.maxConcentration)
  }
}

/**
 * Update existing impurity restriction
 */
export async function updateImpurityRestriction(
  impurityId: string,
  restrictionId: string,
  data: UpdateImpurityRestrictionRequest
): Promise<ImpurityRestriction> {
  // Transform concentration unit from "%" to "PERCENT" for backend
  const backendData = {
    ...data,
    maxConcentration: toBackendConcentration(data.maxConcentration)
  }

  const response = await apiClient.put<any>(
    `/v1/impurities/${impurityId}/restrictions/${restrictionId}`,
    backendData
  )

  // Transform response concentration unit from "PERCENT" to "%"
  return {
    ...response.data,
    maxConcentration: toFrontendConcentration(response.data.maxConcentration)
  }
}

/**
 * Delete impurity restriction
 */
export async function deleteImpurityRestriction(
  impurityId: string,
  restrictionId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/impurities/${impurityId}/restrictions/${restrictionId}`
  )
}
