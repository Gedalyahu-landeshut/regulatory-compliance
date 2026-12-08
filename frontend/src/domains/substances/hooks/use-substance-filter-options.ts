/**
 * useSubstanceFilterOptions Hook
 *
 * Fetches reference data needed for substance dashboard filters:
 * - Families (multi-select) - currently the only filter in use
 *
 * Note: Previously fetched classifications, functions, and allergen groups,
 * but these are not used in the current filter UI. Removed to optimize performance.
 */

"use client"

import { useState, useEffect } from "react"
import { getAvailableFamilies } from "../api/classification"

export interface FilterOption {
  id: string
  name: string
}

export interface SubstanceFilterOptions {
  families: FilterOption[]
}

export function useSubstanceFilterOptions() {
  // Initialize with empty array that won't change reference unless data is fetched
  const [options, setOptions] = useState<SubstanceFilterOptions>(() => ({
    families: [],
  }))
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  useEffect(() => {
    let isMounted = true

    const fetchFilterOptions = async () => {
      try {
        setLoading(true)
        setError(null)

        // Fetch only families - the only filter currently in use
        const families = await getAvailableFamilies(0, 1000)

        // Only update state if component is still mounted
        if (isMounted) {
          setOptions({
            families: families.map((f) => ({
              id: f.id,
              name: f.name,
            })),
          })
        }
      } catch (err) {
        if (isMounted) {
          setError(err instanceof Error ? err : new Error("Failed to fetch filter options"))
          console.error("Failed to fetch filter options:", err)
        }
      } finally {
        if (isMounted) {
          setLoading(false)
        }
      }
    }

    fetchFilterOptions()

    return () => {
      isMounted = false
    }
  }, [])

  return {
    options,
    loading,
    error,
  }
}
