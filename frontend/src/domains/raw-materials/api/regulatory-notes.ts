import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Regulatory Notes entity for raw material
 * Stores regulatory notes/comments related to raw materials
 */
export interface RegulatoryNotes {
  id: string
  rawMaterialId: string
  notes: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request DTO for creating/updating regulatory notes
 */
export interface CreateOrUpdateRegulatoryNotesRequest {
  notes: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Fetch regulatory notes for a raw material
 * @param rawMaterialId - The raw material ID
 * @returns The regulatory notes or null if not found
 *
 * Note: Suppresses toast for 404 errors - hook handles gracefully
 */
export async function getRegulatoryNotes(rawMaterialId: string): Promise<RegulatoryNotes | null> {
  try {
    const response = await apiClient.get<RegulatoryNotes>(
      `/v1/raw-materials/${rawMaterialId}/regulatory-notes`,
      {
        suppressToast: true, // Don't show toast for 404 - hook handles gracefully
      }
    )
    return response.data
  } catch (error: any) {
    // Return null for 404, re-throw other errors
    if (error?.status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Create regulatory notes for a raw material
 * @param rawMaterialId - The raw material ID
 * @param data - The notes data
 * @returns The created regulatory notes
 */
export async function createRegulatoryNotes(
  rawMaterialId: string,
  data: CreateOrUpdateRegulatoryNotesRequest
): Promise<RegulatoryNotes> {
  const response = await apiClient.post<RegulatoryNotes>(
    `/v1/raw-materials/${rawMaterialId}/regulatory-notes`,
    {
      rawmaterialId: rawMaterialId,
      notes: data.notes,
    }
  )
  return response.data
}

/**
 * Update regulatory notes for a raw material
 * @param rawMaterialId - The raw material ID
 * @param notesId - The notes ID
 * @param data - The notes data to update
 * @returns The updated regulatory notes
 */
export async function updateRegulatoryNotes(
  rawMaterialId: string,
  notesId: string,
  data: CreateOrUpdateRegulatoryNotesRequest
): Promise<RegulatoryNotes> {
  const response = await apiClient.put<RegulatoryNotes>(
    `/v1/raw-materials/${rawMaterialId}/regulatory-notes/${notesId}`,
    data
  )
  return response.data
}

/**
 * Delete regulatory notes for a raw material
 * @param rawMaterialId - The raw material ID
 * @returns void
 */
export async function deleteRegulatoryNotes(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/regulatory-notes`)
}
