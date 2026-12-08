"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getAvailableFamilies,
  getSubstanceFamilyAssignments,
  updateFamilyAssignments,
  type SubstanceFamily,
  type SubstanceFamilyAssignmentResponse,
} from "../../../api/classification"
import type { ApiError } from "@/shared/lib/api-client"
import { toast } from "sonner"

export interface FamilyHookData {
  // Available families (reference data)
  availableFamilies: SubstanceFamily[]
  // Current substance family assignments (many-to-many)
  substanceFamilyAssignments: SubstanceFamilyAssignmentResponse[]
  // Selected family IDs (for convenience)
  selectedFamilyIds: string[]
}

export function useFamily(substanceId: string) {
  const [data, setData] = useState<FamilyHookData>({
    availableFamilies: [],
    substanceFamilyAssignments: [],
    selectedFamilyIds: [],
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  /**
   * Fetch both available families and substance's current family assignments
   */
  const fetchData = useCallback(async () => {
    // For new substances, only fetch available families
    if (isNewSubstance) {
      try {
        setLoading(true)
        setError(null)

        const available = await getAvailableFamilies()

        setData({
          availableFamilies: available,
          substanceFamilyAssignments: [],
          selectedFamilyIds: [],
        })
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to fetch families"
        setError(new Error(message))
      } finally {
        setLoading(false)
      }
      return
    }

    // For existing substances, fetch both using allSettled to handle individual failures
    setLoading(true)
    setError(null)

    try {
      const [availableResult, assignmentsResult] = await Promise.allSettled([
        getAvailableFamilies(),
        getSubstanceFamilyAssignments(substanceId),
      ])

      // Handle available families
      let available: SubstanceFamily[] = []
      if (availableResult.status === "fulfilled") {
        available = availableResult.value
      } else {
        throw availableResult.reason
      }

      // Handle substance family assignments (empty array if none)
      let assignments: SubstanceFamilyAssignmentResponse[] = []
      if (assignmentsResult.status === "fulfilled") {
        assignments = assignmentsResult.value
      } else {
        const apiError = assignmentsResult.reason as ApiError
        // 404 means no families assigned yet - this is normal, not an error
        if (apiError.status !== 404) {
          throw assignmentsResult.reason
        }
      }

      setData({
        availableFamilies: available,
        substanceFamilyAssignments: assignments,
        selectedFamilyIds: assignments.map((a) => a.familyId),
      })
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to fetch families"
      setError(new Error(message))
      setData({
        availableFamilies: [],
        substanceFamilyAssignments: [],
        selectedFamilyIds: [],
      })
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  /**
   * Update all family assignments (bulk replace)
   * This replaces all existing assignments with the provided list
   */
  const updateAll = useCallback(
    async (familyIds: string[]) => {
      try {
        const assignments = await updateFamilyAssignments(substanceId, familyIds)

        // Update local state
        setData((prev) => ({
          ...prev,
          substanceFamilyAssignments: assignments,
          selectedFamilyIds: assignments.map((a) => a.familyId),
        }))

        return assignments
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to update family assignments"
        toast.error(message)
        throw err
      }
    },
    [substanceId]
  )

  return {
    // Data
    availableFamilies: data.availableFamilies,
    substanceFamilyAssignments: data.substanceFamilyAssignments,
    selectedFamilyIds: data.selectedFamilyIds,

    // State
    loading,
    error,

    // Actions
    refetch: fetchData,
    updateAll,
  }
}
