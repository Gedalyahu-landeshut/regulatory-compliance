/**
 * useDocuments Hook
 *
 * Manages document data and operations for a substance.
 * Handles pagination, loading, error states, and CRUD operations.
 * Optimistically updates local state for better UX.
 */
"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getDocuments,
  createDocument,
  updateDocument,
  deleteDocument,
  type SubstanceDocument,
  type CreateDocumentRequest,
  type UpdateDocumentRequest,
} from "../../api/documents"

export function useDocuments(substanceId: string) {
  const [documents, setDocuments] = useState<SubstanceDocument[]>([])
  const [count, setCount] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [page, setPage] = useState(0)
  const [pageSize, setPageSize] = useState(20)

  const fetchDocuments = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const response = await getDocuments(substanceId, page, pageSize)
      // PaginatedResponse structure: content[], page: { totalElements, totalPages, etc. }
      setDocuments(response.content || [])
      setCount(response.page?.totalElements || 0)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch documents"))
      setDocuments([])
      setCount(0)
    } finally {
      setLoading(false)
    }
  }, [substanceId, page, pageSize])

  useEffect(() => {
    fetchDocuments()
  }, [fetchDocuments])

  const create = useCallback(
    async (data: CreateDocumentRequest, file?: File) => {
      const result = await createDocument(substanceId, data, file)
      // Optimistically add to list at the top (newer documents first)
      setDocuments((prev) => [result, ...prev])
      setCount((prev) => prev + 1)
      return result
    },
    [substanceId]
  )

  const update = useCallback(
    async (documentId: string, data: UpdateDocumentRequest) => {
      const result = await updateDocument(substanceId, documentId, data)
      // Optimistically update in list
      setDocuments((prev) =>
        prev.map((d) => (d.id === documentId ? result : d))
      )
      return result
    },
    [substanceId]
  )

  const remove = useCallback(
    async (documentId: string) => {
      await deleteDocument(substanceId, documentId)
      // Optimistically remove from list
      setDocuments((prev) => prev.filter((d) => d.id !== documentId))
      setCount((prev) => prev - 1)
    },
    [substanceId]
  )

  return {
    // Data
    documents,
    count,
    loading,
    error,

    // Pagination
    page,
    setPage,
    pageSize,
    setPageSize,

    // CRUD operations
    create,
    update,
    remove,
    refetch: fetchDocuments,
  }
}
