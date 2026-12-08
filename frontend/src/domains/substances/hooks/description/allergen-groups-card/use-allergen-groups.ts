"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getAvailableAllergenGroups,
  getSubstanceAllergenGroups,
  assignAllergenGroup,
  updateAllergenGroup,
  removeAllergenGroup,
  type AllergenGroup,
  type SubstanceAllergenGroupAssignmentResponse,
} from "../../../api/classification"
import { toast } from "sonner"

export interface AllergenGroupsHookData {
  // Available allergen groups (reference data)
  availableGroups: AllergenGroup[]
  // Currently assigned allergen group (1-to-1 relationship)
  substanceAllergenGroup: SubstanceAllergenGroupAssignmentResponse | null
  // Selected group ID (for convenience)
  selectedAllergenGroupId: string | null
}

export function useAllergenGroups(substanceId: string) {
  const [data, setData] = useState<AllergenGroupsHookData>({
    availableGroups: [],
    substanceAllergenGroup: null,
    selectedAllergenGroupId: null,
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  /**
   * Fetch both available groups and substance's current assignment (1-to-1)
   */
  const fetchData = useCallback(async () => {
    // For new substances, only fetch available groups
    if (isNewSubstance) {
      try {
        setLoading(true)
        setError(null)

        const available = await getAvailableAllergenGroups()

        setData({
          availableGroups: available,
          substanceAllergenGroup: null,
          selectedAllergenGroupId: null,
        })
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to fetch allergen groups"
        setError(new Error(message))
      } finally {
        setLoading(false)
      }
      return
    }

    // For existing substances, fetch both using allSettled to handle individual failures
    try {
      setLoading(true)
      setError(null)

      const [availableResult, assignmentsResult] = await Promise.allSettled([
        getAvailableAllergenGroups(),
        getSubstanceAllergenGroups(substanceId),
      ])

      // Handle available allergen groups
      let available: AllergenGroup[] = []
      if (availableResult.status === "fulfilled") {
        available = availableResult.value
      } else {
        throw availableResult.reason
      }

      // Handle substance allergen group assignment (404 is expected if not assigned)
      let assignments: SubstanceAllergenGroupAssignmentResponse[] = []
      if (assignmentsResult.status === "fulfilled") {
        assignments = assignmentsResult.value
      } else {
        const apiError = assignmentsResult.reason as any
        // 404 means no allergen group assigned yet - this is normal, not an error
        if (apiError.status !== 404) {
          throw assignmentsResult.reason
        }
      }

      // Take only the first assignment (1-to-1 pattern)
      const currentAssignment = assignments.length > 0 ? assignments[0] : null

      setData({
        availableGroups: available,
        substanceAllergenGroup: currentAssignment,
        selectedAllergenGroupId: currentAssignment?.groupId || null,
      })
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to fetch allergen groups"
      setError(new Error(message))
      setData({
        availableGroups: [],
        substanceAllergenGroup: null,
        selectedAllergenGroupId: null,
      })
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  /**
   * Update allergen group for a substance (1-to-1 assignment or replacement)
   * Uses POST if no existing assignment, PUT if updating existing
   */
  const update = useCallback(
    async (groupId: string) => {
      try {
        let response: SubstanceAllergenGroupAssignmentResponse

        if (data.substanceAllergenGroup) {
          // Existing assignment → use PUT to update directly
          response = await updateAllergenGroup(substanceId, groupId)
        } else {
          // No existing assignment → use POST to create
          response = await assignAllergenGroup(substanceId, groupId)
        }

        // Update local state
        setData((prev) => ({
          ...prev,
          substanceAllergenGroup: response,
          selectedAllergenGroupId: response.groupId,
        }))

        return response
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to update allergen group"
        toast.error(message)
        throw err
      }
    },
    [substanceId, data.substanceAllergenGroup]
  )

  /**
   * Remove allergen group assignment from substance
   */
  const remove = useCallback(async () => {
    try {
      if (!data.substanceAllergenGroup) {
        return
      }

      await removeAllergenGroup(substanceId)

      // Update local state
      setData((prev) => ({
        ...prev,
        substanceAllergenGroup: null,
        selectedAllergenGroupId: null,
      }))
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to remove allergen group"
      toast.error(message)
      throw err
    }
  }, [substanceId, data.substanceAllergenGroup])

  return {
    // Data
    availableGroups: data.availableGroups,
    substanceAllergenGroup: data.substanceAllergenGroup,
    selectedAllergenGroupId: data.selectedAllergenGroupId,

    // State
    loading,
    error,

    // Actions
    refetch: fetchData,
    update,
    remove,
  }
}
