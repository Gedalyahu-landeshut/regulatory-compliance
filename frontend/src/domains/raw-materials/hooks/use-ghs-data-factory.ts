import { useCallback, useEffect, useState } from "react"

/**
 * Generic factory for GHS data hooks.
 * Both useGHSRiskData and useGHSLabelingData share the same fetch/create/update/delete
 * lifecycle — this factory eliminates the duplication.
 */
export function createGHSHook<TResponse, TCreate extends object, TUpdate extends object>(config: {
  getFn: (rawMaterialId: string) => Promise<TResponse>
  createFn: (rawMaterialId: string, data: TCreate) => Promise<TResponse>
  updateFn: (rawMaterialId: string, data: TUpdate) => Promise<TResponse>
  deleteFn: (rawMaterialId: string) => Promise<void>
  errorMessage: string
}) {
  return function useGHSData(rawMaterialId: string) {
    const [data, setData] = useState<TResponse | null>(null)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<Error | null>(null)
    const [exists, setExists] = useState(false)

    const refetch = useCallback(async () => {
      if (!rawMaterialId) {
        setLoading(false)
        return
      }
      try {
        setLoading(true)
        setError(null)
        const result = await config.getFn(rawMaterialId)
        setData(result)
        setExists(true)
      } catch (err: unknown) {
        const status =
          (err as { status?: number })?.status ??
          (err as { response?: { status?: number } })?.response?.status
        // 404 = not created yet; 500 = backend bug when no data exists (treat as empty)
        if (status === 404 || status === 500) {
          setData(null)
          setExists(false)
          setError(null)
        } else {
          setError(err instanceof Error ? err : new Error(config.errorMessage))
          setData(null)
          setExists(false)
        }
      } finally {
        setLoading(false)
      }
    }, [rawMaterialId])

    useEffect(() => {
      refetch()
    }, [refetch])

    const createOrUpdate = async (payload: TCreate | TUpdate): Promise<TResponse> => {
      if (exists) {
        const updated = await config.updateFn(rawMaterialId, payload as TUpdate)
        setData(updated)
        return updated
      } else {
        const created = await config.createFn(rawMaterialId, payload as TCreate)
        setData(created)
        setExists(true)
        return created
      }
    }

    const remove = async (): Promise<void> => {
      await config.deleteFn(rawMaterialId)
      setData(null)
      setExists(false)
    }

    return { data, loading, error, exists, refetch, createOrUpdate, remove }
  }
}
