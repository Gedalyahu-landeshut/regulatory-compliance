/**
 * Domain Scaffold Generator
 *
 * Interactive CLI that generates all boilerplate files for a new domain
 * following the established patterns (based on the INCI domain).
 *
 * Usage:
 *   npm run scaffold            # Interactive mode (recommended)
 *   npm run scaffold -- --yes   # Skip confirmation prompt
 */

const fs = require("fs")
const path = require("path")
const readline = require("readline")

// ─── Interactive Prompts ────────────────────────────────────────────────────

/**
 * Creates a prompt interface that works correctly with both
 * interactive TTY input and piped stdin (e.g. printf "a\nb" | node script.js).
 *
 * readline.question() loses buffered lines from pipes because lines arrive
 * before the next question() is registered. This implementation buffers
 * all incoming lines and serves them to questions in order.
 */
function createPromptInterface() {
  const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout,
    terminal: process.stdin.isTTY || false,
  })

  const lineBuffer = []
  let pendingResolve = null
  let closed = false

  rl.on("line", (line) => {
    if (pendingResolve) {
      const resolve = pendingResolve
      pendingResolve = null
      resolve(line.trim())
    } else {
      lineBuffer.push(line.trim())
    }
  })

  rl.on("close", () => {
    closed = true
    if (pendingResolve) {
      pendingResolve("")
      pendingResolve = null
    }
  })

  return {
    ask(question) {
      process.stdout.write(question)
      if (lineBuffer.length > 0) {
        const line = lineBuffer.shift()
        // Echo the answer for non-TTY so the output makes sense
        if (!process.stdin.isTTY) process.stdout.write(line + "\n")
        return Promise.resolve(line)
      }
      if (closed) {
        return Promise.resolve("")
      }
      return new Promise((resolve) => {
        pendingResolve = resolve
      })
    },
    close() {
      rl.close()
    },
  }
}

// ─── Naming Conversions ─────────────────────────────────────────────────────

function toPascalCase(kebab) {
  return kebab
    .split("-")
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join("")
}

function toCamelCase(kebab) {
  const pascal = toPascalCase(kebab)
  return pascal.charAt(0).toLowerCase() + pascal.slice(1)
}

function toScreamingSnake(kebab) {
  return kebab.replace(/-/g, "_").toUpperCase()
}

function toLabel(kebab) {
  return kebab
    .split("-")
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(" ")
}

function camelToKebab(str) {
  return str
    .replace(/([A-Z])/g, (m) => `-${m.toLowerCase()}`)
    .replace(/^-/, "")
}

function arrayNameToDomainKebab(arrayName) {
  const base = arrayName.replace(/NavItems$/, "").replace(/Items$/, "")
  return camelToKebab(base)
}

// ─── Templates ──────────────────────────────────────────────────────────────

function typesTemplate({ Pascal, label }) {
  return `/**
 * ${label} Domain Types
 *
 * Type definitions for the ${label} domain.
 * These types match the backend API responses and requests.
 */

/**
 * ${label} response from backend
 */
export interface ${Pascal}Response {
  id: string
  name: string
  description?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * Request payload for creating a new ${label}
 */
export interface Create${Pascal}Request {
  name: string
  description?: string
}

/**
 * Request payload for updating an existing ${label}
 * All fields are optional for partial updates
 */
export interface Update${Pascal}Request {
  name?: string | null
  description?: string | null
}

/**
 * Search criteria for filtering ${label} entries
 */
export interface ${Pascal}SearchCriteria {
  searchTerm?: string
  textOperator?: "STARTS_WITH" | "CONTAINS"
}
`
}

function apiTemplate({ Pascal, camel, kebab, plural, label, importPath }) {
  return `/**
 * ${label} API Layer
 *
 * This module handles all backend communication for ${label} entries.
 * Uses axios to call backend API directly.
 */

import apiClient from "@/shared/lib/api-client"
import type {
  ${Pascal}Response,
  Create${Pascal}Request,
  Update${Pascal}Request,
  ${Pascal}SearchCriteria,
} from "${importPath}/types"
import type { PaginatedResponse } from "@/shared/types"

/**
 * Get ${label} entries with server-side pagination
 */
export async function get${Pascal}Entries(
  criteria?: ${Pascal}SearchCriteria,
  page: number = 0,
  size: number = 20,
  sortField: string = "name",
  sortDirection: "asc" | "desc" = "asc"
): Promise<PaginatedResponse<${Pascal}Response>> {
  const params: Record<string, string | number> = {
    page,
    size,
    sort: \`\${sortField},\${sortDirection}\`,
  }

  if (criteria?.searchTerm?.trim()) {
    params.text = criteria.searchTerm.trim()
    if (criteria?.textOperator) {
      params.textOperator = criteria.textOperator
    }
  }

  const response = await apiClient.get<PaginatedResponse<${Pascal}Response>>(
    "/v1/${plural}/search",
    { params }
  )
  return response.data
}

/**
 * Get ${label} entry by ID
 */
export async function get${Pascal}ById(id: string): Promise<${Pascal}Response> {
  const response = await apiClient.get<${Pascal}Response>(\`/v1/${plural}/\${id}\`)
  return response.data
}

/**
 * Create new ${label} entry
 */
export async function create${Pascal}(data: Create${Pascal}Request): Promise<${Pascal}Response> {
  const response = await apiClient.post<${Pascal}Response>("/v1/${plural}", data)
  return response.data
}

/**
 * Update existing ${label} entry
 */
export async function update${Pascal}(
  id: string,
  data: Update${Pascal}Request
): Promise<${Pascal}Response> {
  const response = await apiClient.put<${Pascal}Response>(\`/v1/${plural}/\${id}\`, data)
  return response.data
}

/**
 * Delete ${label} entry
 */
export async function delete${Pascal}(id: string): Promise<void> {
  await apiClient.delete(\`/v1/${plural}/\${id}\`)
}
`
}

