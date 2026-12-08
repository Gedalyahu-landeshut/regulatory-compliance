"use client"

import type { Metadata } from "next"
import * as React from "react"
import { useRouter } from "next/navigation"
import type { ColumnFiltersState, SortingState } from "@tanstack/react-table"

import type { Substance } from "@/domains/substances/types"
import { SubstancesTable } from "../components/substances-table"
import { SubstanceFilters } from "../components/substance-filters"
import { createColumns } from "../components/columns"
import { useSubstancesList } from "@/domains/substances/hooks/description/use-substances-list"
import { useColumnVisibility } from "@/shared/hooks"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { TooltipProvider } from "@/shared/ui/tooltip"

function useDebouncedValue<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = React.useState(value)

  React.useEffect(() => {
    const timer = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(timer)
  }, [value, delay])

  return debounced
}

export default function SubstanceManagerPage() {
  const router = useRouter()

  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">("STARTS_WITH")
  const debouncedSearch = useDebouncedValue(searchTerm.trim())
  const [selectedFamilies, setSelectedFamilies] = React.useState<string[]>([])

  // Pagination state
  const [currentPage, setCurrentPage] = React.useState(0)
  const [pageSize, setPageSize] = React.useState(20)

  // Table state
  const [sorting, setSorting] = React.useState<SortingState>([{ id: "euName", desc: false }])

  // Column visibility state with localStorage persistence
  const [columnVisibility, setColumnVisibility] = useColumnVisibility("substances-column-visibility")

  // Delete dialog state
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [substancePendingDelete, setSubstancePendingDelete] = React.useState<Substance | null>(null)

  // Memoize criteria object to prevent infinite re-renders
  // Create stable reference that only changes when actual filter values change
  const searchCriteria = React.useMemo(
    () => ({
      text: debouncedSearch,
      textOperator: debouncedSearch ? textOperator : undefined, // Only include operator when searching
      familyIds: selectedFamilies.length > 0 ? selectedFamilies : undefined,
      sorting: sorting,
      page: currentPage,
      size: pageSize,
    }),
     
    [
      debouncedSearch,
      textOperator,
      selectedFamilies,
      sorting,
      currentPage,
      pageSize,
    ]
  )

  // Use custom hook for data management
  // Note: Filter values are now IDs (UUIDs), not names
  const {
    substances = [],
    loading,
    currentPage: apiCurrentPage,
    totalPages,
    pageSize: apiPageSize,
    totalElements,
    createEntry,
    updateEntry,
    deleteEntry
  } = useSubstancesList(searchCriteria)

  const handleRowView = React.useCallback((substance: Substance) => {
    router.push(`/substances/${substance.id}/description`)
  }, [router])

  const handleDeleteClick = React.useCallback((substance: Substance) => {
    setSubstancePendingDelete(substance)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleDeleteConfirm = React.useCallback(async () => {
    if (!substancePendingDelete) return

    try {
      await deleteEntry(substancePendingDelete.id)
      setIsDeleteDialogOpen(false)
      setSubstancePendingDelete(null)
    } catch (error) {
      // Error handling is done in the hook (toast shown there)
    }
  }, [substancePendingDelete, deleteEntry])

  // Create columns with search term for highlighting
  const columns = React.useMemo(
    () => createColumns({
      onView: handleRowView,
      onDelete: handleDeleteClick,
      searchTerm: debouncedSearch,
    }),
    [handleRowView, handleDeleteClick, debouncedSearch]
  )

  const handleResetFilters = React.useCallback(() => {
    setSearchTerm("")
    setTextOperator("STARTS_WITH")
    setSelectedFamilies([])
    setCurrentPage(0)
  }, [])

  // Pagination handlers
  const handleNextPage = React.useCallback(() => {
    setCurrentPage(prev => prev + 1)
  }, [])

  const handlePreviousPage = React.useCallback(() => {
    setCurrentPage(prev => Math.max(0, prev - 1))
  }, [])

  const handlePageSizeChange = React.useCallback((newSize: number) => {
    setPageSize(newSize)
    setCurrentPage(0) // Reset to first page when changing page size
  }, [])

  // Reset to first page when filters change
  const selectedFamiliesKey = JSON.stringify(selectedFamilies)
  React.useEffect(() => {
    setCurrentPage(0)
  }, [debouncedSearch, selectedFamiliesKey])

  const handleCreateNew = React.useCallback(() => {
    router.push("/substances/new/description")
  }, [router])

  return (
    <TooltipProvider>
      <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
        {/* Header */}
        <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">Substance</h1>

      {/* Content that fills remaining viewport */}
      <div className="flex-1 min-h-0">
        <div className="flex h-full flex-col gap-2">
          {/* Filters */}
          <div className="shrink-0">
            <SubstanceFilters
              searchTerm={searchTerm}
              onSearchChange={setSearchTerm}
              textOperator={textOperator}
              onTextOperatorChange={setTextOperator}
              selectedFamilies={selectedFamilies}
              onSelectedFamiliesChange={setSelectedFamilies}
              columnVisibility={columnVisibility}
              onColumnVisibilityChange={setColumnVisibility}
              columns={columns}
              onCreateNew={handleCreateNew}
              onResetFilters={handleResetFilters}
            />
          </div>

          {/* Table with server-side pagination */}
          <div className="flex-1 min-h-0">
            <SubstancesTable
              columns={columns}
              data={substances}
              columnVisibility={columnVisibility}
              onColumnVisibilityChange={setColumnVisibility}
              loading={loading}
              onRowDoubleClick={handleRowView}
              currentPage={apiCurrentPage}
              totalPages={totalPages}
              pageSize={apiPageSize}
              totalElements={totalElements}
              onPreviousPage={handlePreviousPage}
              onNextPage={handleNextPage}
              onPageSizeChange={handlePageSizeChange}
            />
          </div>
        </div>
      </div>

      {/* Delete Confirmation Dialog */}
      <DeleteConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        entry={substancePendingDelete}
        onConfirm={handleDeleteConfirm}
        getEntityName={(entry) => entry.euName || entry.usName}
        getEntityType={() => "substance"}
        warningMessage="This will permanently remove this substance from the system. This action cannot be undone."
      />
    </div>
    </TooltipProvider>
  )
}
