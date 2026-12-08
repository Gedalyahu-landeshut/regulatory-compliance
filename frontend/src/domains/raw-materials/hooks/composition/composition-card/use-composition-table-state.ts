import { useState, useCallback } from "react"
import type { CompositionRow, CompositionFilterType } from "@/domains/raw-materials/models"

/**
 * Manages composition table UI state:
 * - Filter selection
 * - Delete dialog visibility and row selection
 * - Row toggling state
 */
export function useCompositionTableState() {
  const [filter, setFilter] = useState<CompositionFilterType>("all")
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [rowToDelete, setRowToDelete] = useState<CompositionRow | null>(null)
  const [isDeleting, setIsDeleting] = useState(false)
  const [togglingId, setTogglingId] = useState<string | null>(null)

  const openDeleteDialog = useCallback((row: CompositionRow) => {
    setRowToDelete(row)
    setDeleteDialogOpen(true)
  }, [])

  const closeDeleteDialog = useCallback(() => {
    setDeleteDialogOpen(false)
    setRowToDelete(null)
  }, [])

  return {
    filter,
    setFilter,
    deleteDialogOpen,
    rowToDelete,
    isDeleting,
    togglingId,
    openDeleteDialog,
    closeDeleteDialog,
    setIsDeleting,
    setTogglingId,
  }
}
