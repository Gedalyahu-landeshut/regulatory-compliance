import apiClient from "@/shared/lib/api-client"
import type { RawMaterialCountryOrigin, Country } from "@/shared/types"

// ============================================================================
// Country Reference Data API
// ============================================================================

/**
 * Get all countries
 */
export async function getCountries(): Promise<Country[]> {
  const response = await apiClient.get<Country[]>("/v1/reference-data/shared/countries")
  return response.data
}

// ============================================================================
// Raw Material Country Origin API
// ============================================================================

export interface CreateRawMaterialCountryOriginRequest {
  countryCode: string
  percentage: number | null
  displayOrder: number
}

export interface UpdateRawMaterialCountryOriginRequest {
  countryCode?: string
  percentage?: number | null
  displayOrder?: number
}

/**
 * Get all country origins for a raw material
 */
export async function getRawMaterialCountryOrigins(
  rawMaterialId: string
): Promise<RawMaterialCountryOrigin[]> {
  const response = await apiClient.get<RawMaterialCountryOrigin[]>(
    `/v1/raw-materials/${rawMaterialId}/country-origins`
  )
  return response.data
}

/**
 * Get country origin by ID
 */
export async function getRawMaterialCountryOriginById(
  rawMaterialId: string,
  countryOriginId: string
): Promise<RawMaterialCountryOrigin | null> {
  try {
    const response = await apiClient.get<RawMaterialCountryOrigin>(
      `/v1/raw-materials/${rawMaterialId}/country-origins/${countryOriginId}`
    )
    return response.data
  } catch (error: any) {
    if (error?.response?.status === 404) return null
    throw error
  }
}

/**
 * Create a new country origin entry for a raw material
 */
export async function createRawMaterialCountryOrigin(
  rawMaterialId: string,
  data: CreateRawMaterialCountryOriginRequest
): Promise<RawMaterialCountryOrigin> {
  const response = await apiClient.post<RawMaterialCountryOrigin>(
    `/v1/raw-materials/${rawMaterialId}/country-origins`,
    data
  )
  return response.data
}

/**
 * Update country origin entry
 */
export async function updateRawMaterialCountryOrigin(
  rawMaterialId: string,
  countryOriginId: string,
  data: UpdateRawMaterialCountryOriginRequest
): Promise<RawMaterialCountryOrigin> {
  const response = await apiClient.put<RawMaterialCountryOrigin>(
    `/v1/raw-materials/${rawMaterialId}/country-origins/${countryOriginId}`,
    data
  )
  return response.data
}

/**
 * Delete country origin entry
 */
export async function deleteRawMaterialCountryOrigin(
  rawMaterialId: string,
  countryOriginId: string
): Promise<void> {
  await apiClient.delete(`/v1/raw-materials/${rawMaterialId}/country-origins/${countryOriginId}`)
}
