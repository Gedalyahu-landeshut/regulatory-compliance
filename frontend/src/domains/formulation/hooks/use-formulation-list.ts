/**
 * Custom hook for managing Formulation list with server-side pagination
 *
 * Handles data fetching, state management, pagination, and CRUD operations.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getFormulationEntries,
  createFormulation,
  updateFormulation,
  deleteFormulation,
} from "../api/formulation"
import type {
  FormulationResponse,
  FormulationSearchCriteria,
  CreateFormulationRequest,
  UpdateFormulationRequest,
} from "@/domains/formulation/types"

interface UseFormulationListReturn {
  entries: FormulationResponse[]
  loading: boolean
  error: Error | null
  currentPage: number
  pageSize: number
  totalPages: number
  totalElements: number
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
  setSort: (field: string, direction: "asc" | "desc") => void
  refetch: () => Promise<void>
  createEntry: (data: CreateFormulationRequest) => Promise<FormulationResponse>
  updateEntry: (id: string, data: UpdateFormulationRequest) => Promise<FormulationResponse>
  deleteEntry: (id: string) => Promise<void>
}

interface UseFormulationListOptions {
  criteria?: FormulationSearchCriteria
  initialPage?: number
  initialPageSize?: number
}

export function useFormulationList({
  criteria,
  initialPage = 0,
  initialPageSize = 20,
}: UseFormulationListOptions = {}): UseFormulationListReturn {
  const [entries, setEntries] = useState<FormulationResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const [currentPage, setCurrentPage] = useState(initialPage)
  const [pageSize, setPageSizeState] = useState(initialPageSize)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentSortField, setCurrentSortField] = useState("name")
  const [currentSortDirection, setCurrentSortDirection] = useState<"asc" | "desc">("asc")

  const criteriaKey = React.useMemo(
    () =>
      JSON.stringify({
        searchTerm: criteria?.searchTerm,
        textOperator: criteria?.textOperator,
      }),
    [criteria?.searchTerm, criteria?.textOperator]
  )

  const fetchEntries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const criteriaObj: FormulationSearchCriteria = JSON.parse(criteriaKey || "{}")

      const response = await getFormulationEntries(
        criteriaObj,
        currentPage,
        pageSize,
        currentSortField,
        currentSortDirection
      )

      setEntries(response.content)
      setTotalPages(response.page.totalPages)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      const error =
        err instanceof Error ? err : new Error("Failed to fetch Formulation entries")
      setError(error)
      setEntries([])
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [criteriaKey, currentPage, pageSize, currentSortField, currentSortDirection])

  useEffect(() => {
    fetchEntries()
  }, [fetchEntries])

  const nextPage = useCallback(() => {
    if (currentPage < totalPages - 1) {
      setCurrentPage((prev) => prev + 1)
    }
  }, [currentPage, totalPages])

  const previousPage = useCallback(() => {
    if (currentPage > 0) {
      setCurrentPage((prev) => prev - 1)
    }
  }, [currentPage])

  const setPageSize = useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0)
  }, [])

  const setSort = useCallback((field: string, direction: "asc" | "desc") => {
    setCurrentSortField(field)
    setCurrentSortDirection(direction)
  }, [])

  const createEntry = useCallback(
    async (data: CreateFormulationRequest): Promise<FormulationResponse> => {
      try {
        const newEntry = await createFormulation(data)
        toast.success("Formulation created successfully")
        await fetchEntries()
        return newEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to create Formulation")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateFormulationRequest): Promise<FormulationResponse> => {
      try {
        const updatedEntry = await updateFormulation(id, data)
        toast.success("Formulation updated successfully")
        await fetchEntries()
        return updatedEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to update Formulation")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteFormulation(id)
        toast.success("Formulation deleted successfully")
        await fetchEntries()
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to delete Formulation")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  return {
    entries,
    loading,
    error,
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    nextPage,
    previousPage,
    setPageSize,
    setSort,
    refetch: fetchEntries,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
