/**
 * Custom hook for managing Companies list with server-side pagination
 *
 * Handles data fetching, state management, pagination, and CRUD operations.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getCompaniesEntries,
  createCompanies,
  updateCompanies,
  deleteCompanies,
} from "../api/companies"
import type {
  CompaniesResponse,
  CompaniesSearchCriteria,
  CreateCompaniesRequest,
  UpdateCompaniesRequest,
} from "@/domains/companies/types"

interface UseCompaniesListReturn {
  entries: CompaniesResponse[]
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
  createEntry: (data: CreateCompaniesRequest) => Promise<CompaniesResponse>
  updateEntry: (id: string, data: UpdateCompaniesRequest) => Promise<CompaniesResponse>
  deleteEntry: (id: string) => Promise<void>
}

interface UseCompaniesListOptions {
  criteria?: CompaniesSearchCriteria
  initialPage?: number
  initialPageSize?: number
}

export function useCompaniesList({
  criteria,
  initialPage = 0,
  initialPageSize = 20,
}: UseCompaniesListOptions = {}): UseCompaniesListReturn {
  const [entries, setEntries] = useState<CompaniesResponse[]>([])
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
        companyTypes: criteria?.companyTypes,
      }),
    [criteria?.searchTerm, criteria?.textOperator, criteria?.companyTypes]
  )

  const fetchEntries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const criteriaObj: CompaniesSearchCriteria = JSON.parse(criteriaKey || "{}")

      const response = await getCompaniesEntries(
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
        err instanceof Error ? err : new Error("Failed to fetch Companies entries")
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
    async (data: CreateCompaniesRequest): Promise<CompaniesResponse> => {
      try {
        const newEntry = await createCompanies(data)
        toast.success("Companies created successfully")
        await fetchEntries()
        return newEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to create Companies")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const updateEntry = useCallback(
    async (id: string, data: UpdateCompaniesRequest): Promise<CompaniesResponse> => {
      try {
        const updatedEntry = await updateCompanies(id, data)
        toast.success("Companies updated successfully")
        await fetchEntries()
        return updatedEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to update Companies")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteCompanies(id)
        toast.success("Companies deleted successfully")
        await fetchEntries()
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to delete Companies")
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
