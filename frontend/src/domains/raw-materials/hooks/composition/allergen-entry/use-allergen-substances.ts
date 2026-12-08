/**
 * Hook for fetching all allergen substances from the centralized Substances table.
 *
 * Uses the dedicated GET /v1/substances/allergens endpoint which returns
 * substances with class="ALLERGEN" directly from the backend.
 * Transforms them into a flat structure suitable for the allergen entry dialog.
 */

import { useCallback, useEffect, useState } from "react"
import { getAllergenSubstances } from "@/domains/substances/api/substances"
import type { SubstanceAllergenGroupAssignment, SubstanceIdentifier } from "@/domains/substances/types"

// ============================================================================
// Types
// ============================================================================

/**
 * Flat structure for allergen substance data used in the entry dialog.
 * Extracted from full Substance entity for simpler form handling.
 */
export interface AllergenSubstance {
  id: string
  inciNameEu: string
  inciNameUs: string
  identifiers: SubstanceIdentifier[] // All identifiers from the substance
  allergenGroupNames: string[] // e.g., ["26 Allergens"]
}

export interface UseAllergenSubstancesReturn {
  /** List of all allergen substances from the master table */
  substances: AllergenSubstance[]
  /** Loading state for initial fetch */
  loading: boolean
  /** Error if fetch failed */
  error: Error | null
  /** Manually trigger refetch */
  refetch: () => Promise<void>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Fetches all substances with "ALLERGEN" class assignment via dedicated endpoint.
 *
 * @returns AllergenSubstance[] with identifiers and group names
 */
export function useAllergenSubstances(): UseAllergenSubstancesReturn {
  const [substances, setSubstances] = useState<AllergenSubstance[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchSubstances = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const response = await getAllergenSubstances()

      const transformed = response.content.map((substance) => {
        const allergenGroupNames =
          substance.allergenGroups?.map(
            (assignment: SubstanceAllergenGroupAssignment) =>
              assignment.allergenGroup?.name ?? ""
          ).filter(Boolean) ?? []

        return {
          id: substance.id,
          inciNameEu: substance.euName,
          inciNameUs: substance.usName,
          identifiers: substance.identifiers || [],
          allergenGroupNames,
        }
      })

      setSubstances(transformed)
    } catch (err) {
      console.error("[useAllergenSubstances] Error fetching substances:", err)
      setError(
        err instanceof Error ? err : new Error("Failed to fetch allergen substances")
      )
    } finally {
      setLoading(false)
    }
  }, [])

  // Initial fetch
  useEffect(() => {
    fetchSubstances()
  }, [fetchSubstances])

  return {
    substances,
    loading,
    error,
    refetch: fetchSubstances,
  }
}
