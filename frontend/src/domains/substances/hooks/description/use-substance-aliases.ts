"use client"

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  getSubstanceAliases,
  createSubstanceAlias,
  deleteSubstanceAlias,
  updateSubstanceAliases,
} from "../../api/substance-aliases"
import type { SubstanceAliasTypeWithValues } from "../../types"
import type { SpringPageResponse } from "@/shared/types"

/**
 * Hook for managing substance aliases
 *
 * Fetches all alias types grouped with their assigned INCI values for a substance.
 * Provides CRUD operations for aliases with automatic data fetching, loading states,
 * and error handling.
 *
 * @param substanceId - The ID of the substance
 * @returns Object with aliases data (grouped by type) and CRUD operations
 *
 * @example
 * ```tsx
 * const { data, loading, refetch, createAlias, deleteAlias } = useSubstanceAliases(substanceId)
 *
 * // data.content = SubstanceAliasTypeWithValues[]
 * // Create new alias
 * await createAlias(aliasTypeId, inciId)
 *
 * // Delete alias (using assignmentId)
 * await deleteAlias(assignmentId)
 * ```
 */
export function useSubstanceAliases(substanceId: string) {
  const [data, setData] = useState<SpringPageResponse<SubstanceAliasTypeWithValues> | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  // Fetch aliases grouped by type
  const fetchAliases = useCallback(async () => {
    if (substanceId === "new") {
      setData(null)
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getSubstanceAliases(substanceId, 0, 50)
      setData(response)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch aliases")
      setError(error)
      console.error("Error fetching substance aliases:", error)
    } finally {
      setLoading(false)
    }
  }, [substanceId])

  // Initial fetch
  useEffect(() => {
    fetchAliases()
  }, [fetchAliases])

  // Create alias
  const createAlias = useCallback(
    async (aliasTypeId: string, inciId: string) => {
      try {
        await createSubstanceAlias(substanceId, {
          aliasTypeId,
          inciId,
        })
        toast.success("Alias added successfully")
        // Refetch to update the grouped data
        await fetchAliases()
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to create alias")
        console.error("Error creating alias:", error)
        toast.error("Failed to add alias")
        throw error
      }
    },
    [substanceId, fetchAliases]
  )

  // Delete alias
  const deleteAlias = useCallback(
    async (substanceId: string, assignmentId: string) => {
      try {
        await deleteSubstanceAlias(substanceId, assignmentId)
        toast.success("Alias removed successfully")
        // Refetch to update the grouped data
        await fetchAliases()
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to delete alias")
        console.error("Error deleting alias:", error)
        toast.error("Failed to remove alias")
        throw error
      }
    },
    [fetchAliases]
  )

  // Update all aliases (bulk operation)
  const updateAliases = useCallback(
    async (
      substanceId: string,
      assignments: Array<{
        aliasTypeId: string
        inciId: string | null
      }>
    ) => {
      try {
        const response = await updateSubstanceAliases(substanceId, assignments)
        // Update state with the returned final state from backend
        setData(response)
        toast.success("Aliases updated successfully")
        return response
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to update aliases")
        console.error("Error updating aliases:", error)
        toast.error("Failed to update aliases")
        throw error
      }
    },
    []
  )

  return {
    data,
    loading,
    error,
    createAlias,
    deleteAlias,
    updateAliases,
    refetch: fetchAliases,
  }
}
