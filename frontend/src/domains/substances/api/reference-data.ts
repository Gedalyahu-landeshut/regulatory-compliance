/**
 * Reference Data API Functions
 *
 * Handles API calls for reference data (lookup lists)
 * Uses axios apiClient to call backend API directly (via /v1 endpoints)
 *
 * Backend Implementation:
 * - GET /v1/reference-data/shared/countries - List of countries
 * - GET /v1/reference-data/substances/applications-and-uses - List of applications and uses
 */

import apiClient from "@/shared/lib/api-client"

export interface ReferenceDataOption {
  id?: string
  code?: string
  value?: string
  name?: string
  label?: string
  active?: boolean
}

/**
 * Country response from backend
 */
export interface CountryResponse {
  code: string
  name: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface RestrictionsReferenceData {
  countries: ReferenceDataOption[]
  restrictionTypes: ReferenceDataOption[]
  applicationsAndUses: ApplicationAndUseOption[]
}

/**
 * Application and use option with UUID
 */
export interface ApplicationAndUseOption extends ReferenceDataOption {
  id: string  // UUID of the application
}

/**
 * Formats a restriction type enum value to a human-readable label.
 * Converts SCREAMING_SNAKE_CASE to Title Case.
 *
 * @param type - The restriction type enum value (e.g., "IN_PROGRESS")
 * @returns The formatted label (e.g., "In Progress")
 */
function formatRestrictionTypeLabel(type: string): string {
  return type
    .split("_")
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1).toLowerCase())
    .join(" ")
}

/**
 * Get all reference data for restrictions
 * Includes: countries, restriction types (enum values)
 * Fetches from backend API endpoints
 *
 * Backend Endpoints:
 * - GET /v1/reference-data/shared/countries - Get list of countries
 * - GET /v1/reference-data/substances/restriction-types - Get restriction type enum values
 *
 * @returns Reference data containing countries and restriction types
 */
export async function getRestrictionsReferenceData(): Promise<RestrictionsReferenceData> {
  // Fetch countries and restriction types from backend in parallel
  const [countriesRes, restrictionTypesRes, applicationsRes] = await Promise.all([
    apiClient.get("/v1/reference-data/shared/countries"),
    apiClient.get("/v1/reference-data/substances/restriction-types"),
    apiClient.get("/v1/reference-data/substances/applications-and-uses"),
  ])

  // Convert restriction types to ReferenceDataOption format
  const restrictionTypesList = restrictionTypesRes.data as string[]
  const restrictionTypes: ReferenceDataOption[] = restrictionTypesList.map((type) => ({
    code: type,
    value: type,
    name: formatRestrictionTypeLabel(type),
    label: formatRestrictionTypeLabel(type),
  }))
  const applicationsList = (applicationsRes.data.content || applicationsRes.data) as Array<{ id: string; name: string; active?: boolean }>
  const applicationsAndUses: ApplicationAndUseOption[] = applicationsList.map((app) => ({
    id: app.id,
    code: app.id,
    value: app.id,
    name: app.name,
    label: app.name,
    active: app.active,
  }))

  // Convert countries to ReferenceDataOption format
  const countriesList = (countriesRes.data.content || countriesRes.data) as CountryResponse[]
  const countryOptions: ReferenceDataOption[] = countriesList.map((country) => ({
    code: country.code,
    value: country.code,
    name: country.name,
    label: `${country.name} (${country.code})`,
  }))

  return {
    countries: countryOptions,
    restrictionTypes,
    applicationsAndUses,
  }
}

/**
 * Get all countries (used for bulk operations)
 * Fetches from /v1/reference-data/shared/countries
 *
 * @param search - Optional search term to filter countries
 * @returns List of countries
 */
export async function getAllCountries(search?: string): Promise<CountryResponse[]> {
  const params = search ? { search } : {}
  const response = await apiClient.get("/v1/reference-data/shared/countries", { params })

  return response.data.content || response.data
}

/**
 * Get all substance classes
 * Fetches from /v1/reference-data/substance/class
 *
 * @returns List of substance classes
 */
export async function getSubstanceClasses(): Promise<Array<{ id: string; name: string; active?: boolean }>> {
  const response = await apiClient.get("/v1/reference-data/substance/class", {
    params: { page: 0, size: 1000 }, // Fetch all available classes
  })

  const content = response.data.content || response.data
  return (content as Array<{ id: string; name: string; active?: boolean }>).map((item) => ({
    id: item.id,
    name: item.name,
    active: item.active,
  }))
}
