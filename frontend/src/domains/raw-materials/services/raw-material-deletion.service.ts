/**
 * Raw Material Deletion Service
 *
 * Orchestrates the deletion of raw materials with proper cleanup of related data.
 *
 * TEMPORARY SOLUTION:
 * Currently deletes related records manually (site associations, compositions) before
 * deleting the raw material itself. This is a workaround for missing database cascade
 * delete constraints.
 *
 * TODO: Implement DELETE CASCADE on foreign keys in backend:
 * - rawmaterial_site.fk_rawmaterial_site_rawmaterial
 * - composition.fk_composition_rawmaterial
 * - composition_ingredients.fk_composition_ingredients_composition
 * - composition_allergens.fk_composition_allergens_composition
 *
 * Once backend has proper cascades, this service can be simplified to a single
 * DELETE call to /v1/raw-materials/{id}
 *
 * @see CLAUDE.md: Separation of Concerns - API Layer vs Service Layer
 */

import {
  deleteRawMaterial,
} from "@/domains/raw-materials/api/raw-materials"
import {
  getRawMaterialSites,
  deleteRawMaterialSite,
  type RawMaterialSite,
} from "@/domains/raw-materials/api/sites"
import {
  getCompositionVersionHistory,
  deleteComposition,
  type CompositionVersionHistoryResponse,
} from "@/domains/raw-materials/api/composition"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Response DTO for raw material deletion
 */
export interface DeleteRawMaterialResponse {
  // What was deleted
  rawMaterialId: string
  siteAssociationsDeleted: number
  compositionsDeleted: number

  // Metadata
  totalStepsCompleted: number
  errors: DeletionStepError[]
}

/**
 * Error information for a specific deletion step
 */
export interface DeletionStepError {
  step: "sites" | "compositions" | "raw_material"
  error: Error
  message: string
  isRecoverable: boolean
}

// ============================================================================
// Service Implementation
// ============================================================================

/**
 * Delete a raw material with complete cleanup of related data
 *
 * **Step-by-Step Process:**
 *
 * **Step 1: Delete Site Associations** (RECOVERABLE)
 * - GET /v1/raw-materials/{id}/sites
 * - DELETE /v1/raw-materials/{id}/sites/{associationId} for each
 * - Recoverable: If this fails, can still delete the material and clean up later
 *
 * **Step 2: Delete Compositions** (RECOVERABLE)
 * - GET /v1/raw-materials/{id}/composition/versions
 * - DELETE /v1/raw-materials/{id}/composition/versions/{compositionId} for each
 * - Only DRAFT compositions can be deleted - ACTIVE/SUPERSEDED are kept
 * - Recoverable: If this fails, can still delete the material
 *
 * **Step 3: Delete Raw Material** (MANDATORY)
 * - DELETE /v1/raw-materials/{id}
 * - Non-recoverable: This is the final step
 *
 * @param rawMaterialId - The ID of the raw material to delete
 * @returns Promise<DeleteRawMaterialResponse>
 * @throws Will throw only if Step 3 (delete raw material) fails - this is non-recoverable
 *
 * @example
 * ```typescript
 * const response = await deleteRawMaterialWithCleanup("rm-123")
 * console.log(`Deleted material and ${response.siteAssociationsDeleted} site associations`)
 * ```
 */