function hookTemplate({ Pascal, camel, kebab, label, importPath }) {
  return `/**
 * Custom hook for managing ${label} list with server-side pagination
 *
 * Handles data fetching, state management, pagination, and CRUD operations.
 */

"use client"

import { useState, useEffect, useCallback } from "react"
import * as React from "react"
import { toast } from "sonner"
import {
  get${Pascal}Entries,
  create${Pascal},
  update${Pascal},
  delete${Pascal},
} from "../api/${kebab}"
import type {
  ${Pascal}Response,
  ${Pascal}SearchCriteria,
  Create${Pascal}Request,
  Update${Pascal}Request,
} from "${importPath}/types"

interface Use${Pascal}ListReturn {
  entries: ${Pascal}Response[]
  loading: boolean
  error: Error | null
  currentPage: number
  pageSize: number
  totalPages: number
  totalElements: number
  nextPage: () => void
  previousPage: () => void
  setPageSize: (size: number) => void
  setSort: (field: string, direction: "asc" | "desc") => void
  refetch: () => Promise<void>
  createEntry: (data: Create${Pascal}Request) => Promise<${Pascal}Response>
  updateEntry: (id: string, data: Update${Pascal}Request) => Promise<${Pascal}Response>
  deleteEntry: (id: string) => Promise<void>
}

interface Use${Pascal}ListOptions {
  criteria?: ${Pascal}SearchCriteria
  initialPage?: number
  initialPageSize?: number
}

export function use${Pascal}List({
  criteria,
  initialPage = 0,
  initialPageSize = 20,
}: Use${Pascal}ListOptions = {}): Use${Pascal}ListReturn {
  const [entries, setEntries] = useState<${Pascal}Response[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const [currentPage, setCurrentPage] = useState(initialPage)
  const [pageSize, setPageSizeState] = useState(initialPageSize)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)
  const [currentSortField, setCurrentSortField] = useState("name")
  const [currentSortDirection, setCurrentSortDirection] = useState<"asc" | "desc">("asc")

  const criteriaKey = React.useMemo(
    () =>
      JSON.stringify({
        searchTerm: criteria?.searchTerm,
        textOperator: criteria?.textOperator,
      }),
    [criteria?.searchTerm, criteria?.textOperator]
  )

  const fetchEntries = useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const criteriaObj: ${Pascal}SearchCriteria = JSON.parse(criteriaKey || "{}")

      const response = await get${Pascal}Entries(
        criteriaObj,
        currentPage,
        pageSize,
        currentSortField,
        currentSortDirection
      )

      setEntries(response.content)
      setTotalPages(response.page.totalPages)
      setTotalElements(response.page.totalElements)
    } catch (err) {
      const error =
        err instanceof Error ? err : new Error("Failed to fetch ${label} entries")
      setError(error)
      setEntries([])
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [criteriaKey, currentPage, pageSize, currentSortField, currentSortDirection])

  useEffect(() => {
    fetchEntries()
  }, [fetchEntries])

  const nextPage = useCallback(() => {
    if (currentPage < totalPages - 1) {
      setCurrentPage((prev) => prev + 1)
    }
  }, [currentPage, totalPages])

  const previousPage = useCallback(() => {
    if (currentPage > 0) {
      setCurrentPage((prev) => prev - 1)
    }
  }, [currentPage])

  const setPageSize = useCallback((size: number) => {
    setPageSizeState(size)
    setCurrentPage(0)
  }, [])

  const setSort = useCallback((field: string, direction: "asc" | "desc") => {
    setCurrentSortField(field)
    setCurrentSortDirection(direction)
  }, [])

  const createEntry = useCallback(
    async (data: Create${Pascal}Request): Promise<${Pascal}Response> => {
      try {
        const newEntry = await create${Pascal}(data)
        toast.success("${label} created successfully")
        await fetchEntries()
        return newEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to create ${label}")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const updateEntry = useCallback(
    async (id: string, data: Update${Pascal}Request): Promise<${Pascal}Response> => {
      try {
        const updatedEntry = await update${Pascal}(id, data)
        toast.success("${label} updated successfully")
        await fetchEntries()
        return updatedEntry
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to update ${label}")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await delete${Pascal}(id)
        toast.success("${label} deleted successfully")
        await fetchEntries()
      } catch (err) {
        const error =
          err instanceof Error ? err : new Error("Failed to delete ${label}")
        toast.error(error.message)
        throw error
      }
    },
    [fetchEntries]
  )

  return {
    entries,
    loading,
    error,
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    nextPage,
    previousPage,
    setPageSize,
    setSort,
    refetch: fetchEntries,
    createEntry,
    updateEntry,
    deleteEntry,
  }
}
`
}

function columnsTemplate({ Pascal, kebab, label, importPath }) {
  return `"use client"

import * as React from "react"
import { ColumnDef } from "@tanstack/react-table"
import type { ${Pascal}Response } from "${importPath}/types"
import {
  buildSortableHeader,
  createActionsColumn,
  createAuditColumn,
} from "@/shared/lib/table-utils"
import { TruncatedCell } from "@/shared/components/truncated-cell"
import { Check } from "lucide-react"

interface Create${Pascal}ColumnsProps {
  mode: "dashboard" | "selection"
  searchTerm?: string
  selected${Pascal}?: string
  onEdit?: (entry: ${Pascal}Response) => void
  onDelete?: (entry: ${Pascal}Response) => void
}

/**
 * Column factory for ${label} tables
 *
 * Creates column definitions that adapt based on mode:
 * - Dashboard mode: Includes actions and audit columns
 * - Selection mode: Includes selection indicator, excludes actions/audit
 */
export function create${Pascal}Columns({
  mode,
  searchTerm = "",
  selected${Pascal},
  onEdit,
  onDelete,
}: Create${Pascal}ColumnsProps): ColumnDef<${Pascal}Response>[] {
  const columns: ColumnDef<${Pascal}Response>[] = []

  // Selection indicator column (selection mode only)
  if (mode === "selection") {
    columns.push({
      id: "selected",
      header: "",
      size: 40,
      enableHiding: false,
      cell: ({ row }) => {
        const isSelected = row.getValue("name") === selected${Pascal}
        return (
          <div className="flex items-center justify-center">
            {isSelected && <Check className="h-4 w-4 text-blue-600" />}
          </div>
        )
      },
    })
  }

  // Name column (always visible)
  columns.push({
    accessorKey: "name",
    header: buildSortableHeader("Name"),
    size: Number.MAX_SAFE_INTEGER,
    enableHiding: false,
    cell: ({ row }) => {
      const value = row.getValue("name") as string
      const isSelected = mode === "selection" && value === selected${Pascal}
      return (
        <div className="max-w-full">
          <TruncatedCell
            value={value}
            searchTerm={searchTerm}
            className={
              isSelected
                ? "text-xs font-semibold text-blue-700"
                : "text-xs font-semibold text-slate-900"
            }
          />
        </div>
      )
    },
  })

  // Description column
  columns.push({
    accessorKey: "description",
    header: "Description",
    size: 300,
    enableHiding: true,
    cell: ({ row }) => {
      const value = row.getValue("description") as string | null | undefined
      return (
        <div className="max-w-[300px]">
          <TruncatedCell value={value} searchTerm={searchTerm} className="text-xs" />
        </div>
      )
    },
  })

  // Audit column (dashboard mode only)
  if (mode === "dashboard") {
    columns.push(createAuditColumn({ size: 160 }))
  }

  // Actions column (dashboard mode only)
  if (mode === "dashboard" && onEdit && onDelete) {
    columns.push(
      createActionsColumn({
        onEdit,
        onDelete,
        size: 100,
        enableHiding: false,
      })
    )
  }

  return columns
}
`
}

