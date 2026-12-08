"use client"

import { useState, useEffect } from "react"
import type { VisibilityState } from "@tanstack/react-table"

/**
 * Custom hook for managing column visibility with localStorage persistence
 *
 * @param storageKey - Unique key for localStorage (e.g., "inci-column-visibility")
 * @param defaultVisibility - Optional default visibility state
 * @returns Tuple of [columnVisibility, setColumnVisibility]
 *
 * @example
 * const [columnVisibility, setColumnVisibility] = useColumnVisibility("inci-column-visibility")
 */
export function useColumnVisibility(
  storageKey: string,
  defaultVisibility: VisibilityState = {}
) {
  const [columnVisibility, setColumnVisibility] = useState<VisibilityState>(() => {
    // SSR-safe: Skip localStorage access during server-side rendering
    if (typeof window === "undefined") {
      return defaultVisibility
    }

    try {
      const saved = localStorage.getItem(storageKey)
      if (saved) {
        return JSON.parse(saved)
      }
      return defaultVisibility
    } catch (error) {
      console.error(`Failed to load ${storageKey} from localStorage:`, error)
      return defaultVisibility
    }
  })

  // Save to localStorage whenever visibility changes
  useEffect(() => {
    try {
      localStorage.setItem(storageKey, JSON.stringify(columnVisibility))
    } catch (error) {
      console.error(`Failed to save ${storageKey} to localStorage:`, error)
    }
  }, [storageKey, columnVisibility])

  return [columnVisibility, setColumnVisibility] as const
}
