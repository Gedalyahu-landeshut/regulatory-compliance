/**
 * Substances Domain - Type Definitions
 *
 * All types used within the substances domain are defined here.
 * This ensures the domain is isolated and doesn't depend on shared types.
 */

// ============================================
// CAS/EINECS Identifier Types
// ============================================

/** CAS/EINECS Identifier for substance (matches backend SubstanceIdentifier) */
export interface SubstanceIdentifier {
  id: string
  casNumbers: string[] // Array of CAS numbers
  einecsNumbers?: string[] // Array of EINECS numbers
  source?: string // Origin of data
}

// ============================================
// SUBSTANCE TYPES
// ============================================

/** Substance status enumeration */
export type SubstanceStatus = "active" | "archived" | "under-review"

/** Substance entity (aligned with backend SubstanceResponse structure) */
export interface Substance {
  id: string
  euName: string
  usName: string
  allergens26: boolean
  regulatoryNotes?: string

  // DEPRECATED: These will be migrated to dynamic aliases system
  inciMixed?: string
  inciBrazil?: string
  inciChina?: string
  technicalName?: string
  canadianTrivialName?: string

  identifiers: SubstanceIdentifier[]

  // Substance Class (one-to-one, nullable) - renamed to avoid TypeScript keyword conflict
  substanceClass?: SubstanceClassificationAssignment | null

  // Families (many-to-many) - Backend will return array
  families?: SubstanceFamilyAssignment[]

  // Allergen Groups (many-to-many)
  allergenGroups?: SubstanceAllergenGroupAssignment[]

  // Primary Function (one-to-one, nullable)
  function?: SubstanceFunctionAssignment | null

  // Function Inventories (many-to-many)
  functionInventories?: SubstanceFunctionInventoryAssignment[]

  // Aliases (one-to-many) - Dynamic alias system
  aliases?: SubstanceAlias[]

  // Legacy fields for backward compatibility
  class?: string
  functionsInventory?: string[]

