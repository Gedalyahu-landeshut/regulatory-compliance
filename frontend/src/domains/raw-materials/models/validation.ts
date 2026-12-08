/**
 * Raw Materials Domain - Validation Schemas
 *
 * Zod schemas for runtime validation of raw material data.
 * Used across forms, API requests, and data processing.
 *
 * @see https://zod.dev
 * @see CLAUDE.md Guidelines: Use Zod + React Hook Form for all forms
 */

import { z } from "zod"
import type {
  RawMaterialStatus,
  CreateRawMaterialRequest,
  UpdateRawMaterialRequest,
} from "./raw-material"
import type { RawMaterialFilterCriteria } from "./raw-material-filters"

/**
 * Raw Material Status Enum Schema
 */
const rawMaterialStatusSchema = z.enum([
  "active",
  "pending",
  "discontinued",
  "restricted",
  "approved",
  "review",
] as const satisfies readonly RawMaterialStatus[])

/**
 * Create Raw Material Form Schema
 * Used in AddEditRawMaterialDialog for creating new raw materials
 *
 * For CREATE mode: supplierId, siteId, status are mandatory
 * For EDIT mode: only commercialName is mandatory, others are optional
 *
 * The hook handles conditional validation based on mode
 */
export const createRawMaterialSchema = z.object({
  commercialName: z
    .string()
    .min(2, "Commercial name must be at least 2 characters")
    .max(200, "Commercial name must not exceed 200 characters")
    .trim(),

  manufacturerId: z
    .string()
    .optional()
    .or(z.literal("")),

  siteId: z
    .string()
    .optional()
    .or(z.literal("")),

  supplierCompanyId: z
    .string()
    .optional()
    .or(z.literal("")),

  rawMaterialCode: z
    .string()
    .max(100, "Raw material code must not exceed 100 characters")
    .optional()
    .or(z.literal("")),

  description: z
    .string()
    .max(1000, "Description must not exceed 1000 characters")
    .optional()
    .or(z.literal("")),

  productTypeId: z.string().optional().or(z.literal("")),

  launchDate: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, "Invalid date format (use YYYY-MM-DD)")
    .optional()
    .or(z.literal("")),

  internalStatusId: z.string().optional().or(z.literal("")),
}).refine(
  (data) => !data.rawMaterialCode || data.siteId,
  { message: "Site must be selected to provide a Raw Material Code", path: ["rawMaterialCode"] }
)

export type CreateRawMaterialFormData = z.infer<typeof createRawMaterialSchema>

/**
 * Update Raw Material Form Schema
 * Used for editing raw material details
 *
 * Note: Different from CreateRawMaterialSchema to match backend API contract
 */
export const updateRawMaterialSchema = z.object({
  commercialName: z
    .string()
    .min(2, "Commercial name must be at least 2 characters")
    .max(200, "Commercial name must not exceed 200 characters")
    .trim()
    .optional(),

  chemicalCategoryId: z.string().nullish(),

  chemicalCategoryComposition: z
    .string()
    .max(2000, "Category composition must not exceed 2000 characters")
    .nullish(),

  detailsOfOrigins: z
    .string()
    .max(2000, "Details of origins must not exceed 2000 characters")
    .nullish(),

  manufacturingProcess: z
    .string()
    .max(2000, "Manufacturing process must not exceed 2000 characters")
    .nullish(),

  startingCompound: z
    .string()
    .max(2000, "Starting compound must not exceed 2000 characters")
    .nullish(),
})

export type UpdateRawMaterialFormData = z.infer<typeof updateRawMaterialSchema>

/**
 * Raw Material List Filters Schema
 * Used to validate filter criteria from UI
 */
export const rawMaterialFiltersSchema = z.object({
  searchTerm: z.string().optional().or(z.literal("")),

  siteCode: z.string().nullish(),

  supplierCode: z.string().nullish(),

  rawMaterialCode: z.string().nullish(),

  status: z.enum(["all", "active", "pending", "discontinued", "restricted", "approved", "review"]).optional(),
})

export type RawMaterialFiltersFormData = z.infer<typeof rawMaterialFiltersSchema>

/**
 * Search Query Schema
 * Used for search input validation
 */
export const rawMaterialSearchSchema = z.object({
  searchTerm: z
    .string()
    .min(0)
    .max(200, "Search term must not exceed 200 characters"),
})

export type RawMaterialSearchFormData = z.infer<typeof rawMaterialSearchSchema>

/**
 * Pagination Schema
 * Used to validate pagination parameters
 */
export const paginationSchema = z.object({
  page: z.number().int().min(0),
  size: z.number().int().min(1).max(100),
  sort: z.string().optional(),
})

export type PaginationFormData = z.infer<typeof paginationSchema>

/**
 * Helper: Validate create request before sending to API
 */
export function validateCreateRawMaterial(data: unknown): CreateRawMaterialRequest {
  const validated = createRawMaterialSchema.parse(data)
  return {
    commercialName: validated.commercialName,
    description: validated.description || undefined,
    productTypeId: validated.productTypeId || undefined,
    launchDate: validated.launchDate || undefined,
  }
}

/**
 * Helper: Validate update request before sending to API
 */
export function validateUpdateRawMaterial(data: unknown): UpdateRawMaterialRequest {
  const validated = updateRawMaterialSchema.parse(data)
  return {
    commercialName: validated.commercialName || undefined,
    chemicalCategoryId: validated.chemicalCategoryId,
    chemicalCategoryComposition: validated.chemicalCategoryComposition,
    detailsOfOrigins: validated.detailsOfOrigins,
    manufacturingProcess: validated.manufacturingProcess,
    startingCompound: validated.startingCompound,
  }
}

/**
 * Helper: Validate and normalize filters
 */
export function validateFilters(data: unknown): RawMaterialFilterCriteria {
  const validated = rawMaterialFiltersSchema.parse(data)
  return {
    searchTerm: validated.searchTerm?.trim() || undefined,
    siteCode: validated.siteCode?.trim() || undefined,
    supplierCode: validated.supplierCode?.trim() || undefined,
    rawMaterialCode: validated.rawMaterialCode?.trim() || undefined,
    status: validated.status || "all",
  }
}
