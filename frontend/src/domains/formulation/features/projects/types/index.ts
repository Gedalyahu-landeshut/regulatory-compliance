// src/domains/formulation/features/projects/types/index.ts

/** Project lifecycle status. Admin-configurable reference data (ProjectStatus entity). */
export interface ProjectStatus {
  id: string
  name: string // "In Progress" | "On Hold" | "Completed" | "Cancelled" (seeded; admin can add more)
  color: string // hex, e.g. "#2563eb" — admin-settable, drives badge/progress-bar color
  active: boolean
}

/** Rinse status of a project. Admin-configurable reference data (RinseStatus entity). */
export interface RinseStatus {
  id: string
  name: string // "Leave-on" | "Rinse-off" (seeded; admin can add more)
  active: boolean
}

/** Milestone lifecycle status. Admin-configurable reference data (MilestoneStatus entity). */
export interface MilestoneStatus {
  id: string
  name: string // "Pending" | "In Progress" | "Done" (seeded; admin can add more)
  active: boolean
}

export interface TeamMember {
  id: string
  username: string
  name: string      // mapped from backend displayName — "M. Dupont"
  initials: string  // "MD"
  role?: string
}

export interface Brand {
  id: string
  name: string
}

export interface Lab {
  id: string
  name: string
}

/** Active Company of type "Subcontractor". Used by brands that outsource formulation. */
export interface Subcontractor {
  id: string
  name: string
}

export interface ProductType {
  id: string
  name: string
  galenicCode?: string
}

export interface ProjectMilestone {
  id: string
  label: string
  targetDate: string | null
  milestoneStatusId: string
  milestoneStatusName: string
  notes: string | null
  sortOrder: number
}

export interface ProjectTeamMemberEntry {
  teamMemberId: string
  username: string
  displayName: string
  initials: string
  role: string | null
}

export interface Project {
  id: string
  code: string                 // "PRJ5234MA"
  name: string                 // "Mascara Volume Extrême"
  rinseStatusId: string
  rinseStatusName: string
  projectStatusId: string
  projectStatusName: string
  /** Free-text reason captured when transitioning to on-hold or cancelled. */
  statusReason: string | null
  /** Append-only history of status changes. Newest entries last. */
  statusHistory: StatusHistoryEntry[]
  brandId: string | null
  brandName: string | null
  formulationProductTypeId: string | null
  formulationProductTypeName: string | null
  labId: string | null
  labName: string | null
  subcontractorId: string | null
  subcontractorName: string | null
  team: ProjectTeamMemberEntry[]   // team[0] is shown; team.length - 1 is the "+N"
  targetLaunchDate: string | null  // ISO "YYYY-MM-DD"
  /** Target markets (countries or zones such as EU), sorted by name. Saved through `targetMarketCodes`. */
  targetMarkets: ProjectTargetMarket[]
  isLate: boolean                  // server-computed
  regulatoryAlerts: RegulatoryAlert[]
  milestones: ProjectMilestone[]
  /** Brief, Regulatory, Pricing and Samples cards (MP-729) — read from and saved to `/v1/projects/{id}`. */
  brief: ProjectBrief
  regulatory: ProjectRegulatory
  pricing: ProjectPricing
  samples: ProjectSamples
  /** ID of the MilestoneTemplate this project was seeded from. Null when none was selected. */
  sourceTemplateId: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string | null
  modifiedBy: string | null
}

export interface ProjectSummary {
  id: string
  name: string
  code: string
  brandId: string | null
  brandName: string | null
  projectStatusId: string
  projectStatusName: string
  variantsCount: number   // always 0 today — Variant entity doesn't exist server-side
  firstTeamMemberName: string | null
  additionalTeamMemberCount: number
  targetLaunchDate: string | null
  isLate: boolean
  /** Milestone progress, computed server-side — never null once the project has ≥1 milestone. */
  doneMilestonesCount: number
  totalMilestonesCount: number
  /** Null when totalMilestonesCount is 0 ("No milestones defined" is rendered client-side). */
  currentMilestoneLabel: string | null
}

export interface ProjectFilters {
  search: string
  statusIds: string[]     // empty = all
  brandId: string | null
  teamMemberId: string | null
  // Advanced:
  subcontractorId: string | null
  labId: string | null
  productTypeId: string | null
  launchDateFrom: string | null  // ISO
  launchDateTo: string | null    // ISO
}

