import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import {
  getAlternativeSuppliers,
  createAlternativeSupplier,
  updateAlternativeSupplier,
  deleteAlternativeSupplier,
  type AlternativeSupplierResponse,
  type CreateAlternativeSupplierRequest,
  type UpdateAlternativeSupplierRequest,
} from "@/domains/raw-materials/api/alternative-suppliers"

// ============================================================================
// Types
// ============================================================================

export interface UseAlternativeSuppliersReturn {
  /** List of alternative suppliers */
  suppliers: AlternativeSupplierResponse[]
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
  /** Refetch suppliers from server */
  refetch: () => Promise<void>
  /** Create a new supplier */
  createSupplier: (data: CreateAlternativeSupplierRequest) => Promise<AlternativeSupplierResponse | null>
  /** Update a supplier */
  updateSupplier: (supplierId: string, data: UpdateAlternativeSupplierRequest) => Promise<AlternativeSupplierResponse | null>
  /** Delete a supplier */
  deleteSupplierById: (supplierId: string) => Promise<boolean>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useAlternativeSuppliers Hook
 *
 * Manages data fetching and CRUD operations for alternative suppliers.
 *
 * @param rawMaterialId - The raw material ID
 * @param pageSize - Number of items per page (default: 10)
 * @returns Alternative suppliers state and operations
 */
export function useAlternativeSuppliers(
  rawMaterialId: string,
  pageSize: number = 10
): UseAlternativeSuppliersReturn {
  const [suppliers, setSuppliers] = useState<AlternativeSupplierResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentPage, setCurrentPage] = useState(0)

  // Fetch suppliers from server
  const fetchSuppliers = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getAlternativeSuppliers(rawMaterialId, currentPage, pageSize)
      setSuppliers(response.content)
      setTotalPages(response.totalPages)
      setTotalElements(response.totalElements)
    } catch (err: any) {
      // Handle 404 as empty list
      if (err?.status === 404) {
        setSuppliers([])
        setTotalPages(0)
        setTotalElements(0)
        setError(null)
      } else {
        setError(err instanceof Error ? err : new Error("Failed to fetch suppliers"))
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, currentPage, pageSize])

  // Load suppliers on mount and when dependencies change
  useEffect(() => {
    fetchSuppliers()
  }, [fetchSuppliers])

  // Set page
  const setPage = useCallback((page: number) => {
    setCurrentPage(page)
  }, [])

  // Create supplier
  const createSupplier = useCallback(
    async (data: CreateAlternativeSupplierRequest): Promise<AlternativeSupplierResponse | null> => {
      try {
        const created = await createAlternativeSupplier(rawMaterialId, data)
        toast.success("Alternative supplier added successfully")
        // Refetch to get updated list
        await fetchSuppliers()
        return created
      } catch (err: any) {
        toast.error(err?.message || "Failed to add alternative supplier")
        return null
      }
    },
    [rawMaterialId, fetchSuppliers]
  )

  // Update supplier
  const updateSupplier = useCallback(
    async (
      supplierId: string,
      data: UpdateAlternativeSupplierRequest
    ): Promise<AlternativeSupplierResponse | null> => {
      try {
        const updated = await updateAlternativeSupplier(rawMaterialId, supplierId, data)
        toast.success("Alternative supplier updated successfully")
        // Update local state
        setSuppliers((prev) =>
          prev.map((s) => (s.id === supplierId ? updated : s))
        )
        return updated
      } catch (err: any) {
        toast.error(err?.message || "Failed to update alternative supplier")
        return null
      }
    },
    [rawMaterialId]
  )

  // Delete supplier
  const deleteSupplierById = useCallback(
    async (supplierId: string): Promise<boolean> => {
      try {
        await deleteAlternativeSupplier(rawMaterialId, supplierId)
        toast.success("Alternative supplier deleted successfully")
        // Update local state
        setSuppliers((prev) => prev.filter((s) => s.id !== supplierId))
        setTotalElements((prev) => prev - 1)
        return true
      } catch (err: any) {
        toast.error(err?.message || "Failed to delete alternative supplier")
        return false
      }
    },
    [rawMaterialId]
  )

  return {
    suppliers,
    loading,
    error,
    totalPages,
    totalElements,
    currentPage,
    setPage,
    refetch: fetchSuppliers,
    createSupplier,
    updateSupplier,
    deleteSupplierById,
  }
}
