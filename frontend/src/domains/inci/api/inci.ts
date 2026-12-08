/**
 * INCI API Layer
 *
 * This module handles all backend communication for INCI entries.
 * Uses axios to call backend API directly.
 */

import apiClient from "@/shared/lib/api-client"
import type { InciResponse, CreateInciRequest, UpdateInciRequest, InciSearchCriteria } from "@/domains/inci/types"
import type { PaginatedResponse } from "@/shared/types"
import type { SortingState } from "@tanstack/react-table"

// Extended search criteria with sorting for internal use
export interface InciSearchCriteriaWithSorting extends InciSearchCriteria {
    sorting?: SortingState
}

/**
 * Convert TanStack Table SortingState to backend sort parameters
 * Examples:
 *   [{ id: "name", desc: false }] → { sort: ["name,asc"] }
 *   [{ id: "name", desc: true }] → { sort: ["name,desc"] }
 *   [{ id: "name", desc: false }, { id: "createdDate", desc: true }] → { sort: ["name,asc", "createdDate,desc"] }
 */
function buildSortParams(sorting?: SortingState): Record<string, string[]> {
    if (!sorting || sorting.length === 0) {
        return {}
    }

    return {
        sort: sorting.map(sort => `${sort.id},${sort.desc ? 'desc' : 'asc'}`)
    }
}

/**
 * Search INCI entries by name only (optimized endpoint for selectors/dropdowns)
 * Uses /v1/incis/search/by-name endpoint
 *
 * @param name - INCI name to search for
 * @param page - Page number (0-indexed)
 * @param size - Number of results per page
 * @returns Paginated INCI entries matching the name
 */
export async function searchInciByName(
    name: string,
    page: number = 0,
    size: number = 20
): Promise<PaginatedResponse<InciResponse>> {
    const params: Record<string, any> = {
        name: name.trim(),
        page,
        size
    }

    const response = await apiClient.get<PaginatedResponse<InciResponse>>("/v1/incis/search/by-name", { params })
    return response.data
}

/**
 * Get INCI entries with server-side pagination
 * Uses /v1/incis/search endpoint to support filtering
 */
export async function getInciEntries(
    criteria?: InciSearchCriteria,
    page: number = 0,
    size: number = 20,
    sortField: string = "name",
    sortDirection: "asc" | "desc" = "asc"
): Promise<PaginatedResponse<InciResponse>> {
    const params: Record<string, any> = {
        page,
        size,
        sort: `${sortField},${sortDirection}`
    }

    // Add search/filter parameters if provided
    if (criteria?.searchTerm?.trim()) {
        params.text = criteria.searchTerm.trim()
        // Include text operator if provided (backend defaults to STARTS_WITH if not specified)
        if (criteria?.textOperator) {
            params.textOperator = criteria.textOperator
        }
    }
    if (criteria?.euInventorySource?.trim()) {
        params.euInventorySource = criteria.euInventorySource.trim()
    }
    if (criteria?.usInventorySource?.trim()) {
        params.usInventorySource = criteria.usInventorySource.trim()
    }
    if (criteria?.hasAnnexReference !== undefined) {
        params.hasAnnexReference = String(criteria.hasAnnexReference)
    }

    // Use search endpoint which supports all filters and pagination
    const response = await apiClient.get<PaginatedResponse<InciResponse>>("/v1/incis/search", { params })
    return response.data
}

/**
 * Get all INCI entries with optional filtering (non-paginated - for backwards compatibility)
 * Uses backend /v1/incis/search endpoint which supports all filter combinations
 */
export async function getAllInciEntries(criteria?: InciSearchCriteriaWithSorting): Promise<InciResponse[]> {
    const searchTerm = criteria?.searchTerm?.trim()
    const euSource = criteria?.euInventorySource?.trim()
    const usSource = criteria?.usInventorySource?.trim()
    const sortParams = buildSortParams(criteria?.sorting)

    // Build request parameters
    const params: Record<string, any> = { ...sortParams }

    if (searchTerm) {
        params.text = searchTerm
        // Include text operator if provided (backend defaults to STARTS_WITH if not specified)
        if (criteria?.textOperator) {
            params.textOperator = criteria.textOperator
        }
    }
    if (euSource) params.euInventorySource = euSource
    if (usSource) params.usInventorySource = usSource
    if (criteria?.hasAnnexReference !== undefined) {
        params.hasAnnexReference = String(criteria.hasAnnexReference)
    }

    // Use /v1/incis/search endpoint which handles all filter combinations
    // If no filters are provided, it returns all entries
    const response = await apiClient.get<PaginatedResponse<InciResponse>>(
        "/v1/incis/search",
        { params }
    )

    return response.data.content
}

/**
 * Get INCI entry by ID
 */
export async function getInciById(id: string): Promise<InciResponse> {
    const response = await apiClient.get<InciResponse>(`/v1/incis/${id}`)
    return response.data
}

/**
 * Create new INCI entry
 */
export async function createInci(data: CreateInciRequest): Promise<InciResponse> {
    const response = await apiClient.post<InciResponse>("/v1/incis", data)
    return response.data
}

/**
 * Update existing INCI entry
 */
export async function updateInci(id: string, data: UpdateInciRequest): Promise<InciResponse> {
    const response = await apiClient.put<InciResponse>(`/v1/incis/${id}`, data)
    return response.data
}

/**
 * Delete INCI entry
 */
export async function deleteInci(id: string): Promise<void> {
    await apiClient.delete(`/v1/incis/${id}`)
}

/**
 * INCI usage check response from backend
 */
interface InciUsageResponse {
    used: boolean
}

/**
 * Check if INCI entry is used elsewhere in the system
 * Checks if INCI is referenced by any Substance or SubstanceAlias
 *
 * @param id - INCI UUID
 * @returns true if INCI is in use, false if safe to delete
 * @throws Error if INCI not found or API call fails
 */
export async function checkInciUsage(id: string): Promise<boolean> {
    const response = await apiClient.get<InciUsageResponse>(
        `/v1/incis/${id}/usage`
    )
    return response.data.used
}

