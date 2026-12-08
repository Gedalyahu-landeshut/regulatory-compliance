/**
 * Formulation Domain Types
 *
 * Type definitions for the Formulation domain.
 * These types match the backend API responses and requests.
 */

/**
 * Formulation response from backend
 */
export interface FormulationResponse {
  id: string
  name: string
  description?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request payload for creating a new Formulation
 */
export interface CreateFormulationRequest {
  name: string
  description?: string
}

/**
 * Request payload for updating an existing Formulation
 * All fields are optional for partial updates
 */
export interface UpdateFormulationRequest {
  name?: string | null
  description?: string | null
}

/**
 * Search criteria for filtering Formulation entries
 */
export interface FormulationSearchCriteria {
  searchTerm?: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
}
