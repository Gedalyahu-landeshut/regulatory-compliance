/**
 * Companies API Layer
 *
 * Real backend integration via apiClient.
 * Endpoints:
 *   GET    /v1/companies/search                         # Paginated search
 *   GET    /v1/companies/{id}                           # Get by ID
 *   POST   /v1/companies                                # Create
 *   PUT    /v1/companies/{id}                           # Update
 *   DELETE /v1/companies/{id}                           # Delete
 *   GET    /v1/companies/{companyId}/sites              # List sites
 *   POST   /v1/companies/{companyId}/sites              # Create site
 *   PUT    /v1/companies/{companyId}/sites/{id}         # Update site
 *   DELETE /v1/companies/{companyId}/sites/{id}         # Delete site
 *   GET    /v1/companies/{companyId}/contacts           # List contacts
 *   POST   /v1/companies/{companyId}/contacts           # Create contact
 *   PUT    /v1/companies/{companyId}/contacts/{id}      # Update contact
 *   DELETE /v1/companies/{companyId}/contacts/{id}      # Delete contact
 */

import apiClient from "@/shared/lib/api-client"
import type {
  CompaniesResponse,
  CompaniesSearchCriteria,
  CompanyRawMaterialEntry,
  CompanyType,
  ContactResponse,
  CreateCompaniesRequest,
  CreateContactRequest,
  CreateSiteRequest,
  SiteResponse,
  UpdateCompaniesRequest,
  UpdateContactRequest,
  UpdateSiteRequest,
} from "@/domains/companies/types"
import type { PaginatedResponse } from "@/shared/types"

// ─── Backend Response Types ────────────────────────────────

interface BackendCompanyTypeResponse {
  id: string
  name: string
  active: boolean
}

