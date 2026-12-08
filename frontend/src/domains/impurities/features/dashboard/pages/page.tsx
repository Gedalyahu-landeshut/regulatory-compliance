"use client"

import * as React from "react"
import { TooltipProvider } from "@/shared/ui/tooltip"
import { useImpuritiesList } from "@/domains/impurities/hooks/use-impurities-list"
import type { CreateImpurityRequest } from "@/domains/impurities/api/impurities"
import type { Impurity } from "@/domains/impurities/types"
import { ImpuritiesFilters } from "../components/impurities-filters"
import { ImpuritiesTable } from "../components/impurities-table"
import { createImpuritiesColumns } from "../components/impurities-columns"
import { ImpurityFormDialog } from "../components/impurity-form-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { useColumnVisibility } from "@/shared/hooks"

function useDebouncedValue<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = React.useState(value)

  React.useEffect(() => {
    const timer = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(timer)
  }, [value, delay])

  return debounced
}

export default function ImpuritiesPage() {
  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">("STARTS_WITH")
  const debouncedSearch = useDebouncedValue(searchTerm.trim())

  // Column visibility state with localStorage persistence
  const [columnVisibility, setColumnVisibility] = useColumnVisibility("impurities-column-visibility")

  // Dialog state
  const [isFormDialogOpen, setIsFormDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [entryPendingDelete, setEntryPendingDelete] = React.useState<Impurity | null>(null)

  // Use custom hook for data management
  const {
    impurities = [],
    loading,
    totalElements,
    totalPages,
    currentPage,
    pageSize,
    setPageSize,
    nextPage,
    previousPage,
    createEntry,
    deleteEntry,
    refetch,
  } = useImpuritiesList({
    searchTerm: debouncedSearch,
    textOperator,
  })

  // Sort handler
  const handleSortChange = React.useCallback(async (sort: { field: string; direction: "asc" | "desc" } | undefined) => {
    try {
      await refetch(sort)
    } catch (error) {
      console.error("Failed to apply sorting:", error)
    }
  }, [refetch])

  // Page size handler
  const handlePageSizeChange = React.useCallback((size: number) => {
    setPageSize(size)
  }, [setPageSize])

  // Handlers
  const handleCreateClick = React.useCallback(() => {
    setIsFormDialogOpen(true)
  }, [])

  const handleDeleteClick = React.useCallback((entry: Impurity) => {
    setEntryPendingDelete(entry)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleFormSubmit = React.useCallback(
    async (data: CreateImpurityRequest) => {
      await createEntry(data)
      // Success - close dialog
      setIsFormDialogOpen(false)
      // Note: Errors are NOT caught here - they bubble up to the form dialog
      // which displays field-level validation errors under each input
    },
    [createEntry]
  )

  const handleDeleteConfirm = React.useCallback(async () => {
    if (!entryPendingDelete) return

    try {
      await deleteEntry(entryPendingDelete.id)
      setIsDeleteDialogOpen(false)
      setEntryPendingDelete(null)
    } catch (error) {
      // Error handling is done in the hook (toast shown there)
    }
  }, [entryPendingDelete, deleteEntry])

  // Create columns for use in filters component
  const columns = React.useMemo(
    () =>
      createImpuritiesColumns({
        onView: () => {},
        onDelete: handleDeleteClick,
        searchTerm: searchTerm,
      }),
    [handleDeleteClick, searchTerm]
  )

  return (
    <TooltipProvider>
      <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
        {/* Header */}
        <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">Impurity</h1>

        {/* Content that fills remaining viewport */}
        <div className="flex-1 min-h-0">
          <div className="flex h-full flex-col gap-2">
            {/* Filters */}
            <div className="shrink-0">
              <ImpuritiesFilters
                searchTerm={searchTerm}
                onSearchChange={setSearchTerm}
                textOperator={textOperator}
                onTextOperatorChange={setTextOperator}
                onCreateClick={handleCreateClick}
                columnVisibility={columnVisibility}
                onColumnVisibilityChange={setColumnVisibility}
                columns={columns}
              />
            </div>

            {/* Table */}
            <div className="flex-1 min-h-0">
              <ImpuritiesTable
                impurities={impurities}
                searchTerm={searchTerm}
                loading={loading}
                onDeleteClick={handleDeleteClick}
                onSortChange={handleSortChange}
                totalElements={totalElements}
                currentPage={currentPage}
                totalPages={totalPages}
                pageSize={pageSize}
                onPreviousPage={previousPage}
                onNextPage={nextPage}
                onPageSizeChange={handlePageSizeChange}
                columnVisibility={columnVisibility}
                onColumnVisibilityChange={setColumnVisibility}
              />
            </div>
          </div>
        </div>

        {/* Dialogs */}
        <ImpurityFormDialog
          open={isFormDialogOpen}
          onOpenChange={setIsFormDialogOpen}
          editingEntry={null}
          onSubmit={handleFormSubmit}
        />

        <DeleteConfirmationDialog
          open={isDeleteDialogOpen}
          onOpenChange={setIsDeleteDialogOpen}
          entry={entryPendingDelete}
          onConfirm={handleDeleteConfirm}
          getEntityName={(entry) => entry.name}
          getEntityType={() => "impurity"}
          warningMessage="This will permanently remove this impurity from the system. This action cannot be undone."
        />
      </div>
    </TooltipProvider>
  )
}
