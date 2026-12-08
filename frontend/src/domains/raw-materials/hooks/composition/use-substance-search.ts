"use client"

import { useState, useCallback, useMemo } from "react"
import { getSubstances, type SubstanceSearchCriteria } from "@/domains/substances/api/substances"
import type { Substance, SubstanceIdentifier } from "@/domains/substances/types"

// ============================================================================
// Types
// ============================================================================

/**
 * Simplified substance for composition selection
 * Contains only the fields needed for the composition entry form
 */
export interface SubstanceForComposition {
  id: string
  euName: string
  usName: string
  allergens26: boolean
  identifiers: SubstanceIdentifier[]
  casNumbers: string[] // Flattened for search display
  einecsNumbers: string[] // Flattened for search display
}

export interface UseSubstanceSearchReturn {
  substances: SubstanceForComposition[]
  loading: boolean
  error: Error | null
  searchTerm: string
  search: (term: string) => Promise<void>
  clear: () => void
}

// ============================================================================
// Hook Implementation
// ============================================================================

/**
 * Custom hook for searching substances for composition entry
 * Provides debounced search functionality with substance data
 *
 * @returns Object with search results and controls
 */
export function useSubstanceSearch(): UseSubstanceSearchReturn {
  const [substances, setSubstances] = useState<SubstanceForComposition[]>([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [searchTerm, setSearchTerm] = useState("")

  // Transform substance to composition-friendly format
  const transformSubstance = useCallback((substance: Substance): SubstanceForComposition => {
    // Flatten all CAS numbers from identifiers (for search display)
    const casNumbers = substance.identifiers
      ?.flatMap(id => id.casNumbers || [])
      .filter((cas): cas is string => !!cas) ?? []

    // Flatten all EINECS numbers from identifiers (for search display)
    const einecsNumbers = substance.identifiers
      ?.flatMap(id => id.einecsNumbers || [])
      .filter((einecs): einecs is string => !!einecs) ?? []

    return {
      id: substance.id,
      euName: substance.euName,
      usName: substance.usName,
      allergens26: substance.allergens26,
      identifiers: substance.identifiers || [],
      casNumbers: [...new Set(casNumbers)], // Deduplicate
      einecsNumbers: [...new Set(einecsNumbers)], // Deduplicate
    }
  }, [])

  // Search substances by term
  const search = useCallback(async (term: string) => {
    setSearchTerm(term)

    // Don't search if term is too short
    if (!term || term.length < 2) {
      setSubstances([])
      return
    }

    try {
      setLoading(true)
      setError(null)

      const criteria: SubstanceSearchCriteria = {
        text: term,
        textOperator: "CONTAINS", // Use contains for more flexible search
        page: 0,
        size: 50, // Limit results for performance
      }

      const response = await getSubstances(criteria)

      // Transform to composition-friendly format
      const transformed = response.content.map(transformSubstance)
      setSubstances(transformed)
    } catch (err: any) {
      setError(err instanceof Error ? err : new Error("Failed to search substances"))
      setSubstances([])
    } finally {
      setLoading(false)
    }
  }, [transformSubstance])

  // Clear search results
  const clear = useCallback(() => {
    setSearchTerm("")
    setSubstances([])
    setError(null)
  }, [])

  return {
    substances,
    loading,
    error,
    searchTerm,
    search,
    clear,
  }
}

// ============================================================================
// Utility Functions
// ============================================================================

/**
 * Format a substance for display in a dropdown/combobox
 * Shows EU name, US name, and CAS numbers
 */
export function formatSubstanceForDisplay(substance: SubstanceForComposition): string {
  const casDisplay = substance.casNumbers.length > 0
    ? ` (CAS: ${substance.casNumbers.slice(0, 2).join(", ")}${substance.casNumbers.length > 2 ? "..." : ""})`
    : ""
  return `${substance.euName} / ${substance.usName}${casDisplay}`
}

/**
 * Get search terms for a substance (for local filtering)
 */
export function getSubstanceSearchTerms(substance: SubstanceForComposition): string {
  return [
    substance.euName,
    substance.usName,
    ...substance.casNumbers,
    ...substance.einecsNumbers,
  ].join(" ").toLowerCase()
}
