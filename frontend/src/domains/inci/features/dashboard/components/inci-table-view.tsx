"use client"

import * as React from "react"
import type { InciResponse, CreateInciRequest } from "@/domains/inci/types"
import type { SortingState, VisibilityState } from "@tanstack/react-table"
import { InciFilters } from "./inci-filters"
import { InciDataTable } from "./inci-data-table"
import { createInciColumns } from "@/domains/inci/lib/inci-columns"
import { AddEditInciDialog } from "./add-edit-inci-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { useInciList } from "@/domains/inci/hooks/use-inci-list"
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

interface InciTableViewProps {
  /**
   * Mode determines behavior and UI elements
   * - "dashboard": Full CRUD with persistence, debounced search, actions column
   * - "selection": Selection mode with instant search, onRowClick, selection indicator
   */
  mode: "dashboard" | "selection"

  /**
   * Row click handler (selection mode only)
   * In dashboard mode, this is ignored as rows navigate via router
   */
  onRowClick?: (inci: InciResponse) => void

  /**
   * Currently selected INCI name (selection mode only)
   * Shows visual indicator in table
   */
  selectedInci?: string

  /**
   * Enable localStorage persistence for column visibility
   * Defaults to true for dashboard, false for selection
   */
  persistColumnVisibility?: boolean

  /**
   * localStorage key for persisting column visibility
   * Only used if persistColumnVisibility is true
   */
  storageKey?: string

  /**
   * Enable debounced search
   * Defaults to true for dashboard, false for selection
   */
  debounceSearch?: boolean

  /**
   * Initial sorting state
   * Defaults to [{ id: "name", desc: false }]
   */
  initialSorting?: SortingState

  /**
   * Initial page size
   * Defaults to 20
   */
  initialPageSize?: number
}

/**
 * Unified INCI Table View
 *
 * A single component that serves as both:
 * 1. INCI Dashboard table (mode="dashboard")
 * 2. INCI Selector dialog table (mode="selection")
 *
 * This component eliminates code duplication by adapting its behavior
 * based on the `mode` prop.
 *
 * Dashboard Mode Features:
 * - Debounced search (300ms)
 * - localStorage persistence for column visibility
 * - CRUD operations (add/edit/delete dialogs)
 * - Actions and audit columns
 * - Create button in filters
 *
 * Selection Mode Features:
 * - Instant search (no debounce)
 * - Ephemeral state (no persistence)
 * - Selection indicator column
 * - Row click callback
 * - No CRUD operations
 *
 * @example Dashboard mode
 * ```tsx
 * <InciTableView mode="dashboard" />
 * ```
 *
 * @example Selection mode
 * ```tsx
 * <InciTableView
 *   mode="selection"
 *   selectedInci={selectedInci}
 *   onRowClick={handleRowClick}
 * />
 * ```
 */
export function InciTableView({
  mode,
  onRowClick,
  selectedInci,
  persistColumnVisibility = mode === "dashboard",
  storageKey = "inci-column-visibility",
  debounceSearch = mode === "dashboard",
  initialSorting = [{ id: "name", desc: false }],
  initialPageSize = 20,
}: InciTableViewProps) {
  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">("STARTS_WITH")
  const [euSourceFilter, setEuSourceFilter] = React.useState("")
  const [usSourceFilter, setUsSourceFilter] = React.useState("")

  // Apply debounce only in dashboard mode
  const debouncedSearch = useDebouncedValue(searchTerm.trim(), debounceSearch ? 300 : 0)

  // Table state
  const [sorting, setSorting] = React.useState<SortingState>(initialSorting)

  // Column visibility with optional persistence
  // Always call both hooks unconditionally to satisfy rules of hooks
  const persistedVisibility = useColumnVisibility(storageKey)
  const localVisibility = React.useState<VisibilityState>({})

  // Choose which one to use based on the mode
  const [columnVisibility, setColumnVisibility] = persistColumnVisibility
    ? persistedVisibility
    : localVisibility

  // Dialog state (dashboard mode only)
  const [isAddEditDialogOpen, setIsAddEditDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [editingEntry, setEditingEntry] = React.useState<InciResponse | null>(null)
  const [entryPendingDelete, setEntryPendingDelete] = React.useState<InciResponse | null>(null)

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
  } = useInciList({
    criteria: {
      searchTerm: debouncedSearch,
      textOperator,
      euInventorySource: euSourceFilter || undefined,
      usInventorySource: usSourceFilter || undefined,
    },
    initialPageSize,
  })

  // Handle sorting changes
  React.useEffect(() => {
    const sortField = sorting[0]?.id || "name"
    const sortDirection = sorting[0]?.desc ? "desc" : "asc"
    setSort(sortField, sortDirection)
  }, [sorting, setSort])

  // Extract unique source values for filters
  const euSources = React.useMemo(() => {
    if (!entries || !Array.isArray(entries)) return []
    const values = entries.map((entry) => entry.euInventorySource).filter(Boolean)
    return Array.from(new Set(values)).sort((a, b) =>
      a.localeCompare(b, "en", { sensitivity: "base" })
    )
  }, [entries])

  const usSources = React.useMemo(() => {
    if (!entries || !Array.isArray(entries)) return []
    const values = entries.map((entry) => entry.usInventorySource).filter(Boolean)
    return Array.from(new Set(values)).sort((a, b) =>
      a.localeCompare(b, "en", { sensitivity: "base" })
    )
  }, [entries])

  // CRUD handlers (dashboard mode only)
  const handleCreateRequest = React.useCallback(() => {
    setEditingEntry(null)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleEdit = React.useCallback((entry: InciResponse) => {
    setEditingEntry(entry)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleDelete = React.useCallback((entry: InciResponse) => {
    setEntryPendingDelete(entry)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleAddEditSubmit = React.useCallback(
    async (data: CreateInciRequest) => {
      try {
        if (editingEntry) {
          await updateEntry(editingEntry.id, data)
        } else {
          await createEntry(data)
        }
        setIsAddEditDialogOpen(false)
        setEditingEntry(null)
      } catch (error) {
        // Error handling is done in the hook (toast shown there)
        // Just keep dialog open on error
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
    } catch (error) {
      // Error handling is done in the hook (toast shown there)
      // Just keep dialog open on error
    }
  }, [entryPendingDelete, deleteEntry])

  // Create columns based on mode
  const columns = React.useMemo(
    () =>
      createInciColumns({
        mode,
        searchTerm: debouncedSearch,
        selectedInci,
        onEdit: mode === "dashboard" ? handleEdit : undefined,
        onDelete: mode === "dashboard" ? handleDelete : undefined,
      }),
    [mode, debouncedSearch, selectedInci, handleEdit, handleDelete]
  )

  return (
    <>
      {/* Filters Section */}
      <InciFilters
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        textOperator={textOperator}
        onTextOperatorChange={setTextOperator}
        euSourceFilter={euSourceFilter}
        onEuSourceFilterChange={setEuSourceFilter}
        usSourceFilter={usSourceFilter}
        onUsSourceFilterChange={setUsSourceFilter}
        euSources={euSources}
        usSources={usSources}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        columns={columns}
        // Only show create button in dashboard mode
        onCreateClick={mode === "dashboard" ? handleCreateRequest : undefined}
      />

      {/* Table Section */}
      <InciDataTable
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
          <AddEditInciDialog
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
            getEntityType={() => "INCI entry"}
            warningMessage="This will permanently remove this INCI entry from the system. This action cannot be undone."
          />
        </>
      )}
    </>
  )
}
