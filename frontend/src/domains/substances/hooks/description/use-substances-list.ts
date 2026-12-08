/**
 * Custom hook for managing substances list
 *
 * Handles data fetching, state management, and CRUD operations for substance entries.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getSubstances,
  createSubstance,
  updateSubstance,
  deleteSubstance,
  type SubstanceSearchCriteria,
  type CreateSubstanceRequest,
  type UpdateSubstanceRequest,
} from "../../api/substances"
import type { Substance } from "@/domains/substances/types"

interface UseSubstancesListReturn {
  substances: Substance[]
  loading: boolean
  error: Error | null
  // Pagination metadata
  currentPage: number
  totalPages: number
  pageSize: number
  totalElements: number
  refetch: () => Promise<void>
  createEntry: (data: CreateSubstanceRequest) => Promise<Substance>
  updateEntry: (id: string, data: UpdateSubstanceRequest) => Promise<Substance>
  deleteEntry: (id: string) => Promise<void>
}

export function useSubstancesList(criteria?: SubstanceSearchCriteria): UseSubstancesListReturn {
  const [substances, setSubstances] = useState<Substance[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [pagination, setPagination] = useState({
    currentPage: 0,
    totalPages: 0,
    pageSize: 20,
    totalElements: 0,
  })

  // Create a stable criteria string for comparison
  // Use JSON.stringify on the ENTIRE criteria object to create a stable key
  // This handles arrays properly by comparing their serialized values
  const criteriaKey = JSON.stringify(criteria || {})

  const fetchSubstances = useCallback(async () => {
    // Parse criteria from the stable criteriaKey to avoid stale closure
    const parsedCriteria = criteriaKey ? JSON.parse(criteriaKey) as SubstanceSearchCriteria : undefined
    try {
      setLoading(true)
      setError(null)
      const response = await getSubstances(parsedCriteria)
      setSubstances(response.content)
      setPagination({
        currentPage: response.page.number,
        totalPages: response.page.totalPages,
        pageSize: response.page.size,
        totalElements: response.page.totalElements,
      })
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch substances")
      setError(error)
      setSubstances([])
      setPagination({
        currentPage: 0,
        totalPages: 0,
        pageSize: 20,
        totalElements: 0,
      })
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [criteriaKey])

  useEffect(() => {
    fetchSubstances()
  }, [fetchSubstances])

  const createEntry = useCallback(
    async (data: CreateSubstanceRequest): Promise<Substance> => {
      try {
        const newEntry = await createSubstance(data)
        toast.success("Substance created successfully")
        // Refetch from backend to get the complete updated list
        await fetchSubstances()
        return newEntry
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to create substance")
        toast.error(error.message)
        throw error
      }
    },
    [fetchSubstances]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateSubstanceRequest): Promise<Substance> => {
      try {
        const updatedEntry = await updateSubstance(id, data)
        toast.success("Substance updated successfully")
        // Refetch from backend to get the complete updated list
        await fetchSubstances()
        return updatedEntry
      } catch (err) {
        const error = err instanceof Error ? err : new Error("Failed to update substance")
        toast.error(error.message)
        throw error
      }
    },
    [fetchSubstances]
  )

  const deleteEntry = useCallback(async (id: string): Promise<void> => {
    try {
      await deleteSubstance(id)
      toast.success("Substance deleted successfully")
      // Refetch from backend to get the complete updated list
      await fetchSubstances()
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to delete substance")
      toast.error(error.message)
      throw error
    }
  }, [fetchSubstances])

  return {
    substances,
    loading,
    error,
    currentPage: pagination.currentPage,
    totalPages: pagination.totalPages,
    pageSize: pagination.pageSize,
    totalElements: pagination.totalElements,
    refetch: fetchSubstances,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
