/**
 * useSuppliersReference Hook
 *
 * Fetches and caches supplier/company reference data.
 * Used for populating supplier dropdowns in forms.
 */

import { useState, useEffect, useCallback } from "react"
import { getSuppliers, type Company } from "@/domains/raw-materials/api/suppliers"

// ============================================================================
// Types
// ============================================================================

export interface UseSuppliersReferenceReturn {
  suppliers: Company[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

export function useSuppliersReference(): UseSuppliersReferenceReturn {
  const [suppliers, setSuppliers] = useState<Company[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchSuppliers = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const data = await getSuppliers()
      setSuppliers(data)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch suppliers")
      setError(error)
      console.error("Error fetching suppliers:", err)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchSuppliers()
  }, [fetchSuppliers])

  return {
    suppliers,
    loading,
    error,
    refetch: fetchSuppliers,
  }
}