function pageWrapperTemplate({ Pascal, kebab, label }) {
  return `import { Metadata } from "next"
import ${Pascal}DashboardPage from "./${kebab}-dashboard-page"

export const metadata: Metadata = {
  title: "${label} | Regplatform",
  description: "Manage ${label.toLowerCase()} entries with search, filtering, and CRUD operations.",
}

export default function ${Pascal}Page() {
  return <${Pascal}DashboardPage />
}
`
}

function dashboardPageTemplate({ Pascal, kebab, label }) {
  return `"use client"

import { ${Pascal}TableView } from "../components/${kebab}-table-view"

/**
 * ${label} Dashboard Page
 *
 * Displays the ${label} repository with full CRUD capabilities.
 * All business logic is handled by the ${Pascal}TableView component.
 */
export default function ${Pascal}DashboardPage() {
  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Header */}
      <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">${label}</h1>

      {/* Content that fills remaining viewport */}
      <div className="flex-1 min-h-0">
        <div className="flex h-full flex-col gap-2">
          <${Pascal}TableView mode="dashboard" />
        </div>
      </div>
    </div>
  )
}
`
}

function tableViewTemplate({ Pascal, camel, kebab, label, importPath }) {
  return `"use client"

import * as React from "react"
import type { ${Pascal}Response, Create${Pascal}Request } from "${importPath}/types"
import type { SortingState, VisibilityState } from "@tanstack/react-table"
import { ${Pascal}Filters } from "./${kebab}-filters"
import { ${Pascal}DataTable } from "./${kebab}-data-table"
import { create${Pascal}Columns } from "${importPath}/lib/${kebab}-columns"
import { AddEdit${Pascal}Dialog } from "./add-edit-${kebab}-dialog"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { use${Pascal}List } from "${importPath}/hooks/use-${kebab}-list"
import { useColumnVisibility } from "@/shared/hooks"

/**
 * Debounce utility for search input
 */
function useDebouncedValue<T>(value: T, delay = 300) {
  const [debounced, setDebounced] = React.useState(value)

  React.useEffect(() => {
    const timer = window.setTimeout(() => setDebounced(value), delay)
    return () => window.clearTimeout(timer)
  }, [value, delay])

  return debounced
}

interface ${Pascal}TableViewProps {
  mode: "dashboard" | "selection"
  onRowClick?: (entry: ${Pascal}Response) => void
  selected${Pascal}?: string
  persistColumnVisibility?: boolean
  storageKey?: string
  debounceSearch?: boolean
  initialSorting?: SortingState
  initialPageSize?: number
}

/**
 * Unified ${label} Table View
 *
 * Supports two modes:
 * - Dashboard mode: Full CRUD, debounced search, persistent column visibility
 * - Selection mode: Instant search, ephemeral state, row click callback
 */
export function ${Pascal}TableView({
  mode,
  onRowClick,
  selected${Pascal},
  persistColumnVisibility = mode === "dashboard",
  storageKey = "${kebab}-column-visibility",
  debounceSearch = mode === "dashboard",
  initialSorting = [{ id: "name", desc: false }],
  initialPageSize = 20,
}: ${Pascal}TableViewProps) {
  // Filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [textOperator, setTextOperator] = React.useState<"STARTS_WITH" | "CONTAINS">(
    "STARTS_WITH"
  )

  // Apply debounce only in dashboard mode
  const debouncedSearch = useDebouncedValue(searchTerm.trim(), debounceSearch ? 300 : 0)

  // Table state
  const [sorting, setSorting] = React.useState<SortingState>(initialSorting)

  // Column visibility with optional persistence
  const persistedVisibility = useColumnVisibility(storageKey)
  const localVisibility = React.useState<VisibilityState>({})

  const [columnVisibility, setColumnVisibility] = persistColumnVisibility
    ? persistedVisibility
    : localVisibility

  // Dialog state (dashboard mode only)
  const [isAddEditDialogOpen, setIsAddEditDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [editingEntry, setEditingEntry] = React.useState<${Pascal}Response | null>(null)
  const [entryPendingDelete, setEntryPendingDelete] = React.useState<${Pascal}Response | null>(
    null
  )

  // Fetch data using shared hook
  const {
    entries = [],
    loading,
    currentPage,
    pageSize,
    totalPages,
    totalElements,
    nextPage,
    previousPage,
    setPageSize,
    setSort,
    createEntry,
    updateEntry,
    deleteEntry,
  } = use${Pascal}List({
    criteria: {
      searchTerm: debouncedSearch,
      textOperator,
    },
    initialPageSize,
  })

  // Handle sorting changes
  React.useEffect(() => {
    const sortField = sorting[0]?.id || "name"
    const sortDirection = sorting[0]?.desc ? "desc" : "asc"
    setSort(sortField, sortDirection)
  }, [sorting, setSort])

  // CRUD handlers (dashboard mode only)
  const handleCreateRequest = React.useCallback(() => {
    setEditingEntry(null)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleEdit = React.useCallback((entry: ${Pascal}Response) => {
    setEditingEntry(entry)
    setIsAddEditDialogOpen(true)
  }, [])

  const handleDelete = React.useCallback((entry: ${Pascal}Response) => {
    setEntryPendingDelete(entry)
    setIsDeleteDialogOpen(true)
  }, [])

  const handleAddEditSubmit = React.useCallback(
    async (data: Create${Pascal}Request) => {
      try {
        if (editingEntry) {
          await updateEntry(editingEntry.id, data)
        } else {
          await createEntry(data)
        }
        setIsAddEditDialogOpen(false)
        setEditingEntry(null)
      } catch {
        // Error handling is done in the hook (toast shown there)
      }
    },
    [editingEntry, createEntry, updateEntry]
  )

  const handleDeleteConfirm = React.useCallback(async () => {
    if (!entryPendingDelete) return

    try {
      await deleteEntry(entryPendingDelete.id)
      setIsDeleteDialogOpen(false)
      setEntryPendingDelete(null)
    } catch {
      // Error handling is done in the hook (toast shown there)
    }
  }, [entryPendingDelete, deleteEntry])

  // Create columns based on mode
  const columns = React.useMemo(
    () =>
      create${Pascal}Columns({
        mode,
        searchTerm: debouncedSearch,
        selected${Pascal},
        onEdit: mode === "dashboard" ? handleEdit : undefined,
        onDelete: mode === "dashboard" ? handleDelete : undefined,
      }),
    [mode, debouncedSearch, selected${Pascal}, handleEdit, handleDelete]
  )

  return (
    <>
      {/* Filters Section */}
      <${Pascal}Filters
        searchTerm={searchTerm}
        onSearchChange={setSearchTerm}
        textOperator={textOperator}
        onTextOperatorChange={setTextOperator}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        columns={columns}
        onCreateClick={mode === "dashboard" ? handleCreateRequest : undefined}
      />

      {/* Table Section */}
      <${Pascal}DataTable
        columns={columns}
        data={entries}
        onRowClick={onRowClick}
        globalFilter={searchTerm}
        sorting={sorting}
        onSortingChange={setSorting}
        columnVisibility={columnVisibility}
        onColumnVisibilityChange={setColumnVisibility}
        loading={loading}
        currentPage={currentPage}
        totalPages={totalPages}
        pageSize={pageSize}
        totalElements={totalElements}
        onNextPage={nextPage}
        onPreviousPage={previousPage}
        onPageSizeChange={setPageSize}
      />

      {/* CRUD Dialogs (dashboard mode only) */}
      {mode === "dashboard" && (
        <>
          <AddEdit${Pascal}Dialog
            open={isAddEditDialogOpen}
            onOpenChange={setIsAddEditDialogOpen}
            editingEntry={editingEntry}
            onSubmit={handleAddEditSubmit}
          />

          <DeleteConfirmationDialog
            open={isDeleteDialogOpen}
            onOpenChange={setIsDeleteDialogOpen}
            entry={entryPendingDelete}
            onConfirm={handleDeleteConfirm}
            getEntityName={(entry) => entry.name}
            getEntityType={() => "${label}"}
            warningMessage="This will permanently remove this ${label.toLowerCase()} from the system. This action cannot be undone."
          />
        </>
      )}
    </>
  )
}
`
}