interface BackendCompanyResponse {
  id: string
  name: string
  web?: string
  totalRevenue?: string
  worldwideWorkforce?: string
  companyCode?: string
  isSubsidiary: boolean
  subsidiaryOfId?: string
  subsidiaryOfName?: string
  companyTypes: BackendCompanyTypeResponse[]
  comment?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

interface BackendCompanySiteResponse {
  id: string
  companyId: string
  siteName?: string
  countryCode?: string
  countryName?: string
  city: string
  address?: string
  zipCode?: string
  stateRegion?: string
  phoneNumber?: string
  email?: string
  chinaManufacturer?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

interface BackendContactResponse {
  id: string
  siteId: string
  siteName?: string
  title?: string
  lastName: string
  firstName?: string
  jobTitle?: string
  phoneNumber?: string
  email?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

interface BackendPage<T> {
  content: T[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

// ─── Response Mappers ──────────────────────────────────────

function toCompaniesResponse(backend: BackendCompanyResponse): CompaniesResponse {
  return {
    id: backend.id,
    name: backend.name,
    web: backend.web,
    totalRevenue: backend.totalRevenue,
    worldwideWorkforce: backend.worldwideWorkforce,
    companyCode: backend.companyCode,
    isSubsidiary: backend.isSubsidiary,
    subsidiaryOfId: backend.subsidiaryOfId,
    subsidiaryOfName: backend.subsidiaryOfName,
    companyTypes: backend.companyTypes.map((t) => t.name as CompanyType),
    comment: backend.comment,
    createdDate: backend.createdDate,
    modifiedDate: backend.modifiedDate,
    createdBy: backend.createdBy,
    modifiedBy: backend.modifiedBy,
  }
}

function toSiteResponse(backend: BackendCompanySiteResponse): SiteResponse {
  return {
    id: backend.id,
    companyId: backend.companyId,
    siteName: backend.siteName,
    country: backend.countryName ?? backend.countryCode ?? "",
    city: backend.city,
    address: backend.address,
    zipCode: backend.zipCode,
    stateRegion: backend.stateRegion,
    phoneNumber: backend.phoneNumber,
    email: backend.email,
    chinaManufacturer: backend.chinaManufacturer,
    createdDate: backend.createdDate,
    createdBy: backend.createdBy,
    modifiedDate: backend.modifiedDate,
    modifiedBy: backend.modifiedBy,
  }
}

function toContactResponse(backend: BackendContactResponse): ContactResponse {
  return {
    id: backend.id,
    siteId: backend.siteId,
    siteName: backend.siteName,
    title: backend.title,
    lastName: backend.lastName,
    firstName: backend.firstName,
    jobTitle: backend.jobTitle,
    phoneNumber: backend.phoneNumber,
    email: backend.email,
    createdDate: backend.createdDate,
    createdBy: backend.createdBy,
    modifiedDate: backend.modifiedDate,
    modifiedBy: backend.modifiedBy,
  }
}

// ─── Company Type ID Cache ─────────────────────────────────
// Resolves type names like "Manufacturer" to their backend UUIDs.

let companyTypeCache: BackendCompanyTypeResponse[] | null = null

async function getCompanyTypeIds(names: CompanyType[]): Promise<string[]> {
  if (!companyTypeCache) {
    const response = await apiClient.get<BackendCompanyTypeResponse[]>(
      "/v1/reference-data/companies/company-types/active"
    )
    companyTypeCache = response.data
  }
  return companyTypeCache
    .filter((t) => names.includes(t.name as CompanyType))
    .map((t) => t.id)
}

// ─── Company CRUD ──────────────────────────────────────────

export async function getCompaniesEntries(
  criteria?: CompaniesSearchCriteria,
  page: number = 0,
  size: number = 20,
  sortField: string = "name",
  sortDirection: "asc" | "desc" = "asc"
): Promise<PaginatedResponse<CompaniesResponse>> {
  const params: Record<string, string | string[] | number> = {
    page,
    size,
    sort: `${sortField},${sortDirection}`,
  }

  if (criteria?.searchTerm?.trim()) {
    params.text = criteria.searchTerm.trim()
    if (criteria.textOperator) {
      params.textOperator = criteria.textOperator
    }
  }

  if (criteria?.companyTypes && criteria.companyTypes.length > 0) {
    const typeIds = await getCompanyTypeIds(criteria.companyTypes)
    if (typeIds.length > 0) {
      params.companyTypeIds = typeIds
    }
  }

  const response = await apiClient.get<BackendPage<BackendCompanyResponse>>(
    "/v1/companies/search",
    { params }
  )

  const data = response.data
  return {
    content: data.content.map(toCompaniesResponse),
    page: data.page,
  }
}

export async function getCompaniesById(id: string): Promise<CompaniesResponse> {
  const response = await apiClient.get<BackendCompanyResponse>(`/v1/companies/${id}`)
  return toCompaniesResponse(response.data)
}

export async function createCompanies(
  data: CreateCompaniesRequest
): Promise<CompaniesResponse> {
  const typeIds = await getCompanyTypeIds(data.companyTypes)
  const response = await apiClient.post<BackendCompanyResponse>("/v1/companies", {
    name: data.name,
    web: data.web,
    totalRevenue: data.totalRevenue,
    worldwideWorkforce: data.worldwideWorkforce,
    companyCode: data.companyCode,
    isSubsidiary: data.isSubsidiary,
    subsidiaryOfId: data.subsidiaryOfId,
    companyTypeIds: typeIds,
    comment: data.comment,
  })
  return toCompaniesResponse(response.data)
}

export async function updateCompanies(
  id: string,
  data: UpdateCompaniesRequest
): Promise<CompaniesResponse> {
  const body: Record<string, unknown> = {
    name: data.name,
    web: data.web,
    totalRevenue: data.totalRevenue,
    worldwideWorkforce: data.worldwideWorkforce,
    companyCode: data.companyCode,
    isSubsidiary: data.isSubsidiary,
    subsidiaryOfId: data.subsidiaryOfId,
    comment: data.comment,
  }

  if (data.companyTypes !== undefined) {
    if (data.companyTypes === null || data.companyTypes.length === 0) {
      body.companyTypeIds = []
    } else {
      body.companyTypeIds = await getCompanyTypeIds(data.companyTypes)
    }
  }

  const response = await apiClient.put<BackendCompanyResponse>(`/v1/companies/${id}`, body)
  return toCompaniesResponse(response.data)
}

export async function deleteCompanies(id: string): Promise<void> {
  await apiClient.delete(`/v1/companies/${id}`)
}

// ─── Site CRUD ─────────────────────────────────────────────

export async function getSitesByCompanyId(companyId: string): Promise<SiteResponse[]> {
  const response = await apiClient.get<BackendCompanySiteResponse[]>(
    `/v1/companies/${companyId}/sites`
  )
  return response.data.map(toSiteResponse)
}

export async function createSite(
  companyId: string,
  data: CreateSiteRequest
): Promise<SiteResponse> {
  const response = await apiClient.post<BackendCompanySiteResponse>(
    `/v1/companies/${companyId}/sites`,
    {
      siteName: data.siteName,
      countryCode: data.country, // frontend stores code in 'country' field
      city: data.city,
      address: data.address,
      zipCode: data.zipCode,
      stateRegion: data.stateRegion,
      phoneNumber: data.phoneNumber,
      email: data.email,
      chinaManufacturer: data.chinaManufacturer,
    }
  )
  return toSiteResponse(response.data)
}

export async function updateSite(
  id: string,
  data: UpdateSiteRequest,
  companyId: string
): Promise<SiteResponse> {
  const response = await apiClient.put<BackendCompanySiteResponse>(
    `/v1/companies/${companyId}/sites/${id}`,
    {
      siteName: data.siteName,
      countryCode: data.country, // frontend stores code in 'country' field
      city: data.city,
      address: data.address,
      zipCode: data.zipCode,
      stateRegion: data.stateRegion,
      phoneNumber: data.phoneNumber,
      email: data.email,
      chinaManufacturer: data.chinaManufacturer,
    }
  )
  return toSiteResponse(response.data)
}

export async function deleteSite(id: string, companyId: string): Promise<void> {
  await apiClient.delete(`/v1/companies/${companyId}/sites/${id}`)
}

// ─── Contact CRUD ──────────────────────────────────────────

export async function getContactsByCompanyId(companyId: string): Promise<ContactResponse[]> {
  const response = await apiClient.get<BackendContactResponse[]>(
    `/v1/companies/${companyId}/contacts`
  )
  return response.data.map(toContactResponse)
}

export async function createContact(
  companyId: string,
  data: CreateContactRequest
): Promise<ContactResponse> {
  const response = await apiClient.post<BackendContactResponse>(
    `/v1/companies/${companyId}/contacts`,
    data
  )
  return toContactResponse(response.data)
}

export async function updateContact(
  companyId: string,
  id: string,
  data: UpdateContactRequest
): Promise<ContactResponse> {
  const response = await apiClient.put<BackendContactResponse>(
    `/v1/companies/${companyId}/contacts/${id}`,
    data
  )
  return toContactResponse(response.data)
}

export async function deleteContact(companyId: string, id: string): Promise<void> {
  await apiClient.delete(`/v1/companies/${companyId}/contacts/${id}`)
}

// ─── Raw Materials by Company ─────────────────────────────

export async function getRawMaterialsByCompanyId(
  companyId: string
): Promise<CompanyRawMaterialEntry[]> {
  const response = await apiClient.get<CompanyRawMaterialEntry[]>(
    `/v1/companies/${companyId}/raw-materials`
  )
  return response.data
}
