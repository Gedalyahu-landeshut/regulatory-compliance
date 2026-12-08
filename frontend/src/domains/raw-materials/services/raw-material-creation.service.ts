/**
 * Raw Material Creation Service
 *
 * Orchestrates the complete raw material creation workflow:
 * 1. Create raw material entity, with its internal status (MANDATORY)
 * 2. Link manufacturer to raw material (RECOVERABLE)
 * 3. Create site association (RECOVERABLE)
 * 4. Create first composition version with ACTIVE status (RECOVERABLE)
 *
 * Handles:
 * - Sequential API calls in correct order
 * - Error handling and logging
 * - Partial success scenarios (e.g., material created but composition failed)
 * - Type safety with proper interfaces
 *
 * Pattern: Service Layer for complex multi-step operations
 * @see CLAUDE.md: Separation of Concerns - API Layer vs Service Layer
 * @see RawmaterialSupplierController: /v1/raw-materials/{rawmaterialId}/supplier
 */

import type { RawMaterial } from "@/domains/raw-materials/models"
import type { CreateRawMaterialRequest } from "@/domains/raw-materials/api/raw-materials"
import {
  createRawMaterial,
  type CreateRawMaterialApiRequest,
} from "@/domains/raw-materials/api/raw-materials"
import {
  createRawMaterialSite,
  type CreateRawMaterialSiteRequest,
} from "@/domains/raw-materials/api/sites"
import apiClient from "@/shared/lib/api-client"
import {
  createComposition,
  activateComposition,
  type CreateCompositionRequest,
} from "@/domains/raw-materials/api/composition"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Request DTO for creating a raw material with all required metadata
 * Combines raw material data with supplier, site and composition setup
 *
 * Note: This is the user-facing DTO that includes everything (commercialName, supplierId, siteId, etc.)
 * The service breaks this down into separate API calls:
 * - Step 1: createRawMaterial(CreateRawMaterialApiRequest) - base entity + internal status
 * - Step 2: POST /v1/raw-materials/{id}/manufacturer (manufacturerId)
 * - Step 3: createRawMaterialSite(rawMaterialId, siteId)
 * - Step 4: createComposition + activateComposition
 */
export interface CreateRawMaterialWithSetupRequest extends CreateRawMaterialRequest {
  // commercialName: string (from CreateRawMaterialRequest)
  // description?: string
  // productTypeId?: string
  // launchDate?: string
  manufacturerId?: string // Optional manufacturer company ID
  siteId?: string // Optional site ID
  supplierCompanyId?: string // Optional supplier company ID (site-level)
  rawMaterialCode?: string // Optional RM code (requires site)
  internalStatusId?: string // Internal status sent with Step 1; omitted = server assigns the default
}

/**
 * Response DTO containing the result of raw material creation
 * Includes all created entities for reference
 */
export interface CreateRawMaterialWithSetupResponse {
  // Main entity
  rawMaterial: RawMaterial

  // Associated entities
  manufacturerLinked: boolean
  siteAssociationCreated: boolean
  compositionCreated: boolean

  // Metadata
  totalStepsCompleted: number
  errors: CreationStepError[]
}

/**
 * Error information for a specific creation step
 * Helps identify which step failed and why
 */
export interface CreationStepError {
  step: "raw_material" | "manufacturer" | "site_association" | "composition"
  error: Error
  message: string
  isRecoverable: boolean // Can the operation continue without this step?
}

// ============================================================================
// Service Implementation
// ============================================================================

