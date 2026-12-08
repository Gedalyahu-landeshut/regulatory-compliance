// Formulation Lab Types - World Class Cosmetic Formulation Software

// ============================================================================
// CORE ENTITIES
// ============================================================================

export interface Formula {
  id: string
  code: string
  name: string
  version: string
  status: FormulaStatus
  brand: Brand
  project?: Project
  route?: FormulationRoute
  phase: FormulaPhase

  // Formula DNA Metrics
  dna: FormulaDNA

  // Audit
  createdAt: Date
  updatedAt: Date
  createdBy: User
  lastModifiedBy: User

  // Quick stats
  ingredientCount: number
  totalCost: number
  naturalIndex: number

  // Alerts
  alerts: FormulaAlert[]
  complianceStatus: ComplianceStatus
}

export interface FormulaDNA {
  oilWaterRatio: number // 0-100 (percentage oil)
  naturalIndex: number // 0-100 ISO 16128
  costIndex: number // relative cost 0-100
  stabilityScore: number // 0-100
  sensoryProfile: SensoryProfile
}

export interface SensoryProfile {
  texture: number // 1-10
  absorption: number // 1-10
  fragrance: number // 1-10
  appearance: number // 1-10
}

export type FormulaStatus =
  | 'draft'
  | 'in-development'
  | 'testing'
  | 'approved'
  | 'production'
  | 'discontinued'

export type FormulaPhase =
  | 'concept'
  | 'development'
  | 'stability'
  | 'scale-up'
  | 'production'

export type ComplianceStatus = 'compliant' | 'warning' | 'non-compliant' | 'pending'

// ============================================================================
// PROJECTS
// ============================================================================

export interface Project {
  id: string
  code: string
  name: string
  description: string
  brand: Brand
  client?: Client
  status: ProjectStatus
  priority: Priority

  // Health metrics
  health: ProjectHealth

  // Timeline
  startDate: Date
  targetDate: Date
  actualEndDate?: Date

  // Team
  owner: User
  team: User[]

  // Related entities
  formulas: Formula[]
  routes: FormulationRoute[]

  // Budget
  budget: number
  spent: number

  // Audit
  createdAt: Date
  updatedAt: Date
}

export interface ProjectHealth {
  score: number // 0-100
  timeline: HealthIndicator
  budget: HealthIndicator
  quality: HealthIndicator
  risks: Risk[]
}

export type HealthIndicator = 'on-track' | 'at-risk' | 'critical' | 'completed'

export type ProjectStatus =
  | 'planning'
  | 'active'
  | 'on-hold'
  | 'completed'
  | 'cancelled'

export type Priority = 'low' | 'medium' | 'high' | 'critical'

export interface Risk {
  id: string
  description: string
  severity: Priority
  probability: number // 0-1
  impact: string
  mitigation?: string
}

// ============================================================================
// FORMULATION ROUTES (Git-like versioning)
// ============================================================================

export interface FormulationRoute {
  id: string
  code: string
  name: string
  description?: string
  project: Project
  status: RouteStatus

  // Version control
  parentRoute?: FormulationRoute
  branches: FormulationRoute[]
  trials: Trial[]

  // Current version
  currentTrial?: Trial

  // Timeline
  createdAt: Date
  updatedAt: Date
}

export type RouteStatus = 'active' | 'merged' | 'abandoned' | 'archived'

export interface Trial {
  id: string
  code: string
  version: string
  route: FormulationRoute
  status: TrialStatus

  // Formula data
  ingredients: TrialIngredient[]
  phases: Phase[]

  // Diff from parent
  changes?: TrialChanges

  // Notes
  objective?: string
  observations?: string
  conclusion?: string

  // AI suggestions
  aiSuggestions?: AISuggestion[]

  // Audit
  createdAt: Date
  createdBy: User
}

export type TrialStatus = 'draft' | 'testing' | 'validated' | 'rejected'

export interface TrialIngredient {
  id: string
  rawMaterial: RawMaterial
  phase: string
  percentage: number
  function: string
}

export interface Phase {
  id: string
  code: string
  name: string
  order: number
  temperature?: number
  instructions?: string
}

export interface TrialChanges {
  added: TrialIngredient[]
  removed: TrialIngredient[]
  modified: { before: TrialIngredient; after: TrialIngredient }[]
}

export interface AISuggestion {
  id: string
  type: 'stability' | 'cost' | 'compliance' | 'performance'
  message: string
  action?: string
  confidence: number
}

// ============================================================================
// PLANNING & SCHEDULING
// ============================================================================

export interface PlanningEvent {
  id: string
  title: string
  type: EventType
  status: EventStatus

  // Time
  startTime: Date
  endTime: Date
  duration: number // minutes

