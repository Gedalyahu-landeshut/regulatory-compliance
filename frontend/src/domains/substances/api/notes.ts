/**
 * Regulatory Notes API
 *
 * Handles API calls for substance regulatory notes with pagination support
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * Backend Endpoints:
 * - GET /v1/substances/{substanceId}/notes - List notes with pagination
 * - POST /v1/substances/{substanceId}/notes - Create new note
 * - GET /v1/substances/{substanceId}/notes/{noteId} - Get single note
 * - PUT /v1/substances/{substanceId}/notes/{noteId} - Update note
 * - DELETE /v1/substances/{substanceId}/notes/{noteId} - Delete note
 */

import apiClient from "@/shared/lib/api-client"

/**
 * Regulatory note response
 */
export interface RegulatoryNoteResponse {
  id: string
  substanceId: string
  content: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Paginated notes response
 */
export interface NotesPageResponse {
  content: RegulatoryNoteResponse[]
  pageable: {
    pageNumber: number
    pageSize: number
  }
  totalElements: number
  totalPages: number
  last: boolean
  size: number
  number: number
  numberOfElements: number
  first: boolean
  empty: boolean
}

/**
 * Get notes for a substance with pagination
 * Fetches from /v1/substances/{substanceId}/notes
 *
 * @param substanceId - UUID of the substance
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 10)
 * @returns Paginated notes response
 */
export async function getNotes(
  substanceId: string,
  page: number = 0,
  size: number = 10
): Promise<NotesPageResponse> {
  const response = await apiClient.get(`/v1/substances/${substanceId}/notes`, {
    params: { page, size },
  })

  return response.data
}

/**
 * Create a new regulatory note
 * Creates note via POST to /v1/substances/{substanceId}/notes
 *
 * @param substanceId - UUID of the substance
 * @param content - Note content (HTML or plain text)
 * @returns The created note
 */
export async function createNote(substanceId: string, content: string): Promise<RegulatoryNoteResponse> {
  const response = await apiClient.post(`/v1/substances/${substanceId}/notes`, {
    content,
  })

  return response.data
}

/**
 * Get a single note by ID
 *
 * @param substanceId - UUID of the substance
 * @param noteId - UUID of the note
 * @returns The note
 */
export async function getNote(substanceId: string, noteId: string): Promise<RegulatoryNoteResponse> {
  const response = await apiClient.get(`/v1/substances/${substanceId}/notes/${noteId}`)

  return response.data
}

/**
 * Update a regulatory note
 *
 * @param substanceId - UUID of the substance
 * @param noteId - UUID of the note
 * @param content - Updated note content
 * @returns The updated note
 */
export async function updateNote(
  substanceId: string,
  noteId: string,
  content: string
): Promise<RegulatoryNoteResponse> {
  const response = await apiClient.put(`/v1/substances/${substanceId}/notes/${noteId}`, {
    content,
  })

  return response.data
}

/**
 * Delete a regulatory note
 *
 * @param substanceId - UUID of the substance
 * @param noteId - UUID of the note
 */
export async function deleteNote(substanceId: string, noteId: string): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/notes/${noteId}`)
}
