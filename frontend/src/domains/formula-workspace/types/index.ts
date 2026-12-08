/**
 * FormulaWorkspace Types
 *
 * Types pour le module de formulation cosmétique.
 * Inspiré de Coptis avec améliorations UX.
 */

// ============================================
// ENUMS & CONSTANTS
// ============================================

export type TrialStatus =
  | "draft"
  | "in_development"
  | "locked"
  | "active_manufacture"

export type AlertType = "error" | "warning" | "info"

export type AlertCategory =
  | "blacklist"
  | "cmr"
  | "restricted"
  | "missing_price"
  | "allergen"
  | "percentage_exceeded"

export type ComplianceCheckType =
  | "iso_16128"
  | "cosmos"
  | "cmr"
  | "blacklist"
  | "allergen_26"
  | "impurity"

export type ComplianceStatus = "pass" | "fail" | "warning" | "incomplete" | "disabled"

export type WorkspaceTab =
  | "trial"
  | "spec"
  | "iso_16128"
  | "cosmos"
  | "alternative_rm"
  | "simulation"
  | "compliance"
  | "advanced_compliance"

// ============================================
// HIERARCHY ENTITIES (Brand > Project > Route > Site > Trial > Batch)
// ============================================

/**
 * Brand - Marque
 */
export interface Brand {
  id: string
  code: string
  name: string
}

/**
 * Site - Site de production / laboratoire
 */
export interface Site {
  id: string
  code: string
  name: string
  city: string
  country: string
}

/**
 * Project - Projet de développement
 * Code pattern: {brandPrefix}{sequenceNumber} (ex: MASV8775)
 */
export interface Project {
  id: string
  code: string                          // "MASV8775"
  name: string                          // "MASCARA VOLUME BLUE"
  brandId: string
  description?: string
  createdDate: string
}

/**
 * FormulationRoute - Voie de formulation / Famille de formule
 * Code pattern: {projectCode}-{routeNumber} (ex: MASV8775-1)
 */
export interface FormulationRoute {
  id: string
  code: string                          // "MASV8775-1"
  name: string                          // "Standard Route"
  projectId: string
  shadeCode?: string                    // Code teinte optionnel
  formulaCode?: string                  // Code formule (ex: MA234001H1_00500101)
}

/**
 * Batch - Lot de fabrication
 * Lié à un Trial spécifique
 */
export interface Batch {
  id: string
  code: string                          // "BATCH-001"
  trialId: string
  quantity: number
  unit: "g" | "kg"
  status: "planned" | "in_progress" | "completed" | "cancelled"
  manufacturingDate?: string
  expirationDate?: string
}

// ============================================
// CORE ENTITIES
// ============================================

/**
 * Trial (Essai) - Entité principale de formulation
 * Code pattern: {routeCode}.{trialNumber} (ex: MASV8775-1.01)
 */
