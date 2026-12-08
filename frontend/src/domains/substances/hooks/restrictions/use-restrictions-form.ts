/**
 * useRestrictionsForm Hook
 *
 * Manages form state and submission logic for creating and editing substance restrictions
 * Separates business logic from UI components following smart hooks + dumb components pattern
 */
"use client"

import { useState, useCallback } from "react"
import { useRouter } from "next/navigation"
import { toast } from "sonner"
import type {
  SubstanceRestrictionResponse,
  CreateSubstanceRestrictionRequest,
  UpdateSubstanceRestrictionRequest,
  ValidateDuplicateSubstanceRestrictionResponse,
} from "../../api/restrictions"
import { validateDuplicateSubstanceRestriction } from "../../api/restrictions"
import type { ReferenceDataOption } from "../../api/reference-data"

interface UseRestrictionsFormOptions {
  mode: "create" | "edit"
  restriction?: SubstanceRestrictionResponse | null
  referenceData?: {
    countries: ReferenceDataOption[]
    restrictionTypes: ReferenceDataOption[]
    applicationsAndUses: ReferenceDataOption[]
  }
}

interface UseRestrictionsFormReturn {
  // Form state
  isEditing: boolean
  setIsEditing: (value: boolean) => void
  isSubmitting: boolean
  isDuplicateChecking: boolean
  duplicateValidation: ValidateDuplicateSubstanceRestrictionResponse | null

  // Form data
  formData: CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest

  // Handlers
  handleValidateDuplicate: (
    substanceId: string,
    data: CreateSubstanceRestrictionRequest
  ) => Promise<ValidateDuplicateSubstanceRestrictionResponse>
  handleSubmit: (
    substanceId: string,
    data: CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest,
    onSave: (
      substanceId: string,
      restrictionId: string | undefined,
      data: CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest
    ) => Promise<SubstanceRestrictionResponse>
  ) => Promise<void>
  handleCancel: () => void
}

export function useRestrictionsForm(options: UseRestrictionsFormOptions): UseRestrictionsFormReturn {
  const router = useRouter()
  const [isEditing, setIsEditing] = useState(options.mode === "create")
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [isDuplicateChecking, setIsDuplicateChecking] = useState(false)
  const [duplicateValidation, setDuplicateValidation] =
    useState<ValidateDuplicateSubstanceRestrictionResponse | null>(null)
  const [formData, setFormData] = useState<
    CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest
  >(
    options.restriction || {
      countryCode: "",
      substanceRestrictionType: "",
      maximumPercentage: null,
      applicationIds: [],
      applicationAndUseNotes: null,
      observations: null,
      internalComment: null,
      labelingRequirements: null,
      regulatoryReference: null,
      dateOfRevision: null,
      source: null,
      regulatoryCategory: null,
      safetyConcern: null,
      initialListingDate: null,
      allowedUntil: null,
    }
  )

  // Validate for duplicates before submission
  const handleValidateDuplicate = useCallback(
    async (substanceId: string, data: CreateSubstanceRestrictionRequest) => {
      try {
        setIsDuplicateChecking(true)
        const result = await validateDuplicateSubstanceRestriction(substanceId, data)
        setDuplicateValidation(result)

        if (result.isDuplicate) {
          toast.warning("Duplicate Detected", {
            description: result.duplicateDetail || "A similar restriction already exists",
          })
        }

        return result
      } catch (error) {
        toast.error("Failed to validate duplicate", {
          description: error instanceof Error ? error.message : "Unknown error",
        })
        throw error
      } finally {
        setIsDuplicateChecking(false)
      }
    },
    []
  )

  // Handle form submission
  const handleSubmit = useCallback(
    async (
      substanceId: string,
      data: CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest,
      onSave: (
        substanceId: string,
        restrictionId: string | undefined,
        data: CreateSubstanceRestrictionRequest | UpdateSubstanceRestrictionRequest
      ) => Promise<SubstanceRestrictionResponse>
    ) => {
      try {
        setIsSubmitting(true)

        // For new restrictions, check for duplicates first
        if (options.mode === "create" && "substanceRestrictionType" in data) {
          const validation = await validateDuplicateSubstanceRestriction(
            substanceId,
            data as CreateSubstanceRestrictionRequest
          )

          if (validation.isDuplicate) {
            // Allow user to continue if they want to create duplicate
            const shouldContinue = confirm(
              `${validation.duplicateDetail || "A similar restriction already exists"}.\n\nDo you want to continue?`
            )
            if (!shouldContinue) {
              setIsSubmitting(false)
              return
            }
          }
        }

        // Save the restriction
        const response = await onSave(substanceId, options.restriction?.id, data)

        if (options.mode === "create") {
          toast.success("Restriction created successfully")
        } else {
          toast.success("Restriction updated successfully")
          setIsEditing(false)
        }

        setFormData(response)
      } catch (error) {
        const message = error instanceof Error ? error.message : "Failed to save restriction"
        toast.error("Save Failed", { description: message })
        throw error
      } finally {
        setIsSubmitting(false)
      }
    },
    [options.mode, options.restriction?.id]
  )

  // Handle cancel (for edit mode)
  const handleCancel = useCallback(() => {
    setIsEditing(false)
    setFormData(options.restriction || {})
    setDuplicateValidation(null)
  }, [options.restriction])

  return {
    isEditing,
    setIsEditing,
    isSubmitting,
    isDuplicateChecking,
    duplicateValidation,
    formData,
    handleValidateDuplicate,
    handleSubmit,
    handleCancel,
  }
}
