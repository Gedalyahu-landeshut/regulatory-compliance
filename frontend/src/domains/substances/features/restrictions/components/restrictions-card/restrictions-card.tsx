"use client"

import * as React from "react"
import type { VisibilityState } from "@tanstack/react-table"
import { useReactTable, getCoreRowModel, getFilteredRowModel, flexRender } from "@tanstack/react-table"

import { useRestrictionsTable } from "@/domains/substances/hooks/restrictions/use-restrictions-table"
import { useRestrictionsCopyDialog } from "@/domains/substances/hooks/restrictions/use-restrictions-copy-dialog"
import { useRestrictionsReferenceData } from "@/domains/substances/hooks/restrictions/use-restrictions-reference-data"
import { createRestrictionsColumns } from "../restrictions-columns"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { AddEditRestrictionDialog } from "../add-edit-restriction-dialog"
import { RestrictionsFilters } from "../restrictions-filters"
import { CopyRestrictionsDialog } from "./copy-restrictions-dialog"
import { CopyProgressDialog } from "./copy-progress-dialog"
import { CopyResultsDialog } from "./copy-results-dialog"
import { TablePagination } from "@/shared/components/table-pagination"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"

interface RestrictionsCardProps {
  substanceId: string
}

/**
 * RestrictionsCard Component (Dumb Component)
 *
 * Pure presentation component for restrictions table.
 * All business logic is managed by hooks:
 * - useRestrictionsTable: Main table logic
 * - useRestrictionsCopyDialog: Copy dialog logic
 * - useRestrictionsReferenceData: Reference data
 */
