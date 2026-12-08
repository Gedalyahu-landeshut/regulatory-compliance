"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import { useBrandList } from "../hooks/use-brand-list"
import { updateBrand } from "../api/brand"
import { createBrandColumns } from "../lib/brand-columns"
import { BrandFilters } from "./brand-filters"
import { BrandDataTable } from "./brand-data-table"
import { AddEditBrandDialog } from "./add-edit-brand-dialog"
import { DeleteBrandDialog } from "./delete-brand-dialog"
import type { BrandSummaryResponse, CreateBrandRequest } from "../types"

function useDebouncedValue<T>(value: T, delay = 300): T {
  const [debounced, setDebounced] = React.useState(value)
  React.useEffect(() => {
    const t = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(t)
  }, [value, delay])
  return debounced
}

interface BrandTableViewProps {
  mode?: "dashboard" | "selection"
  onRowClick?: (brand: BrandSummaryResponse) => void
}

export function BrandTableView({ mode = "dashboard", onRowClick }: BrandTableViewProps) {
  const router = useRouter()
  const [searchInput, setSearchInput] = React.useState("")
  const debouncedSearch = useDebouncedValue(searchInput, 300)

  const {
    entries,
    loading,
    totalElements,
    currentPage,
    pageSize,
    totalPages,
    typeFilter,
    showArchived,
    setSearchTerm,
    setTypeFilter,
    setShowArchived,
    nextPage,
    previousPage,
    setPageSize,
    createEntry,
    archiveEntry,
    restoreEntry,
    deleteEntry,
    refetch,
  } = useBrandList()

  React.useEffect(() => {
    setSearchTerm(debouncedSearch)
  }, [debouncedSearch, setSearchTerm])

  const [createOpen, setCreateOpen] = React.useState(false)
  const [editingBrand, setEditingBrand] = React.useState<BrandSummaryResponse | null>(null)
  const [deletingBrand, setDeletingBrand] = React.useState<BrandSummaryResponse | null>(null)

  const handleRowClick = React.useCallback(
    (brand: BrandSummaryResponse) => {
      if (onRowClick) {
        onRowClick(brand)
      } else {
        router.push(`/formulation/brands/${brand.id}`)
      }
    },
    [onRowClick, router]
  )

  const handleArchive = React.useCallback(
    async (brand: BrandSummaryResponse) => {
      try {
        await archiveEntry(brand.id)
      } catch {
        // toast handled in hook
      }
    },
    [archiveEntry]
  )

  const handleRestore = React.useCallback(
    async (brand: BrandSummaryResponse) => {
      try {
        await restoreEntry(brand.id)
      } catch {
        // toast handled in hook
      }
    },
    [restoreEntry]
  )

  const columns = React.useMemo(
    () =>
      createBrandColumns({
        mode,
        onRowClick: handleRowClick,
        onEdit: (brand) => setEditingBrand(brand),
        onArchive: handleArchive,
        onRestore: handleRestore,
        onDelete: (brand) => setDeletingBrand(brand),
      }),
    [mode, handleRowClick, handleArchive, handleRestore]
  )

  const handleCreateSubmit = async (data: CreateBrandRequest) => {
    const newBrand = await createEntry(data)
    setCreateOpen(false)
    router.push(`/formulation/brands/${newBrand.id}`)
  }

  const handleEditSubmit = async (data: CreateBrandRequest) => {
    if (!editingBrand) return
    await updateBrand(editingBrand.id, {
      name: data.name,
      brandCode: data.brandCode ?? null,
      brandTypeId: data.brandTypeId,
      comment: data.comment ?? null,
    })
    setEditingBrand(null)
    await refetch()
  }

  const handleDeleteConfirm = async () => {
    if (!deletingBrand) return
    await deleteEntry(deletingBrand.id)
    setDeletingBrand(null)
  }

  const dialogOpen = createOpen || editingBrand !== null

  return (
    <>
      <BrandFilters
        searchTerm={searchInput}
        onSearchChange={setSearchInput}
        typeFilter={typeFilter}
        onTypeFilterChange={setTypeFilter}
        showArchived={showArchived}
        onShowArchivedChange={setShowArchived}
        totalElements={totalElements}
        onCreateClick={() => setCreateOpen(true)}
      />

      <BrandDataTable
        columns={columns}
        data={entries}
        loading={loading}
        currentPage={currentPage}
        totalPages={totalPages}
        pageSize={pageSize}
        totalElements={totalElements}
        onNextPage={nextPage}
        onPreviousPage={previousPage}
        onPageSizeChange={setPageSize}
        onRowClick={handleRowClick}
      />

      <AddEditBrandDialog
        open={dialogOpen}
        onOpenChange={(open) => {
          if (!open) {
            setCreateOpen(false)
            setEditingBrand(null)
          }
        }}
        editingBrand={editingBrand}
        onSubmit={editingBrand ? handleEditSubmit : handleCreateSubmit}
      />

      <DeleteBrandDialog
        open={deletingBrand !== null}
        onOpenChange={(open) => {
          if (!open) setDeletingBrand(null)
        }}
        brand={deletingBrand}
        onConfirm={handleDeleteConfirm}
      />
    </>
  )
}
