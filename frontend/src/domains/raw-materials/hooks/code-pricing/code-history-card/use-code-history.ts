/**
 * useCodeHistory Hook
 *
 * Manages code history data fetching for a raw material.
 * Code history is read-only - it tracks previous codes per site.
 */

import { useState, useEffect, useCallback } from "react"
import {
  getCodeHistory,
  type CodeHistoryResponse,
} from "@/domains/raw-materials/api/code-history"

// ============================================================================
// Types
// ============================================================================

export interface UseCodeHistoryReturn {
  records: CodeHistoryResponse[]
  loading: boolean
  error: Error | null
  totalPages: number
  totalElements: number
  currentPage: number
  setPage: (page: number) => void
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

export function useCodeHistory(rawMaterialId: string): UseCodeHistoryReturn {
  const [records, setRecords] = useState<CodeHistoryResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentPage, setCurrentPage] = useState(0)

  // Fetch records
  const fetchRecords = useCallback(async () => {
    if (!rawMaterialId) return

    setLoading(true)
    setError(null)

    try {
      const response = await getCodeHistory(rawMaterialId, currentPage, 10)
      setRecords(response.content)
      setTotalPages(response.totalPages)
      setTotalElements(response.totalElements)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch code history")
      setError(error)
      console.error("Error fetching code history:", err)
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, currentPage])

  // Initial fetch
  useEffect(() => {
    fetchRecords()
  }, [fetchRecords])

  // Set page
  const setPage = useCallback((page: number) => {
    setCurrentPage(page)
  }, [])

  return {
    records,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch: fetchRecords,
  }
}
