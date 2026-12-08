"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getAvailableSubstanceClasses,
  getSubstanceClass,
  assignSubstanceClass,
  removeSubstanceClass,
  type SubstanceClass,
  type SubstanceClassAssignmentResponse,
} from "../../../api/classification"
import type { ApiError } from "@/shared/lib/api-client"
import { toast } from "sonner"

export interface SubstanceClassHookData {
  // Available substance classes (reference data)
  availableSubstanceClasses: SubstanceClass[]
  // Current substance class assignment (if set)
  substanceClassAssignment: SubstanceClassAssignmentResponse | null
  // Selected substance class ID (for convenience)
  selectedSubstanceClassId: string | null
}

export function useSubstanceClass(substanceId: string) {
  const [data, setData] = useState<SubstanceClassHookData>({
    availableSubstanceClasses: [],
    substanceClassAssignment: null,
    selectedSubstanceClassId: null,
  })

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  /**
   * Fetch both available substance classes and substance's current class assignment
   */
  const fetchData = useCallback(async () => {
    // For new substances, only fetch available substance classes
    if (isNewSubstance) {
      try {
        setLoading(true)
        setError(null)

        const available = await getAvailableSubstanceClasses()

        setData({
          availableSubstanceClasses: available,
          substanceClassAssignment: null,
          selectedSubstanceClassId: null,
        })
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to fetch substance classes"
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
      const [availableResult, substanceResult] = await Promise.allSettled([
        getAvailableSubstanceClasses(),
        getSubstanceClass(substanceId),
      ])

      // Handle available substance classes
      let available: SubstanceClass[] = []
      if (availableResult.status === "fulfilled") {
        available = availableResult.value
      } else {
        throw availableResult.reason
      }

      // Handle substance class assignment (404 is expected if not assigned)
      let substance: SubstanceClassAssignmentResponse | null = null
      if (substanceResult.status === "fulfilled") {
        substance = substanceResult.value
      } else {
        const apiError = substanceResult.reason as ApiError
        // 404 means no class assigned yet - this is normal, not an error
        if (apiError.status !== 404) {
          throw substanceResult.reason
        }
      }

      setData({
        availableSubstanceClasses: available,
        substanceClassAssignment: substance,
        selectedSubstanceClassId: substance?.substanceClassId || null,
      })
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to fetch substance class"
      setError(new Error(message))
      setData({
        availableSubstanceClasses: [],
        substanceClassAssignment: null,
        selectedSubstanceClassId: null,
      })
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  /**
   * Assign or update substance class for a substance
   */
  const update = useCallback(
    async (substanceClassId: string) => {
      try {
        // Backend handles both assign and update with the same PUT endpoint
        const response = await assignSubstanceClass(substanceId, substanceClassId)

        // Update local state
        setData((prev) => ({
          ...prev,
          substanceClassAssignment: response,
          selectedSubstanceClassId: response.substanceClassId,
        }))

        return response
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to update substance class"
        toast.error(message)
        throw err
      }
    },
    [substanceId]
  )

  /**
   * Remove substance class from substance
   */
  const remove = useCallback(async () => {
    try {
      await removeSubstanceClass(substanceId)

      // Update local state
      setData((prev) => ({
        ...prev,
        substanceClassAssignment: null,
        selectedSubstanceClassId: null,
      }))
    } catch (err) {
      const message = err instanceof Error ? err.message : "Failed to remove substance class"
      toast.error(message)
      throw err
    }
  }, [substanceId])

  return {
    // Data
    availableSubstanceClasses: data.availableSubstanceClasses,
    substanceClassAssignment: data.substanceClassAssignment,
    selectedSubstanceClassId: data.selectedSubstanceClassId,
    selectedSubstanceClass: data.availableSubstanceClasses.find(
      (c) => c.id === data.selectedSubstanceClassId
    ),

    // State
    loading,
    error,

    // Actions
    refetch: fetchData,
    update,
    remove,
  }
}
