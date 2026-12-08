/**
 * Raw Material Note API
 *
 * API functions for managing notes associated with raw materials.
 * Each raw material can have one note (singleton pattern).
 *
 * Base URL: /v1/raw-materials/{rawMaterialId}/note
 */

import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Response DTO for a raw material note
 */
export interface RawMaterialNoteResponse {
  id: string
  rawMaterialId: string
  noteText: string
  createdDate: string
  modifiedDate?: string
  createdBy: string
  modifiedBy?: string
}

/**
 * Request DTO for creating a note
 */
export interface CreateNoteRequest {
  noteText: string
}

/**
 * Request DTO for updating a note
 */
export interface UpdateNoteRequest {
  noteText?: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Get the note for a raw material
 * GET /v1/raw-materials/{rawMaterialId}/note
 *
 * @param rawMaterialId - The raw material ID
 * @returns The note or null if not found
 */
export async function getNote(
  rawMaterialId: string
): Promise<RawMaterialNoteResponse | null> {
  try {
    const response = await apiClient.get<RawMaterialNoteResponse>(
      `/v1/raw-materials/${rawMaterialId}/note`,
      {
        suppressToast: true,
      }
    )
    return response.data
  } catch (error: unknown) {
    if ((error as { status?: number })?.status === 404) {
      return null
    }
    throw error
  }
}

/**
 * Create or update a note for a raw material (upsert)
 * POST /v1/raw-materials/{rawMaterialId}/note
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The create request
 * @returns The created/updated note
 */
export async function createNote(
  rawMaterialId: string,
  data: CreateNoteRequest
): Promise<RawMaterialNoteResponse> {
  const response = await apiClient.post<RawMaterialNoteResponse>(
    `/v1/raw-materials/${rawMaterialId}/note`,
    data
  )
  return response.data
}

/**
 * Update a note for a raw material
 * PUT /v1/raw-materials/{rawMaterialId}/note
 *
 * @param rawMaterialId - The raw material ID
 * @param data - The update request
 * @returns The updated note
 */
export async function updateNote(
  rawMaterialId: string,
  data: UpdateNoteRequest
): Promise<RawMaterialNoteResponse> {
  const response = await apiClient.put<RawMaterialNoteResponse>(
    `/v1/raw-materials/${rawMaterialId}/note`,
    data
  )
  return response.data
}

/**
 * Delete the note for a raw material
 * DELETE /v1/raw-materials/{rawMaterialId}/note
 *
 * @param rawMaterialId - The raw material ID
 */
export async function deleteNote(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/note`)
}
