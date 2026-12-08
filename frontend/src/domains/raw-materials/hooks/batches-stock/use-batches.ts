"use client"

/**
 * useBatches — data hook for the Batches & Stock tab (MP-604).
 *
 * Owns the batch list + loading/error state and all CRUD/mutation operations. Calls only the
 * `api/batches.ts` layer (never `apiClient` directly) and stays UI-agnostic per the layered
 * separation in `frontend/CLAUDE.md`.
 */

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"

import type {
  BatchView,
  CreateBatchRequest,
  UpdateBatchIdentificationRequest,
  UpdateBatchNotesRequest,
  UpdateBatchStatusRequest,
  UpdateBatchStockRequest,
} from "@/domains/raw-materials/types/batches"
import {
  createBatch,
  deleteBatch,
  getSiteDefaultSupplier,
  listBatches,
  updateBatchIdentification,
  updateBatchNotes,
  updateBatchStatus,
  updateBatchStock,
  updateSiteDefaultSupplier,
} from "@/domains/raw-materials/api/batches"

export interface UseBatchesResult {
  batches: BatchView[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
  createEntry: (data: CreateBatchRequest) => Promise<BatchView>
  updateStock: (id: string, data: UpdateBatchStockRequest) => Promise<BatchView>
  updateIdentification: (
    id: string,
    data: UpdateBatchIdentificationRequest
  ) => Promise<BatchView>
  updateNotes: (id: string, data: UpdateBatchNotesRequest) => Promise<BatchView>
  updateStatus: (id: string, data: UpdateBatchStatusRequest) => Promise<BatchView>
  deleteEntry: (id: string) => Promise<void>
  getSiteDefault: (siteId: string) => Promise<string | null>
  applySiteDefault: (siteId: string, supplierId: string, batchId: string) => Promise<void>
}

export function useBatches(rawMaterialId: string): UseBatchesResult {
  const [batches, setBatches] = useState<BatchView[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const refetch = useCallback(async () => {
    if (!rawMaterialId || rawMaterialId === "new") {
      setBatches([])
      setLoading(false)
      return
    }
    try {
      setLoading(true)
      setError(null)
      const data = await listBatches(rawMaterialId)
      setBatches(data)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to load batches"))
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    refetch()
  }, [refetch])

  const createEntry = useCallback(
    async (data: CreateBatchRequest): Promise<BatchView> => {
      try {
        const created = await createBatch(rawMaterialId, data)
        await refetch()
        toast.success("Batch created")
        return created
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to create batch")
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  const updateStock = useCallback(
    async (id: string, data: UpdateBatchStockRequest): Promise<BatchView> => {
      try {
        const updated = await updateBatchStock(id, data)
        await refetch()
        toast.success("Stock updated")
        return updated
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to update stock")
        throw err
      }
    },
    [refetch]
  )

  const updateIdentification = useCallback(
    async (id: string, data: UpdateBatchIdentificationRequest): Promise<BatchView> => {
      try {
        const updated = await updateBatchIdentification(id, data)
        await refetch()
        toast.success("Identification updated")
        return updated
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to update identification")
        throw err
      }
    },
    [refetch]
  )

  const updateNotes = useCallback(
    async (id: string, data: UpdateBatchNotesRequest): Promise<BatchView> => {
      try {
        const updated = await updateBatchNotes(id, data)
        await refetch()
        toast.success("Notes saved")
        return updated
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to save notes")
        throw err
      }
    },
    [refetch]
  )

  const updateStatus = useCallback(
    async (id: string, data: UpdateBatchStatusRequest): Promise<BatchView> => {
      try {
        const updated = await updateBatchStatus(id, data)
        await refetch()
        toast.success("Status updated")
        return updated
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to update status")
        throw err
      }
    },
    [refetch]
  )

  const deleteEntry = useCallback(
    async (id: string): Promise<void> => {
      try {
        await deleteBatch(id)
        await refetch()
        toast.success("Batch deleted")
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to delete batch")
        throw err
      }
    },
    [refetch]
  )

  const getSiteDefault = useCallback(
    (siteId: string): Promise<string | null> => getSiteDefaultSupplier(rawMaterialId, siteId),
    [rawMaterialId]
  )

  const applySiteDefault = useCallback(
    async (siteId: string, supplierId: string, batchId: string): Promise<void> => {
      try {
        await updateSiteDefaultSupplier(rawMaterialId, siteId, supplierId, batchId)
        await refetch()
        toast.success("Site default supplier updated")
      } catch (err) {
        toast.error(err instanceof Error ? err.message : "Failed to update site supplier")
        throw err
      }
    },
    [rawMaterialId, refetch]
  )

  return {
    batches,
    loading,
    error,
    refetch,
    createEntry,
    updateStock,
    updateIdentification,
    updateNotes,
    updateStatus,
    deleteEntry,
    getSiteDefault,
    applySiteDefault,
  }
}
