// CAS/EINECS Identifier for substance (matches backend SubstanceIdentifier)
export interface SubstanceIdentifier {
  id: string
  casNumbers: string[] // Array of CAS numbers
  einecsNumbers?: string[] // Array of EINECS numbers
  source?: string // Origin of data (e.g., "Supplier documentation", "Regulatory list", "Literature reference")
}

// Substance entity (aligned with backend SubstanceResponse structure)
// Backend field names: euName, usName, identifiers, classification, family, allergenGroups, createdDate, modifiedDate, modifiedBy
export interface Substance {
  id: string
  // Required INCI Names (backend: euName, usName)
  euName: string
  usName: string

  // Optional INCI Aliases
  inciMixed?: string
  inciBrazil?: string
  inciChina?: string
  technicalName?: string
  canadianTrivialName?: string

  // CAS/EINECS Identifiers (backend: identifiers)
  identifiers: SubstanceIdentifier[]

  // Classification Fields (from backend SubstanceResponse)
  // One-to-One Relationships:
  // - classification: The substance's classification (colorant, preservative, etc.)
  // - family: The substance's family assignment (solvent, polymer, fragrance, etc.)
  // Many-to-Many Relationship:
  // - allergenGroups: The substance's allergen group assignments (citral, eugenol, etc.)
  classification?: any // SubstanceClassificationResponse from backend
  family?: any // SubstanceFamilyAssignmentResponse from backend
  allergenGroups?: any[] // List of SubstanceAllergenGroupAssignmentResponse from backend

  // Legacy fields (deprecated - kept for backward compatibility)
  class?: string // Deprecated: use classification.classification.name instead
  families: string[] // Deprecated: use family.substanceFamily.name instead
  allergenGroup?: string // Deprecated: use allergenGroups array instead
  allergens26: string[] // List of 26 allergens present in this substance

  // Functions
  primaryFunction?: SubstanceFunctionAssignment // One-to-one: Primary function
  functionInventoryAssignments?: SubstanceFunctionInventoryAssignment[] // Many-to-many: Regulatory inventories

  // Deprecated - kept for backward compatibility
  functions?: string[] // From defined list
  functionsInventory?: string[] // As per official inventory

  // Regulatory data
  restrictions: RestrictionSummary[]
  documents: Document[]
  notes: RegulatoryNote[]

  // Metadata (backend field names: createdDate, modifiedDate, modifiedBy)
  status: SubstanceStatus
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

export interface Restriction {
  id: string
  substanceId: string
  country: string
  type: "listed" | "unlisted" | "regulated" | "forbidden"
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
  type: "listed" | "unlisted" | "regulated" | "forbidden"
  maxPercentage?: number
}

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
// PAGINATION TYPES (Backend - Spring Boot)
// ============================================

/**
 * Pagination metadata from Spring Boot Page response
 * Represents the nested "page" object in backend responses
 */
export interface PageInfo {
  size: number // Items per page
  number: number // Current page number (0-indexed)
  totalElements: number // Total count across all pages
  totalPages: number // Total number of pages
}

/**
 * Paginated response from backend (Spring Boot Page format)
 * Used by all API endpoints that return paginated data
 *
 * @template T - The type of items in the content array
 *
 * @example
 * ```typescript
 * // Backend response structure:
 * {
 *   "content": [...],
 *   "page": {
 *     "size": 20,
 *     "number": 0,
 *     "totalElements": 100,
 *     "totalPages": 5
 *   }
 * }
 * ```
 */
export interface PaginatedResponse<T> {
  content: T[] // Array of items for current page
  page: PageInfo // Pagination metadata
}

// Full Spring Boot Page response structure (kept for reference, but PaginatedResponse is preferred)
export interface SpringPageResponse<T> {
  content: T[] // Array of items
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
  totalElements: number // Total count across all pages
  totalPages: number // Total number of pages
  size: number // Items per page
  number: number // Current page number (0-indexed)
  first: boolean // Is first page?
  last: boolean // Is last page?
  numberOfElements: number // Items in current page
  empty: boolean // Is page empty?
  sort: {
    empty: boolean
    sorted: boolean
    unsorted: boolean
  }
}

// API Error types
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

export type RestrictionType = Restriction["type"]
export type RestrictionCountry = Restriction["country"]
export type SubstanceStatus = "active" | "archived" | "under-review"

// Substance Manager Types
export interface InciAlias {
  id: string
  type: "synonym" | "variant" | "deprecated" | "regional"
  linkedInci: string
}

// ============================================
// SUBSTANCE FUNCTIONS
// ============================================

/**
 * Primary function assignment (one-to-one relationship)
 * Each substance has exactly ONE primary function
 */
export interface SubstanceFunctionAssignment {
  substanceId: string
  functionId: string
  substanceFunction: SubstanceFunction
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * Primary function reference data (Humectant, Emollient, Solvent, etc.)
 */
export interface SubstanceFunction {
  id: string
  name: string
  description?: string
  active?: boolean
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * Regulatory inventory reference data (EU CosIng, US FDA, etc.)
 */
export interface SubstanceFunctionInventory {
  id: string
  name: string
  active?: boolean
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * Many-to-many assignment of substance to regulatory inventories
 */
export interface SubstanceFunctionInventoryAssignment {
  id: string
  substanceId: string
  inventoryId: string
  substanceFunctionInventory: SubstanceFunctionInventory
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

export interface SubstanceFormData {
  // Section 1: Identification
  id: string
  inciEU: string
  inciUS: string

