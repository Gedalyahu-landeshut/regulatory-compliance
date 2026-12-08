"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getIdentification,
  updateIdentification,
  type IdentificationData,
  type AuditInfo,
} from "../../../api/substances"

export function useIdentification(substanceId: string) {
  const [data, setData] = useState<IdentificationData | null>(null)
  const [audit, setAudit] = useState<AuditInfo | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  const fetchData = useCallback(async () => {
    // Skip fetching for new substances
    if (isNewSubstance) {
      setData(null)
      setAudit(null)
      setLoading(false)
      setError(null)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getIdentification(substanceId)
      setData(response.data)
      setAudit(response.audit)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch identification"))
      setData(null)
      setAudit(null)
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  const update = useCallback(
    async (updates: Partial<IdentificationData>) => {
      const response = await updateIdentification(substanceId, updates)
      setData(response.data)
      setAudit(response.audit)
      // Return response with added substanceId for redirect after creation
      return { ...response, substanceId: response.substanceId }
    },
    [substanceId]
  )

  return {
    data,
    audit,
    loading,
    error,
    refetch: fetchData,
    update,
  }
}
