"use client"

import * as React from "react"
import type { FormulationResponse, CreateFormulationRequest } from "@/domains/formulation/types"
import type { SortingState, VisibilityState } from "@tanstack/react-table"
import { FormulationFilters } from "./formulation-filters"
import { FormulationDataTable } from "./formulation-data-table"
import { createFormulationColumns } from "@/domains/formulation/lib/formulation-columns"
import { AddEditFormulationDialog } from "./add-edit-formulation-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { useFormulationList } from "@/domains/formulation/hooks/use-formulation-list"
import { useColumnVisibility } from "@/shared/hooks"

/**
 * Debounce utility for search input
 */
function useDebouncedValue<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = React.useState(value)

  React.useEffect(() => {
    const timer = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(timer)
  }, [value, delay])

  return debounced
}

interface FormulationTableViewProps {
  mode: "dashboard" | "selection"
  onRowClick?: (entry: FormulationResponse) => void
  selectedFormulation?: string
  persistColumnVisibility?: boolean
  storageKey?: string
  debounceSearch?: boolean
  initialSorting?: SortingState
  initialPageSize?: number
}

/**
 * Unified Formulation Table View
 *
 * Supports two modes:
 * - Dashboard mode: Full CRUD, debounced search, persistent column visibility
 * - Selection mode: Instant search, ephemeral state, row click callback
 */
export function FormulationTableView({
  mode,
  onRowClick,
  selectedFormulation,
  persistColumnVisibility = mode === "dashboard",
  storageKey = "formulation-column-visibility",
  debounceSearch = mode === "dashboard",
  initialSorting = [{ id: "name", desc: false }],
  initialPageSize = 20,
}: FormulationTableViewProps) {
  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">(
    "STARTS_WITH"
  )

  // Apply debounce only in dashboard mode
  const debouncedSearch = useDebouncedValue(searchTerm.trim(), debounceSearch ? 300 : 0)

  // Table state
  const [sorting, setSorting] = React.useState<SortingState>(initialSorting)

  // Column visibility with optional persistence
  const persistedVisibility = useColumnVisibility(storageKey)
  const localVisibility = React.useState<VisibilityState>({})

  const [columnVisibility, setColumnVisibility] = persistColumnVisibility
    ? persistedVisibility
    : localVisibility

  // Dialog state (dashboard mode only)
  const [isAddEditDialogOpen, setIsAddEditDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [editingEntry, setEditingEntry] = React.useState<FormulationResponse | null>(null)
  const [entryPendingDelete, setEntryPendingDelete] = React.useState<FormulationResponse | null>(
    null
  )

  // Fetch data using shared hook
  const {
    entries = [],
    loading,
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    nextPage,
    previousPage,
    setPageSize,
    setSort,
    createEntry,
    updateEntry,
    deleteEntry,
  } = useFormulationList({
    criteria: {
      searchTerm: debouncedSearch,
      textOperator,
    },
    initialPageSize,
  })

  // Handle sorting changes
  React.useEffect(() => {
    const sortField = sorting[0]?.id || "name"
    const sortDirection = sorting[0]?.desc ? "desc" : "asc"
    setSort(sortField, sortDirection)
  }, [sorting, setSort])

  // CRUD handlers (dashboard mode only)
  const handleCreateRequest = React.useCallback(() => {
    setEditingEntry(null)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleEdit = React.useCallback((entry: FormulationResponse) => {
    setEditingEntry(entry)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleDelete = React.useCallback((entry: FormulationResponse) => {
    setEntryPendingDelete(entry)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleAddEditSubmit = React.useCallback(
    async (data: CreateFormulationRequest) => {
      try {
        if (editingEntry) {
          await updateEntry(editingEntry.id, data)
        } else {
          await createEntry(data)
        }
        setIsAddEditDialogOpen(false)
        setEditingEntry(null)
      } catch {
        // Error handling is done in the hook (toast shown there)
      }
    },
    [editingEntry, createEntry, updateEntry]
  )

  const handleDeleteConfirm = React.useCallback(async () => {
    if (!entryPendingDelete) return

    try {
      await deleteEntry(entryPendingDelete.id)
      setIsDeleteDialogOpen(false)
      setEntryPendingDelete(null)
    } catch {
      // Error handling is done in the hook (toast shown there)
    }
  }, [entryPendingDelete, deleteEntry])

  // Create columns based on mode
  const columns = React.useMemo(
    () =>
      createFormulationColumns({
        mode,
        searchTerm: debouncedSearch,
        selectedFormulation,
        onEdit: mode === "dashboard" ? handleEdit : undefined,
        onDelete: mode === "dashboard" ? handleDelete : undefined,
      }),
    [mode, debouncedSearch, selectedFormulation, handleEdit, handleDelete]
  )

  return (
    <>
      {/* Filters Section */}
      <FormulationFilters
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        textOperator={textOperator}
        onTextOperatorChange={setTextOperator}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        columns={columns}
        onCreateClick={mode === "dashboard" ? handleCreateRequest : undefined}
      />

      {/* Table Section */}
      <FormulationDataTable
        columns={columns}
        data={entries}
        onRowClick={onRowClick}
        globalFilter={searchTerm}
        sorting={sorting}
        onSortingChange={setSorting}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        loading={loading}
        currentPage={currentPage}
        totalPages={totalPages}
        pageSize={pageSize}
        totalElements={totalElements}
        onNextPage={nextPage}
        onPreviousPage={previousPage}
        onPageSizeChange={setPageSize}
      />

      {/* CRUD Dialogs (dashboard mode only) */}
      {mode === "dashboard" && (
        <>
          <AddEditFormulationDialog
            open={isAddEditDialogOpen}
            onOpenChange={setIsAddEditDialogOpen}
            editingEntry={editingEntry}
            onSubmit={handleAddEditSubmit}
          />

          <DeleteConfirmationDialog
            open={isDeleteDialogOpen}
            onOpenChange={setIsDeleteDialogOpen}
            entry={entryPendingDelete}
            onConfirm={handleDeleteConfirm}
            getEntityName={(entry) => entry.name}
            getEntityType={() => "Formulation"}
            warningMessage="This will permanently remove this formulation from the system. This action cannot be undone."
          />
        </>
      )}
    </>
  )
}
