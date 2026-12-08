import { useEffect, useState, useCallback } from "react"
import {
  type RawMaterialSpmStatusResponse,
  type SpmStatusResponse,
  type CreateRawMaterialSpmStatusRequest,
  type UpdateRawMaterialSpmStatusRequest,
  getMicroplasticAssessment,
  createMicroplasticAssessment,
  updateMicroplasticAssessment,
  deleteMicroplasticAssessment,
  getAllSpmStatuses,
} from "../api/microplastic-assessment"

export function useMicroplasticAssessment(rawMaterialId: string) {
  const [assessment, setAssessment] = useState<RawMaterialSpmStatusResponse | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)
  const [exists, setExists] = useState(false)

  const fetchAssessment = useCallback(async () => {
    if (!rawMaterialId) {
      setLoading(false)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const data = await getMicroplasticAssessment(rawMaterialId)
      setAssessment(data)
      setExists(true)
    } catch (err: any) {
      const status = err?.status ?? err?.response?.status
      if (status === 404) {
        setAssessment(null)
        setExists(false)
        setError(null)
      } else {
        if (err instanceof Error) {
          setError(err)
        } else {
          setError(new Error("Failed to fetch microplastic assessment"))
        }
        setAssessment(null)
        setExists(false)
      }
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  useEffect(() => {
    fetchAssessment()
  }, [fetchAssessment])

  const createOrUpdateAssessment = async (
    data: CreateRawMaterialSpmStatusRequest | UpdateRawMaterialSpmStatusRequest
  ): Promise<RawMaterialSpmStatusResponse> => {
    if (exists) {
      const updated = await updateMicroplasticAssessment(rawMaterialId, data)
      setAssessment(updated)
      return updated
    } else {
      const created = await createMicroplasticAssessment(
        rawMaterialId,
        data as CreateRawMaterialSpmStatusRequest
      )
      setAssessment(created)
      setExists(true)
      return created
    }
  }

  const removeAssessment = async (): Promise<void> => {
    await deleteMicroplasticAssessment(rawMaterialId)
    setAssessment(null)
    setExists(false)
  }

  return {
    assessment,
    loading,
    error,
    exists,
    refetch: fetchAssessment,
    createOrUpdateAssessment,
    removeAssessment,
  }
}

export function useSpmStatuses() {
  const [spmStatuses, setSpmStatuses] = useState<SpmStatusResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchSpmStatuses = async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getAllSpmStatuses()
      setSpmStatuses(data)
    } catch (err) {
      if (err instanceof Error) {
        setError(err)
      }
      setSpmStatuses([])
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchSpmStatuses()
  }, [])

  return {
    spmStatuses,
    loading,
    error,
    refetch: fetchSpmStatuses,
  }
}
