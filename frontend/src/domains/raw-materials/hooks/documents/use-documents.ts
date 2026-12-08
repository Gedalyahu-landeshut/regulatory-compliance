"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getDocuments,
  uploadDocument,
  updateDocument,
  deleteDocument,
  downloadDocument,
  getExpirationSummary,
  type RawMaterialDocument,
  type UploadDocumentRequest,
  type UpdateDocumentRequest,
  type ExpirationSummary,
} from "@/domains/raw-materials/api/documents"

// ============================================================================
// Types
// ============================================================================

interface UseDocumentsReturn {
  documents: RawMaterialDocument[]
  loading: boolean
  error: Error | null
  uploading: boolean
  refetch: () => Promise<void>
  upload: (file: File, metadata: UploadDocumentRequest) => Promise<RawMaterialDocument>
  update: (documentId: string, metadata: UpdateDocumentRequest) => Promise<void>
  remove: (documentId: string) => Promise<void>
  download: (documentId: string, fileName: string, returnBlob?: boolean) => Promise<Blob | void>
  expirationSummary: ExpirationSummary | null
  fetchExpirationSummary: () => Promise<void>
}

// ============================================================================
// Custom Hook - Following INCI Pattern
// ============================================================================

/**
 * Custom hook to manage raw material documents
 * Handles loading states, error states, and CRUD operations
 *
 * @param rawMaterialId - The ID of the raw material
 * @returns Object with documents data and operations
 */
export function useDocuments(rawMaterialId: string): UseDocumentsReturn {
  const [documents, setDocuments] = useState<RawMaterialDocument[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [uploading, setUploading] = useState(false)
  const [expirationSummary, setExpirationSummary] = useState<ExpirationSummary | null>(null)

  // Fetch documents from backend
  const fetchDocuments = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)

      // Fetch all documents for the raw material
      const docs = await getDocuments(rawMaterialId)
      setDocuments(docs)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setDocuments([])
        setError(null)
      } else {
        const errorMessage = err?.message || "Failed to fetch documents"
        setError(err instanceof Error ? err : new Error(errorMessage))
        setDocuments([])
        toast.error(errorMessage)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  // Fetch expiration summary
  const fetchExpirationSummary = useCallback(async () => {
    if (!rawMaterialId) return

    try {
      const summary = await getExpirationSummary(rawMaterialId)
      setExpirationSummary(summary)
    } catch (err: any) {
      console.error("Failed to fetch expiration summary:", err)
    }
  }, [rawMaterialId])

  // Upload a new document
  const upload = useCallback(async (
    file: File,
    metadata: UploadDocumentRequest
  ): Promise<RawMaterialDocument> => {
    try {
      setUploading(true)
      setError(null)

      const result = await uploadDocument(rawMaterialId, file, metadata)

      // Refetch documents list to show the new document
      await fetchDocuments()

      toast.success(`Document "${metadata.documentName}" uploaded successfully`)

      return result
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to upload document"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      throw err
    } finally {
      setUploading(false)
    }
  }, [rawMaterialId, fetchDocuments])

  // Update document metadata
  const update = useCallback(async (
    documentId: string,
    metadata: UpdateDocumentRequest
  ) => {
    try {
      setLoading(true)
      setError(null)

      await updateDocument(rawMaterialId, documentId, metadata)

      // Refetch documents to show updated data
      await fetchDocuments()

      toast.success("Document updated successfully")
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to update document"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      throw err
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, fetchDocuments])

  // Delete document
  const remove = useCallback(async (documentId: string) => {
    try {
      setLoading(true)
      setError(null)

      await deleteDocument(rawMaterialId, documentId)

      // Remove from local state immediately for better UX
      setDocuments(prev => prev.filter(doc => doc.id !== documentId))

      // Refetch to ensure consistency
      await fetchDocuments()

      toast.success("Document deleted successfully")
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to delete document"
      setError(err instanceof Error ? err : new Error(errorMessage))
      toast.error(errorMessage)
      // Refetch on error to restore correct state
      await fetchDocuments()
      throw err
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, fetchDocuments])

  // Download document
  const download = useCallback(async (
    documentId: string,
    fileName: string,
    returnBlob?: boolean
  ): Promise<Blob | void> => {
    try {
      const blob = await downloadDocument(rawMaterialId, documentId)

      // If returnBlob is true, just return the blob without downloading
      if (returnBlob) {
        return blob
      }

      // Create download link
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement("a")
      link.href = url
      link.download = fileName
      document.body.appendChild(link)
      link.click()

      // Cleanup
      setTimeout(() => {
        document.body.removeChild(link)
        window.URL.revokeObjectURL(url)
      }, 100)

      toast.success(`Downloaded "${fileName}"`)
    } catch (err: any) {
      const errorMessage = err?.response?.data?.detail || err?.message || "Failed to download document"
      toast.error(errorMessage)
      throw err
    }
  }, [rawMaterialId])

  // Initial fetch on mount or when rawMaterialId changes
  useEffect(() => {
    fetchDocuments()
    fetchExpirationSummary()
  }, [fetchDocuments, fetchExpirationSummary])

  return {
    documents,
    loading,
    error,
    uploading,
    refetch: fetchDocuments,
    upload,
    update,
    remove,
    download,
    expirationSummary,
    fetchExpirationSummary,
  }
}
