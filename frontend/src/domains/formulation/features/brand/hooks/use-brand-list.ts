"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  getBrands,
  createBrand,
  archiveBrand,
  restoreBrand,
  deleteBrand,
} from "../api/brand"
import type {
  BrandSummaryResponse,
  BrandSearchCriteria,
  CreateBrandRequest,
  BrandResponse,
} from "../types"
import type { PaginatedResponse } from "@/shared/types"

interface UseBrandListReturn {
  entries: BrandSummaryResponse[]
  loading: boolean
  error: Error | null
  currentPage: number
  pageSize: number
  totalPages: number
  totalElements: number
  searchTerm: string
  typeFilter: string | undefined
  showArchived: boolean
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
  setSort: (field: string, direction: "asc" | "desc") => void
  setSearchTerm: (term: string) => void
  setTypeFilter: (typeId: string | undefined) => void
  setShowArchived: (show: boolean) => void
  refetch: () => Promise<void>
  createEntry: (data: CreateBrandRequest) => Promise<BrandResponse>
  archiveEntry: (id: string) => Promise<void>
  restoreEntry: (id: string) => Promise<void>
  deleteEntry: (id: string) => Promise<void>
}

interface UseBrandListOptions {
  initialPage?: number
  initialPageSize?: number
}

export function useBrandList({
  initialPage = 0,
  initialPageSize = 20,
}: UseBrandListOptions = {}): UseBrandListReturn {
  const [entries, setEntries] = useState<BrandSummaryResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [currentPage, setCurrentPage] = useState(initialPage)
  const [pageSize, setPageSizeState] = useState(initialPageSize)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentSortField, setCurrentSortField] = useState("modifiedDate")
  const [currentSortDirection, setCurrentSortDirection] = useState<"asc" | "desc">("desc")
  const [searchTerm, setSearchTermState] = useState("")
  const [typeFilter, setTypeFilterState] = useState<string | undefined>(undefined)
  const [showArchived, setShowArchivedState] = useState(false)

  const criteriaKey = React.useMemo(
    () =>
      JSON.stringify({
        searchTerm,
        typeFilter,
        showArchived,
      }),
    [searchTerm, typeFilter, showArchived]
  )

  const fetchEntries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const criteria: BrandSearchCriteria = {
        text: searchTerm || undefined,
        textOperator: "CONTAINS",
        brandTypeId: typeFilter,
        includeArchived: showArchived || undefined,
      }
      const response: PaginatedResponse<BrandSummaryResponse> = await getBrands(
        criteria,
        currentPage,
        pageSize,
        currentSortField,
        currentSortDirection
      )
      setEntries(response.content)
      setTotalPages(response.page.totalPages)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      const e = err instanceof Error ? err : new Error("Failed to fetch brands")
      setError(e)
      setEntries([])
      toast.error(e.message)
    } finally {
      setLoading(false)
    }
  }, [criteriaKey, currentPage, pageSize, currentSortField, currentSortDirection]) // eslint-disable-line react-hooks/exhaustive-deps

  useEffect(() => {
    fetchEntries()
  }, [fetchEntries])

  const nextPage = useCallback(() => {
    if (currentPage < totalPages - 1) setCurrentPage((p) => p + 1)
  }, [currentPage, totalPages])

  const previousPage = useCallback(() => {
    if (currentPage > 0) setCurrentPage((p) => p - 1)
  }, [currentPage])

  const setPageSize = useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0)
  }, [])

  const setSort = useCallback((field: string, direction: "asc" | "desc") => {
    setCurrentSortField(field)
    setCurrentSortDirection(direction)
  }, [])

  const setSearchTerm = useCallback((term: string) => {
    setSearchTermState(term)
    setCurrentPage(0)
  }, [])

  const setTypeFilter = useCallback((typeId: string | undefined) => {
    setTypeFilterState(typeId)
    setCurrentPage(0)
  }, [])

  const setShowArchived = useCallback((show: boolean) => {
    setShowArchivedState(show)
    setCurrentPage(0)
  }, [])

  const createEntry = useCallback(
    async (data: CreateBrandRequest): Promise<BrandResponse> => {
      try {
        const newBrand = await createBrand(data)
        toast.success("Brand created successfully")
        await fetchEntries()
        return newBrand
      } catch (err) {
        const e = err instanceof Error ? err : new Error("Failed to create brand")
        toast.error(e.message)
        throw e
      }
    },
    [fetchEntries]
  )

  const archiveEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await archiveBrand(id)
        toast.success("Brand archived")
        await fetchEntries()
      } catch (err) {
        const e = err instanceof Error ? err : new Error("Failed to archive brand")
        toast.error(e.message)
        throw e
      }
    },
    [fetchEntries]
  )

  const restoreEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await restoreBrand(id)
        toast.success("Brand restored")
        await fetchEntries()
      } catch (err) {
        const e = err instanceof Error ? err : new Error("Failed to restore brand")
        toast.error(e.message)
        throw e
      }
    },
    [fetchEntries]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteBrand(id)
        toast.success("Brand deleted")
        await fetchEntries()
      } catch (err) {
        const e = err instanceof Error ? err : new Error("Failed to delete brand")
        toast.error(e.message)
        throw e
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
    searchTerm,
    typeFilter,
    showArchived,
    nextPage,
    previousPage,
    setPageSize,
    setSort,
    setSearchTerm,
    setTypeFilter,
    setShowArchived,
    refetch: fetchEntries,
    createEntry,
    archiveEntry,
    restoreEntry,
    deleteEntry,
  }
}
