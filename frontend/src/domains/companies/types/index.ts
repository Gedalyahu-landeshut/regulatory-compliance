/**
 * Companies Domain Types
 *
 * Covers the three-level hierarchy: Company → Sites → Contacts
 */

// ─── Company Types ─────────────────────────────────────────

export type CompanyType =
  | "Manufacturer"
  | "Supplier"
  | "Subcontractor"
  | "Packaging"
  | "Test"

export interface CompaniesResponse {
  id: string
  name: string
  web?: string
  totalRevenue?: string
  worldwideWorkforce?: string
  companyCode?: string
  isSubsidiary: boolean
  subsidiaryOfId?: string
  subsidiaryOfName?: string
  companyTypes: CompanyType[]
  comment?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreateCompaniesRequest {
  name: string
  web?: string
  totalRevenue?: string
  worldwideWorkforce?: string
  companyCode?: string
  isSubsidiary: boolean
  subsidiaryOfId?: string
  companyTypes: CompanyType[]
  comment?: string
}

export interface UpdateCompaniesRequest {
  name?: string | null
  web?: string | null
  totalRevenue?: string | null
  worldwideWorkforce?: string | null
  companyCode?: string | null
  isSubsidiary?: boolean | null
  subsidiaryOfId?: string | null
  companyTypes?: CompanyType[] | null
  comment?: string | null
}

export interface CompaniesSearchCriteria {
  searchTerm?: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
  companyTypes?: CompanyType[]
}

// ─── Site Types ────────────────────────────────────────────

export interface SiteResponse {
  id: string
  companyId: string
  siteName?: string
  country: string
  city: string
  address?: string
  zipCode?: string
  stateRegion?: string
  phoneNumber?: string
  email?: string
  chinaManufacturer?: string
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

export interface CreateSiteRequest {
  siteName?: string
  country: string
  city: string
  address?: string
  zipCode?: string
  stateRegion?: string
  phoneNumber?: string
  email?: string
  chinaManufacturer?: string
}

export interface UpdateSiteRequest {
  siteName?: string | null
  country?: string | null
  city?: string | null
  address?: string | null
  zipCode?: string | null
  stateRegion?: string | null
  phoneNumber?: string | null
  email?: string | null
  chinaManufacturer?: string | null
}

// ─── Contact Types ─────────────────────────────────────────

export interface ContactResponse {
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
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

export interface CreateContactRequest {
  siteId: string
  title?: string
  lastName: string
  firstName?: string
  jobTitle?: string
  phoneNumber?: string
  email?: string
}

export interface UpdateContactRequest {
  siteId?: string | null
  title?: string | null
  lastName?: string | null
  firstName?: string | null
  jobTitle?: string | null
  phoneNumber?: string | null
  email?: string | null
}

// ─── Company Raw Material Types ───────────────────────────

export interface CompanyRawMaterialEntry {
  id: string
  commercialName: string
  manufacturerName: string | null
  supplierName: string | null
  siteName: string | null
  rawMaterialCode: string | null
  productTypeName: string | null
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

// ─── Constants ─────────────────────────────────────────────

export const COMPANY_TYPES: CompanyType[] = [
  "Manufacturer",
  "Supplier",
  "Subcontractor",
  "Packaging",
  "Test",
]

export const CONTACT_TITLES = ["Mr.", "Mrs.", "Ms.", "Dr.", "Prof."] as const
