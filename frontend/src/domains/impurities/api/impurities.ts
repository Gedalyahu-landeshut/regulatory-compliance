/**
 * Impurities API Layer
 *
 * This module handles all backend communication for Impurities entries.
 * Communicates with Spring Boot backend using REST API.
 *
 * Backend Endpoints:
 * - GET    /v1/impurities - List all impurities with pagination
 * - GET    /v1/impurities/search - Search impurities by text (name, casNumber, or comment)
 * - GET    /v1/impurities/{id} - Get single impurity
 * - POST   /v1/impurities - Create new impurity
 * - PUT    /v1/impurities/{id} - Update impurity
 * - DELETE /v1/impurities/{id} - Delete impurity
 */

import apiClient from "@/shared/lib/api-client"
import type { Impurity } from "@/domains/impurities/types"
import type { PaginatedResponse } from "@/shared/types"

export interface CreateImpurityRequest {
  name: string
  casNumbers?: string[]
  comment?: string | null
}

/**
 * Update impurity request - matches backend Optional<T> semantics
 * Only include fields that should be updated (undefined = don't update)
 */
export interface UpdateImpurityRequest {
  name?: string
  casNumbers?: string[]
  comment?: string | null
}

export interface ImpuritySearchCriteria {
  text?: string  // Generic search text for name, casNumber, or comment
  textOperator?: "STARTS_WITH" | "CONTAINS" // Text search operator mode
}

/**
 * Get all impurity entries with pagination and sorting
 * Uses default pagination from backend (size=20)
 */
export async function getImpurityEntries(
  criteria?: ImpuritySearchCriteria,
  pageNumber: number = 0,
  pageSize: number = 20,
  sort?: { field: string; direction: "asc" | "desc" }
): Promise<PaginatedResponse<Impurity>> {
  const params: Record<string, any> = {
    page: pageNumber,
    size: pageSize,
  }

  if (criteria?.text?.trim()) {
    params.text = criteria.text.trim()
    // Include text operator if provided (backend defaults to STARTS_WITH if not specified)
    if (criteria?.textOperator) {
      params.textOperator = criteria.textOperator
    }
  }

  // Add sorting parameters (Spring Data format: sort=field,direction)
  if (sort) {
    params.sort = `${sort.field},${sort.direction}`
  }

  // Use search endpoint if text is provided
  const hasSearchParams = params.text
  const endpoint = hasSearchParams ? "/v1/impurities/search" : "/v1/impurities"

  const response = await apiClient.get<PaginatedResponse<Impurity>>(endpoint, {
    params,
  })

  return response.data
}

/**
 * Get impurity entry by ID
 */
export async function getImpurityById(id: string): Promise<Impurity> {
  const response = await apiClient.get<Impurity>(`/v1/impurities/${id}`)
  return response.data
}

/**
 * Create new impurity entry
 */
export async function createImpurity(
  data: CreateImpurityRequest
): Promise<Impurity> {
  const response = await apiClient.post<Impurity>("/v1/impurities", data)
  return response.data
}

/**
 * Update existing impurity entry
 */
export async function updateImpurity(
  id: string,
  data: UpdateImpurityRequest
): Promise<Impurity> {
  const response = await apiClient.put<Impurity>(`/v1/impurities/${id}`, data)
  return response.data
}

/**
 * Delete impurity entry
 */
export async function deleteImpurity(id: string): Promise<void> {
  await apiClient.delete(`/v1/impurities/${id}`)
}
