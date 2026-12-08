/**
 * Blacklist Module - Type Definitions
 *
 * Defines all TypeScript interfaces for the Blacklist module including:
 * - Core Blacklist entity
 * - Five types of rules (Substance, Impurity, Warning, Origin, Regulatory)
 * - Compliance check result types
 */

// ============================================================================
// Core Blacklist Entity
// ============================================================================

export interface Blacklist {
  id: string
  name: string
  brands: string[] // Array of brand names/identifiers
  comments?: string
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// ============================================================================
// Rule Types
// ============================================================================

export type RuleType =
  | "substance"
  | "impurity"
  | "warning"
  | "origin"
  | "regulatory"

export type RuleStatus = "active" | "inactive" | "archived"

// ----------------------------------------------------------------------------
// Substance Rules
// ----------------------------------------------------------------------------

// Selection method - used only in the UI form, not stored in SubstanceRule
export type SubstanceSelectionMethod = "individual" | "keyword" | "family"

export interface SubstanceRule {
  id: string
  blacklistId: string
  substanceId: string // Single substance per rule (required)

  // Concentration limits
  minPercentage?: number // Optional minimum threshold
  maxPercentage: number // Maximum allowed percentage

  comment?: string
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// ----------------------------------------------------------------------------
// Impurity Rules
// ----------------------------------------------------------------------------

export type ImpurityRuleType =
  | "formula_total" // Type A: Aggregate across all raw materials
  | "per_raw_material" // Type B: Maximum per individual raw material

export type ImpurityUnit = "ppm" | "ppb" | "percent"

export interface ImpurityRule {
  id: string
  blacklistId: string
  impurityId: string // Reference to impurity entity
  impurityName: string // For display (e.g., "Lead")
  casNumber: string // CAS number (e.g., "7439-92-1")
  ruleType: ImpurityRuleType
  maxValue: number
  unit: ImpurityUnit
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// ----------------------------------------------------------------------------
// Raw Material Warning Rules
// ----------------------------------------------------------------------------

export type WarningType = "gmo_alert" | "animal_testing"

export type WarningStatus = "green" | "red" | "amber" | "unknown"

export interface WarningRule {
  id: string
  blacklistId: string
  warningType: WarningType
  requiredValue: WarningStatus // Required status (e.g., must be "green")
  appliesTo: "all" | string[] // "all" or specific raw material IDs
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// For displaying warning rule details
export interface WarningRuleDisplay extends WarningRule {
  appliesToDisplay: string // "All raw materials" or list of RM names
}

// ----------------------------------------------------------------------------
// Origin Rules
// ----------------------------------------------------------------------------

export type OriginRuleMode = "allow_only" | "block"

export interface OriginRule {
  id: string
  blacklistId: string
  ruleMode: OriginRuleMode
  origins: string[] // List of origin names (e.g., ["Natural", "Plant-derived", "Mineral"])
  createdAt: string
  createdBy: string
  updatedAt: string
  updatedBy: string
}

// ----------------------------------------------------------------------------
// Regulatory Scope
// ----------------------------------------------------------------------------

export type RegulatoryRegion =
  | "EU"
  | "US"
  | "Japan"
  | "China"
  | "Brazil"
  | "Canada"
  | "South Korea"
  | "Australia"

export interface RegulatoryScope {
  id: string
  blacklistId: string
  regions: RegulatoryRegion[] // Selected regions for compliance checking
  updatedAt: string
  updatedBy: string
}

// ============================================================================
// Compliance Check Types
// ============================================================================

export type ComplianceStatus = "compliant" | "non_compliant" | "not_verifiable"

// ----------------------------------------------------------------------------
// Overall Compliance Result
// ----------------------------------------------------------------------------

export interface ComplianceResult {
  id: string
  formulaId: string
  formulaName: string
  blacklistId: string
  blacklistName: string
  overallPercentage: number // 0-100
  totalRules: number
  passedRules: number
  failedRules: number
  incompleteRules: number // Rules that couldn't be verified due to missing data
  categories: ComplianceCategoryResults
  lastChecked: string // ISO timestamp
}

// ----------------------------------------------------------------------------
// Category-level Results
// ----------------------------------------------------------------------------

export interface ComplianceCategoryResults {
  substances: CategoryResult
  impurities: CategoryResult
  warnings: CategoryResult
  origins: CategoryResult
  regulatory: CategoryResult
}

export interface CategoryResult {
  passed: number
  failed: number
  incomplete: number
  total: number
  percentage: number // 0-100
}

// ----------------------------------------------------------------------------
// Individual Rule Results (for detailed view)
// ----------------------------------------------------------------------------

export interface RuleResult {
  ruleId: string
  ruleName: string // Display name (e.g., "Sodium Lauryl Sulfate — Max 0%")
  ruleType: RuleType
  status: ComplianceStatus
  message: string // Short status message (e.g., "COMPLIANT — Substance not present")
  details?: RuleResultDetails
}

export interface RuleResultDetails {
  failingItems?: FailingItem[] // For non-compliant rules
  missingData?: MissingDataItem[] // For not-verifiable rules
  calculatedValue?: string // For impurities (e.g., "4.2 PPM")
}

export interface FailingItem {
  name: string // Substance name, RM name, etc.
  casNumber?: string
  actualValue?: string // e.g., "0.5%" or "Red"
  source?: string // For substances via RM (e.g., "via Silicone Blend X")
  reason?: string // Additional context
}

export interface MissingDataItem {
  description: string // What data is missing
  affectedItem: string // Which substance/RM/region
}

// ============================================================================
// UI Helper Types
// ============================================================================

// For the list view table
export interface BlacklistListItem {
  id: string
  name: string
  brands: string[]
  rulesCount: number
  ruleTypes: RuleType[] // Which types of rules exist
  lastModified: string
}

// For rule type icons/badges
export interface RuleTypeInfo {
  type: RuleType
  label: string
  icon: string // Lucide icon name
  color: string // Tailwind color class
}

// For brand management in the detail view
export interface BrandOption {
  id: string
  name: string
}

// For substance/impurity search
export interface SearchableItem {
  id: string
  name: string
  casNumber?: string
  additionalInfo?: string
  families?: string[] // Substance families for family-based filtering
}

// For filter states
export interface BlacklistFilters {
  searchTerm: string
  selectedBrands: string[]
}

export interface ComplianceFilters {
  category: "all" | RuleType
  status: "all" | ComplianceStatus
  showFailedOnly: boolean
}

// ============================================================================
// Form Types (for modals)
// ============================================================================

// Form data used in the modal - selection method is for UI only
export interface SubstanceRuleFormData {
  selectionMethod: SubstanceSelectionMethod // UI helper for selection
  keyword?: string // For keyword search
  family?: string // For family selection
  maxPercentage: number
  minPercentage?: number
  comment?: string
}

// Data submitted to create a single substance rule
export interface SubstanceRuleSubmitData {
  substanceId: string
  maxPercentage: number
  minPercentage?: number
  comment?: string
}

export interface ImpurityRuleFormData {
  impurityId: string
  impurityName: string
  casNumber: string
  ruleType: ImpurityRuleType
  maxValue: number
  unit: ImpurityUnit
}

export interface WarningRuleFormData {
  warningType: WarningType
  requiredValue: WarningStatus
  appliesTo: "all" | string[]
}

export interface OriginRuleFormData {
  ruleMode: OriginRuleMode
  origins: string[]
}

export interface BlacklistFormData {
  name: string
  brands: string[]
  comments?: string
}

// ============================================================================
// Constants
// ============================================================================

export const RULE_TYPE_INFO: Record<RuleType, RuleTypeInfo> = {
  substance: {
    type: "substance",
    label: "Substances",
    icon: "TestTube2",
    color: "text-blue-600",
  },
  impurity: {
    type: "impurity",
    label: "Impurities",
    icon: "Beaker",
    color: "text-purple-600",
  },
  warning: {
    type: "warning",
    label: "RM Warnings",
    icon: "AlertTriangle",
    color: "text-amber-600",
  },
  origin: {
    type: "origin",
    label: "Origins",
    icon: "MapPin",
    color: "text-green-600",
  },
  regulatory: {
    type: "regulatory",
    label: "Regulatory",
    icon: "Globe",
    color: "text-slate-600",
  },
}

export const REGULATORY_REGIONS: RegulatoryRegion[] = [
  "EU",
  "US",
  "Japan",
  "China",
  "Brazil",
  "Canada",
  "South Korea",
  "Australia",
]

export const IMPURITY_UNITS: ImpurityUnit[] = ["ppm", "ppb", "percent"]

export const WARNING_TYPES: Record<WarningType, string> = {
  gmo_alert: "GMO Alert",
  animal_testing: "Animal Testing",
}

export const WARNING_STATUSES: Record<WarningStatus, { label: string; color: string }> = {
  green: { label: "Green", color: "text-green-600 bg-green-100" },
  red: { label: "Red", color: "text-red-600 bg-red-100" },
  amber: { label: "Amber", color: "text-amber-600 bg-amber-100" },
  unknown: { label: "Unknown", color: "text-gray-600 bg-gray-100" },
}

export const SUBSTANCE_FAMILIES = [
  "PFAS",
  "Silicones",
  "PEGs",
  "Parabens",
  "Sulfates",
  "Phthalates",
  "Formaldehyde Releasers",
  "Coal Tar Derivatives",
  "Mineral Oil Derivatives",
]

export const ORIGIN_TYPES = [
  "Natural",
  "Plant-derived",
  "Mineral",
  "Synthetic",
  "Animal-derived",
  "Biotechnology",
  "Petrochemical",
]