  // Resources
  equipment?: Equipment[]
  lab?: Lab
  assignee?: User

  // Related
  project?: Project
  formula?: Formula
  trial?: Trial

  // AI scheduling
  aiScheduled?: boolean
  conflictAlerts?: ConflictAlert[]
}

export type EventType =
  | 'experiment'
  | 'testing'
  | 'meeting'
  | 'review'
  | 'production'
  | 'other'

export type EventStatus = 'scheduled' | 'in-progress' | 'completed' | 'cancelled'

export interface Equipment {
  id: string
  name: string
  type: string
  status: 'available' | 'in-use' | 'maintenance'
  capacity?: number
  location: Lab
}

export interface Lab {
  id: string
  name: string
  code: string
  equipment: Equipment[]
  capacity: number
}

export interface ConflictAlert {
  type: 'equipment' | 'personnel' | 'lab'
  message: string
  suggestedResolution?: string
}

// ============================================================================
// TESTS & STABILITY
// ============================================================================

export interface Test {
  id: string
  code: string
  type: TestType
  formula: Formula
  batch?: Batch
  status: TestStatus

  // Timeline
  startDate: Date
  schedule: TestSchedule[]

  // Results
  results: TestResult[]

  // AI predictions
  predictions?: TestPrediction[]

  // Photos
  photos?: TestPhoto[]
}

export type TestType =
  | 'stability'
  | 'compatibility'
  | 'microbiological'
  | 'physicochemical'
  | 'sensory'
  | 'efficacy'

export type TestStatus = 'scheduled' | 'in-progress' | 'completed' | 'failed'

export interface TestSchedule {
  timepoint: string // T0, T1M, T3M, T6M, T12M
  date: Date
  status: 'pending' | 'completed' | 'overdue'
}

export interface TestResult {
  id: string
  timepoint: string
  parameter: string
  value: number | string
  unit: string
  spec?: { min?: number; max?: number; target?: number }
  status: 'pass' | 'fail' | 'warning'
  trend?: 'stable' | 'increasing' | 'decreasing'
}

export interface TestPrediction {
  timepoint: string
  parameter: string
  predictedValue: number
  confidence: number
  trend: string
}

export interface TestPhoto {
  id: string
  timepoint: string
  url: string
  thumbnail: string
  description?: string
  capturedAt: Date
}

// ============================================================================
// SPECIFICATIONS
// ============================================================================

export interface Specification {
  id: string
  code: string
  name: string
  formula: Formula
  version: string
  status: SpecStatus

  // Parameters
  parameters: SpecParameter[]

  // Compliance
  complianceStandards: ComplianceStandard[]

  // AI generated
  aiGenerated?: boolean
  similarProducts?: string[]
}

export type SpecStatus = 'draft' | 'approved' | 'obsolete'

export interface SpecParameter {
  id: string
  category: string
  parameter: string
  unit: string
  target?: number
  min?: number
  max?: number
  method?: string
}

export interface ComplianceStandard {
  id: string
  name: string // "Clean at Sephora", "Credo", "EU Organic"
  status: ComplianceStatus
  details?: string
}

// ============================================================================
// BATCHES
// ============================================================================

export interface Batch {
  id: string
  code: string
  lotNumber: string
  formula: Formula
  trial: Trial
  type: BatchType
  status: BatchStatus

  // Manufacturing
  quantity: number
  unit: string
  site?: string
  equipment?: Equipment[]

  // Traceability
  rawMaterialLots: RawMaterialLot[]

  // Timeline
  manufacturingDate: Date
  expiryDate: Date

  // QC
  qcStatus: 'pending' | 'passed' | 'failed'
  qcResults?: TestResult[]
}

export type BatchType = 'lab' | 'pilot' | 'production'
export type BatchStatus = 'planned' | 'in-progress' | 'completed' | 'rejected'

export interface RawMaterialLot {
  id: string
  rawMaterial: RawMaterial
  lotNumber: string
  quantity: number
  supplier: Supplier
  expiryDate: Date
  coaUrl?: string
}

// ============================================================================
// DOSSIER (PIF)
// ============================================================================

export interface Dossier {
  id: string
  code: string
  product: Product
  version: string
  status: DossierStatus

  // Completion tracking
  completion: DossierCompletion

  // Documents
  sections: DossierSection[]

  // Audit
  lastCompiled: Date
  compiledBy?: User
}

export type DossierStatus = 'draft' | 'under-review' | 'approved' | 'submitted'

export interface DossierCompletion {
  overall: number // 0-100
  bySection: { section: string; completion: number }[]
  missingDocuments: string[]
  expiredDocuments: string[]
}

export interface DossierSection {
  id: string
  name: string
  order: number
  documents: Document[]
  required: boolean
  status: 'complete' | 'incomplete' | 'expired'
}