function filtersTemplate({ Pascal, kebab, label }) {
  return `"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import type { VisibilityState, ColumnDef } from "@tanstack/react-table"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import { ColumnVisibilityControl } from "@/shared/components"
import { SearchWithOperator } from "@/shared/components/filters/search-with-operator"
import { useHideableColumns } from "@/shared/hooks"

interface ${Pascal}FiltersProps {
  searchTerm: string
  onSearchChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  onCreateClick?: () => void
  columnVisibility: VisibilityState
  onColumnVisibilityChange: (visibility: VisibilityState) => void
  columns: ColumnDef<any>[]
}

export function ${Pascal}Filters({
  searchTerm,
  onSearchChange,
  textOperator,
  onTextOperatorChange,
  onCreateClick,
  columnVisibility,
  onColumnVisibilityChange,
  columns,
}: ${Pascal}FiltersProps) {
  const hideableColumns = useHideableColumns(columns, {
    description: "Description",
    modifiedDate: "Last Modified",
  })

  return (
    <div className="flex flex-col gap-3 lg:flex-row lg:items-end lg:flex-wrap">
      {/* Search with Operator Toggle */}
      <div className="flex flex-col gap-1 lg:max-w-md lg:flex-1">
        <Label className="text-xs uppercase tracking-wide text-muted-foreground">
          Search
        </Label>
        <SearchWithOperator
          value={searchTerm}
          onChange={onSearchChange}
          textOperator={textOperator}
          onTextOperatorChange={onTextOperatorChange}
          placeholder="Search across all columns..."
          ariaLabel="Global ${label} search"
        />
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 lg:ml-auto">
        <ColumnVisibilityControl
          columnVisibility={columnVisibility}
          onColumnVisibilityChange={onColumnVisibilityChange}
          hideableColumns={hideableColumns}
        />

        {onCreateClick && (
          <Button onClick={onCreateClick} className="gap-2">
            <Plus className="h-4 w-4" />
            Create
          </Button>
        )}
      </div>
    </div>
  )
}
`
}

function dataTableTemplate({ Pascal, kebab, label }) {
  return `"use client"

import * as React from "react"
import {
  ColumnDef,
  ColumnFiltersState,
  SortingState,
  VisibilityState,
} from "@tanstack/react-table"
import { SimpleDataTable, ResponsiveColumn } from "@/shared/components"

interface DataTableProps<TData, TValue> {
  columns: ColumnDef<TData, TValue>[]
  data: TData[]
  onRowClick?: (row: TData) => void
  columnFilters?: ColumnFiltersState
  globalFilter?: string
  sorting?: SortingState
  onSortingChange?: (updater: any) => void
  columnVisibility?: VisibilityState
  onColumnVisibilityChange?: (updater: any) => void
  loading?: boolean
  currentPage?: number
  totalPages?: number
  pageSize?: number
  totalElements?: number
  onNextPage?: () => void
  onPreviousPage?: () => void
  onPageSizeChange?: (size: number) => void
}

/**
 * Responsive column configuration for ${label} table
 * Columns are hidden progressively as the viewport shrinks
 */
const ${toScreamingSnake(kebab)}_RESPONSIVE_COLUMNS: ResponsiveColumn[] = [
  { id: "description", breakpoint: 820 },
  { id: "modifiedDate", breakpoint: 1200 },
]

export function ${Pascal}DataTable<TData, TValue>({
  columns,
  data,
  onRowClick,
  columnFilters = [],
  globalFilter = "",
  sorting,
  onSortingChange,
  columnVisibility,
  onColumnVisibilityChange,
  loading = false,
  currentPage,
  totalPages,
  pageSize,
  totalElements,
  onNextPage,
  onPreviousPage,
  onPageSizeChange,
}: DataTableProps<TData, TValue>) {
  return (
    <SimpleDataTable
      columns={columns}
      data={data}
      onRowClick={onRowClick}
      columnFilters={columnFilters}
      globalFilter={globalFilter}
      sorting={sorting}
      onSortingChange={onSortingChange}
      columnVisibility={columnVisibility}
      onColumnVisibilityChange={onColumnVisibilityChange}
      responsiveColumns={${toScreamingSnake(kebab)}_RESPONSIVE_COLUMNS}
      loading={loading}
      emptyMessage="No results found."
      currentPage={currentPage}
      totalPages={totalPages}
      pageSize={pageSize}
      totalElements={totalElements}
      onPreviousPage={onPreviousPage}
      onNextPage={onNextPage}
      onPageSizeChange={onPageSizeChange}
    />
  )
}
`
}