/**
 * Create a raw material with complete setup (manufacturer + site association + composition)
 *
 * **Step-by-Step Process:**
 *
 * **Step 1: Create Raw Material**
 * - POST /v1/raw-materials
 * - Required: commercialName
 * - Optional: description, productTypeId, launchDate, internalStatusId
 * - The server assigns the internal status in the same call: the given internalStatusId, or the
 *   status flagged "Default for new raw materials" when none is given. A refused status (inactive
 *   400, unknown 404, or no default configured 400) creates nothing.
 * - Returns: RawMaterial with rawMaterialId
 *
 * **Step 2: Link Manufacturer** (if manufacturerId provided)
 * - POST /v1/raw-materials/{rawMaterialId}/manufacturer
 * - Recoverable: If this fails, material still exists, user can link it later
 *
 * **Step 3: Create Site Association** (if siteId provided)
 * - POST /v1/raw-materials/{rawMaterialId}/sites
 * - Required: siteId, optional rawMaterialCode
 * - Recoverable: If this fails, material still exists, user can add site later
 *
 * **Step 4: Create First Composition** (ACTIVE status)
 * - POST /v1/raw-materials/{rawMaterialId}/composition
 * - Required: versionComment
 * - Status: ACTIVE by default (per specification, not DRAFT)
 * - Recoverable: If this fails, material still exists, composition can be added later
 *
 * @param request - Full creation request with all fields
 * @returns Promise<CreateRawMaterialWithSetupResponse>. Does not throw: if Step 1 fails, nothing
 * was created and the response has totalStepsCompleted 0, the server's message in errors[0], and
 * no rawMaterial (null at runtime).
 *
 * @example
 * ```typescript
 * const response = await createRawMaterialWithSetup({
 *   commercialName: "Jojoba Oil Premium",
 *   supplierId: "sup-123",
 *   siteId: "site-456",
 *   rawMaterialCode: "SAMP-8156",
 *   description: "High-quality jojoba oil"
 * })
 *
 * // Result:
 * // {
 * //   rawMaterial: { id: "rm-789", commercialName: "Jojoba Oil Premium", ... },
 * //   manufacturerLinked: false,
 * //   siteAssociationCreated: true,
 * //   compositionCreated: true,
 * //   totalStepsCompleted: 3,
 * //   errors: []
 * // }
 * ```
 */
export async function createRawMaterialWithSetup(
  request: CreateRawMaterialWithSetupRequest
): Promise<CreateRawMaterialWithSetupResponse> {
  const errors: CreationStepError[] = []
  let rawMaterial: RawMaterial | null = null
  let manufacturerLinked = false
  let siteAssociationCreated = false
  let compositionCreated = false
  let totalStepsCompleted = 0

  try {
    // ========================================================================
    // STEP 1: CREATE RAW MATERIAL (MANDATORY)
    // ========================================================================
    console.log("[Step 1/4] Creating raw material...", {
      commercialName: request.commercialName,
      internalStatusId: request.internalStatusId,
    })

    try {
      rawMaterial = await createRawMaterial({
        commercialName: request.commercialName,
        description: request.description,
        productTypeId: request.productTypeId,
        launchDate: request.launchDate,
        internalStatusId: request.internalStatusId,
      })

      totalStepsCompleted++
      console.log("[Step 1/4] ✅ Raw material created:", {
        id: rawMaterial.rawMaterialId,
        name: rawMaterial.commercialName,
      })
      console.log("[Step 1/4] ℹ️ Full response:", rawMaterial)
    } catch (error: any) {
      // Step 1 is non-recoverable - if we can't create the material, stop here
      const errorMessage = error?.response?.data?.detail || error.message || "Failed to create raw material"
      console.error("[Step 1/4] ❌ Failed to create raw material:", errorMessage)

      errors.push({
        step: "raw_material",
        error: error instanceof Error ? error : new Error(String(error)),
        message: errorMessage,
        isRecoverable: false,
      })

      throw new Error(errorMessage)
    }

    // ========================================================================
    // STEP 2: LINK MANUFACTURER (RECOVERABLE)
    // ========================================================================
    if (request.manufacturerId && rawMaterial) {
      console.log("[Step 2/4] Linking manufacturer...", {
        rawMaterialId: rawMaterial.rawMaterialId,
        manufacturerId: request.manufacturerId,
      })

      try {
        await apiClient.post(
          `/v1/raw-materials/${rawMaterial.rawMaterialId}/manufacturer`,
          {
            rawmaterialId: rawMaterial.rawMaterialId,
            manufacturerCompanyId: request.manufacturerId,
          }
        )

        manufacturerLinked = true
        totalStepsCompleted++
        console.log("[Step 2/4] ✅ Manufacturer linked")
      } catch (error: any) {
        // Step 2 is recoverable - material exists even if manufacturer linking fails
        const errorMessage =
          error?.response?.data?.detail || error.message || "Failed to link manufacturer"
        console.warn("[Step 2/4] ⚠️ Failed to link manufacturer:", errorMessage)

        errors.push({
          step: "manufacturer",
          error: error instanceof Error ? error : new Error(String(error)),
          message: errorMessage,
          isRecoverable: true,
        })
      }
    }

    // ========================================================================
    // STEP 3: CREATE SITE ASSOCIATION (RECOVERABLE)
    // ========================================================================
    if (request.siteId && rawMaterial) {
      console.log("[Step 3/4] Creating site association...", {
        rawMaterialId: rawMaterial.rawMaterialId,
        siteId: request.siteId,
        rawMaterialCode: request.rawMaterialCode,
      })

      try {
        await createRawMaterialSite(rawMaterial.rawMaterialId, {
          siteId: request.siteId,
          rawmaterialCode: request.rawMaterialCode || undefined,
          supplierCompanyId: request.supplierCompanyId || undefined,
        })

        siteAssociationCreated = true
        totalStepsCompleted++
        console.log("[Step 3/4] ✅ Site association created")
      } catch (error: any) {
        // Step 3 is recoverable - material exists even if site association fails
        const errorMessage =
          error?.response?.data?.detail || error.message || "Failed to create site association"
        console.warn("[Step 3/4] ⚠️ Failed to create site association:", errorMessage)

        errors.push({
          step: "site_association",
          error: error instanceof Error ? error : new Error(String(error)),
          message: errorMessage,
          isRecoverable: true,
        })

        // Continue to next step
      }
    }

    // ========================================================================
    // STEP 4: CREATE FIRST COMPOSITION VERSION (RECOVERABLE)
    // ========================================================================
    if (rawMaterial) {
      console.log("[Step 4/4] Creating first composition version...", {
        rawMaterialId: rawMaterial.rawMaterialId,
      })

      try {
        const compositionRequest: CreateCompositionRequest = {
          versionComment: "Initial composition version",
        }

        // Create composition (returns DRAFT status)
        const composition = await createComposition(rawMaterial.rawMaterialId, compositionRequest)

        // Activate composition to ACTIVE status
        await activateComposition(rawMaterial.rawMaterialId, composition.id)

        compositionCreated = true
        totalStepsCompleted++
        console.log("[Step 4/4] ✅ Composition created and activated to ACTIVE status")
      } catch (error: any) {
        // Step 4 is recoverable - material exists even if composition creation fails
        const errorMessage =
          error?.response?.data?.detail || error.message || "Failed to create composition"
        console.warn("[Step 4/4] ⚠️ Failed to create composition:", errorMessage)

        errors.push({
          step: "composition",
          error: error instanceof Error ? error : new Error(String(error)),
          message: errorMessage,
          isRecoverable: true,
        })

        // Continue (material is already created)
      }
    }

    // ========================================================================
    // RETURN SUCCESS RESPONSE
    // ========================================================================
    console.log("[Summary] Raw material creation completed:", {
      totalSteps: 4,
      completed: totalStepsCompleted,
      errors: errors.length,
      materialId: rawMaterial?.rawMaterialId,
    })

    return {
      rawMaterial: rawMaterial!,
      manufacturerLinked,
      siteAssociationCreated,
      compositionCreated,
      totalStepsCompleted,
      errors,
    }
  } catch (error: any) {
    // Non-recoverable error - material creation failed
    console.error("[Service] Fatal error in raw material creation:", error)

    return {
      rawMaterial: rawMaterial!,
      manufacturerLinked,
      siteAssociationCreated,
      compositionCreated,
      totalStepsCompleted,
      errors,
    }
  }
}

