import apiClient from "@/shared/lib/api-client"

// ============================================================================
// Types
// ============================================================================

export interface PropertyDefinition {
  id: string
  name: string
  active?: boolean
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

export interface CreatePropertyDefinitionRequest {
  name: string
}

export interface UpdatePropertyDefinitionRequest {
  name: string
}

export interface SpringPageResponse<T> {
  content: T[]
  page: {
    size: number
    number: number
    totalElements: number
    totalPages: number
  }
}

// ============================================================================
// Property Definition API Functions
// ============================================================================

/**
 * Fetches all property definitions with pagination
 * Used to populate the dropdown list for raw material properties
 *
 * @param page - Page number (0-indexed, default: 0)
 * @param size - Page size (default: 100 to get all definitions)
 * @param sort - Sort parameter (default: "name,asc")
 * @returns Array of property definitions
 */
export async function getPropertyDefinitions(
  page: number = 0,
  size: number = 100,
  sort: string = "name,asc"
): Promise<PropertyDefinition[]> {
  const response = await apiClient.get<SpringPageResponse<PropertyDefinition>>(
    "/v1/reference-data/raw-materials/property-definitions",
    {
      params: { page, size, sort },
    }
  )
  return response.data.content
}

/**
 * Fetches a single property definition by ID
 * @param id - The property definition ID
 * @returns The property definition
 */
export async function getPropertyDefinitionById(id: string): Promise<PropertyDefinition> {
  const response = await apiClient.get<PropertyDefinition>(
    `/v1/reference-data/raw-materials/property-definitions/${id}`
  )
  return response.data
}

/**
 * Creates a new property definition
 * @param data - The property definition data (name)
 * @returns The created property definition
 */
export async function createPropertyDefinition(
  data: CreatePropertyDefinitionRequest
): Promise<PropertyDefinition> {
  const response = await apiClient.post<PropertyDefinition>(
    "/v1/reference-data/raw-materials/property-definitions",
    data
  )
  return response.data
}

/**
 * Updates an existing property definition
 * @param id - The property definition ID
 * @param data - The data to update
 * @returns The updated property definition
 */
export async function updatePropertyDefinition(
  id: string,
  data: UpdatePropertyDefinitionRequest
): Promise<PropertyDefinition> {
  const response = await apiClient.put<PropertyDefinition>(
    `/v1/reference-data/raw-materials/property-definitions/${id}`,
    data
  )
  return response.data
}

/**
 * Deletes a property definition by ID
 * @param id - The property definition ID
 * @returns void
 */
export async function deletePropertyDefinition(id: string): Promise<void> {
  await apiClient.delete(`/v1/reference-data/raw-materials/property-definitions/${id}`)
}

// ============================================================================
// Raw Material Properties API Functions
// ============================================================================

export interface RawMaterialProperties {
  id?: string
  rawMaterialId: string
  propertyDefinitionIds: string[] // Array of selected property definition IDs
  createdDate?: string
  modifiedDate?: string
  createdBy?: string
  modifiedBy?: string
}

/**
 * Fetches the properties assigned to a raw material
 * @param rawMaterialId - The raw material ID
 * @returns The raw material properties with selected property definitions
 */
export async function getRawMaterialProperties(
  rawMaterialId: string
): Promise<RawMaterialProperties> {
  const response = await apiClient.get<RawMaterialProperties>(
    `/v1/raw-materials/${rawMaterialId}/properties`,
    {
      suppressToast: true, // Don't show toast for 404 - properties may not exist yet
    }
  )
  return response.data
}

export interface CreateRawMaterialPropertyRequest {
  rawMaterialId: string
  propertyDefinitionId: string
}

export interface RawMaterialPropertyResponse {
  rawMaterialId: string
  propertyDefinitionId: string
  createdDate?: string
  createdBy?: string
}

/**
 * Adds a single property to a raw material
 * @param rawMaterialId - The raw material ID
 * @param propertyDefinitionId - The property definition ID to add
 * @returns The created property assignment
 */
export async function addRawMaterialProperty(
  rawMaterialId: string,
  propertyDefinitionId: string
): Promise<RawMaterialPropertyResponse> {
  const response = await apiClient.post<RawMaterialPropertyResponse>(
    `/v1/raw-materials/${rawMaterialId}/properties`,
    { rawMaterialId, propertyDefinitionId }
  )
  return response.data
}

/**
 * Removes a single property from a raw material
 * @param rawMaterialId - The raw material ID
 * @param propertyDefinitionId - The property definition ID to remove
 * @returns void
 */
export async function removeRawMaterialProperty(
  rawMaterialId: string,
  propertyDefinitionId: string
): Promise<void> {
  await apiClient.delete(
    `/v1/raw-materials/${rawMaterialId}/properties/${propertyDefinitionId}`
  )
}