function addEditDialogTemplate({ Pascal, camel, label, importPath }) {
  return `"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { z } from "zod"
import type { ${Pascal}Response, Create${Pascal}Request } from "${importPath}/types"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"

// Validation schema (react-hook-form + zod). Extend with the domain's fields.
const ${camel}FormSchema = z.object({
  name: z.string().trim().min(1, "Name is required").max(200, "Name is too long"),
  description: z.string().max(2000, "Description is too long").optional(),
})

type ${Pascal}FormValues = z.infer<typeof ${camel}FormSchema>

const EMPTY_FORM: ${Pascal}FormValues = {
  name: "",
  description: "",
}

interface AddEdit${Pascal}DialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingEntry: ${Pascal}Response | null
  onSubmit: (data: Create${Pascal}Request) => Promise<void>
}

export function AddEdit${Pascal}Dialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
}: AddEdit${Pascal}DialogProps) {
  const mode = editingEntry ? "edit" : "add"

  const form = useForm<${Pascal}FormValues>({
    resolver: zodResolver(${camel}FormSchema),
    defaultValues: EMPTY_FORM,
  })

  // Reset the form when the dialog opens or the editing target changes.
  React.useEffect(() => {
    if (!open) return
    form.reset(
      editingEntry
        ? { name: editingEntry.name, description: editingEntry.description ?? "" }
        : EMPTY_FORM
    )
  }, [open, editingEntry, form])

  const handleSubmit = form.handleSubmit(async (values) => {
    await onSubmit({
      name: values.name,
      description: values.description?.trim() ? values.description : undefined,
    })
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>{mode === "edit" ? "Edit ${label}" : "New ${label}"}</DialogTitle>
          <DialogDescription>
            {mode === "edit"
              ? "Update the ${label.toLowerCase()} details"
              : "Add a new ${label.toLowerCase()} to the system"}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={handleSubmit} className="space-y-4 py-2">
            <FormField
              control={form.control}
              name="name"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Name <span className="text-destructive">*</span>
                  </FormLabel>
                  <FormControl>
                    <Input placeholder="Enter name..." {...field} />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <FormField
              control={form.control}
              name="description"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Description</FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder="Add a description..."
                      className="min-h-[80px]"
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={form.formState.isSubmitting}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={form.formState.isSubmitting}>
                {form.formState.isSubmitting
                  ? "Saving..."
                  : mode === "edit"
                    ? "Update"
                    : "Create"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
`
}

function claudeMdTemplate({ Pascal, camel, kebab, plural, label }) {
  return `# ${label} Domain

## Overview

The **${label}** domain manages ${label.toLowerCase()} entries within Regplatform. It follows a **layered architecture pattern** with clear separation of concerns:

\`\`\`
Page (Orchestrator)
    \\u2193
Custom Hook (Data Management)
    \\u2193
API Layer (Backend Communication)
\`\`\`

**Status:** Scaffolded. Requires backend endpoint integration and type customization.

## File Structure

\`\`\`
${kebab}/
\\u251c\\u2500\\u2500 CLAUDE.md                              # This file
\\u251c\\u2500\\u2500 api/
\\u2502   \\u2514\\u2500\\u2500 ${kebab}.ts                   # CRUD operations via apiClient
\\u251c\\u2500\\u2500 hooks/
\\u2502   \\u2514\\u2500\\u2500 use-${kebab}-list.ts          # Data management with pagination
\\u251c\\u2500\\u2500 lib/
\\u2502   \\u2514\\u2500\\u2500 ${kebab}-columns.tsx          # Column factory (dashboard/selection)
\\u251c\\u2500\\u2500 types/
\\u2502   \\u2514\\u2500\\u2500 index.ts                       # ${Pascal}Response, Create/Update request, SearchCriteria
\\u2514\\u2500\\u2500 features/
    \\u2514\\u2500\\u2500 dashboard/
        \\u251c\\u2500\\u2500 pages/
        \\u2502   \\u251c\\u2500\\u2500 page.tsx               # Next.js route entry + metadata
        \\u2502   \\u2514\\u2500\\u2500 ${kebab}-dashboard-page.tsx  # Thin wrapper -> TableView
        \\u2514\\u2500\\u2500 components/
            \\u251c\\u2500\\u2500 ${kebab}-table-view.tsx      # Unified table (dashboard | selection modes)
            \\u251c\\u2500\\u2500 ${kebab}-filters.tsx         # Search with operator, column visibility
            \\u251c\\u2500\\u2500 ${kebab}-data-table.tsx      # SimpleDataTable wrapper
            \\u2514\\u2500\\u2500 add-edit-${kebab}-dialog.tsx # CRUD form dialog (RHF + zod)
\`\`\`

## Backend Integration

### API Layer (\`api/${kebab}.ts\`)

All backend communication uses \`apiClient\` (axios). No Next.js Route Handlers.

**Functions:**
- \`get${Pascal}Entries(criteria?, page?, size?, sortField?, sortDirection?)\` - Paginated search
- \`get${Pascal}ById(id)\` - Get single entry
- \`create${Pascal}(data)\` - Create entry
- \`update${Pascal}(id, data)\` - Update entry
- \`delete${Pascal}(id)\` - Delete entry

**Backend Endpoints** (update these to match your actual backend):
\`\`\`
GET    /v1/${plural}/search     # Paginated search with filters
GET    /v1/${plural}/{id}       # Get by ID
POST   /v1/${plural}            # Create
PUT    /v1/${plural}/{id}       # Update
DELETE /v1/${plural}/{id}       # Delete
\`\`\`

## Types (\`types/index.ts\`)

\`\`\`typescript
${Pascal}Response          // Backend response (id, name, description, audit fields)
Create${Pascal}Request     // Create payload (name, description)
Update${Pascal}Request     // Partial update payload
${Pascal}SearchCriteria    // Search filters (searchTerm, textOperator)
\`\`\`

## Key Patterns

### Unified Table Component

\`${kebab}-table-view.tsx\` supports two modes:
- **Dashboard mode**: Full CRUD, debounced search (300ms), persistent column visibility (localStorage)
- **Selection mode**: Instant search, ephemeral state, row click callback

### Column Factory

\`lib/${kebab}-columns.tsx\` exports \`create${Pascal}Columns({ mode, searchTerm, selected${Pascal}, onEdit, onDelete })\`:
- Dashboard mode: includes action buttons + audit columns
- Selection mode: includes selection indicator column
- Uses shared utilities: \`buildSortableHeader\`, \`createActionsColumn\`, \`createAuditColumn\`

### Data Flow

\`\`\`
User Action -> Page Handler -> Hook Method -> API Function -> Backend
                                                                \\u2193
Component Re-render <- Hook State Update <- Toast Notification <- Response
\`\`\`

## Customization Checklist

After scaffolding, customize these files:

- [ ] **types/index.ts** - Add domain-specific fields to \`${Pascal}Response\`, \`Create${Pascal}Request\`, \`Update${Pascal}Request\`
- [ ] **api/${kebab}.ts** - Update endpoint paths and add query parameters matching your backend
- [ ] **hooks/use-${kebab}-list.ts** - Update \`criteriaKey\` to include new search criteria fields
- [ ] **lib/${kebab}-columns.tsx** - Add columns for new fields
- [ ] **${kebab}-filters.tsx** - Add filter dropdowns/inputs for domain-specific filters
- [ ] **${kebab}-data-table.tsx** - Update responsive column breakpoints
- [ ] **add-edit-${kebab}-dialog.tsx** - Add form fields for all editable properties

## Principles

1. **Separation of Concerns**: API = HTTP only, Hook = state + CRUD, Components = UI only, Page = orchestration
2. **Props-Based Control**: All components fully controlled via props
3. **Error Handling**: All API errors caught in hook with toast notifications
4. **Type Safety**: Full TypeScript, no \`any\` types
`
}

