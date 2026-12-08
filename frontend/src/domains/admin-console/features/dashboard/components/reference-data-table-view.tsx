"use client"

import { useState, useCallback, useMemo } from "react"
import { useReferenceDataList } from "../../../hooks/use-reference-data-list"
import { createReferenceDataColumns } from "../../../lib/reference-data-columns"
import { ReferenceDataItem, ReferenceDataSearchCriteria, EntityConfig } from "../../../types"
import { AddEditReferenceDataDialog } from "./add-edit-reference-data-dialog"
import { DeleteReferenceDataDialog } from "./delete-reference-data-dialog"
import { ReferenceDataFilters } from "./reference-data-filters"
import { ReferenceDataDataTable } from "./reference-data-data-table"
import { Card } from "@/shared/ui/card"

interface ReferenceDataTableViewProps {
  config: EntityConfig
}

/**
 * Complete table view orchestrator for reference data
 * Manages state for search, pagination, and CRUD dialogs
 */
export function ReferenceDataTableView({ config }: ReferenceDataTableViewProps) {
  const [criteria, setCriteria] = useState<ReferenceDataSearchCriteria>({
    page: 0,
    size: 20,
  })

  const [editingItem, setEditingItem] = useState<ReferenceDataItem | null>(null)
  const [isEditDialogOpen, setIsEditDialogOpen] = useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false)
  const [itemToDelete, setItemToDelete] = useState<ReferenceDataItem | null>(null)
  const [isSubmitting, setIsSubmitting] = useState(false)

  const { items, loading, currentPage, totalPages, pageSize, totalElements, refetch, createItem, updateItem, deleteItem } =
    useReferenceDataList(config, criteria, true)

  // Create columns with handlers
  const columns = useMemo(
    () =>
      createReferenceDataColumns(
        config,
        (item) => {
          setEditingItem(item)
          setIsEditDialogOpen(true)
        },
        (item) => {
          setItemToDelete(item)
          setIsDeleteDialogOpen(true)
        }
      ),
    [config]
  )

  const handlePageChange = useCallback((page: number) => {
    setCriteria((prev) => ({ ...prev, page }))
  }, [])

  const handleCriteriaChange = useCallback((newCriteria: ReferenceDataSearchCriteria) => {
    setCriteria(newCriteria)
  }, [])

  const handleCreateClick = useCallback(() => {
    setEditingItem(null)
    setIsEditDialogOpen(true)
  }, [])

  const handleEditSubmit = async (data: Partial<ReferenceDataItem>) => {
    setIsSubmitting(true)
    try {
      if (editingItem) {
        // Edit mode: use the configured idField
        const id = editingItem[config.idField as keyof ReferenceDataItem] as string
        await updateItem(id, data)
      } else {
        // Create mode
        await createItem(data)
      }
      setIsEditDialogOpen(false)
      setEditingItem(null)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleDeleteConfirm = async () => {
    if (!itemToDelete) return

    setIsSubmitting(true)
    try {
      const id = itemToDelete[config.idField as keyof ReferenceDataItem] as string
      await deleteItem(id)
      setIsDeleteDialogOpen(false)
      setItemToDelete(null)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="space-y-4">
      <Card className="p-4">
        <ReferenceDataFilters
          config={config}
          criteria={criteria}
          onCriteriaChange={handleCriteriaChange}
          onCreateClick={handleCreateClick}
        />

        <ReferenceDataDataTable
          columns={columns}
          data={items}
          loading={loading}
          currentPage={currentPage}
          totalPages={totalPages}
          pageSize={pageSize}
          totalElements={totalElements}
          onPageChange={handlePageChange}
        />
      </Card>

      <AddEditReferenceDataDialog
        config={config}
        open={isEditDialogOpen}
        onOpenChange={setIsEditDialogOpen}
        editingItem={editingItem}
        isSubmitting={isSubmitting}
        onSubmit={handleEditSubmit}
      />

      <DeleteReferenceDataDialog
        config={config}
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        itemToDelete={itemToDelete}
        isSubmitting={isSubmitting}
        onConfirm={handleDeleteConfirm}
      />
    </div>
  )
}
