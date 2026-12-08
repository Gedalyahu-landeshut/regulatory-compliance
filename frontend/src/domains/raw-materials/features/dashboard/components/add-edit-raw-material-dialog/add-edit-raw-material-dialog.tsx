"use client"

/**
 * Add/Edit Raw Material Dialog (Smart Component)
 *
 * Orchestrates the form dialog for creating and editing raw materials.
 * Manages:
 * - Form state and logic via useAddEditForm hook
 * - Dialog open/close state
 * - Product types fetching
 * - Form submission
 *
 * Delegates UI rendering to AddEditRawMaterialForm component.
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */

import * as React from "react"
import { Dialog, DialogContent } from "@/shared/ui/dialog"
import { useAddEditForm } from "@/domains/raw-materials/hooks/dashboard/add-edit-raw-material-dialog"
import { AddEditRawMaterialForm } from "./add-edit-raw-material-form"
import { getSites } from "@/domains/raw-materials/api/sites"
import { getManufacturers } from "@/domains/raw-materials/api/manufacturer"
import { getCompaniesEntries } from "@/domains/companies/api/companies"
import { getInternalStatuses } from "@/domains/raw-materials/api/internal-statuses"
import type { RawMaterial, CreateRawMaterialRequest } from "@/domains/raw-materials/models"
import type { Site } from "@/domains/raw-materials/api/sites"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { InternalStatus } from "@/domains/raw-materials/api/internal-statuses"

// ============================================================================
// Types
// ============================================================================

interface AddEditRawMaterialDialogProps {
  /**
   * Dialog open state
   */
  open: boolean

  /**
   * Dialog state change handler
   */
  onOpenChange: (open: boolean) => void

  /**
   * Material being edited (null for create mode)
   */
  editingEntry: RawMaterial | null

  /**
   * Form submission handler (used for edit mode)
   */
  onSubmit: (data: CreateRawMaterialRequest) => Promise<void>

  /**
   * Callback after successful create (used to refresh list)
   */
  onCreateSuccess?: () => Promise<void>

  /**
   * Callback after successful edit (used to refresh list)
   */
  onEditSuccess?: () => Promise<void>
}

// ============================================================================
// Component
// ============================================================================

/**
 * AddEditRawMaterialDialog Component (Smart)
 *
 * Manages form state and orchestrates the add/edit dialog.
 * All UI rendering is delegated to AddEditRawMaterialForm.
 */
export function AddEditRawMaterialDialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
  onCreateSuccess,
  onEditSuccess,
}: AddEditRawMaterialDialogProps) {
  // Form logic hook
  const {
    form,
    isSubmitting,
    productTypes,
    isLoadingProductTypes,
    mode,
    handleFormSubmit,
  } = useAddEditForm({
    open,
    editingEntry,
    onSubmit,
    onCreateSuccess,
    onEditSuccess,
    onOpenChange,
  })

  // Reference data for creation mode
  const [sites, setSites] = React.useState<Site[]>([])
  const [manufacturers, setManufacturers] = React.useState<CompaniesResponse[]>([])
  const [supplierCompanies, setSupplierCompanies] = React.useState<CompaniesResponse[]>([])
  const [internalStatuses, setInternalStatuses] = React.useState<InternalStatus[]>([])
  const [isLoadingReferenceData, setIsLoadingReferenceData] = React.useState(false)

  // Load sites, manufacturers, suppliers when dialog opens in create mode
  React.useEffect(() => {
    if (!open || mode === "edit") return

    const loadData = async () => {
      try {
        setIsLoadingReferenceData(true)
        const [sitesData, manufacturersData, suppliersData] = await Promise.all([
          getSites(),
          getManufacturers(),
          getCompaniesEntries({ companyTypes: ["Supplier"] }, 0, 200, "name", "asc")
            .then((res) => res.content),
        ])
        setSites(sitesData)
        setManufacturers(manufacturersData)
        setSupplierCompanies(suppliersData)
      } catch (err) {
        console.error("Error loading reference data:", err)
      } finally {
        setIsLoadingReferenceData(false)
      }
    }

    loadData()
  }, [open, mode])

  // Load internal statuses when dialog opens (both add and edit mode)
  React.useEffect(() => {
    if (!open) return

    const loadStatuses = async () => {
      try {
        const statusesData = await getInternalStatuses(0, 100, "code,asc")
        setInternalStatuses(statusesData)

        // Add mode: pre-select the status flagged "Default for new raw materials", if any
        if (mode === "add") {
          const defaultStatus = statusesData.find((s) => s.defaultForNewRawMaterial === true)
          if (defaultStatus && !form.getValues("internalStatusId")) {
            form.setValue("internalStatusId", defaultStatus.id)
          }
        }
      } catch (err) {
        console.error("Error loading internal statuses:", err)
      }
    }

    loadStatuses()
  }, [open, mode, form])

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="!max-w-4xl w-[85vw] max-h-[90vh] overflow-y-auto">
        <AddEditRawMaterialForm
          form={form}
          mode={mode}
          isSubmitting={isSubmitting}
          productTypes={productTypes}
          isLoadingProductTypes={isLoadingProductTypes}
          sites={sites}
          manufacturers={manufacturers}
          supplierCompanies={supplierCompanies}
          internalStatuses={internalStatuses}
          isLoadingReferenceData={isLoadingReferenceData}
          onSubmit={handleFormSubmit}
          onCancel={() => onOpenChange(false)}
        />
      </DialogContent>
    </Dialog>
  )
}
