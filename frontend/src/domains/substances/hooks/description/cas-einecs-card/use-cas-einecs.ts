"use client"

import { useState, useEffect, useCallback } from "react"
import {
  getCasEinecs,
  updateCasEinecs,
  type CasEinecsData,
  type CasEinecsResponse,
  type SubstanceIdentifier,
  type AuditInfo,
} from "../../../api/cas-einecs"

/**
 * useCasEinecs Hook
 *
 * Manages CAS/EINECS identifier data fetching and updates
 * - Fetches from dedicated /v1/substances/{id}/identifiers endpoint
 * - Tracks original IDs to detect new vs existing pairs
 * - Smart updates: UPDATE existing (preserve audit), CREATE new, DELETE removed
 * - Handles loading, error, and audit state
 */
export function useCasEinecs(substanceId: string) {
  const [data, setData] = useState<CasEinecsData | null>(null)
  const [audit, setAudit] = useState<AuditInfo | null>(null)
  const [originalIds, setOriginalIds] = useState<Set<string>>(new Set())
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const isNewSubstance = substanceId === "new"

  const fetchData = useCallback(async () => {
    // Skip fetching for new substances
    if (isNewSubstance) {
      setData(null)
      setAudit(null)
      setOriginalIds(new Set())
      setLoading(false)
      setError(null)
      return
    }

    try {
      setLoading(true)
      setError(null)
      const response = await getCasEinecs(substanceId)
      setData(response.data)
      setAudit(response.audit)

      // Track original IDs to detect new vs existing pairs during updates
      const ids = new Set(response.data.casEinecsPairs.map((pair) => pair.id))
      setOriginalIds(ids)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch CAS/EINECS"))
      setData(null)
      setAudit(null)
      setOriginalIds(new Set())
    } finally {
      setLoading(false)
    }
  }, [substanceId, isNewSubstance])

  useEffect(() => {
    fetchData()
  }, [fetchData])

  /**
   * Update identifiers using smart batch operation
   *
   * The update function intelligently:
   * 1. UPDATES existing identifiers (preserves original createdDate/createdBy)
   * 2. CREATES new identifier pairs (generates new createdDate/createdBy)
   * 3. DELETES removed pairs (if user deleted any)
   *
   * This preserves the audit trail for edited identifiers while properly tracking new ones.
   *
   * @param identifiers - Array of SubstanceIdentifier objects with casNumbers and einecsNumbers
   *   - IDs from original fetch: Will be UPDATED
   *   - New IDs (crypto.randomUUID()): Will be CREATED
   *   - Missing from form: Will be DELETED
   * @returns Updated CasEinecsResponse with new identifiers and audit info
   *
   * @example
   * // User edited existing ID "abc-123" to add more CAS numbers
   * // + Added a new pair (with new UUID)
   * update([
   *   { id: "abc-123", casNumbers: ["50-50-0", "40-40-0"], einecsNumbers: [...] },  // UPDATE
   *   { id: "xyz-789", casNumbers: ["60-60-0"], einecsNumbers: [...] }  // CREATE
   * ])
   */
  const update = useCallback(
    async (identifiers: SubstanceIdentifier[]) => {
      const response = await updateCasEinecs(substanceId, identifiers, originalIds)
      setData(response.data)
      setAudit(response.audit)

      // Update tracked original IDs with the new set of IDs
      const newIds = new Set(response.data.casEinecsPairs.map((pair) => pair.id))
      setOriginalIds(newIds)

      return response
    },
    [substanceId, originalIds]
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
