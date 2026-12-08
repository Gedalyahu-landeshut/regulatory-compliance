import apiClient from "@/shared/lib/api-client"

// --- Shared audit fields ---

interface AuditFields {
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// --- Response types ---

export interface GhsClassificationResponse extends AuditFields {
  id: string
  name: string
  active: boolean
}

export interface GhsRiskCodeResponse extends AuditFields {
  id: string
  code: string
  name: string
  pictogramUrl: string | null
  active: boolean
}

export interface GhsSignalWordResponse extends AuditFields {
  id: string
  name: string
  active: boolean
}

export interface GhsEuhCodeResponse extends AuditFields {
  id: string
  code: string
  legalText: string
  active: boolean
}

export interface GhsPCodeResponse extends AuditFields {
  id: string
  code: string
  safetyPhrase: string
  active: boolean
}

export interface GhsHCodeResponse extends AuditFields {
  id: string
  code: string
  hazardStatement: string
  active: boolean
}

export interface GhsPpeResponse extends AuditFields {
  id: string
  description: string
  pictogramUrl: string | null
  active: boolean
}

// --- Paginated wrapper (Spring Boot Page format) ---

interface PageResponse<T> {
  content: T[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

// --- API functions ---

export async function getGhsClassifications(
  page = 0,
  size = 200
): Promise<PageResponse<GhsClassificationResponse>> {
  const response = await apiClient.get<PageResponse<GhsClassificationResponse>>(
    `/v1/reference-data/raw-materials/ghs-classifications?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsRiskCodes(
  page = 0,
  size = 50
): Promise<PageResponse<GhsRiskCodeResponse>> {
  const response = await apiClient.get<PageResponse<GhsRiskCodeResponse>>(
    `/v1/reference-data/raw-materials/ghs-risk-codes?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsSignalWords(
  page = 0,
  size = 50
): Promise<PageResponse<GhsSignalWordResponse>> {
  const response = await apiClient.get<PageResponse<GhsSignalWordResponse>>(
    `/v1/reference-data/raw-materials/ghs-signal-words?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsEuhCodes(
  page = 0,
  size = 200
): Promise<PageResponse<GhsEuhCodeResponse>> {
  const response = await apiClient.get<PageResponse<GhsEuhCodeResponse>>(
    `/v1/reference-data/raw-materials/ghs-euh-codes?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsPCodes(
  page = 0,
  size = 300
): Promise<PageResponse<GhsPCodeResponse>> {
  const response = await apiClient.get<PageResponse<GhsPCodeResponse>>(
    `/v1/reference-data/raw-materials/ghs-p-codes?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsHCodes(
  page = 0,
  size = 200
): Promise<PageResponse<GhsHCodeResponse>> {
  const response = await apiClient.get<PageResponse<GhsHCodeResponse>>(
    `/v1/reference-data/raw-materials/ghs-h-codes?page=${page}&size=${size}`
  )
  return response.data
}

export async function getGhsPpe(
  page = 0,
  size = 200
): Promise<PageResponse<GhsPpeResponse>> {
  const response = await apiClient.get<PageResponse<GhsPpeResponse>>(
    `/v1/reference-data/raw-materials/ghs-ppe?page=${page}&size=${size}`
  )
  return response.data
}
