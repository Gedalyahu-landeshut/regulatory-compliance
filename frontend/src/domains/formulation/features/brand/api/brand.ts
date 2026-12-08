import apiClient from "@/shared/lib/api-client"
import type {
  BrandResponse,
  BrandSummaryResponse,
  BrandContact,
  BrandTypeRef,
  BrandSearchCriteria,
  CreateBrandRequest,
  UpdateBrandRequest,
  CreateContactRequest,
  UpdateContactRequest,
} from "../types"
import type { PaginatedResponse } from "@/shared/types"

export async function getBrands(
  criteria?: BrandSearchCriteria,
  page: number = 0,
  size: number = 20,
  sortField: string = "modifiedDate",
  sortDirection: "asc" | "desc" = "desc"
): Promise<PaginatedResponse<BrandSummaryResponse>> {
  const params: Record<string, unknown> = {
    page,
    size,
    sort: `${sortField},${sortDirection.toUpperCase()}`,
  }
  if (criteria?.text) params.text = criteria.text
  if (criteria?.textOperator) params.textOperator = criteria.textOperator
  if (criteria?.brandTypeId) params.brandTypeId = criteria.brandTypeId
  if (criteria?.includeArchived) params.includeArchived = true

  const response = await apiClient.get<PaginatedResponse<BrandSummaryResponse>>(
    "/v1/brands/search",
    { params }
  )
  return response.data
}

export async function getBrandById(id: string): Promise<BrandResponse> {
  const response = await apiClient.get<BrandResponse>(`/v1/brands/${id}`)
  return response.data
}

export async function createBrand(data: CreateBrandRequest): Promise<BrandResponse> {
  const response = await apiClient.post<BrandResponse>("/v1/brands", data)
  return response.data
}

export async function updateBrand(id: string, data: UpdateBrandRequest): Promise<BrandResponse> {
  const response = await apiClient.put<BrandResponse>(`/v1/brands/${id}`, data)
  return response.data
}

export async function deleteBrand(id: string): Promise<void> {
  await apiClient.delete(`/v1/brands/${id}`)
}

export async function archiveBrand(id: string): Promise<BrandResponse> {
  const response = await apiClient.post<BrandResponse>(`/v1/brands/${id}/archive`)
  return response.data
}

export async function restoreBrand(id: string): Promise<BrandResponse> {
  const response = await apiClient.post<BrandResponse>(`/v1/brands/${id}/restore`)
  return response.data
}

export async function addContact(
  brandId: string,
  data: CreateContactRequest
): Promise<BrandContact> {
  const response = await apiClient.post<BrandContact>(
    `/v1/brands/${brandId}/contacts`,
    data
  )
  return response.data
}

export async function updateContact(
  brandId: string,
  contactId: string,
  data: UpdateContactRequest
): Promise<BrandContact> {
  const response = await apiClient.put<BrandContact>(
    `/v1/brands/${brandId}/contacts/${contactId}`,
    data
  )
  return response.data
}

export async function deleteContact(brandId: string, contactId: string): Promise<void> {
  await apiClient.delete(`/v1/brands/${brandId}/contacts/${contactId}`)
}

export async function getActiveBrandTypes(): Promise<BrandTypeRef[]> {
  const response = await apiClient.get<BrandTypeRef[]>(
    "/v1/reference-data/brands/brand-types/active"
  )
  return response.data
}

export async function downloadBrandLogo(id: string): Promise<Blob> {
  const response = await apiClient.get<Blob>(`/v1/brands/${id}/logo`, {
    responseType: "blob",
  })
  return response.data
}

export async function uploadBrandLogo(id: string, file: File): Promise<BrandResponse> {
  const formData = new FormData()
  formData.append("file", file)
  const response = await apiClient.post<BrandResponse>(`/v1/brands/${id}/logo`, formData, {
    headers: { "Content-Type": "multipart/form-data" },
  })
  return response.data
}

export async function deleteBrandLogo(id: string): Promise<void> {
  await apiClient.delete(`/v1/brands/${id}/logo`)
}

export interface CompanyOption {
  id: string
  name: string
}

export async function searchCompanies(text: string): Promise<CompanyOption[]> {
  const response = await apiClient.get<PaginatedResponse<CompanyOption>>(
    "/v1/companies/search",
    { params: { text, textOperator: "CONTAINS", size: 20, sort: "name", direction: "ASC" } }
  )
  return response.data.content
}
