import { useEffect, useState, useCallback } from "react"
import {
  type ConditionsOfUseResponse,
  type CreateConditionsOfUseRequest,
  type UpdateConditionsOfUseRequest,
  getConditionsOfUse,
  createConditionsOfUse,
  updateConditionsOfUse,
  deleteConditionsOfUse,
} from "../api/conditions-of-use"

export function useConditionsOfUse(rawMaterialId: string) {
  const [conditions, setConditions] = useState<ConditionsOfUseResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  const fetchConditions = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const data = await getConditionsOfUse(rawMaterialId)
      setConditions(data)
      setExists(true)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setConditions(null)
        setExists(false)
        setError(null)
      } else {
        if (err instanceof Error) {
          setError(err)
        } else {
          setError(new Error("Failed to fetch conditions of use"))
        }
        setConditions(null)
        setExists(false)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchConditions()
  }, [fetchConditions])

  const createOrUpdateConditions = async (
    data: CreateConditionsOfUseRequest | UpdateConditionsOfUseRequest
  ): Promise<ConditionsOfUseResponse> => {
    if (exists) {
      const updated = await updateConditionsOfUse(rawMaterialId, data)
      setConditions(updated)
      return updated
    } else {
      const created = await createConditionsOfUse(
        rawMaterialId,
        data as CreateConditionsOfUseRequest
      )
      setConditions(created)
      setExists(true)
      return created
    }
  }

  const removeConditions = async (): Promise<void> => {
    await deleteConditionsOfUse(rawMaterialId)
    setConditions(null)
    setExists(false)
  }

  return {
    conditions,
    loading,
    error,
    exists,
    refetch: fetchConditions,
    createOrUpdateConditions,
    removeConditions,
  }
}
