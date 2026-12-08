import { useCallback, useEffect, useState } from "react"
import {
  listVersions,
  getVersion,
  createVersion,
  deleteVersion,
  addRow,
  updateRow,
  deleteRow,
  CreateSpecVersionRequest,
  CreateSpecRowRequest,
  UpdateSpecRowRequest,
  SpecVersionSummaryResponse,
  SpecVersionResponse,
  SpecRowResponse,
} from "../api/specification-versions"

export interface UseSpecificationVersionsReturn {
  versions: SpecVersionResponse[]
  loading: boolean
  error: string | null
  createVersion: (request?: CreateSpecVersionRequest) => Promise<void>
  deleteVersion: (versionId: string) => Promise<void>
  addRow: (versionId: string, request: CreateSpecRowRequest) => Promise<void>
  updateRow: (versionId: string, rowId: string, request: UpdateSpecRowRequest) => Promise<void>
  deleteRow: (versionId: string, rowId: string) => Promise<void>
  refetch: () => Promise<void>
}

/**
 * Hook for managing specification versions and rows
 *
 * `enabled` lets a dialog gate the fetch on its own `open` prop (MP-689) so a closed dialog costs
 * nothing. It defaults to `true`, so the Specifications tab's existing call site is unchanged.
 */
export function useSpecificationVersions(
  rawMaterialId: string,
  enabled = true
): UseSpecificationVersionsReturn {
  const [versions, setVersions] = useState<SpecVersionResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  // Fetch all versions and their details
  const refetch = useCallback(async () => {
    if (!enabled) {
      setVersions([])
      setLoading(false)
      return
    }
    try {
      setLoading(true)
      setError(null)

      const summaries = await listVersions(rawMaterialId)

      if (summaries.length === 0) {
        setVersions([])
        return
      }

      // Fetch full details for each version
      const fullVersions = await Promise.all(
        summaries.map((summary) => getVersion(rawMaterialId, summary.id))
      )
      const sorted = fullVersions.sort((a, b) => a.versionNumber - b.versionNumber)
      setVersions(sorted)
    } catch (err: unknown) {
      console.error("Error fetching specification versions:", err)
      const apiErr = err as { status?: number; message?: string }
      if (apiErr?.status === 404) {
        setVersions([])
        setError(null)
      } else {
        setError(apiErr?.message || "Failed to load specifications")
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId, enabled])

  // Fetch on mount
  useEffect(() => {
    if (rawMaterialId) {
      refetch()
    }
  }, [rawMaterialId, refetch])

  // Create a new version
  const handleCreateVersion = useCallback(
    async (request?: CreateSpecVersionRequest) => {
      try {
        await createVersion(rawMaterialId, request)
        await refetch()
      } catch (err) {
        console.error("Error creating version:", err)
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  // Delete a version
  const handleDeleteVersion = useCallback(
    async (versionId: string) => {
      try {
        await deleteVersion(rawMaterialId, versionId)
        await refetch()
      } catch (err) {
        console.error("Error deleting version:", err)
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  // Add a row to a version
  const handleAddRow = useCallback(
    async (versionId: string, request: CreateSpecRowRequest) => {
      try {
        await addRow(rawMaterialId, versionId, request)
        await refetch()
      } catch (err) {
        console.error("Error adding row:", err)
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  // Update a row
  const handleUpdateRow = useCallback(
    async (versionId: string, rowId: string, request: UpdateSpecRowRequest) => {
      try {
        await updateRow(rawMaterialId, versionId, rowId, request)
        await refetch()
      } catch (err) {
        console.error("Error updating row:", err)
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  // Delete a row
  const handleDeleteRow = useCallback(
    async (versionId: string, rowId: string) => {
      try {
        await deleteRow(rawMaterialId, versionId, rowId)
        await refetch()
      } catch (err) {
        console.error("Error deleting row:", err)
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  return {
    versions,
    loading,
    error,
    createVersion: handleCreateVersion,
    deleteVersion: handleDeleteVersion,
    addRow: handleAddRow,
    updateRow: handleUpdateRow,
    deleteRow: handleDeleteRow,
    refetch,
  }
}
