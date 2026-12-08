/**
 * Hook for managing the allergen entry form state.
 *
 * Handles:
 * - Merging master allergen list with existing composition allergens
 * - Tracking percentage changes and dirty state
 * - Real-time allergen group summary calculations
 * - Generating save operations (add/update/delete)
 */

import { useCallback, useMemo, useState } from "react"
import type { AllergenSubstance } from "./use-allergen-substances"
import type {
  AllergenCompositionResponse,
  AddSubstanceRequest,
  UpdateAllergenRequest,
} from "@/domains/raw-materials/api/composition"
import type { SubstanceIdentifier } from "@/domains/substances/types"

// ============================================================================
// Types
// ============================================================================

/**
 * Internal form state for each allergen row in the dialog.
 */
export interface AllergenEntry {
  /** Substance ID from master table */
  substanceId: string
  /** INCI Name (EU) for display */
  inciNameEu: string
  /** INCI Name (US) for display */
  inciNameUs: string
  /** All available identifiers from master */
  identifiers: SubstanceIdentifier[]
  /** Selected identifier ID for this entry */
  selectedIdentifierId: string | null
  /** Allergen group names for grouping */
  allergenGroupNames: string[]
  /** Current percentage value (string for form input) */
  percentageUsed: string
  /**
   * Stored minimum percentage, when the row already exists in the composition.
   *
   * MP-731: this dialog edits only the % used, so the only way it can breach the
   * min <= used <= max rule is against a min/max already stored on an existing row. Carried here
   * so the row can be checked before the request goes out; `undefined` for a row that is not in
   * the composition yet, which therefore has no min or max to breach.
   */
  percentageMin?: number
  /** Stored maximum percentage, when the row already exists in the composition. See `percentageMin`. */
  percentageMax?: number
  /** True if already exists in composition */
  isExisting: boolean
  /** Composition entry ID if existing */
  existingId?: string
  /** Original percentage value (for change detection) */
  originalPercentage: string
}

/**
 * Allergen group summary for the totals table.
 */
export interface AllergenGroupSummary {
  /** Group name (e.g., "26 Allergens") */
  name: string
  /** Total concentration sum from all substances in this group */
  totalConcentration: number
}

/**
 * Changes to save - categorized by operation type.
 */
export interface ChangesToSave {
  /** New allergens to add (% > 0 and not existing) */
  toAdd: AddSubstanceRequest[]
  /** Existing allergens to update (% changed and % > 0) */
  toUpdate: { id: string; request: UpdateAllergenRequest }[]
  /** Existing allergens to delete (% = 0 or empty) */
  toDelete: string[]
}

export interface UseAllergenEntryFormReturn {
  /** All allergen entries (merged from master + existing) */
  entries: AllergenEntry[]
  /** Number of entries with unsaved changes */
  dirtyCount: number
  /** True if any entry has changes */
  hasChanges: boolean
  /** Real-time allergen group summaries */
  groupSummaries: AllergenGroupSummary[]
  /** Update percentage for a specific entry */
  setPercentage: (substanceId: string, value: string) => void
  /** Update selected identifier for a specific entry */
  setIdentifier: (substanceId: string, identifierId: string) => void
  /** Reset form to initial state */
  resetForm: () => void
  /** Get categorized changes for save operation */
  getChangesToSave: () => ChangesToSave
}

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Validate percentage input value.
 * Returns null if valid, error message if invalid.
 */
export function validatePercentage(value: string): string | null {
  if (value === "") return null // Empty is valid (means no entry)

  const num = parseFloat(value)
  if (isNaN(num)) return "Must be a valid number"
  if (num < 0) return "Cannot be negative"
  if (num > 100) return "Cannot exceed 100%"

  // Check decimal places
  const parts = value.split(".")
  if (parts[1] && parts[1].length > 6) return "Maximum 6 decimal places"

  return null
}

/**
 * True when the row's % used differs from what is stored.
 *
 * The one definition of "dirty" for this dialog, used by `dirtyCount` (the unsaved-changes badge),
 * by `getChangesToSave` (which skips every row this returns `false` for, so an untouched row is
 * never submitted) and — MP-731 — by the dialog's Save gate, which may only block on rows the user
 * actually edited. Those three must agree: a row that cannot be submitted cannot be refused
 * either, by this screen or by the server.
 *
 * Compared trimmed, matching the write path.
 */
