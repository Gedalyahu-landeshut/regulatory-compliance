"use client"

import { useState, useEffect, useRef } from "react"
import { useForm, UseFormReturn } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"
import {
  createRawMaterialSchema,
  CreateRawMaterialFormData,
  validateCreateRawMaterial,
} from "@/domains/raw-materials/models"
import { getProductTypes, type ProductType } from "@/domains/raw-materials/api/product-types"
import { getDescription } from "@/domains/raw-materials/api/descriptions"
import { getInternalStatuses } from "@/domains/raw-materials/api/internal-statuses"
import {
  getRawMaterialInternalStatus,
  createRawMaterialInternalStatus,
  deleteRawMaterialInternalStatus,
  type RawMaterialInternalStatus,
} from "@/domains/raw-materials/api/raw-material-internal-status"
import {
  createRawMaterialWithSetup,
  isFullySuccessful,
  getCreationSummaryMessage,
  type CreateRawMaterialWithSetupResponse,
} from "@/domains/raw-materials/services/raw-material-creation.service"
import type { RawMaterial, CreateRawMaterialRequest } from "@/domains/raw-materials/models"

// ============================================================================
// Types
// ============================================================================

interface UseAddEditFormParams {
  open: boolean
  editingEntry: RawMaterial | null
  onSubmit: (data: CreateRawMaterialRequest) => Promise<void>
  onCreateSuccess?: () => Promise<void> // Called after successful create (for refresh)
  onEditSuccess?: () => Promise<void> // Called after successful edit (for refresh)
  onOpenChange: (open: boolean) => void
}

interface UseAddEditFormReturn {
  form: UseFormReturn<CreateRawMaterialFormData>
  isSubmitting: boolean
  productTypes: ProductType[]
  isLoadingProductTypes: boolean
  mode: "add" | "edit"
  handleFormSubmit: (values: CreateRawMaterialFormData) => Promise<void>
}

// ============================================================================
// Custom Hook
// ============================================================================

/**
 * useAddEditForm Hook
 *
 * Manages form state and logic for add/edit raw material dialog.
 * Handles:
 * - Form initialization and validation
 * - Product types fetching
 * - Form submission
 * - Form reset on dialog open/close
 *
 * @param params - Hook parameters
 * @returns Form state and handlers
 */