export const EMPTY_PROJECT_FILTERS: ProjectFilters = {
  search: "",
  statusIds: [],
  brandId: null,
  teamMemberId: null,
  subcontractorId: null,
  labId: null,
  productTypeId: null,
  launchDateFrom: null,
  launchDateTo: null,
}

export interface MilestoneTemplate {
  id: string
  name: string
  /** Ordered milestone labels seeded onto a project at creation. Dates are filled in by the user later. */
  milestoneLabels: string[]
  /** Inactive templates are hidden from the project-creation dropdown but kept for history. */
  active: boolean
  createdAt: string  // ISO date-time
  updatedAt: string  // ISO date-time
  createdBy: string  // user id
  updatedBy: string  // user id
}

export interface CreateProjectInput {
  name: string
  code: string
  rinseStatusId: string
  brandId: string | null
  productTypeId: string | null
  labId: string | null
  subcontractorId: string | null
  teamMemberIds: string[]
  targetLaunchDate: string | null
  /** Optional milestone template. When set, the new project is seeded with the template's milestones. */
  templateId: string | null
}

/** One file attached to a project (MP-729) — `GET /v1/projects/{id}/documents`. */
export interface ProjectAttachment {
  id: string
  fileName: string
  fileSize: number            // bytes
  mimeType: string
  uploadedBy: string | null   // username; null when written by a system operation
  uploadedAt: string | null   // ISO date-time; null when written by a system operation
}

/** The Brief card's four free texts. `""` when not set (the server sends `null`). */
export interface ProjectBrief {
  targetConsumer: string
  claims: string
  formulationConstraints: string
  packagingConstraints: string
}

/** An entry of the admin "Applications and uses" list linked to a project. */
export interface ProjectApplicationUse {
  id: string
  name: string
}

/** A country (or a zone such as EU) a project targets. */
export interface ProjectTargetMarket {
  code: string
  name: string
}

export interface ProjectRegulatory {
  /** Sorted by name. Saved through `applicationUseIds`. */
  applicationUses: ProjectApplicationUse[]
}

/** The Pricing card as it is saved: the whole group is sent and replaced on every save. */
export interface ProjectPricingInput {
  /** No default: `null` until the user picks one. Required by the server when any target is set. */
  currencyCode: string | null
  costPriceTarget: number | null
  distributorPriceTarget: number | null
  retailPriceTarget: number | null
}

export interface ProjectPricing extends ProjectPricingInput {
  currencyName: string | null
}

/**
 * The Samples card as it is saved: the whole group is sent and replaced on every save.
 * Each amount and its unit are both set or both `null`. The sample quantity unit is a
 * unit of type COUNT, the bulk weight unit a unit of type WEIGHT.
 */
export interface ProjectSamplesInput {
  sampleQuantity: number | null
  sampleQuantityUnitId: string | null
  bulkWeight: number | null
  bulkWeightUnitId: string | null
}

export interface ProjectSamples extends ProjectSamplesInput {
  sampleQuantityUnitCode: string | null
  sampleQuantityUnitName: string | null
  bulkWeightUnitCode: string | null
  bulkWeightUnitName: string | null
}

export interface RegulatoryAlert {
  id: string
  severity: "warning" | "critical"
  message: string
}

export interface StatusHistoryEntry {
  id: string
  fromStatusId: string | null    // null for the initial creation entry
  fromStatusName: string | null
  toStatusId: string
  toStatusName: string
  reason: string | null
  changedAt: string  // ISO date-time
  changedBy: string  // username
}

export interface CreateMilestoneTemplateInput {
  name: string
  milestoneLabels: string[]
  active: boolean
}

export type UpdateMilestoneTemplateInput = CreateMilestoneTemplateInput

/**
 * Central library of unique milestone-step label strings (MP-642).
 * Both the milestone-template editor (admin) and the project milestone table
 * autocomplete against this library; either surface can create a new entry.
 * Templates store label *names* (`milestoneLabels: string[]`), so a rename
 * propagates by rewriting matching strings across templates; project milestones
 * keep a text copy taken at creation and are never modified retroactively.
 */
export interface MilestoneLabel {
  id: string          // "ml-…"
  name: string        // unique, case-insensitive
  active: boolean
  createdAt: string   // ISO date-time
  updatedAt: string   // ISO date-time
  createdBy: string   // user id
  updatedBy: string   // user id
}

export interface CreateMilestoneLabelInput {
  name: string
}

export interface RenameMilestoneLabelInput {
  name: string
  active?: boolean
}
