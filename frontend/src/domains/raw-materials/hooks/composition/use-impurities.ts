"use client"

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"
import {
  getAllImpurities,
  searchImpurities,
  type ImpurityResponse,
} from "@/domains/raw-materials/api/impurities"

// ============================================================================
// Types
// ============================================================================

export interface UseImpuritiesReturn {
  // State - Global impurities reference data
  impurities: ImpurityResponse[]
  loading: boolean
  error: Error | null
  searchText: string
  setSearchText: (text: string) => void

  // Operations
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Hook to load and manage global impurities list for selection dialog
 * Loads all impurities from /v1/impurities and provides search
 *
 * @returns State and operations for impurities
 */
export function useImpurities(): UseImpuritiesReturn {
  const [impurities, setImpurities] = useState<ImpurityResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [searchText, setSearchText] = useState("")

  // Fetch all impurities on mount
  const fetchImpurities = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const response = await getAllImpurities(0, 1000) // Load all
      setImpurities(response.content)
    } catch (err: any) {
      const error = new Error(err?.message || "Failed to load impurities")
      setError(error)
      toast.error(`Error loading impurities: ${error.message}`)
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial fetch
  useEffect(() => {
    fetchImpurities()
  }, [fetchImpurities])

  return {
    impurities,
    loading,
    error,
    searchText,
    setSearchText,
    refetch: fetchImpurities,
  }
}
