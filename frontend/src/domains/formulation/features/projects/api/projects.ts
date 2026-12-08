// src/domains/formulation/features/projects/api/projects.ts

import apiClient from "@/shared/lib/api-client"
import type { PaginatedResponse } from "@/shared/types"
import type {
  Brand,
  CreateMilestoneLabelInput,
  CreateMilestoneTemplateInput,
  CreateProjectInput,
  Lab,
  MilestoneLabel,
  MilestoneStatus,
  MilestoneTemplate,
  Project,
  ProductType,
  ProjectBrief,
  ProjectFilters,
  ProjectMilestone,
  ProjectPricingInput,
  ProjectSamplesInput,
  ProjectStatus,
  ProjectSummary,
  RenameMilestoneLabelInput,
  RinseStatus,
  Subcontractor,
  TeamMember,
  UpdateMilestoneTemplateInput,
} from "../types"

// ── Reference data ──────────────────────────────────────────────────────────

export async function listBrands(): Promise<Brand[]> {
  const response = await apiClient.get<PaginatedResponse<Brand>>("/v1/brands/search", {
    params: { size: 500, sort: "name,ASC" },
  })
  return response.data.content
}

export async function listLabs(): Promise<Lab[]> {
  const response = await apiClient.get<Lab[]>("/v1/labs/active")
  return response.data
}

export async function listProductTypes(): Promise<ProductType[]> {
  const response = await apiClient.get<
    { id: string; name: string; galenicCode: string | null; active: boolean }[]
  >("/v1/formulation-product-types/active")
  return response.data.map((pt) => ({
    id: pt.id,
    name: pt.name,
    galenicCode: pt.galenicCode ?? undefined,
  }))
}

let subcontractorCompanyTypeIdCache: string | null = null

async function resolveSubcontractorCompanyTypeId(): Promise<string | null> {
  if (subcontractorCompanyTypeIdCache) return subcontractorCompanyTypeIdCache
  const response = await apiClient.get<{ id: string; name: string }[]>(
    "/v1/reference-data/companies/company-types/active",
  )
  const match = response.data.find((t) => t.name.toLowerCase() === "subcontractor")
  subcontractorCompanyTypeIdCache = match?.id ?? null
  return subcontractorCompanyTypeIdCache
}

export async function listSubcontractors(): Promise<Subcontractor[]> {
  const typeId = await resolveSubcontractorCompanyTypeId()
  if (!typeId) return []
  const response = await apiClient.get<PaginatedResponse<{ id: string; name: string }>>(
    "/v1/companies/search",
    { params: { companyTypeIds: [typeId], active: true, size: 500, sort: "name,ASC" } },
  )
  return response.data.content.map((c) => ({ id: c.id, name: c.name }))
}

export async function listTeamMembers(): Promise<TeamMember[]> {
  const response = await apiClient.get<
    { id: string; username: string; displayName: string; initials: string; active: boolean }[]
  >("/v1/team-members", { params: { active: true } })
  return response.data.map((m) => ({
    id: m.id,
    username: m.username,
    name: m.displayName,
    initials: m.initials,
  }))
}

export async function listStatuses(): Promise<ProjectStatus[]> {
  const response = await apiClient.get<ProjectStatus[]>("/v1/project-statuses/active")
  return response.data
}

export async function listRinseStatuses(): Promise<RinseStatus[]> {
  const response = await apiClient.get<RinseStatus[]>("/v1/rinse-statuses/active")
  return response.data
}

export async function listMilestoneStatuses(): Promise<MilestoneStatus[]> {
  const response = await apiClient.get<MilestoneStatus[]>("/v1/milestone-statuses/active")
  return response.data
}

/** Suggests the next unused Project Code (PRJ#### + optional galenic code suffix). Pure read. */
export async function suggestProjectCode(formulationProductTypeId: string | null): Promise<string> {
  const response = await apiClient.get<{ code: string }>("/v1/projects/suggest-code", {
    params: formulationProductTypeId ? { formulationProductTypeId } : undefined,
  })
  return response.data.code
}

