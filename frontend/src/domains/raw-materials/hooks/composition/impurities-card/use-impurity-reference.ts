/**
 * useImpurityReference Hook
 *
 * Fetches and manages impurity reference data for dropdowns.
 * Supports search functionality.
 */

import { useState, useEffect, useCallback } from "react"
import {
  getAllImpurities,
  searchImpurities,
  type ImpurityResponse,
} from "@/domains/raw-materials/api/impurities"

// ============================================================================
// Types
// ============================================================================

export interface UseImpurityReferenceReturn {
  /** List of impurity reference entries */
  impurities: ImpurityResponse[]
  /** Whether data is loading */
  loading: boolean
  /** Error if any occurred */
  error: Error | null
  /** Current search text */
  searchText: string
  /** Set search text */
  setSearchText: (text: string) => void
  /** Refetch impurities */
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * useImpurityReference Hook
 *
 * Fetches impurity reference data for use in dropdowns/comboboxes.
 * Supports searching by name or CAS number.
 *
 * @returns Impurity reference state and search operations
 */
export function useImpurityReference(): UseImpurityReferenceReturn {
  const [impurities, setImpurities] = useState<ImpurityResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [searchText, setSearchText] = useState("")

  // Fetch impurities from server
  const fetchImpurities = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const response = searchText.trim()
        ? await searchImpurities(searchText.trim())
        : await getAllImpurities()

      setImpurities(response.content)
    } catch (err: unknown) {
      setError(err instanceof Error ? err : new Error("Failed to fetch impurities"))
    } finally {
      setLoading(false)
    }
  }, [searchText])

  // Debounced search effect
  useEffect(() => {
    const debounceTimeout = setTimeout(() => {
      fetchImpurities()
    }, 300)

    return () => clearTimeout(debounceTimeout)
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
