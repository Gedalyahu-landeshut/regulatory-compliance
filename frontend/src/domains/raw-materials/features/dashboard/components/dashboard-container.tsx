/**
 * Raw Materials Dashboard Container
 *
 * Main component that integrates all dashboard features:
 * - Filter bar with search and advanced filters
 * - Expandable data table with sorting/visibility (scrolls internally)
 * - Create/Edit dialog
 * - Pagination and state management
 *
 * Layout: Viewport-based (page doesn't scroll, only grid scrolls)
 * Uses h-full to respect the layout wrapper's height constraints (set by /raw-materials/layout.tsx)
 * The layout wrapper ensures no page-level scrolling
 * @see Substances dashboard layout pattern
 */

"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"

import { RawMaterialsTable } from "./raw-materials-table"
import { RawMaterialFilters } from "./raw-material-filters"
import { AddEditRawMaterialDialog } from "./add-edit-raw-material-dialog"
import { DashboardErrorBoundary } from "./dashboard-error-boundary"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

import {
  RawMaterialFilterCriteria,
  createEmptyFilters,
} from "@/domains/raw-materials/models"
import { getInternalStatuses, type InternalStatus } from "@/domains/raw-materials/api/internal-statuses"
import { useRawMaterialList } from "@/domains/raw-materials/hooks/dashboard/use-raw-material-list"
import type { RawMaterial } from "@/domains/raw-materials/models"
import {
  deleteRawMaterialWithCleanup,
  isDeletionSuccessful,
  isPartialDeletionSuccess,
  getDeletionSummaryMessage,
} from "@/domains/raw-materials/services/raw-material-deletion.service"

const FILTERS_SESSION_KEY = "raw-materials-filters"

function loadFiltersFromSession(): RawMaterialFilterCriteria {
  if (typeof window === "undefined") return createEmptyFilters()
  try {
    const stored = sessionStorage.getItem(FILTERS_SESSION_KEY)
    if (stored) return JSON.parse(stored) as RawMaterialFilterCriteria
  } catch {
    // Ignore parse errors
  }
  return createEmptyFilters()
}

/**
 * DashboardContainer Component
 *
 * Orchestrates:
 * - Data fetching and state management via useRawMaterialList hook
 * - Filter state and UI
 * - Dialog state for create/edit operations
 * - Column visibility management
 * - Pagination
 *
 * Layout Strategy: Viewport-based with fixed header and scrollable grid
 * - Page Title: fixed height
 * - Filter bar: sticky, fixed height
 * - Grid: flex-1, scrolls internally (not the page)
 */
