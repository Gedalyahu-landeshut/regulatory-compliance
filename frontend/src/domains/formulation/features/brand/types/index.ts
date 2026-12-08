/**
 * Brand Domain Types
 * Full type definitions for the Brand sub-module of Formulation.
 */

export interface BrandTypeRef {
  id: string
  name: string
  active: boolean
}

export interface BrandStatusRef {
  id: string
  name: string
  active: boolean
}

export interface BrandContact {
  id: string
  brandId: string
  firstName: string
  lastName: string
  role?: string
  email?: string
  phone?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface BrandCompanyRef {
  id: string
  name: string
}

export interface BrandSummaryResponse {
  id: string
  name: string
  brandCode?: string
  brandType: BrandTypeRef
  status: BrandStatusRef
  logoUrl?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface BrandResponse {
  id: string
  name: string
  brandCode?: string
  brandType: BrandTypeRef
  status: BrandStatusRef
  addressStreet?: string
  addressCity?: string
  addressPostcode?: string
  addressCountry?: string
  comment?: string
  logoUrl?: string
  companies: BrandCompanyRef[]
  contacts: BrandContact[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreateBrandRequest {
  name: string
  brandCode?: string
  brandTypeId: string
  companyIds?: string[]
  addressStreet?: string
  addressCity?: string
  addressPostcode?: string
  addressCountry?: string
  comment?: string
}

export interface UpdateBrandRequest {
  name?: string
  brandCode?: string | null
  brandTypeId?: string | null
  companyIds?: string[] | null
  addressStreet?: string | null
  addressCity?: string | null
  addressPostcode?: string | null
  addressCountry?: string | null
  comment?: string | null
}

export interface BrandSearchCriteria {
  text?: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
  brandTypeId?: string
  includeArchived?: boolean
}

export interface CreateContactRequest {
  firstName: string
  lastName: string
  role?: string
  email?: string
  phone?: string
}

export interface UpdateContactRequest {
  firstName?: string
  lastName?: string
  role?: string | null
  email?: string | null
  phone?: string | null
}
