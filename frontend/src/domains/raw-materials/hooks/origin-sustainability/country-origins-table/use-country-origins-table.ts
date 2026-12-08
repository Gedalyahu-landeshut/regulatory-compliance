"use client"

import { useState, useCallback } from "react"
import { toast } from "sonner"

import type { RawMaterialCountryOrigin } from "@/shared/types"
import type {
  CreateRawMaterialCountryOriginRequest,
  UpdateRawMaterialCountryOriginRequest,
} from "@/domains/raw-materials/api/country-origins"

// ============================================================================
// Types
// ============================================================================

export interface CountryOriginEditingRow {
  id?: string
  countryCode: string
  percentage: string
  displayOrder: number
}

interface UseCountryOriginsTableParams {
  countryOrigins: RawMaterialCountryOrigin[]
  create: (data: CreateRawMaterialCountryOriginRequest) => Promise<void>
  update: (id: string, data: UpdateRawMaterialCountryOriginRequest) => Promise<void>
  remove: (id: string) => Promise<void>
}

interface UseCountryOriginsTableReturn {
  editingRow: CountryOriginEditingRow | null
  setEditingRow: React.Dispatch<React.SetStateAction<CountryOriginEditingRow | null>>
  deleteDialogOpen: boolean
  itemToDelete: string | null
  handleAddNew: () => void
  handleEdit: (item: RawMaterialCountryOrigin) => void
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
 * Hook for managing country origins table UI state (editing, delete dialog)
 * Separates UI logic from data fetching (useCountryOrigins)
 */
export function useCountryOriginsTable({
  countryOrigins,
  create,
  update,
  remove,
}: UseCountryOriginsTableParams): UseCountryOriginsTableReturn {
  const [editingRow, setEditingRow] = useState<CountryOriginEditingRow | null>(null)
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false)
  const [itemToDelete, setItemToDelete] = useState<string | null>(null)

  // Handle add new row
  const handleAddNew = useCallback(() => {
    setEditingRow({
      countryCode: "",
      percentage: "",
      displayOrder: countryOrigins.length + 1,
    })
  }, [countryOrigins.length])

  // Handle edit existing row
  const handleEdit = useCallback((item: RawMaterialCountryOrigin) => {
    setEditingRow({
      id: item.id,
      countryCode: item.country.code,
      percentage: item.percentage?.toString() ?? "",
      displayOrder: item.displayOrder,
    })
  }, [])

  // Handle save (create or update)
  const handleSave = useCallback(async () => {
    if (!editingRow) return

    // Validation - country is required
    if (!editingRow.countryCode) {
      toast.error("Please select a country")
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
          countryCode: editingRow.countryCode,
          percentage,
          displayOrder: editingRow.displayOrder,
        })
      } else {
        // Create new
        await create({
          countryCode: editingRow.countryCode,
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
