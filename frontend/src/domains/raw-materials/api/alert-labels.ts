/**
 * Alert Labels API
 *
 * API functions for managing alert labels (reference data).
 * Alert labels are used to categorize warnings on raw materials.
 *
 * Base URL: /v1/reference-data/alert-labels
 */

import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Response DTO for an alert label
 */
export interface AlertLabelResponse {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate?: string
  createdBy: string
  modifiedBy?: string
}

/**
 * Request DTO for creating an alert label
 */
export interface CreateAlertLabelRequest {
  name: string
}

/**
 * Request DTO for updating an alert label
 */
export interface UpdateAlertLabelRequest {
  name?: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get all alert labels (paginated)
 * GET /v1/reference-data/alert-labels
 *
 * @param page - Page number (0-indexed)
 * @param size - Page size
 * @returns Paginated list of alert labels
 */
export async function getAlertLabels(
  page: number = 0,
  size: number = 100
): Promise<SpringPageResponse<AlertLabelResponse>> {
  const response = await apiClient.get<SpringPageResponse<AlertLabelResponse>>(
    `/v1/reference-data/alert-labels`,
    {
      params: { page, size, sort: "name,asc" },
      suppressToast: true,
    }
  )
  return response.data
}

/**
 * Get a single alert label by ID
 * GET /v1/reference-data/alert-labels/{id}
 *
 * @param id - The alert label ID
 * @returns The alert label
 */
export async function getAlertLabel(id: string): Promise<AlertLabelResponse> {
  const response = await apiClient.get<AlertLabelResponse>(
    `/v1/reference-data/alert-labels/${id}`
  )
  return response.data
}

/**
 * Create a new alert label
 * POST /v1/reference-data/alert-labels
 *
 * @param data - The create request
 * @returns The created alert label
 */
export async function createAlertLabel(
  data: CreateAlertLabelRequest
): Promise<AlertLabelResponse> {
  const response = await apiClient.post<AlertLabelResponse>(
    `/v1/reference-data/alert-labels`,
    data
  )
  return response.data
}

/**
 * Update an alert label
 * PUT /v1/reference-data/alert-labels/{id}
 *
 * @param id - The alert label ID
 * @param data - The update request
 * @returns The updated alert label
 */
export async function updateAlertLabel(
  id: string,
  data: UpdateAlertLabelRequest
): Promise<AlertLabelResponse> {
  const response = await apiClient.put<AlertLabelResponse>(
    `/v1/reference-data/alert-labels/${id}`,
    data
  )
  return response.data
}

/**
 * Delete an alert label
 * DELETE /v1/reference-data/alert-labels/{id}
 *
 * @param id - The alert label ID
 */
export async function deleteAlertLabel(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/alert-labels/${id}`)
}
