"use client"

import { useState, useEffect, useMemo } from "react"
import type { ImpurityRestriction } from "../types"

interface UseRestrictionsModeOptions {
  restrictions: ImpurityRestriction[]
  impurityId: string
}

interface UseRestrictionsModeResult {
  isAdvancedMode: boolean
  setIsAdvancedMode: (advanced: boolean) => void
  hasAdvancedData: boolean
  shouldForceAdvanced: boolean
}

/**
 * Helper to get initial mode from localStorage (client-side only)
 */
function getInitialMode(impurityId: string, hasAdvancedData: boolean): boolean {
  if (typeof window === "undefined") return hasAdvancedData

  const storageKey = `impurity-restrictions-mode-${impurityId}`
  const savedMode = localStorage.getItem(storageKey)

  if (savedMode !== null) {
    return savedMode === "advanced"
  }
  return hasAdvancedData
}

/**
 * Custom hook to manage restrictions view mode (Simplified vs Advanced)
 *
 * Smart detection logic:
 * - Detects if any restriction has advanced data (concentration or applications)
 * - Auto-switches to Advanced mode if data is detected
 * - Persists user's mode preference in localStorage per impurity
 * - Allows manual override by user
 */
export function useRestrictionsMode({
  restrictions,
  impurityId,
}: UseRestrictionsModeOptions): UseRestrictionsModeResult {
  // Derive hasAdvancedData from restrictions (Pattern 3: Derive state)
  const hasAdvancedData = useMemo(
    () =>
      restrictions.some(
        (r) =>
          (r.maxConcentration !== null && r.maxConcentration !== undefined) ||
          (r.applicationsAndUses && r.applicationsAndUses.length > 0)
      ),
    [restrictions]
  )

  // Should force advanced mode if data exists
  const shouldForceAdvanced = hasAdvancedData

  // Initialize with lazy state (Pattern 2: Lazy initial state)
  const [isAdvancedMode, setIsAdvancedMode] = useState(() =>
    getInitialMode(impurityId, hasAdvancedData)
  )

  // Force advanced mode when data exists (derived behavior)
  // This is the only effect we need - and it's for forcing mode, not initializing
  const effectiveMode = shouldForceAdvanced ? true : isAdvancedMode

  // Update localStorage when mode changes (side effect for external system)
  useEffect(() => {
    const storageKey = `impurity-restrictions-mode-${impurityId}`
    localStorage.setItem(storageKey, effectiveMode ? "advanced" : "simplified")
  }, [effectiveMode, impurityId])

  // Custom setter that respects the force condition
  const handleSetAdvancedMode = (advanced: boolean) => {
    // If we should force advanced, don't allow setting to false
    if (shouldForceAdvanced && !advanced) return
    setIsAdvancedMode(advanced)
  }

  return {
    isAdvancedMode: effectiveMode,
    setIsAdvancedMode: handleSetAdvancedMode,
    hasAdvancedData,
    shouldForceAdvanced,
  }
}