function appRouteTemplate({ pagesRouteExport }) {
  return `// Re-export from domains architecture
export { default, metadata } from "${pagesRouteExport}"
`
}

// ─── File Generation ────────────────────────────────────────────────────────

function writeFileIfNotExists(filePath, content) {
  if (fs.existsSync(filePath)) {
    console.log(`  SKIP ${path.relative(process.cwd(), filePath)} (already exists)`)
    return false
  }

  const dir = path.dirname(filePath)
  fs.mkdirSync(dir, { recursive: true })
  fs.writeFileSync(filePath, content, "utf-8")
  console.log(`  CREATE ${path.relative(process.cwd(), filePath)}`)
  return true
}

// ─── Sidebar Helpers ────────────────────────────────────────────────────────

const SIDEBAR_PATH = path.join(
  process.cwd(),
  "src",
  "shared",
  "components",
  "navigation",
  "app-sidebar.tsx"
)

/**
 * Scan the sidebar for existing collapsible nav arrays (major modules).
 * Returns an array of { arrayName, label } objects.
 */
function detectMajorModules({ filterByExistingDomain = false } = {}) {
  if (!fs.existsSync(SIDEBAR_PATH)) return []
  const content = fs.readFileSync(SIDEBAR_PATH, "utf-8")
  const results = []
  const regex = /const\s+(\w+(?:NavItems|Items))\s*=\s*\[/g
  let match
  while ((match = regex.exec(content)) !== null) {
    const arrayName = match[1]
    const label = arrayName
      .replace(/NavItems$/, "")
      .replace(/Items$/, "")
      .replace(/([A-Z])/g, " $1")
      .trim()
      .replace(/^\w/, (c) => c.toUpperCase())
    const domainKebab = arrayNameToDomainKebab(arrayName)
    const domainExists = fs.existsSync(path.join(process.cwd(), "src", "domains", domainKebab))
    results.push({ arrayName, label, domainKebab, domainExists })
  }
  return filterByExistingDomain ? results.filter((m) => m.domainExists) : results
}

/**
 * Ensure a Lucide icon is present in the lucide-react import block.
 * Returns the (possibly modified) content string.
 */
function ensureIconImported(content, icon) {
  const importBlock = content.match(/import\s*\{[^}]*\}\s*from\s*"lucide-react"/s)?.[0] || ""
  const alreadyImported = new RegExp(`\\b${icon}\\b`).test(importBlock)
  if (!alreadyImported) {
    content = content.replace(/} from "lucide-react"/, `  ${icon},\n} from "lucide-react"`)
  }
  return content
}

/**
 * Find the closing `]` index of a named array in source text.
 */
function findArrayEnd(content, arrayName) {
  const start = content.indexOf(`const ${arrayName}`)
  if (start === -1) return -1
  let depth = 0
  let arrayStart = -1
  for (let i = start; i < content.length; i++) {
    if (content[i] === "[") {
      if (arrayStart === -1) arrayStart = i
      depth++
    } else if (content[i] === "]") {
      depth--
      if (depth === 0) return i
    }
  }
  return -1
}

/**
 * Normal module: flat entry added to `otherNavItems`.
 */
function addToSidebarNormal({ kebab, label, icon }) {
  if (!fs.existsSync(SIDEBAR_PATH)) {
    console.log(`  SKIP sidebar (file not found)`)
    return false
  }

  let content = fs.readFileSync(SIDEBAR_PATH, "utf-8")

  if (content.includes(`href: "/${kebab}"`)) {
    console.log(`  SKIP sidebar (/${kebab} already exists)`)
    return false
  }

  if (!/from\s+"lucide-react"/.test(content)) {
    console.log(`  SKIP sidebar (could not find lucide-react import)`)
    return false
  }

  content = ensureIconImported(content, icon)

  const arrayEnd = findArrayEnd(content, "otherNavItems")
  if (arrayEnd === -1) {
    console.log(`  SKIP sidebar (could not find otherNavItems array)`)
    return false
  }

  const newItem = `  {\n    href: "/${kebab}",\n    label: "${label}",\n    icon: ${icon},\n  },\n`
  content = content.slice(0, arrayEnd) + newItem + content.slice(arrayEnd)

  fs.writeFileSync(SIDEBAR_PATH, content, "utf-8")
  console.log(`  UPDATE ${path.relative(process.cwd(), SIDEBAR_PATH)}`)
  return true
}

/**
 * Major module: creates a new `const {camel}NavItems` array with a Dashboard
 * entry, then injects a Collapsible block before the "Other Navigation Items" section.
 */