  // Section 2: Alias INCI
  aliases: InciAlias[]

  // Section 3: CAS/EINECS (using SubstanceIdentifier)
  casEinecsPairs: SubstanceIdentifier[]

  // Section 4: Classification
  class?: string
  families: string[]
  allergenGroup?: string
  allergens26: string[] // List of 26 allergens present

  // Section 5: Functions
  primaryFunctionId?: string // One-to-one: Primary function ID
  inventoryIds?: string[] // Many-to-many: Regulatory inventory IDs

  // Deprecated - kept for backward compatibility
  functions?: string[]
  functionsInventory?: string[]

  // Section 6: Notes
  notes: RegulatoryNote[]
}

// Raw Materials Module Types
export type RawMaterialStatus =
  | "active"
  | "pending"
  | "discontinued"
  | "restricted"
  | "approved"
  | "review"

export interface Site {
  id: string
  code: string
  name: string
  location: string
  country: string
  codePattern: string // e.g., "PAR-{year}-{seq}"
  active: boolean
}

export interface Company {
  id: string
  name: string
  type: "supplier" | "manufacturer" | "both"
  logo?: string
  contact?: string
  email?: string
  country?: string
}

// Backend RawMaterialResponse - minimal fields returned from API
export interface RawMaterial {
  id: string // rawMaterialId from backend
  commercialName: string
  siteCode: string
  rawMaterialCode: string
  internalStatusName: string
  internalStatusColorCode: string
  // Audit Fields
  createdDate: string // ZonedDateTime from backend
  modifiedDate: string // ZonedDateTime from backend
  createdBy: string
  modifiedBy: string
}

// Extended RawMaterial type for detailed views (when more data is available)
export interface RawMaterialDetailed extends RawMaterial {
  supplierId?: string
  siteId?: string
  status?: RawMaterialStatus

  // INCI & Composition
  inciName?: string
  inciId?: string // Reference to InciEntry
  cas?: string
  einecs?: string
  percentage?: number

  // Descriptive Information (US 3.2.1)
  description?: string // Free-text field (long paragraph)
  launchDate?: string // Format: YYYY-MM (Month/Year)
  productType?: string // Reference to ProductType (predefined and editable)
  properties?: string[] // Reference to RawMaterialProperty (predefined and editable, multi-select)

  // Additional Info
  grade?: string
  origin?: string
  batch?: string
  expiryDate?: string
  certifications?: string[]

