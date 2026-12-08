"use client"

import * as React from "react"
import type { SiteCodeRowValues, SiteCodeSaveInput } from "@/domains/raw-materials/models"

// ============================================================================
// Types
// ============================================================================

/**
 * Per-row UI state. Field VALUES are not here — react-hook-form owns them (MP-656).
 * This hook keeps only the state that is not a form field.
 */
export interface RowState {
  isEditing: boolean
  isSaving: boolean
}

/** Persists one row. Takes a single named object — see `SiteCodeSaveInput`. */
export type SiteCodeSaveHandler = (input: SiteCodeSaveInput) => Promise<void>

export interface UseSiteCodesTableReturn {
  getRowState: (siteId: string) => RowState

  handleStartEdit: (siteId: string) => void
  handleCancelEdit: (siteId: string) => void

  handleSave: (siteId: string, values: SiteCodeRowValues, onSave: SiteCodeSaveHandler) => Promise<void>
  handleDelete: (siteId: string, onDelete: (siteId: string) => Promise<void>) => Promise<void>

  formatDate: (dateString: string | null | undefined) => string
}

const DEFAULT_ROW_STATE: RowState = {
  isEditing: false,
  isSaving: false,
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Hook for managing site codes table row state and actions.
 *
 * Owns per-row editing/saving flags, saving and deletion. It does NOT own
 * the edited field values — each editing row has its own react-hook-form instance
 * (`useSiteCodeRowForm`), which is what enforces MP-656's cross-field rule before a save is
 * attempted. Rows are independent: several may be in edit mode at once, and saving one leaves
 * the others untouched — the flags here survive a refetch because they live above the rows,
 * and the values survive it because `SiteCodesTable` keeps the rows mounted through one.
 */
export function useSiteCodesTable(): UseSiteCodesTableReturn {
  const [rowStates, setRowStates] = React.useState<Record<string, RowState>>({})

  const getRowState = React.useCallback(
    (siteId: string): RowState => rowStates[siteId] || DEFAULT_ROW_STATE,
    [rowStates]
  )

  const updateRowState = React.useCallback((siteId: string, updates: Partial<RowState>) => {
    setRowStates((prev) => ({
      ...prev,
      [siteId]: { ...(prev[siteId] || DEFAULT_ROW_STATE), ...updates },
    }))
  }, [])

  const handleStartEdit = React.useCallback(
    (siteId: string) => {
      updateRowState(siteId, { isEditing: true })
    },
    [updateRowState]
  )

  const handleCancelEdit = React.useCallback(
    (siteId: string) => {
      updateRowState(siteId, { isEditing: false, isSaving: false })
    },
    [updateRowState]
  )

  // Save a row that react-hook-form has already validated against siteCodeRowSchema.
  const handleSave = React.useCallback(
    async (siteId: string, values: SiteCodeRowValues, onSave: SiteCodeSaveHandler) => {
      // An empty code cancels the edit rather than reporting an error — the pre-MP-656 UX,
      // preserved (Decision 4). Only a WHOLLY empty row reaches this branch: siteCodeRowSchema
      // raises a `code` issue as soon as any other field carries a value, so a price the user
      // actually typed can no longer be discarded without saying so.
      const trimmedCode = values.code.trim()
      if (!trimmedCode) {
        handleCancelEdit(siteId)
        return
      }

      try {
        updateRowState(siteId, { isSaving: true })

        const trimmedPrice = values.pricePerUnit.trim()
        const price = trimmedPrice === "" ? null : Number(trimmedPrice)

        await onSave({
          siteId,
          code: trimmedCode,
          price,
          unitId: values.unitId || null,
          supplierCompanyId: values.supplierCompanyId || null,
          currencyCode: values.currencyCode || null,
        })

        updateRowState(siteId, { isEditing: false, isSaving: false })
      } catch {
        // useSiteCodes.saveCode has already surfaced the server message via toast.
        updateRowState(siteId, { isSaving: false })
      }
    },
    // handleCancelEdit is in here because the Decision-4 empty-code branch calls it.
    // Omitting it is an exhaustive-deps lint error and a stale-closure hazard.
    [updateRowState, handleCancelEdit]
  )

  const handleDelete = React.useCallback(
    async (siteId: string, onDelete: (siteId: string) => Promise<void>) => {
      try {
        updateRowState(siteId, { isSaving: true })
        await onDelete(siteId)
        updateRowState(siteId, { isEditing: false, isSaving: false })
      } catch {
        updateRowState(siteId, { isSaving: false })
      }
    },
    [updateRowState]
  )

  const formatDate = React.useCallback((dateString: string | null | undefined): string => {
    if (!dateString) return "-"
    try {
      const date = new Date(dateString)
      return date.toLocaleDateString("en-GB", {
        day: "2-digit",
        month: "short",
        year: "numeric",
      })
    } catch {
      return "-"
    }
  }, [])

  return {
    getRowState,
    handleStartEdit,
    handleCancelEdit,
    handleSave,
    handleDelete,
    formatDate,
  }
}
