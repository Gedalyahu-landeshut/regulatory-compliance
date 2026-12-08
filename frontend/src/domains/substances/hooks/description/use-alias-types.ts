"use client"

import { useState, useEffect } from "react"
import { getAliasTypes } from "../../api/alias-types"
import type { SubstanceAliasType } from "../../types"

/**
 * Hook for fetching substance alias types (reference data)
 *
 * Fetches the list of predefined alias types (Trade Name, ECHA Name, etc.)
 * that users can select when creating substance aliases. This is reference
 * data that doesn't change frequently, so it's fetched once on mount.
 *
 * @returns Object with alias types array and loading/error states
 *
 * @example
 * ```tsx
 * const { aliasTypes, loading, error } = useAliasTypes()
 *
 * // Render in select dropdown
 * {aliasTypes.map(type => (
 *   <SelectItem key={type.id} value={type.id}>
 *     {type.name}
 *   </SelectItem>
 * ))}
 * ```
 */
export function useAliasTypes() {
  const [aliasTypes, setAliasTypes] = useState<SubstanceAliasType[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  useEffect(() => {
    const fetchTypes = async () => {
      try {
        setLoading(true)
        setError(null)
        const data = await getAliasTypes()
        setAliasTypes(data)
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to fetch alias types")
        setError(error)
        console.error("Error fetching alias types:", error)
      } finally {
        setLoading(false)
      }
    }

    fetchTypes()
  }, []) // Empty dependency array - fetch once on mount

  return {
    aliasTypes,
    loading,
    error,
  }
}