export function useAddEditForm({
  open,
  editingEntry,
  onSubmit,
  onCreateSuccess,
  onEditSuccess,
  onOpenChange,
}: UseAddEditFormParams): UseAddEditFormReturn {
  // State
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [productTypes, setProductTypes] = useState<ProductType[]>([])
  const [isLoadingProductTypes, setIsLoadingProductTypes] = useState(false)
  const hasLoadedProductTypesRef = useRef(false)
  // ID of the status an administrator flagged as the default for new raw materials; "" when none
  const [defaultInternalStatusId, setDefaultInternalStatusId] = useState("")
  const hasLoadedStatusesRef = useRef(false)
  // Track current internal status association for edit mode (needed for DELETE)
  const [currentInternalStatus, setCurrentInternalStatus] = useState<RawMaterialInternalStatus | null>(null)

  const mode = editingEntry ? "edit" : "add"

  // Initialize form with React Hook Form + Zod
  const form = useForm<CreateRawMaterialFormData>({
    resolver: zodResolver(createRawMaterialSchema),
    defaultValues: {
      commercialName: "",
      manufacturerId: "",
      siteId: "",
      supplierCompanyId: "",
      rawMaterialCode: "",
      description: "",
      productTypeId: "",
      launchDate: "",
      internalStatusId: "",
    },
  })

  /**
   * Load product types and resolve default internal status when dialog opens
   */
  useEffect(() => {
    if (!open) {
      hasLoadedProductTypesRef.current = false
      hasLoadedStatusesRef.current = false
      return
    }

    // Fetch product types (once per dialog open)
    if (!hasLoadedProductTypesRef.current && productTypes.length === 0) {
      hasLoadedProductTypesRef.current = true
      setIsLoadingProductTypes(true)
      getProductTypes(0, 100, "name,asc")
        .then((types) => setProductTypes(types))
        .catch((error) => {
          console.error("Error loading product types:", error)
          toast.error("Erreur lors du chargement des types de produit")
        })
        .finally(() => setIsLoadingProductTypes(false))
    }

    // Resolve the status flagged "Default for new raw materials" (once per dialog open).
    // No flagged status means no pre-selection.
    if (!hasLoadedStatusesRef.current) {
      hasLoadedStatusesRef.current = true
      getInternalStatuses(0, 100, "code,asc")
        .then((statuses) => {
          const defaultStatus = statuses.find((s) => s.defaultForNewRawMaterial === true)
          setDefaultInternalStatusId(defaultStatus?.id ?? "")
        })
        .catch((error) => {
          console.error("Error loading internal statuses for default:", error)
        })
    }
  }, [open, productTypes.length])

  /**
   * Reset form when dialog opens/closes or editing entry changes
   * When editing, fetch the description and internal status data to populate all fields
   */
  useEffect(() => {
    if (open) {
      if (editingEntry) {
        // First set the commercial name immediately
        form.reset({
          commercialName: editingEntry.commercialName,
          manufacturerId: "",
          siteId: "",
          supplierCompanyId: "",
          rawMaterialCode: "",
          description: "",
          productTypeId: "",
          launchDate: "",
          internalStatusId: "",
        })

        // Then fetch description and internal status data in parallel
        const fetchEditData = async () => {
          const [descResult, statusResult] = await Promise.allSettled([
            getDescription(editingEntry.rawMaterialId),
            getRawMaterialInternalStatus(editingEntry.rawMaterialId),
          ])

          // Extract values from settled promises
          const desc = descResult.status === "fulfilled" ? descResult.value : null
          const status = statusResult.status === "fulfilled" ? statusResult.value : null

          // Log errors for non-404 failures
          if (descResult.status === "rejected" && descResult.reason?.status !== 404) {
            console.error("Error loading description:", descResult.reason)
          }
          if (statusResult.status === "rejected" && statusResult.reason?.status !== 404) {
            console.error("Error loading internal status:", statusResult.reason)
          }

          // Save current internal status for later comparison during submit
          setCurrentInternalStatus(status)

          // Update form with fetched data
          form.reset({
            commercialName: editingEntry.commercialName,
            manufacturerId: "",
            siteId: "",
            supplierCompanyId: "",
            rawMaterialCode: "",
            description: desc?.description || "",
            productTypeId: desc?.productTypeId || "",
            launchDate: desc?.launchDate || "",
            internalStatusId: status?.internalStatusId || "",
          })
        }

        fetchEditData()
      } else {
        // Add mode - clear current internal status, pre-select the default status (if any)
        setCurrentInternalStatus(null)
        form.reset({
          commercialName: "",
          manufacturerId: "",
          siteId: "",
          supplierCompanyId: "",
          rawMaterialCode: "",
          description: "",
          productTypeId: "",
          launchDate: "",
          internalStatusId: defaultInternalStatusId,
        })
      }
    } else {
      // Dialog closed - clear current internal status
      setCurrentInternalStatus(null)
    }
  }, [open, editingEntry, form, defaultInternalStatusId])

  /**
   * Handle form submission
   *
   * For CREATE mode: Uses createRawMaterialWithSetup service to orchestrate:
   * 1. Create raw material, sending the selected internal status in the same call
   * 2. Link manufacturer
   * 3. Create site association
   * 4. Create first composition (ACTIVE)
   * A refused create (e.g. 400 inactive status, 404 unknown status) creates nothing: the
   * apiClient interceptor toasts the server's detail and the dialog stays open.
   *
   * For EDIT mode: Uses regular onSubmit callback
   */
  const handleFormSubmit = async (values: CreateRawMaterialFormData) => {
    setIsSubmitting(true)
    try {
      // Validate using Zod helpers
      const submitData = validateCreateRawMaterial(values)

      // ====================================================================
      // CREATE MODE: Use service for multi-step creation
      // ====================================================================
      if (mode === "add") {
        console.log("[Form] Submitting raw material creation with setup...", submitData)

        try {
          const response: CreateRawMaterialWithSetupResponse = await createRawMaterialWithSetup({
            commercialName: submitData.commercialName,
            manufacturerId: values.manufacturerId || "",
            siteId: values.siteId || "",
            supplierCompanyId: values.supplierCompanyId || "",
            rawMaterialCode: values.rawMaterialCode,
            description: submitData.description,
            productTypeId: submitData.productTypeId,
            launchDate: submitData.launchDate,
            internalStatusId: values.internalStatusId || undefined,
          })

          // Show appropriate toast based on success level
          if (isFullySuccessful(response)) {
            // Full success
            toast.success(
              `✅ "${response.rawMaterial.commercialName}" created with site and composition`
            )
          } else if (response.totalStepsCompleted >= 1) {
            // Partial success
            const failedCount = response.errors.length
            toast.warning(
              `⚠️ Material created, but ${failedCount} step(s) failed. You can complete them from the detail page.`
            )
          } else {
            // Complete failure
            toast.error(`❌ Failed to create raw material`)
            return // Don't close dialog on failure
          }

          // Call the parent callback to refresh the list
          if (onCreateSuccess) {
            await onCreateSuccess()
          }
          form.reset()
          onOpenChange(false)
        } catch (error: any) {
          const errorMessage =
            error?.message || "Failed to create raw material with setup"
          console.error("[Form] Creation error:", errorMessage)
          toast.error(errorMessage)
        }
      }
      // ====================================================================
      // EDIT MODE: Use regular submission
      // ====================================================================
      else {
        console.log("[Form] Submitting raw material edit...", submitData)
        await onSubmit(submitData)

        // Handle internal status changes
        const newStatusId = values.internalStatusId || ""
        const currentStatusId = currentInternalStatus?.internalStatusId || ""

        if (newStatusId !== currentStatusId && editingEntry) {
          try {
            // If there was a current status, delete it first
            if (currentInternalStatus?.id) {
              console.log("[Form] Deleting current internal status association:", currentInternalStatus.id)
              await deleteRawMaterialInternalStatus(editingEntry.rawMaterialId, currentInternalStatus.id)
            }

            // If a new status was selected, create it
            if (newStatusId) {
              console.log("[Form] Creating new internal status association:", newStatusId)
              await createRawMaterialInternalStatus(editingEntry.rawMaterialId, newStatusId)
            }
          } catch (statusError: any) {
            console.error("[Form] Error updating internal status:", statusError)
            // Show warning but don't fail the whole operation
            toast.warning("Material updated, but internal status change failed")
          }
        }

        // Call the parent callback to refresh the list after all updates are done
        if (onEditSuccess) {
          await onEditSuccess()
        }

        form.reset()
        onOpenChange(false)
      }
    } catch (error: any) {
      const errorMessage = error?.message || "Form submission error"
      console.error("[Form] Error submitting form:", errorMessage)
      toast.error(errorMessage)
    } finally {
      setIsSubmitting(false)
    }
  }

  return {
    form,
    isSubmitting,
    productTypes,
    isLoadingProductTypes,
    mode,
    handleFormSubmit,
  }
}
