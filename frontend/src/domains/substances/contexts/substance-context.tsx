"use client"

import * as React from "react"
import type { Substance } from "@/domains/substances/types"
import { getSubstanceById } from "@/domains/substances/api/substances"

interface SubstanceContextValue {
  substance: Substance | null
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

const SubstanceContext = React.createContext<SubstanceContextValue | undefined>(
  undefined
)

interface SubstanceProviderProps {
  substanceId: string
  children: React.ReactNode
}

export function SubstanceProvider({
  substanceId,
  children,
}: SubstanceProviderProps) {
  const [substance, setSubstance] = React.useState<Substance | null>(null)
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  const fetchSubstance = React.useCallback(async () => {
    try {
      setLoading(true)
      setError(null)

      const data = await getSubstanceById(substanceId)

      if (!data) {
        throw new Error("Substance not found")
      }

      setSubstance(data)
    } catch (err) {
      setError(err instanceof Error ? err : new Error("Failed to fetch substance"))
      setSubstance(null)
    } finally {
      setLoading(false)
    }
  }, [substanceId])

  // Fetch on mount and when substanceId changes
  React.useEffect(() => {
    fetchSubstance()
  }, [fetchSubstance])

  const value = React.useMemo(
    () => ({
      substance,
      loading,
      error,
      refetch: fetchSubstance,
    }),
    [substance, loading, error, fetchSubstance]
  )

  return (
    <SubstanceContext.Provider value={value}>
      {children}
    </SubstanceContext.Provider>
  )
}

/**
 * Hook to use substance context
 *
 * Must be used within a SubstanceProvider
 *
 * @returns SubstanceContextValue
 * @throws Error if used outside SubstanceProvider
 */
export function useSubstanceContext(): SubstanceContextValue {
  const context = React.useContext(SubstanceContext)

  if (context === undefined) {
    throw new Error("useSubstanceContext must be used within a SubstanceProvider")
  }

  return context
}
