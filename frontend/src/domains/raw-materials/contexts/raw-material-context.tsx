"use client"

import * as React from "react"
import type { RawMaterial } from "@/domains/raw-materials/models"
import { getRawMaterialById } from "@/domains/raw-materials/api/raw-materials"

interface RawMaterialContextValue {
  rawMaterial: RawMaterial | null
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

const RawMaterialContext = React.createContext<RawMaterialContextValue | undefined>(
  undefined
)

export function RawMaterialProvider({
  rawMaterialId,
  children,
}: {
  rawMaterialId: string
  children: React.ReactNode
}) {
  const [rawMaterial, setRawMaterial] = React.useState<RawMaterial | null>(null)
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  const fetchRawMaterial = React.useCallback(async () => {
    try {
      setLoading(true)
      setError(null)
      const data = await getRawMaterialById(rawMaterialId)
      if (!data) throw new Error("Raw material not found")
      setRawMaterial(data)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch raw material"))
      setRawMaterial(null)
    } finally {
      setLoading(false)
    }
  }, [rawMaterialId])

  React.useEffect(() => {
    fetchRawMaterial()
  }, [fetchRawMaterial])

  const value = React.useMemo(
    () => ({ rawMaterial, loading, error, refetch: fetchRawMaterial }),
    [rawMaterial, loading, error, fetchRawMaterial]
  )

  return (
    <RawMaterialContext.Provider value={value}>
      {children}
    </RawMaterialContext.Provider>
  )
}

export function useRawMaterialContext() {
  const context = React.useContext(RawMaterialContext)
  if (context === undefined) {
    throw new Error("useRawMaterialContext must be used within RawMaterialProvider")
  }
  return context
}