export function isAllergenEntryDirty(row: {
  percentageUsed: string
  originalPercentage: string
}): boolean {
  return row.percentageUsed.trim() !== row.originalPercentage.trim()
}

/**
 * Merge master allergen substances with existing composition allergens.
 * Pre-fills percentages for existing entries.
 */
function mergeAllergenData(
  masterSubstances: AllergenSubstance[],
  existingAllergens: AllergenCompositionResponse[]
): AllergenEntry[] {
  // Create lookup map for existing allergens by substanceId
  const existingMap = new Map<string, AllergenCompositionResponse>()
  existingAllergens.forEach((allergen) => {
    existingMap.set(allergen.substanceId, allergen)
  })

  // Merge master list with existing data
  return masterSubstances.map((substance) => {
    const existing = existingMap.get(substance.id)

    if (existing) {
      // Entry exists in composition - pre-fill data
      return {
        substanceId: substance.id,
        inciNameEu: substance.inciNameEu,
        inciNameUs: substance.inciNameUs,
        identifiers: substance.identifiers,
        selectedIdentifierId: existing.selectedIdentifierId,
        allergenGroupNames: substance.allergenGroupNames,
        percentageUsed: existing.percentageUsed.toString(),
        percentageMin: existing.percentageMin,
        percentageMax: existing.percentageMax,
        isExisting: true,
        existingId: existing.id,
        originalPercentage: existing.percentageUsed.toString(),
      }
    } else {
      // New entry - auto-select first identifier if available
      return {
        substanceId: substance.id,
        inciNameEu: substance.inciNameEu,
        inciNameUs: substance.inciNameUs,
        identifiers: substance.identifiers,
        selectedIdentifierId: substance.identifiers[0]?.id ?? null,
        allergenGroupNames: substance.allergenGroupNames,
        percentageUsed: "",
        // No stored row yet, so no min/max to measure the typed % used against.
        percentageMin: undefined,
        percentageMax: undefined,
        isExisting: false,
        existingId: undefined,
        originalPercentage: "",
      }
    }
  })
}

/**
 * Calculate allergen group summaries from current entries.
 * Sums percentages by group name.
 */
