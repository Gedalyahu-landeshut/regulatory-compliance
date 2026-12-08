import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types & Interfaces
// ============================================================================

/**
 * Currency reference data response
 * ISO 4217 currency codes with text primary key
 */
export interface CurrencyResponse {
  code: string // ISO 4217 code (e.g., "EUR", "USD")
  name: string // Display name (e.g., "Euro", "US Dollar")
  active: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// API Functions
// ============================================================================

/**
 * Fetches all currencies for dropdown population
 *
 * @returns Array of currencies ordered by code
 */
export async function getCurrencies(): Promise<CurrencyResponse[]> {
  const response = await apiClient.get<CurrencyResponse[]>(
    "/v1/reference-data/raw-materials/currencies"
  )
  return response.data
}
