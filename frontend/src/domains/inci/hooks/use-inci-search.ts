"use client"

import { useCallback } from "react"
import { getInciEntries } from "@/domains/inci/api/inci"
import type { InciSearchCriteria } from "@/domains/inci/types"

interface InciSearchOption {
  value: string
  label: string
}

/**
 * Hook for searching INCI entries with backend pagination
 * Returns search function compatible with AsyncCombobox component
 */
export function useInciSearch() {
  const searchIncis = useCallback(
    async (searchTerm: string): Promise<InciSearchOption[]> => {
      try {
        const criteria: InciSearchCriteria | undefined = searchTerm.trim() ? { searchTerm } : undefined

        const response = await getInciEntries(criteria, 0, 20)

        return response.content.map((inci) => ({
          value: inci.name,
          label: inci.name,
        }))
      } catch (error) {
        console.error("Error searching INCI entries:", error)
        return []
      }
    },
    []
  )

  return { searchIncis }
}
