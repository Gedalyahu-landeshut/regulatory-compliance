/**
 * Substance Documents API Functions
 *
 * Handles API calls for substance document management.
 * Uses authenticated apiClient that automatically injects Bearer token from session.
 * Backend endpoints under: /v1/substances/{substanceId}/documents
 */

import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/domains/substances/types"

export interface SubstanceDocument {
  id: string
  substanceId: string
  documentName: string
  comment: string | null
  fileName: string
  fileSize: number
  mimeType: string
  createdBy: string | null
  createdDate: string | null
  modifiedBy: string | null
  modifiedDate: string | null
}

export interface SubstanceDocumentResponse extends PaginatedResponse<SubstanceDocument> {}

export interface CreateDocumentRequest {
  documentName: string
  comment?: string
}

export interface UpdateDocumentRequest {
  documentName?: string
  comment?: string
}

/**
 * Get all documents for a substance (paginated)
 * Backend returns: Page<SubstanceDocument> with default sort by id DESC
 * Note: Uses @PageableDefault(size = 20, sort = "id", direction = DESC)
 */
export async function getDocuments(
  substanceId: string,
  page: number = 0,
  size: number = 20
): Promise<SubstanceDocumentResponse> {
  const response = await apiClient.get<SubstanceDocumentResponse>(
    `/v1/substances/${substanceId}/documents`,
    {
      params: {
        page,
        size,
      },
    }
  )
  return response.data
}

/**
 * Create a new document for a substance with file upload
 * Backend expects: multipart/form-data with all parameters as form fields
 *
 * @param substanceId - The substance to attach document to
 * @param data - Document metadata (documentName, comment)
 * @param file - The file to upload (required)
 */
export async function createDocument(
  substanceId: string,
  data: CreateDocumentRequest,
  file?: File
): Promise<SubstanceDocument> {
  // Validate file is provided
  if (!file) {
    throw new Error("File is required to create a document")
  }

  const formData = new FormData()

  // Append all form fields (documentName, comment, file)
  formData.append("documentName", data.documentName)

  if (data.comment) {
    formData.append("comment", data.comment)
  }

  formData.append("file", file)

  console.log("[createDocument] Sending multipart form data:", {
    documentName: data.documentName,
    comment: data.comment,
    fileName: file.name,
    fileSize: file.size,
  })

  // Use native fetch for file uploads to ensure proper FormData handling
  // The apiClient default "Content-Type: application/json" header interferes with FormData
  const { accessToken } = (await (await import("next-auth/react")).getSession()) || {}

  const response = await fetch(`/api/v1/substances/${substanceId}/documents`, {
    method: "POST",
    body: formData,
    headers: {
      ...(accessToken && { Authorization: `Bearer ${accessToken}` }),
    },
    // Don't set Content-Type header - let FormData handle it with proper boundary
  })

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: "Unknown error" }))
    throw new Error(error.detail || error.error || "Failed to create document")
  }

  const result = await response.json()
  return result
}

/**
 * Update an existing document metadata
 * Backend expects: JSON with documentName and/or comment
 */
export async function updateDocument(
  substanceId: string,
  documentId: string,
  data: UpdateDocumentRequest
): Promise<SubstanceDocument> {
  const response = await apiClient.put<SubstanceDocument>(
    `/v1/substances/${substanceId}/documents/${documentId}`,
    data
  )
  return response.data
}

/**
 * Delete a document
 */
export async function deleteDocument(
  substanceId: string,
  documentId: string
): Promise<void> {
  await apiClient.delete(`/v1/substances/${substanceId}/documents/${documentId}`)
}

/**
 * Download a document file
 * Returns the file as a blob for download
 */
export async function downloadDocument(
  substanceId: string,
  documentId: string
): Promise<Blob> {
  const response = await apiClient.get<Blob>(
    `/v1/substances/${substanceId}/documents/${documentId}/download`,
    {
      responseType: "blob",
    }
  )
  return response.data
}
