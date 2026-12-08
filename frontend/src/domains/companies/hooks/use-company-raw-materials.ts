"use client"

import { useState, useEffect, useCallback } from "react"
import type { CompanyRawMaterialEntry } from "@/domains/companies/types"
import { getRawMaterialsByCompanyId } from "@/domains/companies/api/companies"

interface UseCompanyRawMaterialsReturn {
  rawMaterials: CompanyRawMaterialEntry[]
  loading: boolean
  error: Error | null
}

export function useCompanyRawMaterials(
  companyId: string
): UseCompanyRawMaterialsReturn {
  const [rawMaterials, setRawMaterials] = useState<CompanyRawMaterialEntry[]>(
    []
  )
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchRawMaterials = useCallback(async () => {
    if (!companyId) return
    try {
      setError(null)
      const data = await getRawMaterialsByCompanyId(companyId)
      setRawMaterials(data)
    } catch (err) {
      const e =
        err instanceof Error ? err : new Error("Failed to load raw materials")
      setError(e)
    } finally {
      setLoading(false)
    }
  }, [companyId])

  useEffect(() => {
    fetchRawMaterials()
  }, [fetchRawMaterials])

  return { rawMaterials, loading, error }
}