export function RestrictionsCard({ substanceId }: RestrictionsCardProps) {
  // Main table logic
  const tableState = useRestrictionsTable(substanceId)
  const {
    restrictions,
    count,
    loading,
    error,
    currentPage,
    totalPages,
    pageSize,
    totalElements,
    isDialogOpen,
    setIsDialogOpen,
    editingRestriction,
    dialogMode,
    isSubmitting,
    rowSelection,
    setRowSelection,
    columnVisibility,
    setColumnVisibility,
    columnFilters,
    setColumnFilters,
    geographicAreaFilter,
    setGeographicAreaFilter,
    applicationFilter,
    setApplicationFilter,
    uniqueGeographicAreas,
    uniqueApplications,
    updateColumnFilters,
    handleAddNew,
    handleEdit,
    handleDuplicate,
    handleDelete,
    handleFormSubmit,
    handleCloseDialog,
    handleNextPage,
    handlePreviousPage,
    handlePageSizeChange,
    isDeleteDialogOpen,
    setIsDeleteDialogOpen,
    deletingRestriction,
    handleDeleteConfirm,
  } = tableState

  // Copy dialog logic
  const copyState = useRestrictionsCopyDialog(substanceId)
  const {
    selectedSubstances,
    setSelectedSubstances,
    substancesForCopy,
    isLoadingSubstances,
    searchTerm,
    setSearchTerm,
    isProgressDialogOpen,
    setIsProgressDialogOpen,
    copyProgress,
    isResultsDialogOpen,
    setIsResultsDialogOpen,
    copyResults,
    handleOpenCopyDialog,
    handleCloseCopyDialog,
    handleCopyRestrictions,
    handleCloseResultsDialog,
  } = copyState

  // Reference data
  const {
    countries: countriesRaw,
    restrictionTypes: restrictionTypesRaw,
    applicationsAndUses: applicationsAndUsesRaw,
    loading: refDataLoading,
    error: refDataError,
  } = useRestrictionsReferenceData()

  // Transform reference data to match dialog expected format
  const countries = React.useMemo(
    () => countriesRaw.map((c) => ({ label: c.label || c.name || "", value: c.value || c.code || "" })),
    [countriesRaw]
  )

  const restrictionTypes = React.useMemo(
    () => restrictionTypesRaw.map((r) => ({ label: r.label || r.name || "", value: r.value || r.code || "" })),
    [restrictionTypesRaw]
  )

  const applicationsAndUses = React.useMemo(
    () => applicationsAndUsesRaw.map((a) => ({ label: a.label || a.name || "", value: a.value || a.id || "" })),
    [applicationsAndUsesRaw]
  )

  // Create columns with action handlers
  const columns = React.useMemo(
    () => createRestrictionsColumns(handleEdit, handleDuplicate, handleDelete),
    [handleEdit, handleDuplicate, handleDelete]
  )

  // Create TanStack table instance with server-side pagination
  const table = useReactTable({
    data: restrictions,
    columns,
    getCoreRowModel: getCoreRowModel(),
    getFilteredRowModel: getFilteredRowModel(),
    onRowSelectionChange: setRowSelection,
    onColumnFiltersChange: setColumnFilters,
    onColumnVisibilityChange: setColumnVisibility,
    state: {
      rowSelection,
      columnFilters,
      columnVisibility,
    },
    manualPagination: true, // Server-side pagination
    pageCount: totalPages,
  })

  // Update filters when dropdown changes
  React.useEffect(() => {
    updateColumnFilters()
  }, [geographicAreaFilter, applicationFilter, updateColumnFilters])

  // Calculate selected rows count
  const selectedRestrictions = table.getFilteredSelectedRowModel().rows.map((row) => row.original)

  // Loading state
  if (loading || refDataLoading) return <CardSkeleton />

  // Error state
  if (error || refDataError) {
    return (
      <Card>
        <CardContent className="pt-6">
          <div className="text-sm text-destructive">
            Error: {error?.message || refDataError?.message}
          </div>
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <Card>
        <CardHeader>
          <CardTitle className="text-base">Regulatory Restrictions</CardTitle>
        </CardHeader>
        <CardContent className="space-y-4">
          {/* Filters with column visibility and action buttons */}
          <RestrictionsFilters
            geographicAreaFilter={geographicAreaFilter}
            onGeographicAreaFilterChange={setGeographicAreaFilter}
            applicationFilter={applicationFilter}
            onApplicationFilterChange={setApplicationFilter}
            uniqueGeographicAreas={uniqueGeographicAreas}
            uniqueApplications={uniqueApplications}
            table={table}
            onAddNew={handleAddNew}
            onCopy={handleOpenCopyDialog}
            selectedCount={Object.keys(rowSelection).length}
          />

          {/* Table container */}
          <div className="rounded-md border">
            <Table>
              <TableHeader className="bg-slate-50/50">
                  {table.getHeaderGroups().map((headerGroup) => (
                    <TableRow key={headerGroup.id} className="hover:bg-slate-50/50">
                      {headerGroup.headers.map((header) => (
                        <TableHead key={header.id} className="font-semibold">
                          {header.isPlaceholder
                            ? null
                            : flexRender(header.column.columnDef.header, header.getContext())}
                        </TableHead>
                      ))}
                    </TableRow>
                  ))}
                </TableHeader>
                <TableBody>
                  {table.getRowModel().rows?.length ? (
                    table.getRowModel().rows.map((row) => (
                      <TableRow key={row.id} data-state={row.getIsSelected() && "selected"}>
                        {row.getVisibleCells().map((cell) => (
                          <TableCell key={cell.id}>
                            {flexRender(cell.column.columnDef.cell, cell.getContext())}
                          </TableCell>
                        ))}
                      </TableRow>
                    ))
                  ) : (
                    <TableRow>
                      <TableCell colSpan={columns.length} className="text-center py-8">
                        <p className="text-sm text-muted-foreground">
                          No restrictions defined. Click &quot;Add Restriction&quot; to create one.
                        </p>
                      </TableCell>
                    </TableRow>
                  )}
              </TableBody>
            </Table>
          </div>

          {/* Table Pagination Component (same as INCI table) */}
          <TablePagination
            currentPage={currentPage}
            totalPages={totalPages}
            pageSize={pageSize}
            totalElements={totalElements}
            onPreviousPage={handlePreviousPage}
            onNextPage={handleNextPage}
            onPageSizeChange={handlePageSizeChange}
            loading={loading}
          />
        </CardContent>
      </Card>

      {/* Add/Edit Restriction Dialog */}
      <AddEditRestrictionDialog
        open={isDialogOpen}
        onOpenChange={setIsDialogOpen}
        mode={dialogMode}
        editingRestriction={editingRestriction}
        countries={countries}
        restrictionTypes={restrictionTypes}
        applicationsAndUses={applicationsAndUses}
        isSubmitting={isSubmitting}
        onSubmit={handleFormSubmit}
      />

      {/* Delete Confirmation Dialog */}
      <DeleteConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        entry={deletingRestriction}
        onConfirm={handleDeleteConfirm}
        getEntityName={(r) => {
          const country = r.country?.name || "Unknown"
          const type = r.substanceRestrictionType || ""
          return `${country} — ${type}`
        }}
        getEntityType={() => "Restriction"}
        warningMessage="This will permanently remove this restriction."
      />

      {/* Copy to Other Substances Dialog */}
      <CopyRestrictionsDialog
        open={copyState.isCopyDialogOpen}
        onOpenChange={copyState.setIsCopyDialogOpen}
        selectedRestrictions={selectedRestrictions}
        substancesForCopy={substancesForCopy}
        selectedSubstances={selectedSubstances}
        onSelectionChange={setSelectedSubstances}
        isLoadingSubstances={isLoadingSubstances}
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        onCopy={() => {
          handleCopyRestrictions(selectedRestrictions)
          setRowSelection({})
        }}
        onClose={handleCloseCopyDialog}
      />

      {/* Copy Progress Dialog */}
      <CopyProgressDialog
        open={isProgressDialogOpen}
        selectedSubstances={selectedSubstances}
        substancesForCopy={substancesForCopy}
        copyProgress={copyProgress}
      />

      {/* Copy Results Dialog */}
      <CopyResultsDialog
        open={isResultsDialogOpen}
        onOpenChange={setIsResultsDialogOpen}
        copyResults={copyResults}
        onClose={handleCloseResultsDialog}
      />
    </>
  )
}