interface MilestoneTemplateStepResponse {
  id: string
  labelName: string
  sortOrder: number
}

interface MilestoneTemplateResponse {
  id: string
  name: string
  active: boolean
  steps: MilestoneTemplateStepResponse[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

function toMilestoneTemplate(dto: MilestoneTemplateResponse): MilestoneTemplate {
  return {
    id: dto.id,
    name: dto.name,
    milestoneLabels: [...dto.steps]
      .sort((a, b) => a.sortOrder - b.sortOrder)
      .map((s) => s.labelName),
    active: dto.active,
    createdAt: dto.createdDate,
    updatedAt: dto.modifiedDate,
    createdBy: dto.createdBy,
    updatedBy: dto.modifiedBy,
  }
}

export async function listMilestoneTemplates(
  opts?: { activeOnly?: boolean },
): Promise<MilestoneTemplate[]> {
  const response = await apiClient.get<MilestoneTemplateResponse[]>("/v1/milestone-templates", {
    params: { activeOnly: opts?.activeOnly ?? false },
  })
  return response.data.map(toMilestoneTemplate)
}

// ── Project reads ────────────────────────────────────────────────────────────

interface ProjectTeamMemberDto {
  teamMemberId: string
  username: string
  displayName: string
  initials: string
  role: string | null
}

interface ProjectMilestoneDto {
  id: string
  label: string
  targetDate: string | null
  milestoneStatusId: string
  milestoneStatusName: string
  notes: string | null
  sortOrder: number
}

interface ProjectStatusHistoryDto {
  id: string
  fromStatusId: string | null
  fromStatusName: string | null
  toStatusId: string
  toStatusName: string
  reason: string | null
  changedAt: string
  changedBy: string
}

interface ProjectApplicationUseDto {
  id: string
  name: string
}

interface ProjectTargetMarketDto {
  code: string
  name: string
}

interface ProjectResponseDto {
  id: string
  name: string
  code: string
  rinseStatusId: string
  rinseStatusName: string
  projectStatusId: string
  projectStatusName: string
  statusReason: string | null
  brandId: string | null
  brandName: string | null
  formulationProductTypeId: string | null
  formulationProductTypeName: string | null
  labId: string | null
  labName: string | null
  subcontractorId: string | null
  subcontractorName: string | null
  targetLaunchDate: string | null
  isLate: boolean
  sourceTemplateId: string | null
  comment: string | null
  // Brief / Pricing / Samples / Regulatory (MP-729) — null (or []) when not set.
  targetConsumer: string | null
  claims: string | null
  formulationConstraints: string | null
  packagingConstraints: string | null
  currencyCode: string | null
  currencyName: string | null
  costPriceTarget: number | null
  distributorPriceTarget: number | null
  retailPriceTarget: number | null
  sampleQuantity: number | null
  sampleQuantityUnitId: string | null
  sampleQuantityUnitCode: string | null
  sampleQuantityUnitName: string | null
  bulkWeight: number | null
  bulkWeightUnitId: string | null
  bulkWeightUnitCode: string | null
  bulkWeightUnitName: string | null
  applicationUses: ProjectApplicationUseDto[]
  targetMarkets: ProjectTargetMarketDto[]
  team: ProjectTeamMemberDto[]
  milestones: ProjectMilestoneDto[]
  statusHistory: ProjectStatusHistoryDto[]
  createdDate: string
  modifiedDate: string
  createdBy: string | null
  modifiedBy: string | null
}

function toProject(dto: ProjectResponseDto): Project {
  return {
    id: dto.id,
    name: dto.name,
    code: dto.code,
    rinseStatusId: dto.rinseStatusId,
    rinseStatusName: dto.rinseStatusName,
    projectStatusId: dto.projectStatusId,
    projectStatusName: dto.projectStatusName,
    statusReason: dto.statusReason,
    statusHistory: dto.statusHistory.map((h) => ({
      id: h.id,
      fromStatusId: h.fromStatusId,
      fromStatusName: h.fromStatusName,
      toStatusId: h.toStatusId,
      toStatusName: h.toStatusName,
      reason: h.reason,
      changedAt: h.changedAt,
      changedBy: h.changedBy,
    })),
    brandId: dto.brandId,
    brandName: dto.brandName,
    formulationProductTypeId: dto.formulationProductTypeId,
    formulationProductTypeName: dto.formulationProductTypeName,
    labId: dto.labId,
    labName: dto.labName,
    subcontractorId: dto.subcontractorId,
    subcontractorName: dto.subcontractorName,
    team: dto.team.map((t) => ({
      teamMemberId: t.teamMemberId,
      username: t.username,
      displayName: t.displayName,
      initials: t.initials,
      role: t.role,
    })),
    targetLaunchDate: dto.targetLaunchDate,
    targetMarkets: dto.targetMarkets.map((m) => ({ code: m.code, name: m.name })),
    isLate: dto.isLate,
    regulatoryAlerts: [],
    milestones: dto.milestones.map((m) => ({
      id: m.id,
      label: m.label,
      targetDate: m.targetDate,
      milestoneStatusId: m.milestoneStatusId,
      milestoneStatusName: m.milestoneStatusName,
      notes: m.notes,
      sortOrder: m.sortOrder,
    })),
    brief: {
      targetConsumer: dto.targetConsumer ?? "",
      claims: dto.claims ?? "",
      formulationConstraints: dto.formulationConstraints ?? "",
      packagingConstraints: dto.packagingConstraints ?? "",
    },
    regulatory: {
      applicationUses: dto.applicationUses.map((a) => ({ id: a.id, name: a.name })),
    },
    pricing: {
      currencyCode: dto.currencyCode,
      currencyName: dto.currencyName,
      costPriceTarget: dto.costPriceTarget,
      distributorPriceTarget: dto.distributorPriceTarget,
      retailPriceTarget: dto.retailPriceTarget,
    },
    samples: {
      sampleQuantity: dto.sampleQuantity,
      sampleQuantityUnitId: dto.sampleQuantityUnitId,
      sampleQuantityUnitCode: dto.sampleQuantityUnitCode,
      sampleQuantityUnitName: dto.sampleQuantityUnitName,
      bulkWeight: dto.bulkWeight,
      bulkWeightUnitId: dto.bulkWeightUnitId,
      bulkWeightUnitCode: dto.bulkWeightUnitCode,
      bulkWeightUnitName: dto.bulkWeightUnitName,
    },
    sourceTemplateId: dto.sourceTemplateId,
    createdDate: dto.createdDate,
    modifiedDate: dto.modifiedDate,
    createdBy: dto.createdBy,
    modifiedBy: dto.modifiedBy,
  }
}

export async function getProjectById(id: string): Promise<Project | null> {
  try {
    const response = await apiClient.get<ProjectResponseDto>(`/v1/projects/${id}`, {
      suppressToast: true,
    })
    return toProject(response.data)
  } catch (err) {
    const status = (err as { status?: number })?.status
    if (status === 404) return null
    throw err
  }
}

interface ProjectSummaryResponseDto {
  id: string
  name: string
  code: string
  brandId: string | null
  brandName: string | null
  projectStatusId: string
  projectStatusName: string
  variantsCount: number
  firstTeamMemberName: string | null
  additionalTeamMemberCount: number
  doneMilestonesCount: number
  totalMilestonesCount: number
  currentMilestoneLabel: string | null
  targetLaunchDate: string | null
  isLate: boolean
}

function toProjectSummary(dto: ProjectSummaryResponseDto): ProjectSummary {
  return {
    id: dto.id,
    name: dto.name,
    code: dto.code,
    brandId: dto.brandId,
    brandName: dto.brandName,
    projectStatusId: dto.projectStatusId,
    projectStatusName: dto.projectStatusName,
    variantsCount: dto.variantsCount,
    firstTeamMemberName: dto.firstTeamMemberName,
    additionalTeamMemberCount: dto.additionalTeamMemberCount,
    doneMilestonesCount: dto.doneMilestonesCount,
    totalMilestonesCount: dto.totalMilestonesCount,
    currentMilestoneLabel: dto.currentMilestoneLabel,
    targetLaunchDate: dto.targetLaunchDate,
    isLate: dto.isLate,
  }
}

export interface ProjectSearchResult {
  items: ProjectSummary[]
  totalElements: number
  totalPages: number
  activeCount: number
}

function buildSearchParams(
  filters: ProjectFilters,
  page: number,
  size: number,
): Record<string, unknown> {
  const params: Record<string, unknown> = {
    page,
    size,
    sort: "createdDate,DESC",
  }
  if (filters.search) params.search = filters.search
  if (filters.statusIds.length > 0) params.statusIds = filters.statusIds
  if (filters.brandId) params.brandId = filters.brandId
  if (filters.teamMemberId) params.teamMemberId = filters.teamMemberId
  if (filters.subcontractorId) params.subcontractorId = filters.subcontractorId
  if (filters.labId) params.labId = filters.labId
  if (filters.productTypeId) params.formulationProductTypeId = filters.productTypeId
  if (filters.launchDateFrom) params.launchDateFrom = filters.launchDateFrom
  if (filters.launchDateTo) params.launchDateTo = filters.launchDateTo
  return params
}

interface ProjectSearchResponseDto {
  page: PaginatedResponse<ProjectSummaryResponseDto>
  activeCount: number
}

export async function searchProjects(
  filters: ProjectFilters,
  page: number,
  size: number,
): Promise<ProjectSearchResult> {
  const response = await apiClient.get<ProjectSearchResponseDto>("/v1/projects/search", {
    params: buildSearchParams(filters, page, size),
  })
  return {
    items: response.data.page.content.map(toProjectSummary),
    totalElements: response.data.page.page.totalElements,
    totalPages: response.data.page.page.totalPages,
    activeCount: response.data.activeCount,
  }
}

/** Same filter surface as {@link searchProjects}, minus teamMemberId — the backend fixes it to the current user. */
export async function searchMyProjects(
  filters: Omit<ProjectFilters, "teamMemberId">,
  page: number,
  size: number,
): Promise<ProjectSearchResult> {
  const response = await apiClient.get<ProjectSearchResponseDto>("/v1/projects/my-work", {
    params: buildSearchParams({ ...filters, teamMemberId: null }, page, size),
  })
  return {
    items: response.data.page.content.map(toProjectSummary),
    totalElements: response.data.page.page.totalElements,
    totalPages: response.data.page.page.totalPages,
    activeCount: response.data.activeCount,
  }
}

// ── My Work: pending actions + recent activity ──────────────────────────────

interface PendingActionResponseDto {
  projectId: string
  iconKind: string
  title: string
  subtitle: string
  urgency: "urgent" | "normal"
  urgencyLabel: string
}

export interface PendingAction {
  id: string
  iconKind: "review" | "submit" | "alert" | "warning" | "info"
  title: string
  subtitle: string
  urgency: "urgent" | "normal"
  urgencyLabel: string
  href: string
}

export async function listPendingActions(): Promise<PendingAction[]> {
  const response = await apiClient.get<PendingActionResponseDto[]>(
    "/v1/projects/my-work/pending-actions",
  )
  return response.data.map((a) => ({
    id: `${a.iconKind}-${a.projectId}`,
    iconKind: a.iconKind as PendingAction["iconKind"],
    title: a.title,
    subtitle: a.subtitle,
    urgency: a.urgency,
    urgencyLabel: a.urgencyLabel,
    href: `/formulation/projects/${a.projectId}`,
  }))
}

interface ActivityItemResponseDto {
  id: string
  entityType: string
  entityId: string
  iconKind: string
  title: string
  subtitle: string
  occurredAt: string
}

export interface RecentActivityItem {
  id: string
  iconKind: "review" | "submit" | "alert" | "warning" | "info"
  title: string
  subtitle: string
  timestamp: string
  href: string
}

export async function listRecentActivity(): Promise<RecentActivityItem[]> {
  const response = await apiClient.get<ActivityItemResponseDto[]>("/v1/projects/my-work/activity")
  return response.data.map((a) => ({
    id: a.id,
    iconKind: a.iconKind as RecentActivityItem["iconKind"],
    title: a.title,
    subtitle: a.subtitle,
    timestamp: a.occurredAt,
    href: `/formulation/projects/${a.entityId}`,
  }))
}

// ── Project mutations ────────────────────────────────────────────────────────

function resolveTeamMemberUsernames(
  teamMemberIds: string[],
  teamMembers: TeamMember[],
): string[] {
  return teamMemberIds
    .map((id) => teamMembers.find((m) => m.id === id)?.username)
    .filter((u): u is string => Boolean(u))
}

export async function createProject(
  input: CreateProjectInput,
  teamMembers: TeamMember[],
): Promise<Project> {
  const response = await apiClient.post<ProjectResponseDto>("/v1/projects", {
    name: input.name,
    code: input.code,
    rinseStatusId: input.rinseStatusId,
    brandId: input.brandId,
    formulationProductTypeId: input.productTypeId,
    labId: input.labId,
    subcontractorId: input.subcontractorId,
    teamMemberUsernames: resolveTeamMemberUsernames(input.teamMemberIds, teamMembers),
    targetLaunchDate: input.targetLaunchDate,
    templateId: input.templateId,
  })
  return toProject(response.data)
}

export async function updateProjectDetails(
  id: string,
  input: CreateProjectInput,
  teamMembers: TeamMember[],
): Promise<Project> {
  const response = await apiClient.put<ProjectResponseDto>(`/v1/projects/${id}`, {
    name: input.name,
    code: input.code,
    rinseStatusId: input.rinseStatusId,
    brandId: input.brandId,
    formulationProductTypeId: input.productTypeId,
    labId: input.labId,
    subcontractorId: input.subcontractorId,
    teamMemberUsernames: resolveTeamMemberUsernames(input.teamMemberIds, teamMembers),
    targetLaunchDate: input.targetLaunchDate,
  })
  return toProject(response.data)
}

export async function deleteProject(id: string): Promise<void> {
  await apiClient.delete(`/v1/projects/${id}`)
}

export interface PatchProjectFields {
  rinseStatusId?: string
  labId?: string | null
  teamMemberIds?: string[]
  comment?: string | null
  /** Brief card — the whole group is replaced; an empty text clears its field. */
  brief?: ProjectBrief
  /** Pricing card — the whole group is replaced; `null` clears a field. */
  pricing?: ProjectPricingInput
  /** Samples card — the whole group is replaced; `null` clears a field. */
  samples?: ProjectSamplesInput
  /** Replaces the project's whole set of applications/uses. `[]` clears it. */
  applicationUseIds?: string[]
  /** Replaces the project's whole set of target markets (country codes). `[]` clears it. */
  targetMarketCodes?: string[]
}

const blankToNull = (value: string): string | null => {
  const trimmed = value.trim()
  return trimmed === "" ? null : trimmed
}

/**
 * Partial project update for a single detail-tab card (e.g. Lab & team, Regulatory,
 * Brief, Pricing, Samples) — narrower than {@link updateProjectDetails}, which always
 * sends the full {@link CreateProjectInput} shape from the create/edit dialog.
 *
 * Only the keys present in `patch` are sent; the server leaves the others unchanged.
 * `brief`, `pricing` and `samples` are groups the server replaces whole, so a card
 * always sends its whole group. A unit is sent as `null` whenever its amount is empty,
 * because the server refuses a unit without an amount.
 */
export async function patchProject(
  id: string,
  patch: PatchProjectFields,
  teamMembers: TeamMember[],
): Promise<Project> {
  const body: Record<string, unknown> = {}
  if (patch.rinseStatusId !== undefined) body.rinseStatusId = patch.rinseStatusId
  if (patch.labId !== undefined) body.labId = patch.labId
  if (patch.teamMemberIds !== undefined) {
    body.teamMemberUsernames = resolveTeamMemberUsernames(patch.teamMemberIds, teamMembers)
  }
  if (patch.comment !== undefined) body.comment = patch.comment
  if (patch.brief !== undefined) {
    body.brief = {
      targetConsumer: blankToNull(patch.brief.targetConsumer),
      claims: blankToNull(patch.brief.claims),
      formulationConstraints: blankToNull(patch.brief.formulationConstraints),
      packagingConstraints: blankToNull(patch.brief.packagingConstraints),
    }
  }
  if (patch.pricing !== undefined) {
    body.pricing = {
      currencyCode: patch.pricing.currencyCode,
      costPriceTarget: patch.pricing.costPriceTarget,
      distributorPriceTarget: patch.pricing.distributorPriceTarget,
      retailPriceTarget: patch.pricing.retailPriceTarget,
    }
  }
  if (patch.samples !== undefined) {
    const { sampleQuantity, sampleQuantityUnitId, bulkWeight, bulkWeightUnitId } = patch.samples
    body.samples = {
      sampleQuantity,
      sampleQuantityUnitId: sampleQuantity === null ? null : sampleQuantityUnitId,
      bulkWeight,
      bulkWeightUnitId: bulkWeight === null ? null : bulkWeightUnitId,
    }
  }
  if (patch.applicationUseIds !== undefined) body.applicationUseIds = patch.applicationUseIds
  if (patch.targetMarketCodes !== undefined) body.targetMarketCodes = patch.targetMarketCodes
  const response = await apiClient.put<ProjectResponseDto>(`/v1/projects/${id}`, body)
  return toProject(response.data)
}

export async function changeProjectStatus(
  id: string,
  statusId: string,
  reason: string | null,
): Promise<Project> {
  const response = await apiClient.patch<ProjectResponseDto>(`/v1/projects/${id}/status`, {
    statusId,
    reason,
  })
  return toProject(response.data)
}

// ── Milestones (project detail Overview tab) ────────────────────────────────

export async function addMilestone(
  projectId: string,
  input: { label: string; targetDate: string | null; notes: string | null },
): Promise<{ milestone: ProjectMilestone; labelNewlyCreated: boolean }> {
  const response = await apiClient.post<{
    milestone: ProjectMilestoneDto
    labelNewlyCreated: boolean
  }>(`/v1/projects/${projectId}/milestones`, {
    label: input.label,
    targetDate: input.targetDate,
    notes: input.notes,
  })
  return {
    milestone: response.data.milestone,
    labelNewlyCreated: response.data.labelNewlyCreated,
  }
}

export async function updateMilestone(
  projectId: string,
  milestoneId: string,
  patch: Partial<ProjectMilestone>,
): Promise<ProjectMilestone> {
  const response = await apiClient.patch<ProjectMilestoneDto>(
    `/v1/projects/${projectId}/milestones/${milestoneId}`,
    {
      label: patch.label,
      targetDate: patch.targetDate,
      milestoneStatusId: patch.milestoneStatusId,
      notes: patch.notes,
    },
  )
  return response.data
}

export async function deleteMilestone(projectId: string, milestoneId: string): Promise<void> {
  await apiClient.delete(`/v1/projects/${projectId}/milestones/${milestoneId}`)
}

export async function reorderMilestones(
  projectId: string,
  orderedIds: string[],
): Promise<ProjectMilestone[]> {
  const response = await apiClient.post<ProjectResponseDto>(
    `/v1/projects/${projectId}/milestones/reorder`,
    { orderedIds },
  )
  return response.data.milestones
}

export async function applyMilestoneTemplate(
  projectId: string,
  templateId: string,
): Promise<Project> {
  const response = await apiClient.post<ProjectResponseDto>(
    `/v1/projects/${projectId}/milestones/apply-template`,
    { templateId },
  )
  return toProject(response.data)
}

// ── Milestone templates (admin) ─────────────────────────────────────────────

export async function createMilestoneTemplate(
  input: CreateMilestoneTemplateInput,
): Promise<MilestoneTemplate> {
  const response = await apiClient.post<MilestoneTemplateResponse>("/v1/milestone-templates", {
    name: input.name,
    steps: input.milestoneLabels.map((labelName) => ({ labelName })),
  })
  return toMilestoneTemplate(response.data)
}

export async function updateMilestoneTemplate(
  id: string,
  input: UpdateMilestoneTemplateInput,
): Promise<MilestoneTemplate> {
  const response = await apiClient.put<MilestoneTemplateResponse>(
    `/v1/milestone-templates/${id}`,
    {
      name: input.name,
      active: input.active,
      steps: input.milestoneLabels.map((labelName) => ({ labelName })),
    },
  )
  return toMilestoneTemplate(response.data)
}

export async function getMilestoneTemplateUsage(): Promise<Record<string, number>> {
  const response = await apiClient.get<Record<string, number>>("/v1/milestone-templates/usage")
  return response.data
}

export async function deleteMilestoneTemplate(id: string): Promise<void> {
  await apiClient.delete(`/v1/milestone-templates/${id}`)
}

// ── Milestone labels (MP-642) ────────────────────────────────────────────────

interface MilestoneLabelResponseDto {
  id: string
  name: string
  active: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

function toMilestoneLabel(dto: MilestoneLabelResponseDto): MilestoneLabel {
  return {
    id: dto.id,
    name: dto.name,
    active: dto.active,
    createdAt: dto.createdDate,
    updatedAt: dto.modifiedDate,
    createdBy: dto.createdBy,
    updatedBy: dto.modifiedBy,
  }
}

/** Admin table passes no args (sees all labels); autocomplete pickers pass activeOnly: true. */
export async function listMilestoneLabels(opts?: { activeOnly?: boolean }): Promise<MilestoneLabel[]> {
  const response = await apiClient.get<MilestoneLabelResponseDto[]>("/v1/milestone-labels", {
    params: { activeOnly: opts?.activeOnly ?? false },
  })
  return response.data.map(toMilestoneLabel)
}

export async function getMilestoneLabelUsage(): Promise<Record<string, number>> {
  const response = await apiClient.get<Record<string, number>>("/v1/milestone-labels/usage")
  return response.data
}

export async function createMilestoneLabel(
  input: CreateMilestoneLabelInput,
): Promise<MilestoneLabel> {
  const response = await apiClient.post<MilestoneLabelResponseDto>("/v1/milestone-labels", {
    name: input.name,
  })
  return toMilestoneLabel(response.data)
}

export async function renameMilestoneLabel(
  id: string,
  input: RenameMilestoneLabelInput,
): Promise<MilestoneLabel> {
  const response = await apiClient.patch<MilestoneLabelResponseDto>(
    `/v1/milestone-labels/${id}`,
    { name: input.name, active: input.active },
  )
  return toMilestoneLabel(response.data)
}

export async function deleteMilestoneLabel(id: string): Promise<void> {
  await apiClient.delete(`/v1/milestone-labels/${id}`)
}
