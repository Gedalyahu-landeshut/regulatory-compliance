/**
 * Type definitions for Impurities Management module
 * Aligned with backend Spring Boot API responses
 */

// ============================================================================
// Impurity Reference Types
// ============================================================================

/**
 * Impurity entity from backend
 * Maps to ImpurityResponse DTO from Spring Boot
 */
export interface Impurity {
  id: string
  name: string
  casNumbers?: string[]
  restrictionLists?: RestrictionList[]
  comment?: string | null
  createdDate: string | Date
  modifiedDate: string | Date
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// Impurity Restriction Types
// ============================================================================

export type ConcentrationUnit = "PPM" | "PPB" | "%"

/**
 * Concentration value with unit
 * Maps to ConcentrationValueDto from Spring Boot
 */
export interface ConcentrationValue {
  value: number
  unit: ConcentrationUnit
}

/**
 * Restriction list reference data
 * Maps to RestrictionListResponse DTO from Spring Boot
 */
export interface RestrictionList {
  id: string // UUID
  name: string // Unique display name
  description?: string | null
  active?: boolean
  createdDate: string | Date
  modifiedDate: string | Date
  createdBy: string
  modifiedBy: string
}

/**
 * Application and use reference data
 * Maps to SubstanceApplicationAndUseResponse DTO from Spring Boot
 */
export interface SubstanceApplicationAndUse {
  id: string
  name: string
  category: "PRODUCT_FORM" | "TARGET_AREA" | "AGE_GROUP" | "OTHER"
  description?: string | null
  active?: boolean
  createdDate: string | Date
  modifiedDate: string | Date
  createdBy: string
  modifiedBy: string
}

/**
 * Impurity restriction with expanded reference data
 * Maps to ImpurityRestrictionResponse DTO from Spring Boot
 */
export interface ImpurityRestriction {
  id: string
  impurityId: string
  impurityName: string
  casNumbers?: string[]
  restrictionList: RestrictionList
  applicationsAndUses: SubstanceApplicationAndUse[]
  maxConcentration?: ConcentrationValue | null
  comment?: string | null
  createdDate: string | Date
  modifiedDate: string | Date
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// Form Types
// ============================================================================

export interface ImpurityFormValues {
  name: string
  casNumbers?: string[]
  comment?: string
}

export interface ImpurityRestrictionFormValues {
  impurityId: string
  restrictionList: string
  applicationsAndUses?: string[]
  maxConcentration?: {
    value: string | number
    unit: ConcentrationUnit
  } | null
  comment?: string
}

// ============================================================================
// Filter Types
// ============================================================================

export interface ImpurityFilters {
  searchTerm: string
}

export interface RestrictionFilters {
  searchTerm: string
  restrictionList: string | "all"
}

// ============================================================================
// Predefined Values
// ============================================================================

// Note: Restriction lists are now loaded from backend API
// See: GET /v1/reference-data/impurity/restriction-lists

export const APPLICATION_AND_USE_OPTIONS = [
  "Leave On",
  "Rinse Off",
  "Face (including neck)",
  "Body",
  "Hair",
  "Oral care",
  "Children under 3 years",
  "Children 3-12 years",
] as const

export const CONCENTRATION_UNITS: ConcentrationUnit[] = ["PPM", "PPB", "%"]

// ============================================================================
// Display Helper Types
// ============================================================================

export interface ImpurityOption {
  value: string
  label: string
  casNumbers?: string[]
}