function addToSidebarMajor({ kebab, label, icon, camel }) {
  if (!fs.existsSync(SIDEBAR_PATH)) {
    console.log(`  SKIP sidebar (file not found)`)
    return false
  }

  let content = fs.readFileSync(SIDEBAR_PATH, "utf-8")

  if (content.includes(`href: "/${kebab}"`)) {
    console.log(`  SKIP sidebar (/${kebab} already exists)`)
    return false
  }

  if (!/from\s+"lucide-react"/.test(content)) {
    console.log(`  SKIP sidebar (could not find lucide-react import)`)
    return false
  }

  // 1. Ensure icon is imported (LayoutDashboard is already there for the Dashboard sub-item)
  content = ensureIconImported(content, icon)

  // 2. Inject the new nav array before `const otherNavItems`
  const navArrayDecl =
    `const ${camel}NavItems = [\n` +
    `  {\n` +
    `    href: "/${kebab}",\n` +
    `    label: "Dashboard",\n` +
    `    icon: LayoutDashboard,\n` +
    `  },\n` +
    `]\n\n`

  const otherNavIdx = content.indexOf("const otherNavItems")
  if (otherNavIdx === -1) {
    console.log(`  SKIP sidebar (could not find otherNavItems)`)
    return false
  }
  content = content.slice(0, otherNavIdx) + navArrayDecl + content.slice(otherNavIdx)

  // 3. Inject <Collapsible> block before `{/* Other Navigation Items */}`
  const marker = "{/* Other Navigation Items */}"
  const markerIdx = content.indexOf(marker)
  if (markerIdx === -1) {
    console.log(`  SKIP sidebar (could not find injection marker)`)
    return false
  }

  const collapsibleBlock =
    `{/* ${label} Collapsible Group */}\n` +
    `              <Collapsible defaultOpen className="group/collapsible">\n` +
    `                <SidebarMenuItem>\n` +
    `                  <CollapsibleTrigger asChild>\n` +
    `                    <SidebarMenuButton\n` +
    `                      className="py-6 px-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:px-0 group-data-[collapsible=icon]:w-full"\n` +
    `                    >\n` +
    `                      <${icon} className="h-5 w-5 flex-shrink-0" />\n` +
    `                      <span className="flex-1 text-sm font-medium leading-tight group-data-[collapsible=icon]:hidden">\n` +
    `                        ${label}\n` +
    `                      </span>\n` +
    `                      <ChevronDown className="ml-auto h-4 w-4 transition-transform group-data-[state=open]/collapsible:rotate-180 group-data-[collapsible=icon]:hidden" />\n` +
    `                    </SidebarMenuButton>\n` +
    `                  </CollapsibleTrigger>\n` +
    `                  <CollapsibleContent>\n` +
    `                    <SidebarMenuSub className="pr-0 ml-0 border-l-0 pl-6 group-data-[collapsible=icon]:pl-0">\n` +
    `                      {${camel}NavItems.map((item) => {\n` +
    `                        const isActive =\n` +
    `                          pathname === item.href ||\n` +
    `                          (pathname?.startsWith(item.href) && item.href !== "/")\n` +
    `\n` +
    `                        return (\n` +
    `                          <SidebarMenuSubItem key={item.href}>\n` +
    `                            <SidebarMenuSubButton\n` +
    `                              asChild\n` +
    `                              isActive={isActive}\n` +
    `                              className="group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full"\n` +
    `                            >\n` +
    `                              <Link href={item.href} className="flex items-center gap-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full">\n` +
    `                                <item.icon className="h-4 w-4 flex-shrink-0" />\n` +
    `                                <span className="text-sm font-medium leading-tight truncate group-data-[collapsible=icon]:hidden">\n` +
    `                                  {item.label}\n` +
    `                                </span>\n` +
    `                              </Link>\n` +
    `                            </SidebarMenuSubButton>\n` +
    `                          </SidebarMenuSubItem>\n` +
    `                        )\n` +
    `                      })}\n` +
    `                    </SidebarMenuSub>\n` +
    `                  </CollapsibleContent>\n` +
    `                </SidebarMenuItem>\n` +
    `              </Collapsible>\n\n              `

  content = content.slice(0, markerIdx) + collapsibleBlock + content.slice(markerIdx)

  fs.writeFileSync(SIDEBAR_PATH, content, "utf-8")
  console.log(`  UPDATE ${path.relative(process.cwd(), SIDEBAR_PATH)}`)
  return true
}

/**
 * Minor module: appends an entry to an existing major module's nav array.
 */
function addToSidebarMinor({ kebab, label, icon, majorArrayName }) {
  if (!fs.existsSync(SIDEBAR_PATH)) {
    console.log(`  SKIP sidebar (file not found)`)
    return false
  }

  let content = fs.readFileSync(SIDEBAR_PATH, "utf-8")

  if (content.includes(`href: "/${kebab}"`)) {
    console.log(`  SKIP sidebar (/${kebab} already exists)`)
    return false
  }

  if (!/from\s+"lucide-react"/.test(content)) {
    console.log(`  SKIP sidebar (could not find lucide-react import)`)
    return false
  }

  content = ensureIconImported(content, icon)

  const arrayEnd = findArrayEnd(content, majorArrayName)
  if (arrayEnd === -1) {
    console.log(`  SKIP sidebar (could not find array "${majorArrayName}")`)
    return false
  }

  const newItem = `  {\n    href: "/${kebab}",\n    label: "${label}",\n    icon: ${icon},\n  },\n`
  content = content.slice(0, arrayEnd) + newItem + content.slice(arrayEnd)

  fs.writeFileSync(SIDEBAR_PATH, content, "utf-8")
  console.log(`  UPDATE ${path.relative(process.cwd(), SIDEBAR_PATH)}`)
  return true
}

/**
 * Dispatch to the right sidebar updater based on module type.
 */
function addToSidebar(ctx) {
  const { moduleType } = ctx
  if (moduleType === "major") return addToSidebarMajor(ctx)
  if (moduleType === "minor") return addToSidebarMinor(ctx)
  return addToSidebarNormal(ctx)
}

function generateFiles(ctx) {
  const { kebab, moduleType, parentDomain } = ctx
  const root = process.cwd()

  // Minor modules live inside the parent domain's features folder
  const domainDir = moduleType === "minor"
    ? path.join(root, "src", "domains", parentDomain, "features", kebab)
    : path.join(root, "src", "domains", kebab)

  // Minor: flat pages/components (no extra features/dashboard nesting)
  const pagesDir = moduleType === "minor"
    ? path.join(domainDir, "pages")
    : path.join(domainDir, "features", "dashboard", "pages")

  const componentsDir = moduleType === "minor"
    ? path.join(domainDir, "components")
    : path.join(domainDir, "features", "dashboard", "components")

  const appRouteDir = path.join(root, "src", "app", "(protected)", kebab)

  const files = [
    // Domain documentation
    [path.join(domainDir, "CLAUDE.md"), claudeMdTemplate(ctx)],

    // Types
    [path.join(domainDir, "types", "index.ts"), typesTemplate(ctx)],

    // API
    [path.join(domainDir, "api", `${kebab}.ts`), apiTemplate(ctx)],

    // Hook
    [path.join(domainDir, "hooks", `use-${kebab}-list.ts`), hookTemplate(ctx)],

    // Columns
    [path.join(domainDir, "lib", `${kebab}-columns.tsx`), columnsTemplate(ctx)],

    // Pages
    [path.join(pagesDir, "page.tsx"), pageWrapperTemplate(ctx)],
    [path.join(pagesDir, `${kebab}-dashboard-page.tsx`), dashboardPageTemplate(ctx)],

    // Components
    [path.join(componentsDir, `${kebab}-table-view.tsx`), tableViewTemplate(ctx)],
    [path.join(componentsDir, `${kebab}-filters.tsx`), filtersTemplate(ctx)],
    [path.join(componentsDir, `${kebab}-data-table.tsx`), dataTableTemplate(ctx)],
    [path.join(componentsDir, `add-edit-${kebab}-dialog.tsx`), addEditDialogTemplate(ctx)],

    // App route re-export
    [path.join(appRouteDir, "page.tsx"), appRouteTemplate(ctx)],
  ]

  let created = 0
  let skipped = 0

  for (const [filePath, content] of files) {
    if (writeFileIfNotExists(filePath, content)) {
      created++
    } else {
      skipped++
    }
  }

  // Add navigation item to sidebar
  addToSidebar(ctx)

  return { created, skipped }
}