export function DashboardContainer() {
  const router = useRouter()

  // Filter state — persisted in sessionStorage so criteria survive navigation
  const [filters, setFilters] = React.useState<RawMaterialFilterCriteria>(loadFiltersFromSession)

  // Sync filter changes to sessionStorage
  React.useEffect(() => {
    try {
      sessionStorage.setItem(FILTERS_SESSION_KEY, JSON.stringify(filters))
    } catch {
      // Ignore storage errors (e.g., private browsing quota)
    }
  }, [filters])
  /**
   * Whether rows are collapsed to one per material (the sub-grid then lists the
   * material's sites). A DISPLAY choice owned here and flipped by the filter
   * panel's switch — deliberately NOT part of `filters`, since it narrows
   * nothing, is never sent to the server and must not count towards the active
   * filter badge.
   *
   * Flipping it does NOT reset the page. Page 0 is forced on a filter change
   * because the current page number is meaningless against a different result
   * set; this toggle re-queries nothing, so the page the user is on still holds
   * the same materials and throwing them back to page 1 would be a punishment
   * for a display preference.
   */
  const [groupByMaterial, setGroupByMaterial] = React.useState(true)

  // Dialog state
  const [isDialogOpen, setIsDialogOpen] = React.useState(false)
  const [editingEntry, setEditingEntry] = React.useState<RawMaterial | null>(null)

  // Delete confirmation dialog state
  const [showDeleteDialog, setShowDeleteDialog] = React.useState(false)
  const [materialToDelete, setMaterialToDelete] = React.useState<RawMaterial | null>(null)

  // Column visibility state
  const [columnVisibility, setColumnVisibility] = React.useState({})

  // Pagination state
  const [currentPage, setCurrentPage] = React.useState(0)
  const [pageSize, setPageSize] = React.useState(50)

  // Internal statuses for filter dropdown
  const [internalStatuses, setInternalStatuses] = React.useState<InternalStatus[]>([])
  const [isLoadingInternalStatuses, setIsLoadingInternalStatuses] = React.useState(false)

  // Load internal statuses on mount (for filter dropdown)
  React.useEffect(() => {
    const loadInternalStatuses = async () => {
      setIsLoadingInternalStatuses(true)
      try {
        const statuses = await getInternalStatuses(0, 100, "code,asc")
        setInternalStatuses(statuses)
      } catch (err) {
        console.error("Error loading internal statuses:", err)
      } finally {
        setIsLoadingInternalStatuses(false)
      }
    }
    loadInternalStatuses()
  }, [])

  // Fetch data using custom hook
  const {
    materials,
    loading,
    error,
    currentPage: apiCurrentPage,
    totalPages: apiTotalPages,
    pageSize: apiPageSize,
    totalElements: apiTotalElements,
    refetch,
    createEntry,
    updateEntry,
    deleteEntry,
  } = useRawMaterialList({
    searchTerm: filters.searchTerm,
    page: currentPage,
    size: pageSize,
    siteCode: filters.siteCode,
    supplierCode: filters.supplierCode,
    rawMaterialCode: filters.rawMaterialCode,
    status: filters.status,
    internalStatusCode: filters.internalStatusCode,
  })

  /**
   * Clear all active filters
   */
  const handleClearFilters = () => {
    setFilters(createEmptyFilters())
    setCurrentPage(0)
  }

  /**
   * Handle advanced filters apply
   * Reset to page 0 when filters change
   */
  const handleApplyAdvancedFilters = () => {
    setCurrentPage(0)
  }

  /**
   * Handle create button click
   */
  const handleCreate = () => {
    setEditingEntry(null)
    setIsDialogOpen(true)
  }

  /**
   * Handle form submission (create/update)
   */
  const handleFormSubmit = async (data: any) => {
    try {
      if (editingEntry) {
        await updateEntry(editingEntry.rawMaterialId, data)
        toast.success("Material updated successfully")
      } else {
        await createEntry(data)
        toast.success("Material created successfully")
      }
      setIsDialogOpen(false)
      setEditingEntry(null)
      setCurrentPage(0)
      await refetch()
    } catch (error) {
      // Error already handled in hook with toast
      console.error("Form submission error:", error)
    }
  }

  /**
   * Handle edit button click
   */
  const handleEdit = (material: RawMaterial) => {
    setEditingEntry(material)
    setIsDialogOpen(true)
  }

  /**
   * Handle delete button click
   */
  const handleDelete = (material: RawMaterial) => {
    setMaterialToDelete(material)
    setShowDeleteDialog(true)
  }

  /**
   * Confirm delete action
   */
  const handleConfirmDelete = async () => {
    if (!materialToDelete) return

    try {
      // Use service to delete with proper cleanup of related data
      const response = await deleteRawMaterialWithCleanup(materialToDelete.rawMaterialId)

      // Show appropriate toast based on deletion success level
      if (isDeletionSuccessful(response)) {
        // Full success
        toast.success(
          `✅ "${materialToDelete.commercialName}" deleted successfully`
        )
      } else if (isPartialDeletionSuccess(response)) {
        // Partial success - material deleted but some cleanup failed
        toast.warning(
          `⚠️ Material deleted, but ${response.errors.length} cleanup error(s) occurred`
        )
      } else {
        // Complete failure
        toast.error(`❌ Failed to delete material`)
        return // Don't close dialog on failure
      }

      setShowDeleteDialog(false)
      setMaterialToDelete(null)
      setCurrentPage(0)
      await refetch()
    } catch (error) {
      // Error already logged in service
      console.error("Delete error:", error)
      toast.error("Failed to delete material")
    }
  }

  return (
    <div className="flex flex-col h-[calc(100vh-3rem)] -mx-4 sm:-mx-6 lg:-mx-8 -mb-4 sm:-mb-6 lg:-mb-8">
      {/* Page Title */}
      <div className="bg-white px-6 py-3 shrink-0">
        <h1 className="text-2xl font-semibold text-slate-900">Raw Materials</h1>
      </div>

      {/* Sticky Filter Bar with Create Button */}
      <div className="px-6 bg-white shrink-0">
        <RawMaterialFilters
          filters={filters}
          onFiltersChange={setFilters}
          onApplyAdvancedFilters={handleApplyAdvancedFilters}
          enableGrouping={true}
          groupByMaterial={groupByMaterial}
          onGroupByMaterialChange={setGroupByMaterial}
          columnVisibility={columnVisibility}
          onColumnVisibilityChange={setColumnVisibility}
          internalStatuses={internalStatuses}
          isLoadingInternalStatuses={isLoadingInternalStatuses}
          actionButton={
            <Button
              onClick={() => {
                setEditingEntry(null)
                setIsDialogOpen(true)
              }}
              className="gap-2 shrink-0 h-10"
            >
              <Plus className="h-4 w-4" />
              Create
            </Button>
          }
        />
      </div>

      {/* Grid Container - Flex-1, scrolls internally */}
      <div className="flex-1 min-h-0 overflow-hidden bg-white flex flex-col">
        {/* Main Grid */}
        <div className="flex-1 min-h-0 overflow-hidden px-6 pb-2">
          <RawMaterialsTable
            data={materials}
            groupByMaterial={groupByMaterial}
            loading={loading}
            emptyMessage="No raw materials found"
            columnVisibility={columnVisibility}
            onColumnVisibilityChange={setColumnVisibility}
            onEdit={handleEdit}
            onDelete={handleDelete}
            currentPage={apiCurrentPage}
            totalPages={apiTotalPages}
            pageSize={apiPageSize}
            totalElements={apiTotalElements}
            onPreviousPage={() => setCurrentPage(Math.max(0, currentPage - 1))}
            onNextPage={() => setCurrentPage(currentPage + 1)}
            onPageSizeChange={setPageSize}
          />
        </div>
      </div>

      {/* Create/Edit Dialog */}
      <AddEditRawMaterialDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        editingEntry={editingEntry}
        onSubmit={handleFormSubmit}
        onCreateSuccess={refetch}
        onEditSuccess={refetch}
      />

      {/* Delete Confirmation Dialog */}
      <DeleteConfirmationDialog
        open={showDeleteDialog}
        onOpenChange={(open) => {
          setShowDeleteDialog(open)
          if (!open) setMaterialToDelete(null)
        }}
        entry={materialToDelete}
        onConfirm={handleConfirmDelete}
        title="Delete Raw Material"
        getEntityName={(material) => material.commercialName}
        getEntityType={() => "raw material"}
      />
    </div>
  )
}