export interface Document {
  id: string
  name: string
  type: DocumentType
  url: string
  version: string
  status: 'valid' | 'expired' | 'missing'
  expiryDate?: Date
  uploadedAt: Date
  uploadedBy: User
}

export type DocumentType = 'sds' | 'tds' | 'coa' | 'spec' | 'test-report' | 'claim-support' | 'other'

// ============================================================================
// REGULATORY
// ============================================================================

export interface RegulatoryAnalysis {
  id: string
  formula: Formula
  regions: RegionCompliance[]
  overallStatus: ComplianceStatus
  lastAnalyzed: Date
}

export interface RegionCompliance {
  region: Region
  status: ComplianceStatus
  issues: RegulatoryIssue[]
  recommendations: RegulatoryRecommendation[]
}

export interface Region {
  code: string
  name: string
  flag: string
}

export interface RegulatoryIssue {
  id: string
  ingredient: RawMaterial
  regulation: string
  issue: string
  severity: Priority
}

export interface RegulatoryRecommendation {
  id: string
  type: 'replace' | 'reduce' | 'remove' | 'document'
  ingredient: RawMaterial
  suggestion: string
  alternatives?: RawMaterial[]
}

export interface RegulatoryNews {
  id: string
  title: string
  summary: string
  region: Region
  effectiveDate: Date
  impactedFormulas: Formula[]
  source: string
  url: string
}

// ============================================================================
// LIBRARIES
// ============================================================================

export interface Library {
  id: string
  type: LibraryType
  name: string
  description?: string
  items: LibraryItem[]
  owner?: Brand | Project
}

export type LibraryType = 'project' | 'brand' | 'general'

export interface LibraryItem {
  id: string
  type: 'formula' | 'template' | 'base' | 'concept'
  name: string
  description: string
  tags: string[]
  formula?: Formula
  thumbnail?: string
}

// ============================================================================
// SDS
// ============================================================================

export interface SDS {
  id: string
  rawMaterial: RawMaterial
  supplier: Supplier
  version: string
  language: string

  // Extracted data
  extractedData: SDSExtractedData

  // File
  fileUrl: string
  uploadedAt: Date

  // AI parsing
  parsingConfidence: number
  parsingStatus: 'pending' | 'completed' | 'failed'
}

export interface SDSExtractedData {
  productName: string
  casNumber: string
  hazards: Hazard[]
  flashPoint?: number
  boilingPoint?: number
  density?: number
  ph?: number
  storageConditions?: string
  handlingPrecautions?: string[]
  ppeRequired?: string[]
}

export interface Hazard {
  code: string
  statement: string
  category: string
  pictogram?: string
}

// ============================================================================
// SUPPORTING ENTITIES
// ============================================================================

export interface Brand {
  id: string
  name: string
  code: string
  logo?: string
}

export interface Client {
  id: string
  name: string
  code: string
}

export interface User {
  id: string
  name: string
  email: string
  avatar?: string
  role: string
}

export interface RawMaterial {
  id: string
  code: string
  inciName: string
  tradeName: string
  supplier: Supplier
  cas?: string
  einecs?: string
  functions: string[]
  naturalOrigin?: number
  cost: number
}

export interface Supplier {
  id: string
  name: string
  code: string
}

export interface Product {
  id: string
  name: string
  code: string
  brand: Brand
  formula: Formula
}

export interface FormulaAlert {
  id: string
  type: 'compliance' | 'stability' | 'cost' | 'supply' | 'expiry'
  severity: Priority
  message: string
  action?: string
}

// ============================================================================
// AI & BRIEFING
// ============================================================================

export interface MorningBriefing {
  date: Date
  user: User

  // Summary
  summary: string

  // Tasks
  pendingApprovals: ApprovalTask[]
  upcomingDeadlines: DeadlineItem[]
  stabilityAlerts: StabilityAlert[]

  // AI insights
  aiInsights: AIInsight[]

  // Quick stats
  stats: BriefingStats
}

export interface ApprovalTask {
  id: string
  type: 'formula' | 'spec' | 'batch' | 'dossier'
  item: string
  requester: User
  requestedAt: Date
  urgency: Priority
}

export interface DeadlineItem {
  id: string
  type: 'project' | 'test' | 'dossier'
  item: string
  deadline: Date
  daysRemaining: number
}

export interface StabilityAlert {
  id: string
  formula: Formula
  test: Test
  parameter: string
  message: string
  severity: Priority
}

export interface AIInsight {
  id: string
  type: 'tip' | 'warning' | 'opportunity'
  message: string
  action?: string
}

export interface BriefingStats {
  formulasInDevelopment: number
  activeProjects: number
  pendingTests: number
  complianceIssues: number
}
