import apiClient from "@/shared/lib/api-client"

/**
 * Response types for specification versions and rows
 *
 * `unitId`/`unitCode` are `null` unless the row's analysis definition has `hasUnit = true`.
 * `controlledValues` is empty unless `type = TEXT_CONTROLLED` (MP-594/MP-650, 4.3).
 */
export interface SpecRowResponse {
  id: string
  analysisDefinitionId: string
  analysisDefinitionName: string
  type: string
  textValue: string | null
  numericValue: number | null
  minValue: number | null
  maxValue: number | null
  referenceMethod: string | null
  method: string | null
  comment: string | null
  unitId: string | null
  unitCode: string | null
  controlledValues: string[]
}

export interface SpecVersionSummaryResponse {
  id: string
  versionNumber: number
  rowCount: number
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface SpecVersionResponse {
  id: string
  versionNumber: number
  rows: SpecRowResponse[]
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request types
 */
export interface CreateSpecVersionRequest {
  copyFromVersionId?: string
}

export interface CreateSpecRowRequest {
  analysisDefinitionId: string
  textValue: string | null
  numericValue: number | null
  minValue: number | null
  maxValue: number | null
  referenceMethod: string | null
  method: string | null
  comment: string | null
  /** Required when the definition has hasUnit=true, rejected otherwise. */
  unitId: string | null
  /** Required (at least one entry) when the definition's resultType is TEXT_CONTROLLED. */
  controlledValues: string[]
}

export interface UpdateSpecRowRequest {
  textValue?: string | null
  numericValue?: number | null
  minValue?: number | null
  maxValue?: number | null
  referenceMethod?: string | null
  method?: string | null
  comment?: string | null
  /** Omitted/null both leave the row's unit untouched — there is no way to clear an already-set unit here. */
  unitId?: string | null
  /** Add-only: values already saved on the row are never updated or removed even if omitted here. */
  controlledValues: string[]
}

/**
 * List all specification versions for a raw material
 */
export async function listVersions(
  rawMaterialId: string
): Promise<SpecVersionSummaryResponse[]> {
  const response = await apiClient.get<SpecVersionSummaryResponse[]>(
    `/v1/raw-materials/${rawMaterialId}/specification-versions`,
    { suppressToast: true }
  )
  return response.data || []
}

/**
 * Get a specific version with all its rows
 */
export async function getVersion(
  rawMaterialId: string,
  versionId: string
): Promise<SpecVersionResponse> {
  const response = await apiClient.get<SpecVersionResponse>(
    `/v1/raw-materials/${rawMaterialId}/specification-versions/${versionId}`
  )
  return response.data
}

/**
 * Create a new specification version
 */
export async function createVersion(
  rawMaterialId: string,
  request?: CreateSpecVersionRequest
): Promise<SpecVersionResponse> {
  const response = await apiClient.post<SpecVersionResponse>(
    `/v1/raw-materials/${rawMaterialId}/specification-versions`,
    request || {}
  )
  return response.data
}

/**
 * Delete a specification version
 */
export async function deleteVersion(
  rawMaterialId: string,
  versionId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/specification-versions/${versionId}`
  )
}

/**
 * Add a row to a specification version
 */
export async function addRow(
  rawMaterialId: string,
  versionId: string,
  request: CreateSpecRowRequest
): Promise<SpecRowResponse> {
  const response = await apiClient.post<SpecRowResponse>(
    `/v1/raw-materials/${rawMaterialId}/specification-versions/${versionId}/rows`,
    request
  )
  return response.data
}

/**
 * Update a specification row
 */
export async function updateRow(
  rawMaterialId: string,
  versionId: string,
  rowId: string,
  request: UpdateSpecRowRequest
): Promise<SpecRowResponse> {
  const response = await apiClient.put<SpecRowResponse>(
    `/v1/raw-materials/${rawMaterialId}/specification-versions/${versionId}/rows/${rowId}`,
    request
  )
  return response.data
}

/**
 * Delete a specification row
 */
export async function deleteRow(
  rawMaterialId: string,
  versionId: string,
  rowId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/specification-versions/${versionId}/rows/${rowId}`
  )
}
