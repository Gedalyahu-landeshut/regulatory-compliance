import apiClient from "@/shared/lib/api-client"
import { PaginatedResponse } from "@/shared/types"
import { EntityConfig, ReferenceDataItem, ReferenceDataSearchCriteria } from "../types"

/**
 * A mock-first entity's CRUD surface, matching the four data-access functions below. Keeping
 * this behind a per-entity registry keeps the generic api entity-agnostic: adding another
 * `mock: true` entity means registering its own mock here, not sharing this one's store.
 */
interface MockReferenceDataApi {
  list: (
    criteria: ReferenceDataSearchCriteria
  ) => Promise<PaginatedResponse<ReferenceDataItem>>
  create: (payload: Partial<ReferenceDataItem>) => Promise<ReferenceDataItem>
  update: (
    id: string,
    payload: Partial<ReferenceDataItem>
  ) => Promise<ReferenceDataItem>
  remove: (id: string) => Promise<void>
}

/** Registry of mock apis, keyed by `EntityConfig.slug`. Empty now that batch-statuses (MP-647)
 *  has been flipped to the real backend — add an entry here for the next mock-first entity. */
const MOCK_APIS: Record<string, MockReferenceDataApi> = {}

/**
 * Resolve the mock api for a `mock: true` entity, or throw if none is registered — so a new
 * mock entity that forgets to register fails loudly instead of silently reading/writing
 * another entity's store.
 */
function resolveMockApi(config: EntityConfig): MockReferenceDataApi {
  const mockApi = MOCK_APIS[config.slug]
  if (!mockApi) {
    throw new Error(
      `Entity "${config.slug}" is marked mock:true but has no registered mock api in MOCK_APIS`
    )
  }
  return mockApi
}

/**
 * Fetch a paginated list of reference data items for a given entity
 */
export async function fetchReferenceDataList(
  config: EntityConfig,
  criteria: ReferenceDataSearchCriteria
): Promise<PaginatedResponse<ReferenceDataItem>> {
  // Mock-first entities (data the backend cannot serve yet) read from a local store.
  if (config.mock) {
    return resolveMockApi(config).list(criteria)
  }

  const params: Record<string, unknown> = {
    page: criteria.page ?? 0,
    size: criteria.size ?? 20,
  }

  if (criteria.search) {
    params.search = criteria.search
  }

  try {
    const response = await apiClient.get<
      PaginatedResponse<ReferenceDataItem> | ReferenceDataItem[]
    >(config.apiPath, { params })

    // Handle endpoints that return a plain array instead of PaginatedResponse
    if (Array.isArray(response.data)) {
      return {
        content: response.data,
        page: {
          size: response.data.length,
          number: 0,
          totalElements: response.data.length,
          totalPages: 1,
        },
      }
    }

    return response.data
  } catch (error) {
    console.error(`Failed to fetch ${config.label}`, error)
    throw error
  }
}

/**
 * Create a new reference data item
 */
export async function createReferenceDataItem(
  config: EntityConfig,
  payload: Partial<ReferenceDataItem>
): Promise<ReferenceDataItem> {
  if (config.mock) {
    return resolveMockApi(config).create(payload)
  }

  try {
    const response = await apiClient.post<ReferenceDataItem>(
      config.apiPath,
      payload
    )
    return response.data
  } catch (error) {
    console.error(`Failed to create ${config.label}`, error)
    throw error
  }
}

/**
 * Update an existing reference data item
 */
export async function updateReferenceDataItem(
  config: EntityConfig,
  id: string,
  payload: Partial<ReferenceDataItem>
): Promise<ReferenceDataItem> {
  if (config.mock) {
    return resolveMockApi(config).update(id, payload)
  }

  try {
    const response = await apiClient.put<ReferenceDataItem>(
      `${config.apiPath}/${id}`,
      payload
    )
    return response.data
  } catch (error) {
    console.error(`Failed to update ${config.label}`, error)
    throw error
  }
}

/**
 * Delete a reference data item
 */
export async function deleteReferenceDataItem(
  config: EntityConfig,
  id: string
): Promise<void> {
  if (config.mock) {
    return resolveMockApi(config).remove(id)
  }

  try {
    await apiClient.delete(`${config.apiPath}/${id}`)
  } catch (error) {
    console.error(`Failed to delete ${config.label}`, error)
    throw error
  }
}
