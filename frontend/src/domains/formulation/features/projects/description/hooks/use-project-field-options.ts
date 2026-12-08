// src/domains/formulation/features/projects/description/hooks/use-project-field-options.ts
"use client"

// Option lists for the Regulatory, Pricing and Samples edit forms (MP-729), read from the
// admin-managed reference data. Each hook loads only while `enabled` is true (the card is
// in edit mode); read mode shows the names the project response already carries.
//
// Only active entries are offered. A value the project already holds is kept in the list
// even when it has since been deactivated, shown greyed (`active: false`) so it stays
// visible and can be removed — the server keeps an already-saved value without
// re-checking it, and refuses only a newly chosen inactive one.

import * as React from "react"
import { getApplicationsAndUse } from "@/domains/impurities/api/applications-and-use"
import { getCountries } from "@/domains/raw-materials/api/country-origins"
import { getCurrencies } from "@/domains/raw-materials/api/currencies"
import { getUnitTypes } from "@/domains/raw-materials/api/unit-types"
import { getUnits } from "@/domains/raw-materials/api/units"
import {
  BULK_WEIGHT_UNIT_TYPE_CODE,
  SAMPLE_QUANTITY_UNIT_TYPE_CODE,
} from "../../lib/project-detail-fields"

export interface FieldOption {
  value: string
  label: string
  /** `false` for a saved value that is no longer active: shown greyed, cannot be picked again. */
  active?: boolean
}

interface OnDemandState<T> {
  data: T | null
  loading: boolean
  error: Error | null
}

/** Runs `load` each time `enabled` becomes true. `load` must be a stable (module-level) function. */
function useOnDemand<T>(enabled: boolean, load: () => Promise<T>): OnDemandState<T> {
  const [state, setState] = React.useState<OnDemandState<T>>({
    data: null,
    loading: false,
    error: null,
  })

  React.useEffect(() => {
    if (!enabled) return
    let cancelled = false
    setState((prev) => ({ ...prev, loading: true, error: null }))
    load()
      .then((data) => {
        if (!cancelled) setState({ data, loading: false, error: null })
      })
      .catch((e: unknown) => {
        // The apiClient interceptor has already shown the error.
        if (!cancelled) {
          setState((prev) => ({
            ...prev,
            loading: false,
            error: e instanceof Error ? e : new Error("Failed to load the list"),
          }))
        }
      })
    return () => {
      cancelled = true
    }
  }, [enabled, load])

  return state
}

/** Adds each saved value missing from the active list as a greyed option. */
function withSavedOptions(active: FieldOption[], saved: FieldOption[]): FieldOption[] {
  const known = new Set(active.map((o) => o.value))
  const missing = saved
    .filter((o) => !known.has(o.value))
    .map((o) => ({ ...o, active: false }))
  return [...active, ...missing]
}

// ── Regulatory: applications/uses + target markets ─────────────────────────

async function loadRegulatoryLists() {
  const [applicationUses, countries] = await Promise.all([getApplicationsAndUse(), getCountries()])
  return { applicationUses, countries }
}

export function useRegulatoryOptions(
  enabled: boolean,
  saved: { applicationUses: FieldOption[]; targetMarkets: FieldOption[] },
) {
  const { data, loading, error } = useOnDemand(enabled, loadRegulatoryLists)

  const applicationUseOptions = React.useMemo(() => {
    const active = (data?.applicationUses ?? [])
      .filter((a) => a.active === true)
      .map((a) => ({ value: a.id, label: a.name }))
      .sort((a, b) => a.label.localeCompare(b.label))
    return withSavedOptions(active, saved.applicationUses)
  }, [data, saved.applicationUses])

  const targetMarketOptions = React.useMemo(() => {
    const active = (data?.countries ?? [])
      .filter((c) => c.active === true)
      .map((c) => ({ value: c.code, label: `${c.name} (${c.code})` }))
    return withSavedOptions(active, saved.targetMarkets)
  }, [data, saved.targetMarkets])

  return { applicationUseOptions, targetMarketOptions, loading, error }
}

// ── Pricing: currencies ────────────────────────────────────────────────────

export function useCurrencyOptions(enabled: boolean, saved: FieldOption | null) {
  const { data, loading, error } = useOnDemand(enabled, getCurrencies)

  const currencyOptions = React.useMemo(() => {
    const active = (data ?? [])
      .filter((c) => c.active === true)
      .map((c) => ({ value: c.code, label: `${c.code} — ${c.name}` }))
    return withSavedOptions(active, saved ? [saved] : [])
  }, [data, saved])

  return { currencyOptions, loading, error }
}

// ── Samples: Count units and Weight units ──────────────────────────────────

async function loadSampleUnits() {
  const [units, unitTypes] = await Promise.all([
    getUnits(0, 500),
    getUnitTypes({ codes: [SAMPLE_QUANTITY_UNIT_TYPE_CODE, BULK_WEIGHT_UNIT_TYPE_CODE] }),
  ])
  return { units, unitTypes }
}

export function useSampleUnitOptions(
  enabled: boolean,
  saved: { sampleQuantityUnit: FieldOption | null; bulkWeightUnit: FieldOption | null },
) {
  const { data, loading, error } = useOnDemand(enabled, loadSampleUnits)

  const { countUnitOptions, weightUnitOptions } = React.useMemo(() => {
    const unitsOfType = (typeCode: string): FieldOption[] => {
      // Match the unit type on its code, never its name; an inactive type offers no units.
      const typeIds = new Set(
        (data?.unitTypes ?? [])
          .filter((t) => t.code === typeCode && t.active === true)
          .map((t) => t.id),
      )
      return (data?.units ?? [])
        .filter((u) => u.active === true && typeIds.has(u.unitTypeId))
        .map((u) => ({ value: u.id, label: `${u.name} (${u.code})` }))
    }
    return {
      countUnitOptions: withSavedOptions(
        unitsOfType(SAMPLE_QUANTITY_UNIT_TYPE_CODE),
        saved.sampleQuantityUnit ? [saved.sampleQuantityUnit] : [],
      ),
      weightUnitOptions: withSavedOptions(
        unitsOfType(BULK_WEIGHT_UNIT_TYPE_CODE),
        saved.bulkWeightUnit ? [saved.bulkWeightUnit] : [],
      ),
    }
  }, [data, saved.sampleQuantityUnit, saved.bulkWeightUnit])

  return { countUnitOptions, weightUnitOptions, loading, error }
}
