/**
 * useWarnings Hook
 *
 * Manages raw material warnings data fetching and CRUD operations.
 */

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getWarnings,
  createWarning,
  updateWarning,
  deleteWarning,
  type RawMaterialWarningResponse,
  type CreateWarningRequest,
  type UpdateWarningRequest,
} from "@/domains/raw-materials/api/raw-material-warnings"

// ============================================================================
// Types
// ============================================================================

export interface UseWarningsReturn {
  /** List of warnings */
  warnings: RawMaterialWarningResponse[]
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Total pages for pagination */
  totalPages: number
  /** Total elements */
  totalElements: number
  /** Current page */
  currentPage: number
  /** Set current page */
  setPage: (page: number) => void
  /** Refetch warnings */
  refetch: () => Promise<void>
  /** Create a new warning */
  createWarningEntry: (data: CreateWarningRequest) => Promise<RawMaterialWarningResponse | null>
  /** Update a warning */
  updateWarningEntry: (warningId: string, data: UpdateWarningRequest) => Promise<RawMaterialWarningResponse | null>
  /** Delete a warning */
  deleteWarningEntry: (warningId: string) => Promise<boolean>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useWarnings Hook
 *
 * Manages data fetching and CRUD operations for raw material warnings.
 *
 * @param rawMaterialId - The raw material ID
 * @param pageSize - Number of items per page (default: 20)
 * @returns Warnings state and operations
 */
export function useWarnings(
  rawMaterialId: string,
  pageSize: number = 20
): UseWarningsReturn {
  const [warnings, setWarnings] = useState<RawMaterialWarningResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentPage, setCurrentPage] = useState(0)

  // Fetch warnings
  const fetchWarnings = useCallback(async () => {
    if (!rawMaterialId) {
      setWarnings([])
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getWarnings(rawMaterialId, currentPage, pageSize)
      setWarnings(response.content)
      setTotalPages(response.totalPages)
      setTotalElements(response.totalElements)
    } catch (err: unknown) {
      if ((err as { status?: number })?.status === 404) {
        setWarnings([])
        setTotalPages(0)
        setTotalElements(0)
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch alerts"))
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, currentPage, pageSize])

  useEffect(() => {
    fetchWarnings()
  }, [fetchWarnings])

  // Set page
  const setPage = useCallback((page: number) => {
    setCurrentPage(page)
  }, [])

  // Create warning
  const createWarningEntry = useCallback(
    async (data: CreateWarningRequest): Promise<RawMaterialWarningResponse | null> => {
      try {
        const created = await createWarning(rawMaterialId, data)
        toast.success("Alert added successfully")
        await fetchWarnings()
        return created
      } catch (error) {
        console.error("Error in createWarningEntry hook:", error)
        // Re-throw the error so calling code can handle it
        throw error
      }
    },
    [rawMaterialId, fetchWarnings]
  )

  // Update warning
  const updateWarningEntry = useCallback(
    async (
      warningId: string,
      data: UpdateWarningRequest
    ): Promise<RawMaterialWarningResponse | null> => {
      try {
        const updated = await updateWarning(rawMaterialId, warningId, data)
        toast.success("Alert updated successfully")
        setWarnings((prev) =>
          prev.map((w) => (w.id === warningId ? updated : w))
        )
        return updated
      } catch {
        return null
      }
    },
    [rawMaterialId]
  )

  // Delete warning
  const deleteWarningEntry = useCallback(
    async (warningId: string): Promise<boolean> => {
      try {
        await deleteWarning(rawMaterialId, warningId)
        toast.success("Alert removed successfully")
        setWarnings((prev) => prev.filter((w) => w.id !== warningId))
        setTotalElements((prev) => prev - 1)
        return true
      } catch {
        return false
      }
    },
    [rawMaterialId]
  )

  return {
    warnings,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch: fetchWarnings,
    createWarningEntry,
    updateWarningEntry,
    deleteWarningEntry,
  }
}
