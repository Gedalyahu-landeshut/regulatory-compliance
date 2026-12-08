"use client"

import * as React from "react"
import { useForm, type UseFormReturn } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"

import type { RawMaterialSite } from "@/domains/raw-materials/api/sites"
import {
  EMPTY_SITE_CODE_ROW,
  siteCodeRowSchema,
  type SiteCodeRowValues,
} from "@/domains/raw-materials/models"

// ============================================================================
// Types
// ============================================================================

export interface UseSiteCodeRowFormParams {
  /** Site this row belongs to */
  siteId: string
  /** Existing association for the site, or null when no code is assigned yet */
  association: RawMaterialSite | null
  /** Flips the row into edit mode (owned by useSiteCodesTable) */
  onStartEdit: (siteId: string) => void
  /** Flips the row out of edit mode (owned by useSiteCodesTable) */
  onCancelEdit: (siteId: string) => void
  /** Persists the validated row */
  onSave: (siteId: string, values: SiteCodeRowValues) => Promise<void>
}

export interface UseSiteCodeRowFormReturn {
  form: UseFormReturn<SiteCodeRowValues>
  /** Seed the form from the association, then open the row for editing */
  startEdit: () => void
  /** Discard the typed values and close the row */
  cancelEdit: () => void
  /** Validate and save; a no-op while a save is already in flight */
  submit: () => Promise<void>
  /** True from the moment `submit` starts until the save settles */
  isSubmitting: boolean
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Form state for ONE Sites & Suppliers row.
 *
 * Deliberately one instance per row rather than one shared instance per table: rows are
 * independently editable, so a shared form would either render another row's values or need
 * a sweep that closes every other open row and throws its unsaved input away.
 */
export function useSiteCodeRowForm({
  siteId,
  association,
  onStartEdit,
  onCancelEdit,
  onSave,
}: UseSiteCodeRowFormParams): UseSiteCodeRowFormReturn {
  const form = useForm<SiteCodeRowValues>({
    resolver: zodResolver(siteCodeRowSchema),
    defaultValues: EMPTY_SITE_CODE_ROW,
    mode: "onSubmit",
    reValidateMode: "onChange",
  })

  // Creating an association is not idempotent, and `isSubmitting` only reaches the Save
  // button's `disabled` prop after a re-render — which a second click can beat, producing two
  // creates where the second 409s over a create that succeeded. This ref closes that window
  // synchronously, before the async zod resolution `handleSubmit` awaits.
  const inFlightRef = React.useRef(false)

  const startEdit = React.useCallback(() => {
    // Every field is seeded from the association verbatim, `unitId` included — even when the
    // Price Unit dropdown does not offer that unit (it offers only weight/volume units, and
    // offers nothing at all while the unit reference data is unavailable). Seeding from the
    // dropdown's list instead would open the field looking empty on a row that has a unit
    // stored, which reads as "no unit is set". `SiteCodeTableRow` re-adds such a value as a
    // disabled option so it stays visible and can only be replaced deliberately.
    form.reset({
      code: association?.rawmaterialCode ?? "",
      pricePerUnit: association?.pricePerUnit != null ? String(association.pricePerUnit) : "",
      currencyCode: association?.currencyCode ?? "",
      unitId: association?.unitId ?? "",
      supplierCompanyId: association?.supplierCompanyId ?? "",
    })
    onStartEdit(siteId)
  }, [association, form, onStartEdit, siteId])

  const cancelEdit = React.useCallback(() => {
    form.reset(EMPTY_SITE_CODE_ROW)
    onCancelEdit(siteId)
  }, [form, onCancelEdit, siteId])

  // A failed save leaves the row in edit mode with the typed values intact so the user can
  // retry; re-entering edit mode always re-seeds via `startEdit`, so nothing stale survives.
  const submit = React.useCallback(async () => {
    if (inFlightRef.current) return
    inFlightRef.current = true
    try {
      await form.handleSubmit(async (values) => {
        await onSave(siteId, values)
      })()
    } finally {
      inFlightRef.current = false
    }
  }, [form, onSave, siteId])

  return {
    form,
    startEdit,
    cancelEdit,
    submit,
    isSubmitting: form.formState.isSubmitting,
  }
}
