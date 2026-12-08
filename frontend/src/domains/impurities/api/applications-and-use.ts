/**
 * Applications and Use API Layer
 *
 * This module handles all backend communication for Substance Applications and Use reference data.
 * Communicates with Spring Boot backend using REST API.
 *
 * Backend Endpoints:
 * - GET /v1/reference-data/substances/applications-and-uses - List all applications and uses
 * - GET /v1/reference-data/substances/applications-and-uses/{id} - Get single application
 * - POST /v1/reference-data/substances/applications-and-uses - Create new application
 * - PUT /v1/reference-data/substances/applications-and-uses/{id} - Update application
 * - DELETE /v1/reference-data/substances/applications-and-uses/{id} - Delete application
 */

import apiClient from "@/shared/lib/api-client"
import type { SubstanceApplicationAndUse } from "@/domains/impurities/types"

/**
 * Get all substance applications and uses
 * Can optionally filter by search term or category
 */
export async function getApplicationsAndUse(
  search?: string,
  category?: "PRODUCT_FORM" | "TARGET_AREA" | "AGE_GROUP" | "OTHER"
): Promise<SubstanceApplicationAndUse[]> {
  const params: Record<string, string> = {}
  if (search) params.search = search
  if (category) params.category = category

  const response = await apiClient.get<SubstanceApplicationAndUse[]>(
    "/v1/reference-data/substances/applications-and-uses",
    { params }
  )

  return response.data
}

/**
 * Get application and use by ID
 */
export async function getApplicationAndUseById(
  id: string
): Promise<SubstanceApplicationAndUse> {
  const response = await apiClient.get<SubstanceApplicationAndUse>(
    `/v1/reference-data/substances/applications-and-uses/${id}`
  )
  return response.data
}

/**
 * Get application and use by name
 */
export async function getApplicationAndUseByName(
  name: string
): Promise<SubstanceApplicationAndUse> {
  const response = await apiClient.get<SubstanceApplicationAndUse>(
    `/v1/reference-data/substances/applications-and-uses/name/${encodeURIComponent(name)}`
  )
  return response.data
}

export interface CreateApplicationAndUseRequest {
  name: string
  category: "PRODUCT_FORM" | "TARGET_AREA" | "AGE_GROUP" | "OTHER"
  description?: string | null
}

/**
 * Create a new application and use
 */
export async function createApplicationAndUse(
  data: CreateApplicationAndUseRequest
): Promise<SubstanceApplicationAndUse> {
  const response = await apiClient.post<SubstanceApplicationAndUse>(
    "/v1/reference-data/substances/applications-and-uses",
    data
  )
  return response.data
}
