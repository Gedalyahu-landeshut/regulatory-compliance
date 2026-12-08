/**
 * INCI Domain Types
 *
 * Type definitions for INCI (International Nomenclature of Cosmetic Ingredients) domain.
 * These types match the backend API responses and requests.
 */

/**
 * INCI entry response from backend
 * Represents a single INCI nomenclature entry
 */
export interface InciResponse {
  id: string
  name: string
  annexReference?: string
  usMonograph?: string
  euInventorySource: string
  usInventorySource: string
  comment?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request payload for creating a new INCI entry
 */
export interface CreateInciRequest {
  name: string
  annexReference?: string
  usMonograph?: string
  euInventorySource?: string
  usInventorySource?: string
  comment?: string
  synonyms?: string[]
}

/**
 * Request payload for updating an existing INCI entry
 * All fields are optional for partial updates
 */
export interface UpdateInciRequest {
  name?: string | null
  annexReference?: string | null
  usMonograph?: string | null
  euInventorySource?: string | null
  usInventorySource?: string | null
  comment?: string | null
}

/**
 * Search criteria for filtering INCI entries
 */
export interface InciSearchCriteria {
  searchTerm?: string // Search query for name, comment, etc.
  textOperator?: "STARTS_WITH" | "CONTAINS" // Text search operator mode
  euInventorySource?: string // Filter by EU inventory source
  usInventorySource?: string // Filter by US inventory source
  hasAnnexReference?: boolean // Filter by presence of annex reference
}
