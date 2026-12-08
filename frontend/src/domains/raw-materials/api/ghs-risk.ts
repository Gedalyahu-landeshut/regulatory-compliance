import apiClient from "@/shared/lib/api-client"
import type {
  GhsClassificationResponse,
  GhsRiskCodeResponse,
  GhsSignalWordResponse,
  GhsEuhCodeResponse,
  GhsPCodeResponse,
  GhsHCodeResponse,
  GhsPpeResponse,
} from "./ghs-reference-data"

// --- Risk Data Types ---

export interface GHSRiskDataResponse {
  rawMaterialId: string
  signalWord: GhsSignalWordResponse | null
  comment: string | null
  classifications: GhsClassificationResponse[]
  riskCodes: GhsRiskCodeResponse[]
  euhCodes: GhsEuhCodeResponse[]
  pCodes: GhsPCodeResponse[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreateGHSRiskDataRequest {
  signalWordId?: string | null
  comment?: string | null
  classificationIds: string[]
  riskCodeIds: string[]
  euhCodeIds: string[]
  pCodeIds: string[]
}

export interface UpdateGHSRiskDataRequest {
  signalWordId?: string | null
  comment?: string | null
  classificationIds?: string[]
  riskCodeIds?: string[]
  euhCodeIds?: string[]
  pCodeIds?: string[]
}

// --- Labeling Data Types ---

export interface GHSLabelingDataResponse {
  rawMaterialId: string
  hCodes: GhsHCodeResponse[]
  ppe: GhsPpeResponse[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreateGHSLabelingDataRequest {
  hCodeIds: string[]
  ppeIds: string[]
}

export interface UpdateGHSLabelingDataRequest {
  hCodeIds?: string[]
  ppeIds?: string[]
}

// --- Risk Data API ---

export async function getGHSRiskData(
  rawMaterialId: string
): Promise<GHSRiskDataResponse> {
  const response = await apiClient.get<GHSRiskDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-risk`,
    { suppressToast: true }
  )
  return response.data
}

export async function createGHSRiskData(
  rawMaterialId: string,
  data: CreateGHSRiskDataRequest
): Promise<GHSRiskDataResponse> {
  const response = await apiClient.post<GHSRiskDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-risk`,
    data
  )
  return response.data
}

export async function updateGHSRiskData(
  rawMaterialId: string,
  data: UpdateGHSRiskDataRequest
): Promise<GHSRiskDataResponse> {
  const response = await apiClient.put<GHSRiskDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-risk`,
    data
  )
  return response.data
}

export async function deleteGHSRiskData(rawMaterialId: string): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/ghs-risk`)
}

// --- Labeling Data API ---

export async function getGHSLabelingData(
  rawMaterialId: string
): Promise<GHSLabelingDataResponse> {
  const response = await apiClient.get<GHSLabelingDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-labeling`,
    { suppressToast: true }
  )
  return response.data
}

export async function createGHSLabelingData(
  rawMaterialId: string,
  data: CreateGHSLabelingDataRequest
): Promise<GHSLabelingDataResponse> {
  const response = await apiClient.post<GHSLabelingDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-labeling`,
    data
  )
  return response.data
}

export async function updateGHSLabelingData(
  rawMaterialId: string,
  data: UpdateGHSLabelingDataRequest
): Promise<GHSLabelingDataResponse> {
  const response = await apiClient.put<GHSLabelingDataResponse>(
    `/v1/raw-materials/${rawMaterialId}/ghs-labeling`,
    data
  )
  return response.data
}

export async function deleteGHSLabelingData(
  rawMaterialId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/ghs-labeling`)
}