// ============================================================================
// Helper Functions for Error Analysis
// ============================================================================

/**
 * Check if creation was fully successful: the material was created and every step that
 * ran succeeded. The manufacturer, site and composition steps are optional, so the number
 * of completed steps is not compared against a fixed total.
 *
 * @param response - Creation response
 * @returns true if the material was created and no step failed
 */
export function isFullySuccessful(response: CreateRawMaterialWithSetupResponse): boolean {
  return response.errors.length === 0 && response.totalStepsCompleted >= 1
}

/**
 * Check if creation is partially successful (material created, some optional steps failed)
 *
 * @param response - Creation response
 * @returns true if material created but some optional steps failed
 */
export function isPartiallySuccessful(response: CreateRawMaterialWithSetupResponse): boolean {
  return (
    response.totalStepsCompleted >= 1 &&
    response.errors.some((e) => e.isRecoverable)
  )
}

/**
 * Get user-friendly message for creation result
 *
 * @param response - Creation response
 * @returns Formatted message describing what happened
 */
export function getCreationSummaryMessage(response: CreateRawMaterialWithSetupResponse): string {
  const { totalStepsCompleted, errors, rawMaterial } = response

  if (totalStepsCompleted === 0) {
    return `Failed to create raw material: ${errors[0]?.message || "Unknown error"}`
  }

  if (errors.length === 0) {
    return `✅ "${rawMaterial.commercialName}" created successfully with manufacturer, site and composition`
  }

  if (totalStepsCompleted >= 1 && errors.length > 0) {
    const failedSteps = errors.map((e) => e.step).join(", ")
    return `⚠️ "${rawMaterial.commercialName}" created, but ${failedSteps} failed. You can complete these from the detail page.`
  }

  return `Material creation completed (${totalStepsCompleted} steps)`
}
