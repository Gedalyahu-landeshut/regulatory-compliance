"use client"

import { useState, useCallback } from "react"
import { toast } from "sonner"

import type { RawMaterialOrigin } from "@/shared/types"
import type {
  CreateRawMaterialOriginRequest,
  UpdateRawMaterialOriginRequest,
} from "@/domains/raw-materials/api/origin-types"

// ============================================================================
// Types
// ============================================================================

export interface EditingRow {
  id?: string
  mainOriginId: string
  percentage: string
  displayOrder: number
}

interface UseOriginTypesTableParams {
  origins: RawMaterialOrigin[]
  create: (data: CreateRawMaterialOriginRequest) => Promise<void>
  update: (id: string, data: UpdateRawMaterialOriginRequest) => Promise<void>
  remove: (id: string) => Promise<void>
}

interface UseOriginTypesTableReturn {
  editingRow: EditingRow | null
  setEditingRow: React.Dispatch<React.SetStateAction<EditingRow | null>>
  deleteDialogOpen: boolean
  itemToDelete: string | null
  handleAddNew: () => void
  handleEdit: (item: RawMaterialOrigin) => void
  handleSave: () => Promise<void>
  handleCancel: () => void
  handleDelete: (id: string) => void
  handleConfirmDelete: () => Promise<void>
  setDeleteDialogOpen: (open: boolean) => void
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * Hook for managing origin types table UI state (editing, delete dialog)
 * Separates UI logic from data fetching (useOriginTypes)
 */
export function useOriginTypesTable({
  origins,
  create,
  update,
  remove,
}: UseOriginTypesTableParams): UseOriginTypesTableReturn {
  const [editingRow, setEditingRow] = useState<EditingRow | null>(null)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [itemToDelete, setItemToDelete] = useState<string | null>(null)

  // Handle add new row
  const handleAddNew = useCallback(() => {
    setEditingRow({
      mainOriginId: "",
      percentage: "",
      displayOrder: origins.length + 1,
    })
  }, [origins.length])

  // Handle edit existing row
  const handleEdit = useCallback((item: RawMaterialOrigin) => {
    setEditingRow({
      id: item.id,
      mainOriginId: item.mainOrigin.id,
      percentage: item.percentage?.toString() ?? "",
      displayOrder: item.displayOrder,
    })
  }, [])

  // Handle save (create or update)
  const handleSave = useCallback(async () => {
    if (!editingRow) return

    // Validation - origin is required
    if (!editingRow.mainOriginId) {
      toast.error("Please select an origin")
      return
    }

    // Parse percentage - allow null/empty
    let percentage: number | null = null
    if (editingRow.percentage.trim() !== "") {
      const parsed = parseFloat(editingRow.percentage)
      if (isNaN(parsed) || parsed < 0 || parsed > 100) {
        toast.error("Percentage must be between 0 and 100, or leave empty")
        return
      }
      percentage = parsed
    }

    try {
      if (editingRow.id) {
        // Update existing
        await update(editingRow.id, {
          mainOriginId: editingRow.mainOriginId,
          percentage,
          displayOrder: editingRow.displayOrder,
        })
      } else {
        // Create new
        await create({
          mainOriginId: editingRow.mainOriginId,
          percentage,
          displayOrder: editingRow.displayOrder,
        })
      }
      setEditingRow(null)
    } catch {
      // Error handled by data hook
    }
  }, [editingRow, create, update])

  // Handle cancel editing
  const handleCancel = useCallback(() => {
    setEditingRow(null)
  }, [])

  // Handle delete button click
  const handleDelete = useCallback((id: string) => {
    setItemToDelete(id)
    setDeleteDialogOpen(true)
  }, [])

  // Handle confirm delete
  const handleConfirmDelete = useCallback(async () => {
    if (itemToDelete) {
      await remove(itemToDelete)
      setDeleteDialogOpen(false)
      setItemToDelete(null)
    }
  }, [itemToDelete, remove])

  return {
    editingRow,
    setEditingRow,
    deleteDialogOpen,
    itemToDelete,
    handleAddNew,
    handleEdit,
    handleSave,
    handleCancel,
    handleDelete,
    handleConfirmDelete,
    setDeleteDialogOpen,
  }
}