  restrictions?: RestrictionSummary[]
  blacklists?: string[]
  documents?: Document[]
  notes?: RegulatoryNote[]
  status?: SubstanceStatus
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

// ============================================
// RESTRICTION TYPES
// ============================================

export type RestrictionType = "listed" | "unlisted" | "regulated" | "forbidden"

export interface Restriction {
  id: string
  substanceId: string
  country: string
  type: RestrictionType
  maxPercentage?: number
  applications: string[]
  observations?: string
  internalComment?: string
  labelingRequirements?: string
  reference?: string
  revisionDate?: string
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface RestrictionSummary {
  country: string
  type: RestrictionType
  maxPercentage?: number
}

// ============================================
// DOCUMENT & NOTES TYPES
// ============================================

export interface Document {
  id: string
  name: string
  comment?: string
  fileUrl: string
  category?: string
  renewable?: boolean
  expiresAt?: string
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface NoteAttachment {
  id: string
  name: string
  type: "pdf" | "excel" | "word" | "image" | "other"
  url: string
  size?: string
  uploadedAt: string
}

export interface RegulatoryNote {
  id: string
  content: string
  createdAt: string
  createdBy: string
  attachments?: NoteAttachment[]
}

// ============================================
// INCI TYPES
// ============================================

export interface InciAlias {
  id: string
  type: "synonym" | "variant" | "deprecated" | "regional"
  linkedInci: string
}

export interface InciResponse {
  id: string
  name: string
  translations?: {
    [language: string]: string
  }
}

// ============================================
// FUNCTION TYPES (Reference Data)
// ============================================

export type FunctionType = "Defined List" | "Official Inventory"

export interface SubstanceFunction {
  id: string
  name: string
  type?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceFunctionAssignment {
  id: string
  substanceId: string
  substanceFunctionId: string
  substanceFunction: SubstanceFunction
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceFunctionInventory {
  id: string
  name: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceFunctionInventoryAssignment {
  id: string
  substanceId: string
  inventoryId: string
  substanceFunctionInventory: SubstanceFunctionInventory
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================
// SUBSTANCE CLASS TYPES (Reference Data)
// Note: "substanceClass" is used to avoid TypeScript keyword conflict with "class"
// This represents the classification/class of a substance
// ============================================

export interface SubstanceClass {
  id: string
  name: string
  category?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceClassificationAssignment {
  id: string
  substanceId: string
  substanceClassId: string
  substanceClass: SubstanceClass
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================
// FAMILY TYPES (Reference Data)
// ============================================

export interface SubstanceFamily {
  id: string
  name: string
  description?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceFamilyAssignment {
  id: string
  substanceId: string
  substanceFamilyId: string
  substanceFamily: SubstanceFamily
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================
// ALLERGEN TYPES (Reference Data)
// ============================================

export interface AllergenGroup {
  id: string
  name: string
  description?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SubstanceAllergenGroupAssignment {
  id: string
  substanceId: string
  allergenGroupId: string
  allergenGroup: AllergenGroup
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================
// ALIAS TYPES (Reference Data + Assignments)
// ============================================

/**
 * Substance Alias Type (reference data)
 * Defines the type of alias (Trade Name, ECHA Name, etc.)
 */
export interface SubstanceAliasType {
  id: string
  name: string // "Trade Name", "ECHA Name", "IUPAC Name", etc.
  description?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Substance Alias (old structure - deprecated)
 * Links a substance to an INCI through a specific alias type
 */
export interface SubstanceAlias {
  id: string
  substanceId: string
  aliasTypeId: string
  aliasTypeName: string // Denormalized for convenience
  inci: InciResponse // Full INCI object (not just name)
  createdDate: string
  createdBy: string
  lastModifiedDate: string
  lastModifiedBy: string
}

/**
 * Substance Alias Value
 * Individual assignment of INCI to alias type for a substance
 * Returned from backend grouped by type
 */
export interface SubstanceAliasValue {
  assignmentId: string // UUID of the assignment
  inci: InciResponse // Full INCI entry
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * Substance Alias Type with Values
 * Backend response structure - alias type grouped with all its assigned INCI values
 * Matches backend SubstanceAliasTypeWithValuesResponse
 */
export interface SubstanceAliasTypeWithValues {
  aliasType: SubstanceAliasType
  values: SubstanceAliasValue[] // Can be empty if not assigned
}

/**
 * Aliases Form Values
 * Maps alias type ID to selected INCI ID
 * Used in edit mode form
 */
export interface AliasesFormValues {
  [aliasTypeId: string]: string // INCI ID or empty string
}

// ============================================
// RAW MATERIAL TYPES (Reference)
// ============================================

export type RawMaterialStatus =
  | "active"
  | "pending"
  | "discontinued"
  | "restricted"
  | "approved"
  | "review"

export interface RawMaterial {
  id: string
  commercialName: string
  supplierId: string
  siteId: string
  siteCode: string
  status: RawMaterialStatus
  inciName: string
  inciId?: string
  cas?: string
  einecs?: string
  percentage?: number
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
  documents?: Document[]
  notes?: RegulatoryNote[]
}

// ============================================
// PAGINATION TYPES
// ============================================

export interface PageInfo {
  size: number
  number: number
  totalElements: number
  totalPages: number
}

export interface PaginatedResponse<T> {
  content: T[]
  page: PageInfo
}

export interface SpringPageResponse<T> {
  content: T[]
  pageable: {
    pageNumber: number
    pageSize: number
    sort: {
      empty: boolean
      sorted: boolean
      unsorted: boolean
    }
    offset: number
    paged: boolean
    unpaged: boolean
  }
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
  numberOfElements: number
  empty: boolean
  sort: {
    empty: boolean
    sorted: boolean
    unsorted: boolean
  }
}

// ============================================
// ERROR TYPES
// ============================================

export interface ApiError {
  status: number
  message: string
  problemDetail?: ProblemDetail
}

export interface ProblemDetail {
  type: string
  title: string
  detail: string
  status: number
  instance: string
  timestamp: string
  path: string
  traceId: string
}

// ============================================
// SEARCH & FILTER TYPES
// ============================================

/**
 * Substance search request (matches backend SubstanceSearchRequest)
 * Sent as POST body to /v1/substances/search
 */
export interface SubstanceSearchRequest {
  text?: string                  // Searches across euName, usName, and CAS numbers
  textOperator?: "STARTS_WITH" | "CONTAINS"  // Search operator mode (default: STARTS_WITH if not provided)
  substanceClassIds?: string[]   // Filter by substance class UUIDs (renamed from classificationIds)
  functionIds?: string[]         // Filter by function UUIDs
  familyIds?: string[]           // Filter by family UUIDs
  allergens26?: boolean          // Filter by allergen status
}

// ============================================
// SUBSTANCE REFERENCE TYPES
// ============================================