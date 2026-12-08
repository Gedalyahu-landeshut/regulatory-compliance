/**
 * useImpurityComposition Hook
 *
 * Manages impurity composition data fetching and CRUD operations
 * for a specific composition version.
 */

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getImpurityCompositions,
  createImpurityComposition,
  updateImpurityComposition,
  deleteImpurityComposition,
  type ImpurityCompositionResponse,
  type CreateImpurityCompositionRequest,
  type UpdateImpurityCompositionRequest,
} from "@/domains/raw-materials/api/impurity-composition"

// ============================================================================
// Types
// ============================================================================

export interface UseImpurityCompositionReturn {
  /** List of impurity composition entries */
  impurities: ImpurityCompositionResponse[]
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
  /** Refetch impurities from server */
  refetch: () => Promise<void>
  /** Create a new impurity entry */
  createImpurity: (data: CreateImpurityCompositionRequest) => Promise<ImpurityCompositionResponse | null>
  /** Update an impurity entry */
  updateImpurity: (id: string, data: UpdateImpurityCompositionRequest) => Promise<ImpurityCompositionResponse | null>
  /** Delete an impurity entry */
  deleteImpurityById: (id: string) => Promise<boolean>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useImpurityComposition Hook
 *
 * Manages data fetching and CRUD operations for impurity composition entries.
 *
 * @param rawMaterialId - The raw material ID
 * @param compositionId - The composition version ID (optional - won't fetch if null)
 * @param pageSize - Number of items per page (default: 10)
 * @returns Impurity composition state and operations
 */
export function useImpurityComposition(
  rawMaterialId: string,
  compositionId: string | null,
  pageSize: number = 10
): UseImpurityCompositionReturn {
  const [impurities, setImpurities] = useState<ImpurityCompositionResponse[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentPage, setCurrentPage] = useState(0)

  // Fetch impurities from server
  const fetchImpurities = useCallback(async () => {
    if (!rawMaterialId || !compositionId) {
      setImpurities([])
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getImpurityCompositions(rawMaterialId, compositionId, currentPage, pageSize)
      setImpurities(response.content)
      setTotalPages(response.totalPages)
      setTotalElements(response.totalElements)
    } catch (err: unknown) {
      // Handle 404 as empty list (composition may not have impurities yet)
      if ((err as { status?: number })?.status === 404) {
        setImpurities([])
        setTotalPages(0)
        setTotalElements(0)
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch impurities"))
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, compositionId, currentPage, pageSize])

  // Load impurities on mount and when dependencies change
  useEffect(() => {
    fetchImpurities()
  }, [fetchImpurities])

  // Reset page when compositionId changes
  useEffect(() => {
    setCurrentPage(0)
  }, [compositionId])

  // Set page
  const setPage = useCallback((page: number) => {
    setCurrentPage(page)
  }, [])

  // Create impurity
  const createImpurity = useCallback(
    async (data: CreateImpurityCompositionRequest): Promise<ImpurityCompositionResponse | null> => {
      if (!compositionId) return null

      try {
        const created = await createImpurityComposition(rawMaterialId, compositionId, data)
        toast.success("Impurity added successfully")
        await fetchImpurities()
        return created
      } catch (err: unknown) {
        // Error toast is handled by apiClient interceptor
        return null
      }
    },
    [rawMaterialId, compositionId, fetchImpurities]
  )

  // Update impurity
  const updateImpurity = useCallback(
    async (
      id: string,
      data: UpdateImpurityCompositionRequest
    ): Promise<ImpurityCompositionResponse | null> => {
      if (!compositionId) return null

      try {
        const updated = await updateImpurityComposition(rawMaterialId, compositionId, id, data)
        toast.success("Impurity updated successfully")
        // Update local state
        setImpurities((prev) =>
          prev.map((imp) => (imp.id === id ? updated : imp))
        )
        return updated
      } catch (err: unknown) {
        // Error toast is handled by apiClient interceptor
        return null
      }
    },
    [rawMaterialId, compositionId]
  )

  // Delete impurity
  const deleteImpurityById = useCallback(
    async (id: string): Promise<boolean> => {
      if (!compositionId) return false

      try {
        await deleteImpurityComposition(rawMaterialId, compositionId, id)
        toast.success("Impurity removed successfully")
        // Update local state
        setImpurities((prev) => prev.filter((imp) => imp.id !== id))
        setTotalElements((prev) => prev - 1)
        return true
      } catch (err: unknown) {
        // Error toast is handled by apiClient interceptor
        return false
      }
    },
    [rawMaterialId, compositionId]
  )

  return {
    impurities,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch: fetchImpurities,
    createImpurity,
    updateImpurity,
    deleteImpurityById,
  }
}
