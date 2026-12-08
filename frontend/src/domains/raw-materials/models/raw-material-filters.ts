/**
 * Raw Materials Domain - Filter Types
 *
 * This module defines filter and search criteria types for raw material queries.
 * Used by the list view and filter components.
 *
 * @see features/dashboard/components/raw-material-filters.tsx
 */

import type { RawMaterialStatus } from "./raw-material"

/**
 * Raw Material Filter Criteria
 *
 * Represents the current filter/search state for raw material list.
 * All fields are optional - undefined means "no filter applied for this field".
 *
 * This is used both:
 * 1. Client-side: To store filter UI state
 * 2. Server-side: To pass filter criteria to backend API
 *
 * Maps to API parameters:
 * - searchTerm → commercialName
 * - siteCode → siteCode
 * - supplierCode → supplierCode
 * - rawMaterialCode → rawMaterialCode
 * - status → internalStatusCode
 */
export interface RawMaterialFilterCriteria {
  /**
   * Global search term for commercial name
   * API param: commercialName
   */
  searchTerm?: string

  /**
   * Filter by site code (e.g., SITE-A, PAR, LYO)
   * API param: siteCode
   */
  siteCode?: string | null

  /**
   * Filter by supplier code (e.g., SUP-001)
   * API param: supplierCode
   */
  supplierCode?: string | null

  /**
   * Filter by raw material code (e.g., PAINT, RM-001)
   * API param: rawMaterialCode
   */
  rawMaterialCode?: string | null

  /**
   * Filter by internal status (text search)
   * API param: internalStatusCode
   * "all" means no status filter applied
   * @deprecated Use internalStatusCode for dropdown selection
   */
  status?: RawMaterialStatus | "all"

  /**
   * Filter by internal status code (dropdown selection)
   * API param: internalStatusCode
   * e.g., "ACTIVE", "PENDING", "DISCONTINUED"
   */
  internalStatusCode?: string | null
}

/**
 * @deprecated Use RawMaterialFilterCriteria instead
 * Kept for backward compatibility with existing code
 */
export interface RawMaterialFilters {
  searchTerm: string
  siteCode: string | null
  supplierCode: string | null
  rawMaterialCode: string | null
  status: RawMaterialStatus | "all"
}

/**
 * Sort field options for raw material list
 */
export type RawMaterialSortField =
  | "commercialName"
  | "siteCode"
  | "createdDate"
  | "modifiedDate"
  | "internalStatusName"

/**
 * Sort direction
 */
export type SortDirection = "asc" | "desc"

/**
 * Sort configuration for raw material list
 */
export interface RawMaterialSort {
  field: RawMaterialSortField
  direction: SortDirection
}

/**
 * Query parameters for fetching raw materials
 * Used to pass to backend API
 */
export interface RawMaterialQueryParams {
  // Pagination
  page?: number // 0-indexed page number
  size?: number // Items per page (default: 20)
  sort?: string // TanStack Table sort format: "field,asc|desc"

  // Filters
  searchTerm?: string
  siteCode?: string
  supplierCode?: string
  rawMaterialCode?: string
  status?: RawMaterialStatus

  // Grouping (client-side only)
  groupByMaterial?: boolean
}

/**
 * Pagination state
 */
export interface PaginationState {
  currentPage: number // 0-indexed
  pageSize: number
  totalPages: number
  totalElements: number
}

/**
 * Helper: Create empty filter criteria
 */
export function createEmptyFilters(): RawMaterialFilterCriteria {
  return {
    searchTerm: "",
    siteCode: null,
    supplierCode: null,
    rawMaterialCode: null,
    status: "all",
    internalStatusCode: null,
  }
}

/**
 * Helper: Check if any filters are applied
 */
export function hasActiveFilters(filters: RawMaterialFilterCriteria): boolean {
  return Boolean(
    filters.searchTerm?.trim() ||
      filters.siteCode?.trim() ||
      filters.supplierCode?.trim() ||
      filters.rawMaterialCode?.trim() ||
      (filters.status && filters.status !== "all") ||
      filters.internalStatusCode?.trim()
  )
}

/**
 * Helper: Count active filters
 */
export function countActiveFilters(filters: RawMaterialFilterCriteria): number {
  let count = 0
  if (filters.searchTerm?.trim()) count++
  if (filters.siteCode?.trim()) count++
  if (filters.supplierCode?.trim()) count++
  if (filters.rawMaterialCode?.trim()) count++
  if (filters.status && filters.status !== "all") count++
  if (filters.internalStatusCode?.trim()) count++
  return count
}

/**
 * Helper: Reset specific filter
 */
export function resetFilter(
  filters: RawMaterialFilterCriteria,
  field: keyof RawMaterialFilterCriteria
): RawMaterialFilterCriteria {
  return {
    ...filters,
    [field]: field === "status" ? "all" : null,
  }
}

/**
 * Helper: Reset all filters
 */
export function resetAllFilters(): RawMaterialFilterCriteria {
  return createEmptyFilters()
}
