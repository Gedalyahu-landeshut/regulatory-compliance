/**
 * Reusable Table Pagination Component
 *
 * This component provides a consistent pagination UI for all server-side paginated tables.
 * It handles:
 * - Page navigation (Previous/Next buttons)
 * - Page size selection
 * - Total row count display
 * - Loading states with skeleton loaders
 *
 * Usage:
 * ```tsx
 * <TablePagination
 *   currentPage={0}
 *   totalPages={10}
 *   pageSize={20}
 *   totalElements={200}
 *   onPreviousPage={() => setPage(page - 1)}
 *   onNextPage={() => setPage(page + 1)}
 *   onPageSizeChange={(size) => setPageSize(size)}
 *   loading={isLoading}
 * />
 * ```
 */

import * as React from "react"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Skeleton } from "@/shared/ui/skeleton"

interface TablePaginationProps {
  /** Current page number (0-indexed) */
  currentPage: number
  /** Total number of pages */
  totalPages: number
  /** Current page size */
  pageSize: number
  /** Total number of rows across all pages */
  totalElements: number
  /** Handler for previous page button */
  onPreviousPage?: () => void
  /** Handler for next page button */
  onNextPage?: () => void
  /** Handler for page size change */
  onPageSizeChange?: (size: number) => void
  /** Loading state - shows skeleton loaders */
  loading?: boolean
  /** Available page size options */
  pageSizeOptions?: number[]
}

export function TablePagination({
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onPreviousPage,
  onNextPage,
  onPageSizeChange,
  loading = false,
  pageSizeOptions = [50, 100],
}: TablePaginationProps) {
  return (
    <div className="flex shrink-0 items-center justify-between border-t bg-white px-4 py-4">
      {loading ? (
        <>
          <Skeleton className="h-4 w-32" />
          <div className="flex items-center space-x-2">
            <Skeleton className="h-8 w-32" />
            <Skeleton className="h-8 w-20" />
            <Skeleton className="h-8 w-20" />
          </div>
        </>
      ) : (
        <>
          <div className="flex items-center gap-4">
            <div className="flex items-center gap-2">
              <span className="text-sm text-muted-foreground">Rows per page:</span>
              <Select
                value={pageSize?.toString() || "50"}
                onValueChange={(value) => onPageSizeChange?.(Number(value))}
              >
                <SelectTrigger className="h-8 w-[80px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {pageSizeOptions.map((size) => (
                    <SelectItem key={size} value={size.toString()}>
                      {size}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <div className="flex items-center space-x-2">
            <Button
              variant="outline"
              size="sm"
              onClick={onPreviousPage}
              disabled={currentPage === 0 || !totalPages}
            >
              Previous
            </Button>
            <span className="text-sm text-muted-foreground">
              Page {(currentPage ?? 0) + 1} of {totalPages || 1}
            </span>
            <Button
              variant="outline"
              size="sm"
              onClick={onNextPage}
              disabled={!totalPages || currentPage >= totalPages - 1}
            >
              Next
            </Button>
          </div>
        </>
      )}
    </div>
  )
}
