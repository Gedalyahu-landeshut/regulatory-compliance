/**
 * Utility functions for Impurities Management
 */

import type { Impurity, ImpurityOption, ConcentrationValue } from "../types"

/**
 * Formats an impurity for display in dropdowns/selectors
 */
export function formatImpurityOption(impurity: Impurity): ImpurityOption {
  const casNumbers = impurity.casNumbers || []
  return {
    value: impurity.id,
    label: casNumbers.length > 0
      ? `${impurity.name} (CAS: ${casNumbers[0]}${casNumbers.length > 1 ? `, +${casNumbers.length - 1} more` : ""})`
      : impurity.name,
    casNumbers: impurity.casNumbers,
  }
}

/**
 * Formats concentration value for display
 */
export function formatConcentration(
  concentration: ConcentrationValue | null | undefined
): string {
  if (!concentration) {
    return "—"
  }
  return `${concentration.value} ${concentration.unit}`
}

/**
 * Searches impurities by name or CAS numbers
 */
export function searchImpurities(
  impurities: Impurity[],
  searchTerm: string
): Impurity[] {
  if (!searchTerm.trim()) {
    return impurities
  }

  const term = searchTerm.toLowerCase().trim()

  return impurities.filter((impurity) => {
    const nameMatch = impurity.name.toLowerCase().includes(term)
    const casMatch = (impurity.casNumbers || []).some((cas) =>
      cas.toLowerCase().includes(term)
    )
    return nameMatch || casMatch
  })
}

/**
 * Checks if a concentration value is empty (null/undefined) vs zero
 */
export function isConcentrationEmpty(
  concentration: ConcentrationValue | null | undefined
): boolean {
  return !concentration || concentration.value === undefined
}

/**
 * Validates CAS number format
 */
export function isValidCasNumber(cas: string): boolean {
  if (!cas || cas.trim() === "") return true // Optional field
  return /^\d{2,7}-\d{2}-\d$/.test(cas.trim())
}

/**
 * Formats date for display
 */
export function formatDate(date: Date | string): string {
  const d = typeof date === "string" ? new Date(date) : date
  return new Intl.DateTimeFormat("en-US", {
    year: "numeric",
    month: "short",
    day: "numeric",
  }).format(d)
}

/**
 * Checks for duplicate impurity + restriction list combination
 */
export function isDuplicateRestriction(
  impurityId: string,
  restrictionList: string,
  restrictions: { id: string; impurityId: string; restrictionList: string }[],
  excludeId?: string
): boolean {
  return restrictions.some(
    (r) =>
      r.impurityId === impurityId &&
      r.restrictionList === restrictionList &&
      (excludeId === undefined || r.id !== excludeId)
  )
}

/**
 * Checks if a restriction has advanced data (concentration or applications)
 * Used to display indicator icon in simplified view
 */
export function hasAdvancedRestrictionData(restriction: {
  maxConcentration?: { value: number; unit: string } | null
  applicationsAndUses?: string[]
}): boolean {
  const hasConcentration: boolean =
    restriction.maxConcentration !== null &&
    restriction.maxConcentration !== undefined

  const hasApplications: boolean =
    !!(restriction.applicationsAndUses && restriction.applicationsAndUses.length > 0)

  return hasConcentration || hasApplications
}
