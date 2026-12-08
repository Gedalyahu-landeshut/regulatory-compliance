import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types for Raw Material Internal Status
// ============================================================================

export interface RawMaterialInternalStatus {
  id: string // Association ID - use for DELETE/PUT
  rawmaterialId: string
  internalStatusId: string // Status reference ID - use in request body
  internalStatusCode: string
  internalStatusColor: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get the internal status for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @returns The raw material's internal status or null if not found
 */
export async function getRawMaterialInternalStatus(
  rawMaterialId: string
): Promise<RawMaterialInternalStatus | null> {
  try {
    const response = await apiClient.get<RawMaterialInternalStatus>(
      `/v1/raw-materials/${rawMaterialId}/internal-status`,
      {
        suppressToast: true, // Don't show toast for 404 - no status assigned yet
      }
    )
    return response.data
  } catch (error: any) {
    // Return null for 404, re-throw other errors
    if (error?.status === 404 || error?.response?.status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Assign an internal status to a raw material
 * @param rawMaterialId - The ID of the raw material
 * @param internalStatusId - The ID of the internal status to assign
 * @returns The created raw material internal status
 */
export async function createRawMaterialInternalStatus(
  rawMaterialId: string,
  internalStatusId: string
): Promise<RawMaterialInternalStatus> {
  const response = await apiClient.post<RawMaterialInternalStatus>(
    `/v1/raw-materials/${rawMaterialId}/internal-status`,
    {
      rawmaterialId: rawMaterialId,
      internalStatusId: internalStatusId,
    }
  )
  return response.data
}

/**
 * Delete the internal status for a raw material
 * @param rawMaterialId - The ID of the raw material
 * @param associationId - The ID of the internal status association (NOT the status ID)
 * @returns void
 */
export async function deleteRawMaterialInternalStatus(
  rawMaterialId: string,
  associationId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/internal-status/${associationId}`
  )
}
