/**
 * Formulation API Layer
 *
 * This module handles all backend communication for Formulation entries.
 * Uses axios to call backend API directly.
 */

import apiClient from "@/shared/lib/api-client"
import type {
  FormulationResponse,
  CreateFormulationRequest,
  UpdateFormulationRequest,
  FormulationSearchCriteria,
} from "@/domains/formulation/types"
import type { PaginatedResponse } from "@/shared/types"

/**
 * Get Formulation entries with server-side pagination
 */
export async function getFormulationEntries(
  criteria?: FormulationSearchCriteria,
  page: number = 0,
  size: number = 20,
  sortField: string = "name",
  sortDirection: "asc" | "desc" = "asc"
): Promise<PaginatedResponse<FormulationResponse>> {
  const params: Record<string, string | number> = {
    page,
    size,
    sort: `${sortField},${sortDirection}`,
  }

  if (criteria?.searchTerm?.trim()) {
    params.text = criteria.searchTerm.trim()
    if (criteria?.textOperator) {
      params.textOperator = criteria.textOperator
    }
  }

  const response = await apiClient.get<PaginatedResponse<FormulationResponse>>(
    "/v1/formulations/search",
    { params }
  )
  return response.data
}

/**
 * Get Formulation entry by ID
 */
export async function getFormulationById(id: string): Promise<FormulationResponse> {
  const response = await apiClient.get<FormulationResponse>(`/v1/formulations/${id}`)
  return response.data
}

/**
 * Create new Formulation entry
 */
export async function createFormulation(data: CreateFormulationRequest): Promise<FormulationResponse> {
  const response = await apiClient.post<FormulationResponse>("/v1/formulations", data)
  return response.data
}

/**
 * Update existing Formulation entry
 */
export async function updateFormulation(
  id: string,
  data: UpdateFormulationRequest
): Promise<FormulationResponse> {
  const response = await apiClient.put<FormulationResponse>(`/v1/formulations/${id}`, data)
  return response.data
}

/**
 * Delete Formulation entry
 */
export async function deleteFormulation(id: string): Promise<void> {
  await apiClient.delete(`/v1/formulations/${id}`)
}