export interface Trial {
  // Hierarchy references
  routeId: string
  routeCode: string                     // "MASV8775-1"
  projectId: string
  projectCode: string                   // "MASV8775"
  brandId: string
  id: string
  code: string                        // Auto-généré: "MASV8775-1.01"
  name: string
  description?: string
  status: TrialStatus
  siteId: string
  siteName: string
  batchSize: number                   // en grammes
  batchSizeUnit: "g" | "kg"
  items: FormulaItem[]
  phases: PhaseInfo[]
  operatingInstructions: OperatingInstruction[]
  // Calculated fields
  totalPercentage: number
  costPerKg: number
  trialCost: number
  costComplete: boolean               // true si tous les items ont un prix
  // Impurity totals (calculated from raw materials)
  impurityTotals?: {
    arsenic?: number                  // ppm
    antimony?: number                 // ppm
    cadmium?: number                  // ppm
    lead?: number                     // ppm
    mercury?: number                  // ppm
    nickel?: number                   // ppm
  }
  // Applied blacklist
  appliedBlacklistId?: string
  appliedBlacklistName?: string
  // Compliance
  complianceAlerts: ComplianceAlert[]
  complianceChecks: ComplianceCheck[]
  // Audit
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

/**
 * FormulaItem - Ligne d'ingrédient dans la grille
 */
export interface FormulaItem {
  id: string
  displayOrder: number                // Ordre global d'affichage
  phase: string                       // "A", "B", "C" ou "A1", "A2", "B1"...
  phaseOrder: number                  // Ordre dans la phase
  // Raw Material info
  rawMaterialId: string
  rawMaterialCode: string             // "RM001"
  rawMaterialName: string             // "DEIONIZED WATER"
  inciName: string                    // "AQUA"
  inciComposition?: InciComponent[]   // Pour expansion détaillée
  supplierName?: string
  // Formulation
  percentage: number                  // 0.00 à 100.00
  lotNumber?: string                  // Traçabilité lot
  specificGravity?: number            // Densité
  // Cost
  costPerKg: number | null            // null si manquant
  lineCost: number | null             // percentage * costPerKg / 100
  // Alerts
  alerts: ItemAlert[]
  // Premix
  isPremix: boolean
  premixTrialId?: string
  premixItems?: FormulaItem[]         // Items du premix (si expandé)
  lifecycleStatus?: "authorized" | "experimental" | "restricted"
}

/**
 * InciComponent - Composant de la composition INCI détaillée
 */
export interface InciComponent {
  id: string
  inciName: string
  percentage: number
  casNumber?: string
}

/**
 * PhaseInfo - Informations agrégées par phase
 */
export interface PhaseInfo {
  name: string                        // "A", "B", "C"
  displayOrder: number
  totalPercentage: number
  itemCount: number
  isCollapsed: boolean
}

/**
 * ItemAlert - Alerte sur un ingrédient
 */
export interface ItemAlert {
  id: string
  type: AlertType
  category: AlertCategory
  message: string
  regulation?: string                 // "EU Reg 1223/2009"
  maxAllowed?: number                 // % max autorisé
}

// ============================================
// COMPLIANCE
// ============================================

/**
 * ComplianceAlert - Alerte globale de conformité
 */
export interface ComplianceAlert {
  id: string
  severity: AlertType
  title: string
  description: string
  affectedItems: string[]             // IDs des items concernés
  regulation?: string
  actionRequired?: string
}

/**
 * ComplianceCheck - Résultat d'un check réglementaire
 */
export interface ComplianceCheck {
  id: string
  type: ComplianceCheckType
  label: string                       // "ISO 16128 Natural Origin"
  status: ComplianceStatus
  score?: number                      // Pour ISO: 95.5%
  threshold?: number                  // Seuil requis
  message?: string
  details?: string
  missingDataItems?: MissingDataItem[]
}

/**
 * MissingDataItem - Item avec données manquantes pour calcul
 */
export interface MissingDataItem {
  rawMaterialId: string
  rawMaterialName: string
  missingField: string
  linkToComplete: string
}

// ============================================
// BLACKLIST COMPLIANCE (EPIC 30)
// ============================================

export type BlacklistRuleCategory =
  | "substance"
  | "impurity"
  | "raw_material_warning"
  | "origin"
  | "regulatory"

export interface BlacklistRule {
  id: string
  name: string
  category: BlacklistRuleCategory
  description: string
  severity: "error" | "warning" | "info"
  // Direct properties for rule logic (used in mock data)
  forbiddenInci?: string[]
  maxConcentration?: { inciName: string; max: number; unit?: "%" | "ppm" }
  requiredOrigin?: string
}

export interface Blacklist {
  id: string
  name: string
  description: string
  version?: string
  market?: string
  lastUpdated?: string
  rules: BlacklistRule[]
}

export interface BlacklistRuleResult {
  ruleId: string
  status: "pass" | "fail" | "incomplete"
  message: string
  affectedItemIds?: string[]
  missingData?: boolean
  category?: BlacklistRuleCategory
  severity?: "error" | "warning" | "info"
  failingItems?: string[] // INCI names of failing items
  currentValue?: number // For concentration violations
  maxAllowed?: number // For concentration violations
}

export interface BlacklistComplianceResult {
  blacklistId: string
  timestamp: string
  overallStatus: "pass" | "fail" | "warning"
  score: number // 0-100
  rules: BlacklistRuleResult[]
  // Category-level statistics
  categoryStats: {
    category: BlacklistRuleCategory
    total: number
    passed: number
    failed: number
    incomplete: number
    score: number
  }[]
}

// ============================================
// OPERATING INSTRUCTIONS
// ============================================

/**
 * OperatingInstruction - Instructions opératoires par phase
 */
export interface OperatingInstruction {
  id: string
  phase: string
  procedureSteps: string              // Rich text HTML
  temperature?: number                // °C
  temperatureMax?: number
  duration?: number
  durationUnit: "sec" | "min" | "h"
  agitationType?: string              // "Paddle", "Homogenizer"
  agitationSpeed?: number             // RPM
  equipment?: string
  safetyNotes?: string
}

// ============================================
// RAW MATERIAL SEARCH
// ============================================

/**
 * RawMaterialSearchResult - Résultat de recherche MP
 */
export interface RawMaterialSearchResult {
  id: string
  code: string
  name: string
  inciName: string
  tradeName?: string
  costPerKg: number | null
  supplierName?: string
  families: string[]
  // Flags
  hasRestrictions: boolean
  isCmr: boolean
  isAllergen: boolean
  isBlacklisted: boolean
}

/**
 * RawMaterialSearchCriteria - Critères de recherche
 */
export interface RawMaterialSearchCriteria {
  searchTerm: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
  families?: string[]
  excludeIds?: string[]
  siteId?: string
}

// ============================================
// STATE & ACTIONS
// ============================================

/**
 * WorkspaceState - État du workspace
 */
export interface WorkspaceState {
  // Hierarchy selection
  selectedBrandId: string | null
  selectedProjectId: string | null
  selectedRouteId: string | null
  selectedSiteId: string | null
  selectedTrialId: string | null
  selectedBatchId: string | null
  // Data
  brands: Brand[]
  projects: Project[]
  routes: FormulationRoute[]
  sites: Site[]
  trials: Trial[]
  batches: Batch[]
  // Current trial
  trial: Trial | null
  isLoading: boolean
  isSaving: boolean
  isDirty: boolean
  error: string | null
  // UI State
  activeWorkspaceTab: WorkspaceTab
  selectedPhase: string | null
  expandedItems: Set<string>
  editingItemId: string | null
  isSearchOpen: boolean
  searchTargetPhase: string | null
  isPanelOpen: boolean
  activeTab: "compliance" | "instructions"
  // Compliance (EPIC 30)
  isComplianceModalOpen: boolean
  selectedBlacklistId: string | null
  // History
  history: Trial[]
  historyIndex: number
  // UI Helpers
  lastAddedItemId?: string | null
}

/**
 * AddItemPayload - Données pour ajouter un item
 */
export interface AddItemPayload {
  rawMaterial: RawMaterialSearchResult
  phase: string
  percentage: number
  insertAfterItemId?: string
}

/**
 * UpdateItemPayload - Données pour modifier un item
 */
export interface UpdateItemPayload {
  itemId: string
  updates: Partial<Pick<FormulaItem, "percentage" | "phase" | "lotNumber" | "phaseOrder" | "costPerKg">>
}

/**
 * MoveItemPayload - Données pour déplacer un item
 */
export interface MoveItemPayload {
  itemId: string
  toPhase: string
  toIndex: number
}

// ============================================
// FORM SCHEMAS (for Zod validation)
// ============================================

export interface CreateTrialFormData {
  name: string
  siteId: string
  batchSize: number
  batchSizeUnit: "g" | "kg"
  copyFromTrialId?: string
  copyNotes?: boolean
  copyLotNumbers?: boolean
}

export interface UpdatePercentageFormData {
  itemId: string
  percentage: number
}

export interface OperatingInstructionFormData {
  phase: string
  procedureSteps: string
  temperature?: number
  temperatureMax?: number
  duration?: number
  durationUnit: "sec" | "min" | "h"
  agitationType?: string
  agitationSpeed?: number
  equipment?: string
  safetyNotes?: string
}