function calculateGroupSummaries(entries: AllergenEntry[]): AllergenGroupSummary[] {
  const groupTotals = new Map<string, number>()

  for (const entry of entries) {
    const percentage = parseFloat(entry.percentageUsed) || 0
    if (percentage === 0) continue

    for (const groupName of entry.allergenGroupNames) {
      groupTotals.set(groupName, (groupTotals.get(groupName) ?? 0) + percentage)
    }
  }

  return Array.from(groupTotals.entries())
    .map(([name, totalConcentration]) => ({ name, totalConcentration }))
    .sort((a, b) => a.name.localeCompare(b.name))
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Create a stable key for the source data to detect changes.
 * Uses JSON serialization for deep comparison.
 */
function createSourceKey(
  substances: AllergenSubstance[],
  allergens: AllergenCompositionResponse[]
): string {
  // Create a lightweight key based on IDs and key values
  const substanceIds = substances.map((s) => s.id).join(",")
  const allergenData = allergens
    .map((a) => `${a.id}:${a.percentageUsed}`)
    .join(",")
  return `${substanceIds}|${allergenData}`
}

/**
 * Manages form state for the allergen entry dialog.
 *
 * Uses a modifications map to track changes from the base merged data,
 * avoiding setState in effects which can cause cascading renders.
 *
 * @param allergenSubstances - Master list of all allergen substances
 * @param existingAllergens - Current allergens in the composition
 */
export function useAllergenEntryForm(
  allergenSubstances: AllergenSubstance[],
  existingAllergens: AllergenCompositionResponse[]
): UseAllergenEntryFormReturn {
  // Create a stable key for the source data
  const sourceKey = useMemo(
    () => createSourceKey(allergenSubstances, existingAllergens),
    [allergenSubstances, existingAllergens]
  )

  // Track modifications separately from base data
  // Key: substanceId, Value: { percentageUsed?, selectedIdentifierId? }
  // The modifications map is reset when sourceKey changes (via key prop on parent)
  const [modifications, setModifications] = useState<
    Map<string, { percentageUsed?: string; selectedIdentifierId?: string }>
  >(new Map())

  // Track the last source key to detect changes
  const [lastSourceKey, setLastSourceKey] = useState(sourceKey)

  // When source data changes, clear modifications
  // This is a valid pattern: updating state based on props
  if (sourceKey !== lastSourceKey) {
    setLastSourceKey(sourceKey)
    if (modifications.size > 0) {
      setModifications(new Map())
    }
  }

  // Compute base entries from source data (memoized, no side effects)
  const baseEntries = useMemo(
    () => mergeAllergenData(allergenSubstances, existingAllergens),
    [allergenSubstances, existingAllergens]
  )

  // Apply modifications to base entries
  const entries = useMemo(() => {
    if (modifications.size === 0) return baseEntries

    return baseEntries.map((entry) => {
      const mod = modifications.get(entry.substanceId)
      if (!mod) return entry

      return {
        ...entry,
        percentageUsed: mod.percentageUsed ?? entry.percentageUsed,
        selectedIdentifierId: mod.selectedIdentifierId ?? entry.selectedIdentifierId,
      }
    })
  }, [baseEntries, modifications])

  // Update percentage for a specific entry
  const setPercentage = useCallback((substanceId: string, value: string) => {
    setModifications((prev) => {
      const next = new Map(prev)
      const existing = next.get(substanceId) ?? {}
      next.set(substanceId, { ...existing, percentageUsed: value })
      return next
    })
  }, [])

  // Update identifier for a specific entry
  const setIdentifier = useCallback((substanceId: string, identifierId: string) => {
    setModifications((prev) => {
      const next = new Map(prev)
      const existing = next.get(substanceId) ?? {}
      next.set(substanceId, { ...existing, selectedIdentifierId: identifierId })
      return next
    })
  }, [])

  // Reset form to initial state
  const resetForm = useCallback(() => {
    setModifications(new Map())
  }, [])

  // Calculate dirty entries (percentage changed from original)
  const dirtyCount = useMemo(() => {
    return entries.filter(isAllergenEntryDirty).length
  }, [entries])

  // Check if any changes exist
  const hasChanges = dirtyCount > 0

  // Calculate real-time group summaries
  const groupSummaries = useMemo(
    () => calculateGroupSummaries(entries),
    [entries]
  )

  // Generate categorized changes for save operation
  const getChangesToSave = useCallback((): ChangesToSave => {
    const toAdd: AddSubstanceRequest[] = []
    const toUpdate: { id: string; request: UpdateAllergenRequest }[] = []
    const toDelete: string[] = []

    for (const entry of entries) {
      const currentValue = entry.percentageUsed.trim()
      const currentNum = parseFloat(currentValue) || 0
      const hasChanged = isAllergenEntryDirty(entry)

      if (!hasChanged) {
        // No change - skip
        continue
      }

      if (!entry.isExisting) {
        // New entry
        if (currentNum > 0) {
          // Add to composition
          toAdd.push({
            substanceId: entry.substanceId,
            selectedIdentifierId: entry.selectedIdentifierId ?? undefined,
            percentageUsed: currentNum,
            includeInMainIngredients: false, // Always route to allergen table
          })
        }
        // If currentNum <= 0 and not existing, skip (no action needed)
      } else {
        // Existing entry
        if (currentNum > 0) {
          // Update existing.
          //
          // MP-731: the three percentages are a replacement server-side — each is written as sent
          // and an omitted one clears the column — so the row's stored min and max have to travel
          // with the typed % used. Sending only the % used would wipe the % Min / % Max of every
          // row this dialog saves, which is exactly the range the Save gate measures the typed
          // value against.
          toUpdate.push({
            id: entry.existingId!,
            request: {
              percentageUsed: currentNum,
              percentageMin: entry.percentageMin ?? null,
              percentageMax: entry.percentageMax ?? null,
              selectedIdentifierId: entry.selectedIdentifierId ?? undefined,
            },
          })
        } else {
          // Delete existing (empty or zero)
          toDelete.push(entry.existingId!)
        }
      }
    }

    return { toAdd, toUpdate, toDelete }
  }, [entries])

  return {
    entries,
    dirtyCount,
    hasChanges,
    groupSummaries,
    setPercentage,
    setIdentifier,
    resetForm,
    getChangesToSave,
  }
}
