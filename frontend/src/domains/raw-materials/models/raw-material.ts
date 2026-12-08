/**
 * Raw Materials Domain - Core Types
 *
 * This module defines the core entity types for raw materials.
 * These types are aligned with the backend RawMaterial API response structure.
 *
 * @see Backend API: /v1/raw-materials
 */

/**
 * Raw Material Status Enum
 * Represents the lifecycle state of a raw material
 */
export type RawMaterialStatus =
  | "active"
  | "pending"
  | "discontinued"
  | "restricted"
  | "approved"
  | "review"

/**
 * Production Site Reference
 * Represents a production facility where raw materials are managed
 *
 * @example
 * {
 *   id: "site-1",
 *   code: "PAR",
 *   name: "Paris Manufacturing",
 *   location: "Paris, France",
 *   country: "FR",
 *   codePattern: "PAR-{year}-{seq}",
 *   active: true
 * }
 */
export interface Site {
  id: string
  code: string // Site short code (PAR, LYO, NJ, etc.)
  name: string // Full site name
  location: string // Geographic location
  country: string // Country code (ISO)
  codePattern: string // Pattern for auto-generating raw material codes
  active: boolean
}

/**
 * Supplier/Company Reference
 * Represents a supplier or manufacturing company
 */
export interface Company {
  id: string
  name: string
  type: "supplier" | "manufacturer" | "both"
  logo?: string
  contact?: string
  email?: string
  country?: string
}

/**
 * Raw Material - Minimal List View Type
 *
 * This is the response type from the search endpoint.
 * Contains only the essential fields needed for the dashboard list view.
 *
 * For detailed information, use RawMaterialDetailed after fetching by ID.
 *
 * @see POST /v1/raw-materials/search - Returns paginated list of RawMaterial
 * @see GET /v1/raw-materials/{id} - Returns full RawMaterialDetailed
 */
export interface RawMaterial {
  rawMaterialId: string // Unique identifier
  commercialName: string // Display name used in list
  siteCode: string | null // Generated code (e.g., "SITE-001") - nullable
  rawMaterialCode: string | null // Internal reference code - nullable
  supplierCode: string | null // Supplier reference code - nullable
  manufacturerCompanyName: string | null // Manufacturer company name (global, not site-scoped)
  internalStatusName: string | null // Human-readable status label - nullable
  internalStatusColorCode: string | null // Hex color for status badge - nullable
  /**
   * Whether this raw material's internal status lets it be added to a formula (MP-706).
   * Served by the search endpoint; false when the material has no status.
   */
  internalStatusUsableInFormula: boolean

  // Audit Fields
  createdDate: string // ISO 8601 ZonedDateTime
  modifiedDate: string // ISO 8601 ZonedDateTime
  createdBy: string // User ID who created
  modifiedBy: string // User ID who last modified
}

/**
 * Raw Material - Extended Detail Type
 *
 * Used when viewing or editing a raw material detail.
 * Extends RawMaterial with additional fields from the detail endpoint.
 *
 * @see GET /v1/raw-materials/{id}
 */
export interface RawMaterialDetailed extends RawMaterial {
  supplierId?: string
  siteId?: string
  status?: RawMaterialStatus

  // INCI & Composition References
  inciName?: string
  inciId?: string // Reference to InciEntry
  cas?: string
  einecs?: string
  percentage?: number

  // Descriptive Information (US 3.2.1)
  description?: string // Free-text field
  launchDate?: string // Format: YYYY-MM-DD
  productType?: string // Reference to ProductType
  properties?: string[] // Multi-select properties

  // Additional Info
  grade?: string
  origin?: string
  batch?: string
  expiryDate?: string
  certifications?: string[]
}

/**
 * Raw Material Description - Separate Entity
 *
 * Represents the US 3.2.1 descriptive information section.
 * This is a separate entity that can be updated independently.
 *
 * @see POST /v1/raw-materials/{id}/description
 * @see PUT /v1/raw-materials/{id}/description
 */
export interface RawMaterialDescription {
  rawMaterialId: string
  description?: string
  productTypeId?: string
  productTypeName?: string
  launchDate?: string // LocalDate format: YYYY-MM-DD
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Reference Data - Product Type
 * Predefined product categories (cosmetic, personal care, etc.)
 */
export interface ProductType {
  id: string
  name: string
  description?: string
  active: boolean
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

/**
 * Reference Data - Raw Material Property
 * Properties/characteristics that can be assigned to raw materials
 */
export interface RawMaterialProperty {
  id: string
  name: string
  description?: string
  category?: string // Physical, Chemical, Performance, etc.
  active: boolean
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

/**
 * Create Raw Material Request
 * DTO for creating a new raw material via POST /v1/raw-materials
 */
export interface CreateRawMaterialRequest {
  commercialName: string // Required
  description?: string
  productTypeId?: string
  launchDate?: string // ISO date string (YYYY-MM-DD)
}

/**
 * Update Raw Material Request
 * DTO for updating an existing raw material via PUT /v1/raw-materials/{id}
 *
 * Note: This has different fields than CreateRawMaterialRequest
 * This is intentional to match the backend API contract
 */
export interface UpdateRawMaterialRequest {
  commercialName?: string
  chemicalCategoryId?: string | null
  chemicalCategoryComposition?: string | null
  detailsOfOrigins?: string | null
  manufacturingProcess?: string | null
  startingCompound?: string | null
}

/**
 * Type Guard: Check if value is a RawMaterial
 */
export function isRawMaterial(value: unknown): value is RawMaterial {
  return (
    typeof value === "object" &&
    value !== null &&
    "rawMaterialId" in value &&
    "commercialName" in value &&
    "createdDate" in value
  )
}

/**
 * Type Guard: Check if value is a RawMaterialDetailed
 */
export function isRawMaterialDetailed(value: unknown): value is RawMaterialDetailed {
  return isRawMaterial(value) && ("supplierId" in value || "inciName" in value)
}
