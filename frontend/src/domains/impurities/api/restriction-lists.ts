/**
 * Restriction Lists API Layer
 *
 * This module handles all backend communication for Restriction Lists reference data.
 * Communicates with Spring Boot backend using REST API.
 *
 * Backend Endpoints:
 * - GET    /v1/reference-data/impurity/restriction-lists - List all restriction lists with pagination
 * - GET    /v1/reference-data/impurity/restriction-lists/{code} - Get single restriction list
 * - POST   /v1/reference-data/impurity/restriction-lists - Create new restriction list
 * - PUT    /v1/reference-data/impurity/restriction-lists/{code} - Update restriction list
 * - DELETE /v1/reference-data/impurity/restriction-lists/{code} - Delete restriction list
 */

import apiClient from "@/shared/lib/api-client"
import type { RestrictionList } from "@/domains/impurities/types"
import type { PaginatedResponse } from "@/shared/types"

/**
 * Get all restriction lists with pagination
 * Uses default pagination from backend (size=20, sorted by code)
 */
export async function getRestrictionLists(
  pageNumber: number = 0,
  pageSize: number = 100 // Large size to get all restriction lists for dropdowns
): Promise<PaginatedResponse<RestrictionList>> {
  const params = {
    page: pageNumber,
    size: pageSize,
  }

  const response = await apiClient.get<PaginatedResponse<RestrictionList>>(
    "/v1/reference-data/impurity/restriction-lists",
    { params }
  )

  return response.data
}

/**
 * Get restriction list by ID (UUID)
 */
export async function getRestrictionListById(
  id: string
): Promise<RestrictionList> {
  const response = await apiClient.get<RestrictionList>(
    `/v1/reference-data/impurity/restriction-lists/${id}`
  )
  return response.data
}

/**
 * Get restriction list by name
 */
export async function getRestrictionListByName(
  name: string
): Promise<RestrictionList> {
  const response = await apiClient.get<RestrictionList>(
    `/v1/reference-data/impurity/restriction-lists/name/${encodeURIComponent(name)}`
  )
  return response.data
}

export interface CreateRestrictionListRequest {
  name: string
  description?: string | null
}

/**
 * Create a new restriction list
 */
export async function createRestrictionList(
  data: CreateRestrictionListRequest
): Promise<RestrictionList> {
  const response = await apiClient.post<RestrictionList>(
    "/v1/reference-data/impurity/restriction-lists",
    data
  )
  return response.data
}