export async function deleteRawMaterialWithCleanup(
  rawMaterialId: string
): Promise<DeleteRawMaterialResponse> {
  const errors: DeletionStepError[] = []
  let siteAssociationsDeleted = 0
  let compositionsDeleted = 0
  let totalStepsCompleted = 0

  try {
    // ========================================================================
    // STEP 1: DELETE SITE ASSOCIATIONS (RECOVERABLE)
    // ========================================================================
    console.log("[Step 1/3] Deleting site associations...", {
      rawMaterialId,
    })

    try {
      const sites = await getRawMaterialSites(rawMaterialId)

      // Delete each site association
      for (const site of sites) {
        try {
          await deleteRawMaterialSite(rawMaterialId, site.id)
          siteAssociationsDeleted++
          console.log("[Step 1/3] ✅ Deleted site association:", site.id)
        } catch (error: any) {
          const errorMessage =
            error?.response?.data?.detail || error.message || "Failed to delete site association"
          console.warn(
            "[Step 1/3] ⚠️ Failed to delete site association:",
            site.id,
            errorMessage
          )

          errors.push({
            step: "sites",
            error: error instanceof Error ? error : new Error(String(error)),
            message: errorMessage,
            isRecoverable: true,
          })
        }
      }

      totalStepsCompleted++
      console.log("[Step 1/3] ✅ Site associations cleanup completed:", {
        deleted: siteAssociationsDeleted,
        attempted: sites.length,
      })
    } catch (error: any) {
      const errorMessage =
        error?.response?.data?.detail || error.message || "Failed to fetch site associations"
      console.warn("[Step 1/3] ⚠️ Failed to fetch site associations:", errorMessage)

      errors.push({
        step: "sites",
        error: error instanceof Error ? error : new Error(String(error)),
        message: errorMessage,
        isRecoverable: true,
      })

      // Continue to next step
    }

    // ========================================================================
    // STEP 2: DELETE COMPOSITIONS (RECOVERABLE)
    // ========================================================================
    console.log("[Step 2/3] Deleting composition versions...", {
      rawMaterialId,
    })

    try {
      const response = await getCompositionVersionHistory(rawMaterialId, 0, 1000)
      const compositions = response.content || []

      // Delete each DRAFT composition (ACTIVE/SUPERSEDED are managed by backend)
      for (const composition of compositions) {
        // Only delete DRAFT compositions - ACTIVE/SUPERSEDED should not be deleted
        if (composition.status === "DRAFT") {
          try {
            await deleteComposition(rawMaterialId, composition.id)
            compositionsDeleted++
            console.log(
              "[Step 2/3] ✅ Deleted composition version:",
              composition.versionNumber
            )
          } catch (error: any) {
            const errorMessage =
              error?.response?.data?.detail ||
              error.message ||
              "Failed to delete composition"
            console.warn(
              "[Step 2/3] ⚠️ Failed to delete composition:",
              composition.versionNumber,
              errorMessage
            )

            errors.push({
              step: "compositions",
              error: error instanceof Error ? error : new Error(String(error)),
              message: errorMessage,
              isRecoverable: true,
            })
          }
        } else {
          console.log(
            `[Step 2/3] ℹ️ Skipping ${composition.status} composition (v${composition.versionNumber}) - not deleted`
          )
        }
      }

      totalStepsCompleted++
      console.log("[Step 2/3] ✅ Composition cleanup completed:", {
        deleted: compositionsDeleted,
        skipped: compositions.length - compositionsDeleted,
        total: compositions.length,
      })
    } catch (error: any) {
      const errorMessage =
        error?.response?.data?.detail ||
        error.message ||
        "Failed to fetch composition history"
      console.warn("[Step 2/3] ⚠️ Failed to fetch composition history:", errorMessage)

      errors.push({
        step: "compositions",
        error: error instanceof Error ? error : new Error(String(error)),
        message: errorMessage,
        isRecoverable: true,
      })

      // Continue to next step
    }

    // ========================================================================
    // STEP 3: DELETE RAW MATERIAL (MANDATORY)
    // ========================================================================
    console.log("[Step 3/3] Deleting raw material...", {
      rawMaterialId,
    })

    try {
      await deleteRawMaterial(rawMaterialId)

      totalStepsCompleted++
      console.log("[Step 3/3] ✅ Raw material deleted")
    } catch (error: any) {
      // Step 3 is non-recoverable - if we can't delete the material, fail here
      const errorMessage =
        error?.response?.data?.detail || error.message || "Failed to delete raw material"
      console.error("[Step 3/3] ❌ Failed to delete raw material:", errorMessage)

      errors.push({
        step: "raw_material",
        error: error instanceof Error ? error : new Error(String(error)),
        message: errorMessage,
        isRecoverable: false,
      })

      throw new Error(errorMessage)
    }

    // ========================================================================
    // RETURN SUCCESS RESPONSE
    // ========================================================================
    console.log("[Summary] Raw material deletion completed:", {
      totalSteps: 3,
      completed: totalStepsCompleted,
      siteAssociationsDeleted,
      compositionsDeleted,
      errors: errors.length,
      rawMaterialId,
    })

    return {
      rawMaterialId,
      siteAssociationsDeleted,
      compositionsDeleted,
      totalStepsCompleted,
      errors,
    }
  } catch (error: any) {
    // Non-recoverable error - deletion failed
    console.error("[Service] Fatal error in raw material deletion:", error)

    return {
      rawMaterialId,
      siteAssociationsDeleted,
      compositionsDeleted,
      totalStepsCompleted,
      errors,
    }
  }
}

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Check if deletion was fully successful (all steps completed)
 *
 * @param response - Deletion response
 * @returns true if all steps completed without errors
 */
export function isDeletionSuccessful(response: DeleteRawMaterialResponse): boolean {
  return response.totalStepsCompleted === 3 && response.errors.length === 0
}

/**
 * Check if deletion is partially successful (material deleted, some cleanup failed)
 *
 * @param response - Deletion response
 * @returns true if material deleted but some cleanup failed
 */
export function isPartialDeletionSuccess(response: DeleteRawMaterialResponse): boolean {
  return response.totalStepsCompleted === 3 && response.errors.some((e) => e.isRecoverable)
}

/**
 * Get user-friendly message for deletion result
 *
 * @param response - Deletion response
 * @returns Formatted message describing what happened
 */
export function getDeletionSummaryMessage(response: DeleteRawMaterialResponse): string {
  const { totalStepsCompleted, errors, siteAssociationsDeleted, compositionsDeleted } =
    response

  if (totalStepsCompleted < 3) {
    return `Failed to delete raw material: ${errors[errors.length - 1]?.message || "Unknown error"}`
  }

  if (totalStepsCompleted === 3 && errors.length === 0) {
    return `✅ Material deleted successfully (cleaned up ${siteAssociationsDeleted} sites and ${compositionsDeleted} compositions)`
  }

  if (totalStepsCompleted === 3 && errors.length > 0) {
    return `⚠️ Material deleted, but ${errors.length} cleanup error(s) occurred. The material is deleted but some related data may remain.`
  }

  return `Material deletion completed`
}