// ─── Main ───────────────────────────────────────────────────────────────────

async function main() {
  const prompt = createPromptInterface()
  const skipConfirm = process.argv.includes("--yes") || process.argv.includes("-y")

  console.log("")
  console.log("  Regplatform Domain Scaffold Generator")
  console.log("  -----------------------------------")
  console.log("")

  // 1. Module type (first — determines everything else)
  console.log("  Module type:")
  console.log("    1) Normal  – standalone sidebar link")
  console.log("    2) Major   – collapsible sidebar group (with Dashboard sub-item)")
  console.log("    3) Minor   – sub-item inside an existing major module")
  console.log("")
  const moduleTypeAnswer = await prompt.ask("  Select type (1): ")
  const moduleTypeNum = moduleTypeAnswer.trim() || "1"

  let moduleType = "normal"
  if (moduleTypeNum === "2") moduleType = "major"
  else if (moduleTypeNum === "3") moduleType = "minor"

  // 2. If Minor: pick the parent major module immediately
  let majorArrayName = ""
  if (moduleType === "minor") {
    const majors = detectMajorModules({ filterByExistingDomain: true })
    if (majors.length === 0) {
      console.log("\n  No major modules found in sidebar. Create a major module first.\n")
      prompt.close()
      process.exit(1)
    }

    console.log("")
    console.log("  Available major modules:")
    majors.forEach((m, i) => {
      console.log(`    ${i + 1}) ${m.label}  (${m.arrayName})`)
    })
    console.log("")

    let majorIndex = -1
    while (majorIndex === -1) {
      const ans = await prompt.ask(`  Select major module (1): `)
      const num = parseInt(ans.trim() || "1", 10)
      if (num >= 1 && num <= majors.length) {
        majorIndex = num - 1
      } else {
        console.log(`  Please enter a number between 1 and ${majors.length}.\n`)
      }
    }
    majorArrayName = majors[majorIndex].arrayName
    console.log("")
  }

  // 3. Domain name (existence check only applies to non-minor, since minor domains
  //    can share a name with a major module at a different level)
  let kebab = ""
  while (!kebab) {
    const answer = await prompt.ask("  Domain name (kebab-case, e.g. alert-label): ")
    if (!answer) {
      console.log("  Domain name is required.\n")
      continue
    }
    if (!/^[a-z][a-z0-9]*(-[a-z0-9]+)*$/.test(answer)) {
      console.log(`  "${answer}" is not valid kebab-case. Use lowercase letters/digits separated by hyphens.\n`)
      continue
    }
    const domainDir = path.join(process.cwd(), "src", "domains", answer)
    if (moduleType !== "minor" && fs.existsSync(domainDir)) {
      console.log(`  Domain "${answer}" already exists at src/domains/${answer}/. Choose a different name.\n`)
      continue
    }
    kebab = answer
  }

  // 4. Label
  const defaultLabel = toLabel(kebab)
  const labelAnswer = await prompt.ask(`  Display label (${defaultLabel}): `)
  const label = labelAnswer || defaultLabel

  // 5. Plural
  const defaultPlural = kebab + "s"
  const pluralAnswer = await prompt.ask(`  API plural (${defaultPlural}): `)
  const plural = pluralAnswer || defaultPlural

  // 6. Icon
  const defaultIcon = "FileText"
  const iconAnswer = await prompt.ask(`  Lucide icon (${defaultIcon}): `)
  const icon = iconAnswer || defaultIcon

  // Derive naming variants
  const Pascal = toPascalCase(kebab)
  const camel = toCamelCase(kebab)
  const SCREAMING = toScreamingSnake(kebab)

  const moduleTypeLabel = moduleType === "major" ? "Major" : moduleType === "minor" ? "Minor" : "Normal"

  // Compute parent domain and import paths
  const parentDomain = moduleType === "minor" ? arrayNameToDomainKebab(majorArrayName) : ""
  const importPath = moduleType === "minor"
    ? `@/domains/${parentDomain}/features/${kebab}`
    : `@/domains/${kebab}`
  const pagesRouteExport = moduleType === "minor"
    ? `${importPath}/pages/page`
    : `${importPath}/features/dashboard/pages/page`

  const ctx = {
    kebab,
    Pascal,
    camel,
    SCREAMING,
    label,
    plural,
    icon,
    moduleType,
    majorArrayName,
    parentDomain,
    importPath,
    pagesRouteExport,
  }

  // Summary
  console.log("")
  console.log("  Configuration:")
  console.log(`    Type:       ${moduleTypeLabel}`)
  if (moduleType === "minor") {
    console.log(`    Parent:     ${parentDomain}  (${majorArrayName})`)
    console.log(`    Location:   src/domains/${parentDomain}/features/${kebab}/`)
  }
  console.log(`    Name:       ${kebab}`)
  console.log(`    Label:      ${label}`)
  console.log(`    PascalCase: ${Pascal}`)
  console.log(`    camelCase:  ${camel}`)
  console.log(`    Plural:     ${plural}`)
  console.log(`    Icon:       ${icon}`)
  console.log(`    Route:      /${kebab}`)
  console.log(`    API:        /v1/${plural}`)
  console.log("")

  // 7. Confirm
  if (!skipConfirm) {
    const confirm = await prompt.ask("  Generate 12 files with this configuration? (Y/n): ")
    if (confirm && confirm.toLowerCase() !== "y" && confirm.toLowerCase() !== "yes") {
      console.log("\n  Cancelled.\n")
      prompt.close()
      process.exit(0)
    }
  }

  prompt.close()

  // Generate
  console.log("")
  const { created, skipped } = generateFiles(ctx)

  console.log(`\n  Done! Created ${created} files${skipped > 0 ? `, skipped ${skipped}` : ""}.`)
  console.log(`\n  Next steps:`)
  console.log(`    1. Customize types in src/domains/${kebab}/types/index.ts`)
  console.log(`    2. Update API endpoints in src/domains/${kebab}/api/${kebab}.ts`)
  console.log(`    3. Add columns in src/domains/${kebab}/lib/${kebab}-columns.tsx`)
  console.log(`    4. Add form fields in add-edit-${kebab}-dialog.tsx`)
  console.log(`    5. Run: npm run build`)
  console.log("")
}

main()
