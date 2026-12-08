/**
 * Functions API Functions
 *
 * Handles API calls for substance functions data
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * ⚠️ TODO: BLOCKED - Backend API Issue
 *
 * The backend Substance entity does NOT currently have functions or functionsInventory fields.
 * The updateFunctions() function will fail with HTTP 400 error.
 *
 * Waiting for backend to implement one of:
 * 1. SubstanceFunctionAssignmentController at /v1/substances/{substanceId}/function-assignments (Recommended)
 * 2. Add functions and functionsInventory fields to Substance entity and UpdateSubstanceRequest
 *
 * See functions-card.tsx for more details.
 */

import apiClient from "@/shared/lib/api-client"
import type { AuditInfo } from "./substances"

export interface FunctionsData {
  functions: string[]
  functionsInventory: string[]
}

export interface FunctionsResponse {
  data: FunctionsData
  audit: AuditInfo
}

/**
 * Get functions data for a substance
 * Fetches from /v1/substances/{id} and extracts functions information
 *
 * ⚠️ Note: Backend currently does NOT return functions or functionsInventory fields
 */
export async function getFunctions(substanceId: string): Promise<FunctionsResponse> {
  const response = await apiClient.get(`/v1/substances/${substanceId}`)
  const substance = response.data

  return {
    data: {
      functions: substance.functions || [],
      functionsInventory: substance.functionsInventory || [],
    },
    audit: {
      updatedBy: substance.modifiedBy,
      updatedAt: substance.modifiedDate,
      createdBy: substance.createdBy,
      createdAt: substance.createdDate,
    },
  }
}

/**
 * Update functions data for a substance
 * Updates the substance with new functions via /v1/substances/{id}
 */
export async function updateFunctions(
  substanceId: string,
  data: Partial<FunctionsData>
): Promise<FunctionsResponse> {
  const response = await apiClient.put(`/v1/substances/${substanceId}`, data)
  const substance = response.data

  return {
    data: {
      functions: substance.functions || [],
      functionsInventory: substance.functionsInventory || [],
    },
    audit: {
      updatedBy: substance.modifiedBy,
      updatedAt: substance.modifiedDate,
      createdBy: substance.createdBy,
      createdAt: substance.createdDate,
    },
  }
}
