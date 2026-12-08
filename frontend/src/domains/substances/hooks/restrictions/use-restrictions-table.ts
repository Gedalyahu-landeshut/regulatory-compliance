"use client"

import { useState, useCallback, useMemo } from "react"
import { toast } from "sonner"
import type { ColumnFiltersState, RowSelectionState, VisibilityState } from "@tanstack/react-table"

import type { RestrictionData } from "@/domains/substances/api/restrictions"
import { useRestrictions } from "./use-restrictions"

/**
 * useRestrictionsTable Hook
 *
 * Manages all UI state and logic for the restrictions table:
 * - Dialog state (add, edit, duplicate)
 * - Filter state
 * - Row selection
 * - Form submission
 * - Basic row operations (add, edit, duplicate, delete)
 *
 * Separates business logic from presentation components
 */
export function useRestrictionsTable(substanceId: string) {
  // Data management from restrictions hook
  const { restrictions, total, totalPages, currentPage, pageSize, loading, error, create, update, remove, refetch } = useRestrictions(substanceId)

  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = useState(false)
  const [editingRestriction, setEditingRestriction] = useState<RestrictionData | null>(null)
  const [dialogMode, setDialogMode] = useState<"add" | "edit" | "duplicate">("add")
  const [isSubmitting, setIsSubmitting] = useState(false)

  // Selection state
  const [rowSelection, setRowSelection] = useState<RowSelectionState>({})

  // Column visibility state
  const [columnVisibility, setColumnVisibility] = useState<VisibilityState>({})

  // Filter state
  const [columnFilters, setColumnFilters] = useState<ColumnFiltersState>([])
  const [geographicAreaFilter, setGeographicAreaFilter] = useState<string>("all")
  const [applicationFilter, setApplicationFilter] = useState<string>("all")

  // Calculate unique values for filter dropdowns
  const uniqueGeographicAreas = useMemo(() => {
    const areas = new Set(restrictions.map((r) => r.country?.code || r.country?.name || "Unknown"))
    return Array.from(areas).sort()
  }, [restrictions])

  const uniqueApplications = useMemo(() => {
    const apps = new Set(
      restrictions.flatMap((r) => r.applications?.map((app) => app.name) || [])
    )
    return Array.from(apps).sort()
  }, [restrictions])

  // Update column filters when filter dropdowns change
  const updateColumnFilters = useCallback(() => {
    const filters: ColumnFiltersState = []

    if (geographicAreaFilter !== "all") {
      filters.push({ id: "country", value: geographicAreaFilter })
    }

    if (applicationFilter !== "all") {
      filters.push({ id: "applications", value: applicationFilter })
    }

    setColumnFilters(filters)
  }, [geographicAreaFilter, applicationFilter])

  // Handler: Add new restriction
  const handleAddNew = useCallback(() => {
    setEditingRestriction(null)
    setDialogMode("add")
    setIsDialogOpen(true)
  }, [])

  // Handler: Edit restriction
  const handleEdit = useCallback((restriction: RestrictionData) => {
    setEditingRestriction(restriction)
    setDialogMode("edit")
    setIsDialogOpen(true)
  }, [])

  // Handler: Duplicate restriction (internal - same substance)
  const handleDuplicate = useCallback((restriction: RestrictionData) => {
    setEditingRestriction(restriction)
    setDialogMode("duplicate")
    setIsDialogOpen(true)
  }, [])

  // Delete dialog state
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [deletingRestriction, setDeletingRestriction] = useState<RestrictionData | null>(null)

  // Handler: Request delete (opens confirmation dialog)
  const handleDelete = useCallback((restriction: RestrictionData) => {
    setDeletingRestriction(restriction)
    setIsDeleteDialogOpen(true)
  }, [])

  // Handler: Confirm delete
  const handleDeleteConfirm = useCallback(async () => {
    if (!deletingRestriction) return
    try {
      await remove(deletingRestriction.id)
      toast.success("Restriction deleted successfully")
      setIsDeleteDialogOpen(false)
      setDeletingRestriction(null)
    } catch {
      toast.error("Failed to delete restriction")
    }
  }, [deletingRestriction, remove])

  // Handler: Form submission (create/update/duplicate)
  const handleFormSubmit = useCallback(
    async (data: any) => {
      try {
        setIsSubmitting(true)

        // Map form field names to backend API field names
        // Only include fields that are set in the form - omit explicit nulls to avoid database type inference issues
        const payload: any = {
          countryCode: data.geographicArea,
          substanceRestrictionType: data.restrictionType,
          maximumPercentage: data.maxPercentage ? parseFloat(data.maxPercentage) : null,
          applicationIds: data.applicationsAndUses || [],
        }

        // Only add optional fields if they have values
        if (data.applicationAndUseNotes) payload.applicationAndUseNotes = data.applicationAndUseNotes
        if (data.observations) payload.observations = data.observations
        if (data.internalComment) payload.internalComment = data.internalComment
        if (data.labelingRequirements) payload.labelingRequirements = data.labelingRequirements
        if (data.regulatoryReference) payload.regulatoryReference = data.regulatoryReference
        if (data.dateOfRevision) {
          // Convert Date to ISO-8601 format (YYYY-MM-DD) using local time (not UTC)
          const date = data.dateOfRevision instanceof Date ? data.dateOfRevision : new Date(data.dateOfRevision)
          // Use pad to ensure zero-padding for month and day
          const year = date.getFullYear()
          const month = String(date.getMonth() + 1).padStart(2, '0')
          const day = String(date.getDate()).padStart(2, '0')
          payload.dateOfRevision = `${year}-${month}-${day}`
        }

        if (dialogMode === "edit" && editingRestriction) {
          await update(editingRestriction.id, payload)
          toast.success("Restriction updated successfully")
        } else if (dialogMode === "duplicate") {
          await create(payload)
          toast.success("Restriction duplicated successfully")
        } else {
          await create(payload)
          toast.success("Restriction created successfully")
        }

        setIsDialogOpen(false)
        setEditingRestriction(null)
      } catch (error) {
        const errorMessage =
          dialogMode === "edit"
            ? "Failed to update restriction"
            : dialogMode === "duplicate"
            ? "Failed to duplicate restriction"
            : "Failed to create restriction"
        toast.error(errorMessage)
        console.error(error)
      } finally {
        setIsSubmitting(false)
      }
    },
    [dialogMode, editingRestriction, create, update]
  )

  // Handler: Close dialog
  const handleCloseDialog = useCallback(() => {
    setIsDialogOpen(false)
    setEditingRestriction(null)
  }, [])

  // Pagination handlers
  const handleNextPage = useCallback(() => {
    refetch({ page: currentPage + 1 })
  }, [currentPage, refetch])

  const handlePreviousPage = useCallback(() => {
    refetch({ page: currentPage - 1 })
  }, [currentPage, refetch])

  const handlePageSizeChange = useCallback((size: number) => {
    refetch({ page: 0, size })
  }, [refetch])

  return {
    // Data
    restrictions,
    count: total,
    loading,
    error,

    // Pagination
    currentPage,
    totalPages,
    pageSize,
    totalElements: total,

    // Dialog state
    isDialogOpen,
    setIsDialogOpen,
    editingRestriction,
    setEditingRestriction,
    dialogMode,
    setDialogMode,
    isSubmitting,

    // Selection state
    rowSelection,
    setRowSelection,

    // Column visibility state
    columnVisibility,
    setColumnVisibility,

    // Filter state
    columnFilters,
    setColumnFilters,
    geographicAreaFilter,
    setGeographicAreaFilter,
    applicationFilter,
    setApplicationFilter,
    uniqueGeographicAreas,
    uniqueApplications,
    updateColumnFilters,

    // Delete dialog state
    isDeleteDialogOpen,
    setIsDeleteDialogOpen,
    deletingRestriction,

    // Handlers
    handleAddNew,
    handleEdit,
    handleDuplicate,
    handleDelete,
    handleDeleteConfirm,
    handleFormSubmit,
    handleCloseDialog,
    handleNextPage,
    handlePreviousPage,
    handlePageSizeChange,
  }
}
