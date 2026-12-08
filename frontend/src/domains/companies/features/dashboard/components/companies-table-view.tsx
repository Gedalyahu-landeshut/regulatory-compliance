"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import type { CompaniesResponse, CreateCompaniesRequest, CompanyType } from "@/domains/companies/types"
import type { SortingState, VisibilityState } from "@tanstack/react-table"
import { CompaniesFilters } from "./companies-filters"
import { CompaniesDataTable } from "./companies-data-table"
import { createCompaniesColumns } from "@/domains/companies/lib/companies-columns"
import { AddEditCompaniesDialog } from "./add-edit-companies-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { useCompaniesList } from "@/domains/companies/hooks/use-companies-list"
import { useColumnVisibility } from "@/shared/hooks"

function useDebouncedValue<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = React.useState(value)

  React.useEffect(() => {
    const timer = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(timer)
  }, [value, delay])

  return debounced
}

interface CompaniesTableViewProps {
  mode: "dashboard" | "selection"
  onRowClick?: (entry: CompaniesResponse) => void
  selectedCompanies?: string
  persistColumnVisibility?: boolean
  storageKey?: string
  debounceSearch?: boolean
  initialSorting?: SortingState
  initialPageSize?: number
}

export function CompaniesTableView({
  mode,
  onRowClick,
  selectedCompanies,
  persistColumnVisibility = mode === "dashboard",
  storageKey = "companies-column-visibility",
  debounceSearch = mode === "dashboard",
  initialSorting = [{ id: "name", desc: false }],
  initialPageSize = 20,
}: CompaniesTableViewProps) {
  const router = useRouter()

  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">(
    "STARTS_WITH"
  )
  const [selectedTypes, setSelectedTypes] = React.useState<CompanyType[]>([])

  const debouncedSearch = useDebouncedValue(searchTerm.trim(), debounceSearch ? 300 : 0)

  // Table state
  const [sorting, setSorting] = React.useState<SortingState>(initialSorting)

  // Column visibility
  const persistedVisibility = useColumnVisibility(storageKey)
  const localVisibility = React.useState<VisibilityState>({})
  const [columnVisibility, setColumnVisibility] = persistColumnVisibility
    ? persistedVisibility
    : localVisibility

  // Dialog state
  const [isAddEditDialogOpen, setIsAddEditDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [editingEntry, setEditingEntry] = React.useState<CompaniesResponse | null>(null)
  const [entryPendingDelete, setEntryPendingDelete] = React.useState<CompaniesResponse | null>(null)

  // Fetch data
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
  } = useCompaniesList({
    criteria: {
      searchTerm: debouncedSearch,
      textOperator,
      companyTypes: selectedTypes.length > 0 ? selectedTypes : undefined,
    },
    initialPageSize,
  })

  // Sorting sync
  React.useEffect(() => {
    const sortField = sorting[0]?.id || "name"
    const sortDirection = sorting[0]?.desc ? "desc" : "asc"
    setSort(sortField, sortDirection)
  }, [sorting, setSort])

  // Row click → navigate to detail
  const handleRowClick = React.useCallback(
    (entry: CompaniesResponse) => {
      if (onRowClick) {
        onRowClick(entry)
      } else if (mode === "dashboard") {
        router.push(`/companies/${entry.id}`)
      }
    },
    [mode, onRowClick, router]
  )

  // CRUD handlers
  const handleCreateRequest = React.useCallback(() => {
    setEditingEntry(null)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleEdit = React.useCallback((entry: CompaniesResponse) => {
    setEditingEntry(entry)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleDelete = React.useCallback((entry: CompaniesResponse) => {
    setEntryPendingDelete(entry)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleAddEditSubmit = React.useCallback(
    async (data: CreateCompaniesRequest) => {
      try {
        if (editingEntry) {
          await updateEntry(editingEntry.id, data)
        } else {
          await createEntry(data)
        }
        setIsAddEditDialogOpen(false)
        setEditingEntry(null)
      } catch {
        // Error handling in hook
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
      // Error handling in hook
    }
  }, [entryPendingDelete, deleteEntry])

  const columns = React.useMemo(
    () =>
      createCompaniesColumns({
        mode,
        searchTerm: debouncedSearch,
        selectedCompanies,
        onEdit: mode === "dashboard" ? handleEdit : undefined,
        onDelete: mode === "dashboard" ? handleDelete : undefined,
      }),
    [mode, debouncedSearch, selectedCompanies, handleEdit, handleDelete]
  )

  return (
    <>
      <CompaniesFilters
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        textOperator={textOperator}
        onTextOperatorChange={setTextOperator}
        selectedTypes={selectedTypes}
        onSelectedTypesChange={setSelectedTypes}
        onResetFilters={() => {
          setSearchTerm("")
          setSelectedTypes([])
        }}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        columns={columns}
        onCreateClick={mode === "dashboard" ? handleCreateRequest : undefined}
      />

      <CompaniesDataTable
        columns={columns}
        data={entries}
        onRowClick={handleRowClick}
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

      {mode === "dashboard" && (
        <>
          <AddEditCompaniesDialog
            open={isAddEditDialogOpen}
            onOpenChange={setIsAddEditDialogOpen}
            editingEntry={editingEntry}
            onSubmit={handleAddEditSubmit}
            allCompanies={entries}
          />

          <DeleteConfirmationDialog
            open={isDeleteDialogOpen}
            onOpenChange={setIsDeleteDialogOpen}
            entry={entryPendingDelete}
            onConfirm={handleDeleteConfirm}
            getEntityName={(entry) => entry.name}
            getEntityType={() => "Company"}
            warningMessage="This will permanently remove this company and all associated sites and contacts. This action cannot be undone."
          />
        </>
      )}
    </>
  )
}
