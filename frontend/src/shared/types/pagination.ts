/**
 * Shared pagination types for server-side paginated lists
 *
 * This file re-exports pagination types from the main types file for convenience.
 * The actual definitions are in index.ts to match Spring Boot Page response structure.
 */

// Re-export pagination types from index.ts
export type { PageInfo, PaginatedResponse } from "./index"

/**
 * Pagination parameters for API requests
 */
export interface PaginationParams {
  /** Page number (0-indexed) */
  page: number
  /** Number of items per page */
  size: number
  /** Optional sorting configuration */
  sort?: SortParams
}

/**
 * Sort parameters for API requests
 */
export interface SortParams {
  /** Field name to sort by */
  field: string
  /** Sort direction */
  direction: "asc" | "desc"
}

/**
 * Client-side pagination state
 * Used by custom hooks and components to manage pagination
 */
export interface PaginationState {
  /** Current page number (0-indexed) */
  currentPage: number
  /** Number of items per page */
  pageSize: number
  /** Total number of pages */
  totalPages: number
  /** Total number of items across all pages */
  totalElements: number
}

/**
 * Pagination controls/handlers
 * Returned by custom hooks for component use
 */
export interface PaginationControls {
  /** Navigate to the next page */
  nextPage: () => void
  /** Navigate to the previous page */
  previousPage: () => void
  /** Change the number of items per page */
  setPageSize: (size: number) => void
  /** Jump to a specific page (0-indexed) */
  goToPage: (page: number) => void
}
