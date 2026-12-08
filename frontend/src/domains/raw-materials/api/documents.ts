import apiClient from "@/shared/lib/api-client"
import type {
  RawMaterialDocument,
  DocumentCore,
  DocumentType,
  Language,
} from "@/shared/types"
import { DocumentStatus } from "@/shared/types"

// Re-export types from shared for convenience
export type {
  RawMaterialDocument,
  DocumentCore,
  DocumentType,
  Language
} from "@/shared/types"

export { DocumentStatus } from "@/shared/types"

/**
 * Request for uploading a new document
 */
export interface UploadDocumentRequest {
  documentName: string
  documentTypeId: string
  languageCode: string
  documentDate?: string // YYYY-MM-DD
  documentExpirationDate?: string // YYYY-MM-DD
  documentRequestDate?: string // YYYY-MM-DD
  comment?: string
}

/**
 * Request for updating document metadata
 */
export interface UpdateDocumentRequest {
  documentName?: string | null
  documentTypeId?: string | null
  languageCode?: string | null
  documentDate?: string | null
  documentExpirationDate?: string | null
  documentRequestDate?: string | null
  comment?: string | null
}

/**
 * Search criteria for documents
 */
export interface DocumentSearchCriteria {
  documentTypeId?: string
  languageCode?: string
  status?: DocumentStatus
  expiringBefore?: string // YYYY-MM-DD
  expiringAfter?: string // YYYY-MM-DD
}

/**
 * Expiration summary response - matches backend ExpirationSummaryResponse
 */
export interface ExpirationSummary {
  totalDocuments: number
  expiredCount: number
  expiringSoonCount: number
  activeCount: number
  thresholdDays: number         // Days threshold for "expiring soon" (typically 30)
}

// Spring Page Response type
interface SpringPageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
  first: boolean
  last: boolean
}

// ============================================================================
// API Functions - Following INCI Pattern (Direct Backend Calls)
// ============================================================================

/**
 * Get all documents for a raw material with pagination
 * @param rawMaterialId - The raw material ID
 * @param page - Page number (0-indexed)
 * @param size - Page size (default: 20)
 * @param sort - Sort parameter (default: "createdDate,desc")
 * @returns Array of documents from Spring Page response
 */
export async function getDocuments(
  rawMaterialId: string,
  page?: number,
  size?: number,
  sort?: string
): Promise<RawMaterialDocument[]> {
  const params: any = {}
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size
  params.sort = sort || "createdDate,desc"

  const response = await apiClient.get<SpringPageResponse<RawMaterialDocument>>(
    `/v1/raw-materials/${rawMaterialId}/documents`,
    { params }
  )

  return response.data.content
}

/**
 * Get a single document by ID
 * @param rawMaterialId - The raw material ID
 * @param documentId - The document ID
 * @returns The document
 */
export async function getDocumentById(
  rawMaterialId: string,
  documentId: string
): Promise<RawMaterialDocument> {
  const response = await apiClient.get<RawMaterialDocument>(
    `/v1/raw-materials/${rawMaterialId}/documents/${documentId}`
  )
  return response.data
}

/**
 * Upload a new document for a raw material
 * @param rawMaterialId - The raw material ID
 * @param file - The file to upload
 * @param metadata - The document metadata
 * @returns The created document
 */
export async function uploadDocument(
  rawMaterialId: string,
  file: File,
  metadata: UploadDocumentRequest
): Promise<RawMaterialDocument> {
  const formData = new FormData()
  formData.append("file", file)
  formData.append("documentName", metadata.documentName)
  formData.append("documentTypeId", metadata.documentTypeId)
  formData.append("languageCode", metadata.languageCode)

  if (metadata.documentDate) {
    formData.append("documentDate", metadata.documentDate)
  }
  if (metadata.documentExpirationDate) {
    formData.append("documentExpirationDate", metadata.documentExpirationDate)
  }
  if (metadata.documentRequestDate) {
    formData.append("documentRequestDate", metadata.documentRequestDate)
  }
  if (metadata.comment) {
    formData.append("comment", metadata.comment)
  }

  const response = await apiClient.post<RawMaterialDocument>(
    `/v1/raw-materials/${rawMaterialId}/documents`,
    formData,
    {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    }
  )

  return response.data
}

/**
 * Update document metadata
 * @param rawMaterialId - The raw material ID
 * @param documentId - The document ID
 * @param metadata - The metadata to update
 * @returns The updated document
 */
export async function updateDocument(
  rawMaterialId: string,
  documentId: string,
  metadata: UpdateDocumentRequest
): Promise<RawMaterialDocument> {
  const response = await apiClient.put<RawMaterialDocument>(
    `/v1/raw-materials/${rawMaterialId}/documents/${documentId}`,
    metadata
  )
  return response.data
}

/**
 * Delete a document
 * @param rawMaterialId - The raw material ID
 * @param documentId - The document ID
 * @returns void
 */
export async function deleteDocument(
  rawMaterialId: string,
  documentId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/documents/${documentId}`)
}

/**
 * Download a document file
 * @param rawMaterialId - The raw material ID
 * @param documentId - The document ID
 * @returns Blob containing the file data
 */
export async function downloadDocument(
  rawMaterialId: string,
  documentId: string
): Promise<Blob> {
  const response = await apiClient.get(
    `/v1/raw-materials/${rawMaterialId}/documents/${documentId}/download`,
    { responseType: "blob" }
  )
  return response.data
}

/**
 * Search documents with criteria
 * @param rawMaterialId - The raw material ID (optional for global search)
 * @param criteria - Search criteria
 * @param page - Page number
 * @param size - Page size
 * @returns Page of documents matching criteria
 */
export async function searchDocuments(
  rawMaterialId: string,
  criteria: DocumentSearchCriteria,
  page?: number,
  size?: number
): Promise<RawMaterialDocument[]> {
  const params: any = { ...criteria }
  if (page !== undefined) params.page = page
  if (size !== undefined) params.size = size

  const response = await apiClient.get<SpringPageResponse<RawMaterialDocument>>(
    `/v1/raw-materials/${rawMaterialId}/documents/search`,
    { params }
  )

  return response.data.content
}

/**
 * Get expiration summary for documents
 * @param rawMaterialId - The raw material ID
 * @returns Expiration summary statistics
 */
export async function getExpirationSummary(
  rawMaterialId: string
): Promise<ExpirationSummary> {
  const response = await apiClient.get<ExpirationSummary>(
    `/v1/raw-materials/${rawMaterialId}/documents/expiration-summary`
  )
  return response.data
}
