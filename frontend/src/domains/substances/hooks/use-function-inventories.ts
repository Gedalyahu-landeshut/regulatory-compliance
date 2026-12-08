"use client"

/**
 * useFunctionInventories - Regulatory Inventory Management Hook
 *
 * Manages fetching, state, and operations for a substance's regulatory inventory assignments
 * (many-to-many relationship: a substance can be in MULTIPLE regulatory inventories)
 *
 * Features:
 * - Fetch available regulatory inventories from reference data
 * - Get substance's current inventory assignments
 * - Remove individual inventory assignments
 * - Update all inventory assignments (replace pattern via PUT endpoint)
 * - Loading and error states
 */

import { useState, useEffect, useCallback, useMemo } from "react"
import { toast } from "sonner"
import {
  updateAllFunctionInventories,
  getFunctionInventoryAssignments,
  removeFunctionInventoryAssignment,
} from "../api/substance-function-inventory"
import { getAvailableInventories } from "../api/substance-function-inventory-reference"
import type {
  SubstanceFunctionInventory,
  SubstanceFunctionInventoryAssignment,
} from "@/shared/types"

interface UseFunctionInventoriesReturn {
  // Reference data (available inventories)
  availableInventories: SubstanceFunctionInventory[]
  inventoriesLoading: boolean
  inventoriesError: Error | null

  // Assignment data
  assignments: SubstanceFunctionInventoryAssignment[]
  assignedInventoryIds: Set<string>
  assignmentsLoading: boolean
  assignmentsError: Error | null

  // Operations
  removeInventory: (inventoryId: string) => Promise<void>
  updateInventories: (inventoryIds: string[]) => Promise<SubstanceFunctionInventoryAssignment[]>
  refetch: () => Promise<void>
}

export function useFunctionInventories(
  substanceId: string | null | undefined
): UseFunctionInventoriesReturn {
  // Reference data state
  const [availableInventories, setAvailableInventories] = useState<
    SubstanceFunctionInventory[]
  >([])
  const [inventoriesLoading, setInventoriesLoading] = useState(false)
  const [inventoriesError, setInventoriesError] = useState<Error | null>(null)

  // Assignment state
  const [assignments, setAssignments] = useState<SubstanceFunctionInventoryAssignment[]>([])
  const [assignmentsLoading, setAssignmentsLoading] = useState(false)
  const [assignmentsError, setAssignmentsError] = useState<Error | null>(null)

  // Derived: Array of assigned inventory IDs for quick lookup (memoized to prevent infinite loops)
  const assignedInventoryIds = useMemo(
    () => new Set(assignments.map((a) => a.inventoryId)),
    [assignments]
  )

  // Fetch reference data (available inventories)
  const fetchReferenceInventories = useCallback(async () => {
    try {
      setInventoriesLoading(true)
      setInventoriesError(null)
      const inventories = await getAvailableInventories()
      setAvailableInventories(inventories)
    } catch (error) {
      const err = error instanceof Error ? error : new Error("Failed to fetch inventories")
      setInventoriesError(err)
      toast.error("Failed to load regulatory inventories", { description: err.message })
    } finally {
      setInventoriesLoading(false)
    }
  }, [])

  // Fetch substance's current inventory assignments
  const fetchAssignments = useCallback(async () => {
    if (!substanceId || substanceId === "new") {
      setAssignments([])
      setAssignmentsLoading(false)
      return
    }

    try {
      setAssignmentsLoading(true)
      setAssignmentsError(null)
      const result = await getFunctionInventoryAssignments(substanceId)
      setAssignments(result)
    } catch (error) {
      const err = error instanceof Error ? error : new Error("Failed to fetch assignments")
      setAssignmentsError(err)
      // Don't show toast - 404 is expected when no assignments
    } finally {
      setAssignmentsLoading(false)
    }
  }, [substanceId])

  // Initial fetch on component mount
  useEffect(() => {
    fetchReferenceInventories()
    fetchAssignments()
  }, [fetchReferenceInventories, fetchAssignments])

  // Remove a single inventory assignment
  const removeInventory = useCallback(
    async (inventoryId: string) => {
      if (!substanceId || substanceId === "new") {
        throw new Error("Cannot remove inventory from new substance")
      }

      try {
        await removeFunctionInventoryAssignment(substanceId, inventoryId)
        setAssignments((prev) => prev.filter((a) => a.inventoryId !== inventoryId))
        toast.success("Inventory assignment removed")
      } catch (error) {
        const err = error instanceof Error ? error : new Error("Failed to remove inventory")
        toast.error("Failed to remove inventory", { description: err.message })
        throw err
      }
    },
    [substanceId]
  )

  // Update all inventory assignments (replace pattern via PUT endpoint)
  const updateInventories = useCallback(
    async (inventoryIds: string[]): Promise<SubstanceFunctionInventoryAssignment[]> => {
      if (!substanceId || substanceId === "new") {
        throw new Error("Cannot update inventories for new substance")
      }

      try {
        const result = await updateAllFunctionInventories(substanceId, inventoryIds)
        setAssignments(result)
        toast.success("Functions inventory updated")
        return result
      } catch (error) {
        const err = error instanceof Error ? error : new Error("Failed to update inventories")
        toast.error("Failed to update inventories", { description: err.message })
        throw err
      }
    },
    [substanceId]
  )

  // Manual refetch
  const refetch = useCallback(async () => {
    await Promise.all([fetchReferenceInventories(), fetchAssignments()])
  }, [fetchReferenceInventories, fetchAssignments])

  return {
    availableInventories,
    inventoriesLoading,
    inventoriesError,
    assignments,
    assignedInventoryIds,
    assignmentsLoading,
    assignmentsError,
    removeInventory,
    updateInventories,
    refetch,
  }
}