  // References
  documents?: Document[]
  notes?: RegulatoryNote[]
}

// Raw Material Description - Separate entity for descriptive information (US 3.2.1)
export interface RawMaterialDescription {
  rawMaterialId: string
  description?: string
  productTypeId?: string
  productTypeName?: string
  launchDate?: string // LocalDate format: YYYY-MM-DD
  createdDate: string // ZonedDateTime
  modifiedDate: string // ZonedDateTime
  createdBy: string
  modifiedBy: string
}

// Reference Data for Raw Materials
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

export interface RawMaterialProperty {
  id: string
  name: string
  description?: string
  category?: string // Optional grouping (e.g., "Physical", "Chemical", "Performance")
  active: boolean
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface RawMaterialFilters {
  searchTerm: string
  siteId: string | null
  siteCode: string | null
  status: RawMaterialStatus | "all"
  supplierId: string | null
  inciName: string | null
}

// =============================================
// ORIGIN & SUSTAINABILITY (US 4.2.0)
// =============================================

// Reference Data
export interface OriginType {
  id: string
  name: string // e.g., "Végétal", "Animal", "Minéral", "Synthétique"
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface ChemicalCategory {
  id: string
  name: string // e.g., "Surfactant", "Emollient", "Preservative"
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface Country {
  code: string // ISO country code (PK)
  name: string
  region?: string
  active?: boolean
}

// Main Origin Reference Data
export interface MainOrigin {
  id: string
  name: string
  active?: boolean
  createdDate?: string
  modifiedDate?: string
  createdBy?: string
  modifiedBy?: string
}

// Raw Material Origin (links raw material to main origin)
export interface RawMaterialOrigin {
  id: string
  rawMaterialId: string
  mainOrigin: MainOrigin
  percentage: number | null // 0.0001 to 100.0000, up to 4 decimals (optional)
  displayOrder: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * @deprecated Use RawMaterialOrigin instead
 */
export interface RawMaterialOriginType {
  id: string
  rawMaterialId: string
  originType: OriginType
  percentage: number // 0.01 to 100.00, up to 4 decimals
  displayOrder: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Country Origin Breakdown
export interface RawMaterialCountryOrigin {
  id: string
  rawMaterialId: string
  country: Country
  percentage: number | null // 0.01 to 100.00, up to 4 decimals (optional)
  displayOrder: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Natural Index (1:1 relationship with RawMaterial)
export interface RawMaterialNaturalIndex {
  id: string
  rawMaterialId: string
  // ISO 16128 indicators (4 decimals)
  isoNaturalContent?: number // 0.0000 to 100.0000
  isoNaturalOriginContent?: number
  isoOrganicContent?: number
  isoOrganicOriginContent?: number
  // COSMOS indicators (6 decimals)
  cosmosSyntheticGraft?: number // 0.000000 to 100.000000
  cosmosSynthetic?: number
  cosmosPpai?: number // Plant-based and Physically Altered Ingredient
  cosmosCpai?: number // Chemically Processed Agro-Ingredient
  cosmosOrganicPpai?: number
  cosmosOrganicCpai?: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// Sustainability Components
export interface RawMaterialSustainabilityComponent {
  id: string
  rawMaterialId: string
  component: string // Free text (e.g., "Coconut", "Palm", "Soy")
  certification?: string // Free text (e.g., "RSPO", "FairTrade", "COSMOS")
  certificationNumber?: string
  geographicOrigin?: Country
  displayOrder: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// =============================================
// RAW MATERIAL DOCUMENTS (US 3.2.2)
// =============================================

/**
 * Document Core - matches backend DocumentCoreResponse
 * Represents the physical file and its storage metadata
 */
export interface DocumentCore {
  id: string
  name: string              // Document name (not filename)
  comment?: string          // Optional comment
  fileName: string          // Original file name
  fileSize: number          // Bytes
  mimeType: string          // MIME type (e.g., "application/pdf")
  fileExtension: string     // e.g., "pdf", "docx"
  checksum: string          // SHA-256 hash
  storageType: string       // LOCAL, S3, etc.
  storageKey: string        // Path or key in storage
  version: number           // Version number
  isLatest: boolean         // Is latest version flag
}

/**
 * Document Type - matches backend DocumentTypeResponse
 * Predefined document categories (CoA, MSDS, TDS, etc.)
 */
export interface DocumentType {
  id: string
  name: string
  code: string
  description?: string
  displayOrder: number      // Sort order for display
  active: boolean
}

export interface Language {
  code: string // ISO code (e.g., "EN", "FR")
  name: string
  nativeName: string
}

/**
 * Document status enum - matches backend DocumentStatus
 * Status is auto-calculated based on expiration date:
 * - ACTIVE: Valid and not expiring soon
 * - EXPIRED: Past expiration date
 * - EXPIRING_SOON: Will expire within 30 days (threshold configurable)
 * - MISSING: Requested but not uploaded
 */
export enum DocumentStatus {
  ACTIVE = "ACTIVE",
  EXPIRED = "EXPIRED",
  EXPIRING_SOON = "EXPIRING_SOON",
  MISSING = "MISSING"
}

export interface RawMaterialDocument {
  id: string
  rawMaterialId: string
  documentCore: DocumentCore
  documentType: DocumentType
  language: Language
  documentDate?: string // LocalDate format: YYYY-MM-DD
  documentExpirationDate?: string // LocalDate format: YYYY-MM-DD
  documentRequestDate?: string // LocalDate format: YYYY-MM-DD
  comment?: string
  status: DocumentStatus
  createdOn: string // ZonedDateTime
  createdBy: string
  updatedOn: string // ZonedDateTime
  updatedBy: string
}

// =============================================
// RAW MATERIAL COMPOSITION (US 3.2.3)
// =============================================

export interface CompositionEntry {
  id: string
  rawMaterialId: string
  versionId: string // Links to CompositionVersion

  // Substance identification (from Substances Table)
  substanceId: string
  inciNameEU: string // Display from linked substance
  inciNameUS: string // Display from linked substance
  selectedCasNumber: string // Selected CAS from substance's casEinecsPairs

  // Percentages
  percentageUsed: number // Up to 6 decimal places
  percentageMin?: number // Optional, up to 6 decimal places
  percentageMax?: number // Optional, up to 6 decimal places

  // Additional info
  origins?: string // Free-text
  reachRegistrationNumber?: string // Alphanumeric

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface CompositionVersion {
  id: string
  rawMaterialId: string
  versionNumber: number // Auto-incremented (V1, V2, V3...)
  status: "active" | "archived"
  comment: string // Mandatory explanation of changes

  // Snapshot of composition at this version
  entries: CompositionEntry[]
  totalPercentage: number // Calculated sum of percentageUsed

  // System-generated
  createdAt: string
  createdBy: string
}

export interface ImpurityEntry {
  id: string
  rawMaterialId: string

  // Impurity identification (from predefined Impurities Table)
  impurityId: string
  impurityName: string // Display from linked impurity
  casNumber: string // Auto-populated from linked impurity

  // Quantities
  minQuantity?: number // Variable precision
  maxQuantity?: number // Variable precision
  unit: string // %, ppm, ppb, mg/kg, μg/kg (configurable dropdown)

  // Additional info
  comment?: string

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface CompositionAlert {
  id: string
  rawMaterialId: string

  // Alert definition (from user-defined configuration table)
  alertName: string // e.g., "CMR Substance Present", "SVHC Listed", "Vegan Compliance"
  status: "ok" | "not_ok" | "uncertain" | "not_applicable"

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export type AlertStatus = "ok" | "not_ok" | "uncertain" | "not_applicable"

export const ALERT_STATUS_CONFIG: Record<AlertStatus, { label: string; icon: string; color: string }> = {
  ok: { label: "OK", icon: "✅", color: "text-green-600" },
  not_ok: { label: "Not OK", icon: "❌", color: "text-red-600" },
  uncertain: { label: "Uncertain", icon: "⚠️", color: "text-orange-600" },
  not_applicable: { label: "Not Applicable", icon: "⊘", color: "text-slate-400" },
}

// =============================================
// RAW MATERIAL PROPERTIES (US 3.2.4)
// =============================================

// Sub-section 3.2.4.1: Nature, Origins & Sustainability
export interface NatureOriginsData {
  id: string
  rawMaterialId: string

  // Chemical Category
  chemicalCategory?: string // User-configurable dropdown
  chemicalCategoryComposition?: string // Long paragraph

  // Primary Origins (multiple rows)
  primaryOrigins: OriginBreakdown[]
  detailsOfOrigins?: string // Long paragraph

  // Manufacturing Process
  manufacturingProcess?: string // Long paragraph (Tab 1)
  startingCompound?: string // Long paragraph (Tab 2)

  // Country of Origin
  countryOfOriginBreakdown: CountryBreakdown[]

  // Sustainability
  sustainabilityDetails: SustainabilityDetail[]

  // System-generated
  updatedAt: string
  updatedBy: string
}

export interface OriginBreakdown {
  id: string
  origin: string // User-configurable dropdown (e.g., "Plant-based", "Synthetic", "Mineral")
  percentage: number // Up to 4 decimal places
}

export interface CountryBreakdown {
  id: string
  country: string // ISO 3166 or custom list
  percentage: number // Up to 4 decimal places
}

export interface SustainabilityDetail {
  id: string
  component: string // e.g., "Coconut (Cocos nucifera)"
  certification?: string // e.g., "RSPO", "FairTrade", "COSMOS"
  certificationNumber?: string
  geographicOrigin: string // Country or regional zone
}

// Sub-section 3.2.4.2: Specifications
export interface SpecificationEntry {
  id: string
  rawMaterialId: string
  versionId: string // Links to SpecificationVersion

  // Analysis details
  analysis: string // Predefined + user-configurable (e.g., "pH", "Viscosity")
  unit?: string // Free-text or dropdown

  // Value specification (EITHER specification OR min/max, NOT both)
  specification?: string // e.g., "pH 5.5", "Colorless"
  min?: number // Up to 6 decimal places
  max?: number // Up to 6 decimal places

  // Methods
  referenceMethod?: string // e.g., "ISO 1234", "USP 42"
  method?: string // Additional procedural details

  // Additional info
  comment?: string

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface SpecificationVersion {
  id: string
  rawMaterialId: string
  versionNumber: number
  versionLabel?: string // Optional user-defined label
  status: "active" | "archived"

  // Snapshot
  entries: SpecificationEntry[]

  // System-generated
  createdAt: string
  createdBy: string
}

// Sub-section 3.2.4.3: Conditions of Use
export interface ConditionsOfUse {
  id: string
  rawMaterialId: string

  // Text fields
  incompatibility?: string // Long paragraph
  formulationGuidance?: string // Long paragraph
  storageConditions?: string // Long paragraph
  disposalInformation?: string // Long paragraph
  solubility?: string // Free-text

  // Numeric fields
  shelfLifeMonths?: number // Integer
  density?: number // Up to 4 decimal places
  carbonFootprint?: number // Up to 4 decimal places
  carbonFootprintUnit?: string // Dropdown (e.g., "mg CO₂ / kg", "g CO₂ / kg")
  usagePercentageMin?: number // Up to 4 decimal places
  usagePercentageMax?: number // Up to 4 decimal places

  // System-generated
  updatedAt: string
  updatedBy: string
}

// Sub-section 3.2.4.4: GHS Risk Phrases and Labeling
export interface GHSRiskData {
  id: string
  rawMaterialId: string

  // General comment
  comment?: string // Long paragraph

  // Classification
  classifications: GHSClassificationEntry[]

  // System-generated
  updatedAt: string
  updatedBy: string
}

export interface GHSClassificationEntry {
  id: string
  rawMaterialId: string

  // Classification
  classification: string // Predefined GHS hazard classes (non-editable)

  // Global Risk Code and Pictogram (linked)
  globalRiskCode: string // e.g., "GHS01", "GHS02" (non-editable dropdown)
  pictogram: string // Auto-filled based on globalRiskCode

  // Signal Word
  signalWord: "none" | "caution" | "warning" | "danger" // Non-editable dropdown

  // EUH Codes (multiple entries)
  euhCodes: GHSCodeEntry[]

  // P Codes (multiple entries)
  pCodes: GHSCodeEntry[]

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

export interface GHSCodeEntry {
  id: string
  code: string // e.g., "EUH066", "P280" (non-editable dropdown)
  legalText: string // Auto-filled from predefined lists
}

export interface GHSLabelingData {
  id: string
  rawMaterialId: string

  // Hazard Statements (multiple entries)
  hazardStatements: HazardStatement[]

  // PPE Requirements (multiple entries)
  ppeRequirements: PPERequirement[]

  // System-generated
  updatedAt: string
  updatedBy: string
}

export interface HazardStatement {
  id: string
  hazardStatement: string // Description (e.g., "Causes skin irritation")
  hazardNumber: string // H-code (e.g., "H315")
}

export interface PPERequirement {
  id: string
  ppeDescription: string // e.g., "Safety Gloves", "Safety Goggles"
  pictogram?: string // Optional icon/image
}

// Sub-section 3.2.4.5: Microplastic
export interface MicroplasticData {
  id: string
  rawMaterialId: string

  spmStatus: "banned" | "derogation_4a" | "derogation_5b" | "exclusion" | "non_applicable"
  spmStatusJustification?: string // Long paragraph
  assessmentMethod?: string // Free-text
  results?: string // Long paragraph
  supportingDocumentUrl?: string // File upload
  supportingDocumentName?: string

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// Sub-section 3.2.4.6: Animal Testing
export interface AnimalTestingData {
  id: string
  rawMaterialId: string

  noAnimalTestingAfterMarch2009: boolean // Checkbox
  comment?: string // Long paragraph

  // System-generated
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// =============================================
// REGULATORY CALCULATION SYSTEM
// =============================================

// Regulatory restriction for substance-based calculations
export interface RegulatoryRestriction {
  id: string
  substanceId: string
  inciName: string
  country: string
  regulationType: "forbidden" | "regulated" | "listed" | "unlisted"
  maxPercentageInFormula?: number // Max % allowed in final formula
  maxPercentageInRawMaterial?: number // Max % in raw material composition
  applications?: string[] // Product types where restriction applies
  observations?: string
  reference?: string // Regulatory reference
}

// Live regulatory roll-up calculation result
export interface RegulatoryRollup {
  substanceId: string
  inciName: string
  casNumber?: string
  percentageInComposition: number

  // Regulatory status
  isForbidden: boolean
  isRegulated: boolean

  // Restrictions
  regulatoryRestrictions: RegulatoryRestriction[]

  // Calculated limits
  maxPercentageInFormula: number | null // Most restrictive limit
  restrictionSource: string // Which restriction is most limiting
  complianceStatus: "compliant" | "non_compliant" | "warning" | "check_required"
  complianceMessage: string
}

// Document compliance status
export interface DocumentComplianceStatus {
  documentType: string
  isCritical: boolean // Marked as critical for compliance
  hasValidDocument: boolean
  latestDocument?: RawMaterialDocument
  expirationStatus?: "valid" | "expiring_soon" | "expired" | "missing"
  daysUntilExpiration?: number
  blockingReason?: string
}

// Overall compliance summary for raw material
export interface RawMaterialComplianceStatus {
  rawMaterialId: string
  overallStatus: "compliant" | "warning" | "non_compliant" | "blocked"

  // Document status
  documentStatus: DocumentComplianceStatus[]
  hasExpiredCriticalDocuments: boolean
  hasExpiringSoonDocuments: boolean

  // Composition status
  compositionStatus: "valid" | "invalid" | "incomplete"
  totalPercentage: number
  hasRegulatoryIssues: boolean
  regulatoryRollup: RegulatoryRollup[]

  // Properties status
  microplasticStatus?: "banned" | "derogation_4a" | "derogation_5b" | "exclusion" | "non_applicable"
  animalTestingCompliant?: boolean

  // Active alerts
  activeAlertsCount: number
  criticalAlertsCount: number

  // Blocking conditions
  isBlocked: boolean
  blockingReasons: string[]

  // Last updated
  lastCalculated: string
}

// =============================================
// FEATURE 1: MATERIAL HEALTH SCORE™ & LIFECYCLE AUTOMATON
// =============================================

// Health Score calculation result
export interface HealthScoreBreakdown {
  overall: number // 0-100
  pillars: {
    regulatory: number // Weight: 30%
    safety: number // Weight: 25%
    environmental: number // Weight: 20%
    documentation: number // Weight: 15%
    quality: number // Weight: 10%
  }
  confidence: number // 0-100
  lastCalculated: string
  factors: HealthFactor[]
}

// Individual factors contributing to health score
export interface HealthFactor {
  pillar: "regulatory" | "safety" | "environmental" | "documentation" | "quality"
  description: string
  impact: number // -100 to +100 (negative = penalty, positive = bonus)
  severity: "critical" | "warning" | "positive" | "info"
  source?: string // Where this factor came from (e.g., "Composition analysis", "Document status")
}

// Lifecycle state machine
export type MaterialLifecycleStatus =
  | "draft" // Initial state, not ready for use
  | "under_review" // Submitted for regulatory review
  | "approved" // Ready for use in formulas
  | "restricted" // Conditional use only
  | "sunset" // Phasing out, use discouraged
  | "archived" // No longer available

// Lifecycle transition definition
export interface StateTransition {
  from: MaterialLifecycleStatus
  to: MaterialLifecycleStatus
  trigger: TransitionTrigger
  conditions: TransitionCondition[]
  actions: AutomatedAction[]
  requiresApproval: boolean
  approvalRole?: string // e.g., "regulatory_manager", "quality_assurance"
}

// Triggers that can initiate state transitions
export type TransitionTrigger =
  | "manual" // User clicks "Approve", "Archive", etc.
  | "health_score_threshold" // Score crosses threshold (e.g., >80 for auto-approve)
  | "document_expiration" // Critical document expires
  | "regulatory_change" // New restriction detected
  | "supplier_audit_fail" // Supplier audit results
  | "time_based" // After X days in current state
  | "composition_change" // Composition updated

// Conditions that must be met for transition
export interface TransitionCondition {
  type:
    | "health_score_above"
    | "health_score_below"
    | "documents_valid"
    | "no_critical_restrictions"
    | "time_in_state"
    | "manual_approval"
  value?: number | string // Threshold value (e.g., 80 for score, "30 days" for time)
  description: string
}

// Automated actions executed on transition
export interface AutomatedAction {
  type:
    | "send_notification" // Email/SMS to stakeholders
    | "create_task" // Add task to workflow queue
    | "update_flag" // Set internal flag
    | "log_event" // Audit log entry
    | "recalculate_score" // Trigger score recalculation
  target?: string // Who/what receives the action
  message?: string // Notification content
  metadata?: Record<string, any>
}

// Lifecycle history for audit trail
export interface LifecycleHistoryEntry {
  id: string
  rawMaterialId: string
  fromState: MaterialLifecycleStatus
  toState: MaterialLifecycleStatus
  trigger: TransitionTrigger
  triggeredBy: string // User ID or "system"
  timestamp: string
  reason?: string // Manual explanation
  metadata?: {
    healthScoreAtTransition?: number
    documentsValidAtTransition?: boolean
    criticalFactors?: string[]
  }
}

// Extended RawMaterial with Health Score
export interface RawMaterialWithHealth extends RawMaterial {
  healthScore?: HealthScoreBreakdown
  lifecycleStatus: MaterialLifecycleStatus
  lifecycleHistory?: LifecycleHistoryEntry[]
  nextReviewDate?: string // When next assessment is due
  riskLevel?: "low" | "medium" | "high" | "critical"
}
