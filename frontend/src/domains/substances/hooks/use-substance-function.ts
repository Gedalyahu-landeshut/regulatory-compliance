"use client"

/**
 * useSubstanceFunction - Primary Function Management Hook
 *
 * Manages fetching, state, and operations for a substance's primary function
 * (one-to-one relationship: each substance has exactly ONE primary function)
 *
 * Features:
 * - Fetch available functions from reference data
 * - Get substance's current function assignment
 * - Assign/update primary function
 * - Remove primary function
 * - Loading and error states
 */

import { useState, useEffect, useCallback } from "react"
import { toast } from "sonner"
import {
  assignPrimaryFunction,
  getPrimaryFunction,
  removePrimaryFunction,
} from "../api/substance-function"
import { getAvailableFunctions } from "../api/substance-function-reference"
import type { SubstanceFunctionAssignment, SubstanceFunction } from "@/shared/types"

interface UseSubstanceFunctionReturn {
  // Reference data (available functions)
  availableFunctions: SubstanceFunction[]
  functionsLoading: boolean
  functionsError: Error | null

  // Assignment data
  assignment: SubstanceFunctionAssignment | null
  assignmentLoading: boolean
  assignmentError: Error | null

  // Operations
  assignFunction: (functionId: string) => Promise<SubstanceFunctionAssignment>
  removeFunction: () => Promise<void>
  refetch: () => Promise<void>
}

export function useSubstanceFunction(
  substanceId: string | null | undefined
): UseSubstanceFunctionReturn {
  // Reference data state
  const [availableFunctions, setAvailableFunctions] = useState<SubstanceFunction[]>([])
  const [functionsLoading, setFunctionsLoading] = useState(false)
  const [functionsError, setFunctionsError] = useState<Error | null>(null)

  // Assignment state
  const [assignment, setAssignment] = useState<SubstanceFunctionAssignment | null>(null)
  const [assignmentLoading, setAssignmentLoading] = useState(false)
  const [assignmentError, setAssignmentError] = useState<Error | null>(null)

  // Fetch reference data (available functions)
  const fetchReferenceFunctions = useCallback(async () => {
    try {
      setFunctionsLoading(true)
      setFunctionsError(null)
      const functions = await getAvailableFunctions()
      setAvailableFunctions(functions)
    } catch (error) {
      const err = error instanceof Error ? error : new Error("Failed to fetch functions")
      setFunctionsError(err)
      toast.error("Failed to load functions", { description: err.message })
    } finally {
      setFunctionsLoading(false)
    }
  }, [])

  // Fetch substance's current function assignment
  const fetchAssignment = useCallback(async () => {
    if (!substanceId || substanceId === "new") {
      setAssignment(null)
      setAssignmentLoading(false)
      return
    }

    try {
      setAssignmentLoading(true)
      setAssignmentError(null)
      const result = await getPrimaryFunction(substanceId)
      setAssignment(result)
    } catch (error) {
      // 404 is expected when no function is assigned
      if (error instanceof Error && error.message.includes("404")) {
        setAssignment(null)
      } else {
        const err = error instanceof Error ? error : new Error("Failed to fetch function")
        setAssignmentError(err)
        // Don't show toast for 404, it's expected
      }
    } finally {
      setAssignmentLoading(false)
    }
  }, [substanceId])

  // Initial fetch on component mount
  useEffect(() => {
    fetchReferenceFunctions()
    fetchAssignment()
  }, [fetchReferenceFunctions, fetchAssignment])

  // Assign or update primary function
  const assignFunction = useCallback(
    async (functionId: string): Promise<SubstanceFunctionAssignment> => {
      if (!substanceId || substanceId === "new") {
        throw new Error("Cannot assign function to new substance")
      }

      try {
        const result = await assignPrimaryFunction(substanceId, functionId)
        setAssignment(result)
        toast.success("Function assigned successfully")
        return result
      } catch (error) {
        const err = error instanceof Error ? error : new Error("Failed to assign function")
        toast.error("Failed to assign function", { description: err.message })
        throw err
      }
    },
    [substanceId]
  )

  // Remove primary function
  const removeFunction = useCallback(async () => {
    if (!substanceId || substanceId === "new") {
      throw new Error("Cannot remove function from new substance")
    }

    try {
      await removePrimaryFunction(substanceId)
      setAssignment(null)
      toast.success("Function removed successfully")
    } catch (error) {
      const err = error instanceof Error ? error : new Error("Failed to remove function")
      toast.error("Failed to remove function", { description: err.message })
      throw err
    }
  }, [substanceId])

  // Manual refetch
  const refetch = useCallback(async () => {
    await Promise.all([fetchReferenceFunctions(), fetchAssignment()])
  }, [fetchReferenceFunctions, fetchAssignment])

  return {
    availableFunctions,
    functionsLoading,
    functionsError,
    assignment,
    assignmentLoading,
    assignmentError,
    assignFunction,
    removeFunction,
    refetch,
  }
}
