"use client"

import * as React from "react"

import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/shared/ui/card"
import { ErrorState } from "@/shared/components/states"
import { useSitesReference, useSiteCodes, useUnitsReference } from "@/domains/raw-materials/hooks"
import { useUnitTypesReference } from "@/domains/raw-materials/hooks/code-pricing/use-unit-types-reference"
import { getCompaniesEntries } from "@/domains/companies/api/companies"
import { getCurrencies, type CurrencyResponse } from "@/domains/raw-materials/api/currencies"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { SiteCodeSaveInput } from "@/domains/raw-materials/models"

import { SiteCodesTable } from "./site-codes-table"

// ============================================================================
// Types
// ============================================================================

interface SiteCodesCardProps {
  rawMaterialId: string
  /** Callback when a site code is changed (save or delete) */
  onCodeChange?: () => void
}

// ============================================================================
// Constants
// ============================================================================

/**
 * Unit type codes whose units this card offers in the Standard Price → Price Unit dropdown
 * (MP-656 PO follow-up: "we need to limit the Price Unit to Units of Weight or Unit of
 * Volume, no other units should be allowed").
 *
 * Matched on the unit type's `code`, never on its `name`: `unit_type` is admin-managed
 * reference data, so a type can be renamed at any time while its code stays stable.
 */
const PRICE_UNIT_TYPE_CODES: readonly string[] = ["WEIGHT", "VOLUME"]

// ============================================================================
// Component
// ============================================================================

/**
 * Site-Specific Raw Material Codes Card
 *
 * Displays all available sites with their assigned raw material codes, prices, and units.
 * Allows inline editing of codes, prices, and units per row.
 *
 * Features:
 * - Lists all sites from reference data (fixed rows)
 * - Shows existing codes for this raw material
 * - Inline edit per row (click edit → input → save/cancel), validated with react-hook-form + zod
 * - Several rows may be open for editing at once: each owns its own form, and neither saving
 *   another row nor retrying a reference list re-renders the table from a skeleton, so no open
 *   row loses what has been typed into it
 * - MP-656: Currency and Price Unit are required as soon as a Standard Price is entered
 * - MP-656 (PO follow-up): the Price Unit dropdown only offers units of a weight or volume
 *   unit type; other units stay available everywhere else and are still accepted by the API.
 *   A row that already points at some other unit keeps showing it — narrowing what may be
 *   picked never silently blanks what is stored — and when the narrowing leaves nothing to
 *   pick at all, the card says so instead of just showing an empty dropdown
 * - Because both of those fields are required with a price, an empty Currency dropdown blocks
 *   a save just as an empty Price Unit dropdown does. Each gets its own notice with Retry, and
 *   the two reference lists are fetched independently so one failure cannot empty the other
 * - Delete code functionality
 * - MP-708: an editing row can fill its RM Code from a generated suggestion, which persists
 *   nothing — the row's own Save records it along with the supplier and pricing, and Cancel
 *   discards it. The button is disabled, not hidden, once the field carries a code
 * - Price and Unit columns with full edit support
 */
export function SiteCodesCard({ rawMaterialId, onCodeChange }: SiteCodesCardProps) {
  // Fetch all sites reference data
  const {
    sites,
    loading: loadingSites,
    error: sitesError,
    refetch: refetchSites,
  } = useSitesReference()

  // Fetch site codes for this raw material
  const {
    siteCodes,
    loading: loadingCodes,
    error: codesError,
    refetch: refetchCodes,
    saveCode,
    deleteCode,
  } = useSiteCodes(rawMaterialId)

  // Fetch available units for pricing
  const {
    units,
    loading: loadingUnits,
    error: unitsError,
    refetch: refetchUnits,
  } = useUnitsReference()

  // Fetch unit types, used only to narrow the Price Unit dropdown below
  const {
    unitTypes,
    loading: loadingUnitTypes,
    error: unitTypesError,
    refetch: refetchUnitTypes,
  } = useUnitTypesReference()

  /**
   * Units offered in the Price Unit dropdown: only those belonging to a weight or volume
   * unit type (MP-656 PO follow-up — see PRICE_UNIT_TYPE_CODES).
   *
   * This narrows what this one dropdown *offers*; it does not enforce anything. The shared
   * `useUnitsReference` hook and the backend both still accept any unit, by design — every
   * other screen keeps the full list.
   *
   * Fails closed: if either fetch fails or returns nothing, no allowed type id resolves and
   * the dropdown offers nothing rather than offering forbidden units. An empty dropdown is
   * not self-explanatory, so that state is called out by the notice below — and a row's
   * stored unit still displays regardless, because each row reads the `unitCode` its own
   * association carries rather than looking the id up in any fetched list. That is what
   * keeps failing closed from reading as "this row has no unit".
   */
  const priceUnits = React.useMemo(() => {
    const allowedTypeIds = new Set(
      unitTypes
        .filter((unitType) => PRICE_UNIT_TYPE_CODES.includes(unitType.code))
        .map((unitType) => unitType.id)
    )
    return units.filter((unit) => allowedTypeIds.has(unit.unitTypeId))
  }, [units, unitTypes])

  /**
   * Supplier companies and currencies are fetched by two independent effects, never as one
   * `Promise.all`. They fill two unrelated dropdowns and cost different things when they fail:
   * an empty Supplier dropdown blocks nothing (`siteCodeRowSchema` raises no issue on that
   * field), while an empty Currency dropdown makes every priced row unsaveable, because MP-656
   * requires a currency as soon as a price is set. `Promise.all` settles as a unit, so a
   * companies failure used to empty the Currency dropdown too — a row unsaveable because of a
   * fetch that has nothing to do with currencies.
   *
   * Only the currency failure is surfaced on the card, for the same reason: it is the one that
   * blocks a save. A companies failure already raises the `apiClient` toast and leaves an
   * optional field empty, which is the whole of its cost.
   */
  const [supplierCompanies, setSupplierCompanies] = React.useState<CompaniesResponse[]>([])
  const [currencies, setCurrencies] = React.useState<CurrencyResponse[]>([])
  const [loadingCurrencies, setLoadingCurrencies] = React.useState(true)
  const [currenciesError, setCurrenciesError] = React.useState<Error | null>(null)

  const loadSupplierCompanies = React.useCallback(async () => {
    try {
      const response = await getCompaniesEntries({ companyTypes: ["Supplier"] }, 0, 200, "name", "asc")
      setSupplierCompanies(response.content)
    } catch {
      // `apiClient` has already toasted. The dropdown stays empty; nothing else is affected.
      setSupplierCompanies([])
    }
  }, [])

  const loadCurrencies = React.useCallback(async () => {
    setLoadingCurrencies(true)
    try {
      setCurrencies(await getCurrencies())
      setCurrenciesError(null)
    } catch (err: unknown) {
      setCurrencies([])
      setCurrenciesError(err instanceof Error ? err : new Error("Failed to load currencies"))
    } finally {
      setLoadingCurrencies(false)
    }
  }, [])

  React.useEffect(() => {
    loadSupplierCompanies()
  }, [loadSupplierCompanies])

  React.useEffect(() => {
    loadCurrencies()
  }, [loadCurrencies])

  /**
   * The table's skeleton means "there is nothing to render yet", never "a request is in
   * flight". `SiteCodesTable` early-returns that skeleton instead of its body, which unmounts
   * every `SiteCodeTableRow` and, with it, the react-hook-form instance each editing row owns —
   * so any other row the user had open comes back still in edit mode but blank, its typed input
   * gone. Two things must therefore stay out of this flag:
   *
   * - the reference lists (units, unit types, currencies), which only fill dropdowns; a
   *   notice's Retry refetches them with rows on screen;
   * - a refetch of the rows themselves. `useSiteCodes.loading` covers its first load only and
   *   stays false for the refetch every save and delete performs. `sites.length === 0`
   *   does the same job for the sites list, whose hook has no such distinction and would flip
   *   its `loading` on any future refetch of already-loaded sites.
   */
  const loadingRows = loadingCodes || (loadingSites && sites.length === 0)
  const loadingPriceUnits = loadingUnits || loadingUnitTypes

  // The failures are reported separately because they cost different things. Losing the sites
  // or their codes leaves nothing to show, so the card is replaced. Losing the unit reference
  // data, or the currencies, leaves every row readable and editable except for one dropdown —
  // so the card stays and a notice says which part is missing. Folding either into the
  // whole-card branch used to hide it completely, since that branch only fires when there are
  // no sites.
  const sitesLoadError = sitesError || codesError
  const priceUnitsError = unitsError || unitTypesError
  const priceUnitsUnavailable = !loadingRows && !loadingPriceUnits && priceUnits.length === 0
  const currenciesUnavailable = !loadingRows && !loadingCurrencies && currencies.length === 0

  // Each of the card's three Retry buttons re-runs every fetch whose failure raised the notice
  // it sits in, and only those — including the Currency notice, whose `loadCurrencies` is
  // declared above and covers the single fetch behind it. The Price Unit dropdown is empty if
  // EITHER the units or the unit types failed (`priceUnits` intersects the two), so its Retry
  // re-runs both.
  const retryPriceUnits = React.useCallback(async () => {
    await Promise.all([refetchUnits(), refetchUnitTypes()])
  }, [refetchUnits, refetchUnitTypes])

  // The whole-card failure is likewise `sitesError || codesError`, so its Retry must re-run both
  // fetches. Retrying the codes alone could never clear a sites failure — and the sites list is
  // what that branch is waiting on, since it only renders while `sites` is empty.
  const retrySites = React.useCallback(async () => {
    await Promise.all([refetchSites(), refetchCodes()])
  }, [refetchSites, refetchCodes])

  // `saveCode` and `deleteCode` already refetch the codes themselves before they resolve, so
  // neither handler repeats it — doing so cost a second identical GET per mutation. What stays
  // is `onCodeChange`, which is not a repeat: it refreshes the Code History card and the
  // container's own separate `useSiteCodes` instance, which feeds the pricing grid.
  const handleSave = async (input: SiteCodeSaveInput) => {
    await saveCode(input)
    onCodeChange?.()
  }

  const handleDelete = async (siteId: string) => {
    await deleteCode(siteId)
    onCodeChange?.()
  }

  // Error state — only when there is nothing to render at all
  if (sitesLoadError && !sites.length) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>Sites &amp; Suppliers</CardTitle>
          <CardDescription>RM code, assigned supplier and standard price per industrial site</CardDescription>
        </CardHeader>
        <CardContent>
          <ErrorState
            error={sitesLoadError}
            title="Failed to Load Sites"
            message="We couldn't load the site data. Please try again."
            onRetry={retrySites}
            isRetrying={loadingRows}
          />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <CardTitle>Sites &amp; Suppliers</CardTitle>
        <CardDescription>RM code, assigned supplier and standard price per industrial site</CardDescription>
      </CardHeader>
      <CardContent>
        {priceUnitsUnavailable && (
          <ErrorState
            error={priceUnitsError ?? "No weight or volume unit is available"}
            title="Price Unit options unavailable"
            message={
              priceUnitsError
                ? "The unit reference data could not be loaded, so the Price Unit dropdown is empty. Existing units are still shown, but a row with a standard price cannot be saved until this loads."
                : "No unit of a weight or volume type is configured, so the Price Unit dropdown is empty. A row with a standard price cannot be saved until one exists."
            }
            onRetry={retryPriceUnits}
            isRetrying={loadingPriceUnits}
            retryText="Retry"
          />
        )}
        {currenciesUnavailable && (
          <ErrorState
            error={currenciesError ?? "No currency is available"}
            title="Currency options unavailable"
            message={
              currenciesError
                ? "The currency reference data could not be loaded, so the Currency dropdown is empty. A row with a standard price cannot be saved until this loads."
                : "No currency is configured, so the Currency dropdown is empty. A row with a standard price cannot be saved until one exists."
            }
            onRetry={loadCurrencies}
            isRetrying={loadingCurrencies}
            retryText="Retry"
          />
        )}
        <SiteCodesTable
          sites={sites}
          siteCodes={siteCodes}
          units={priceUnits}
          supplierCompanies={supplierCompanies}
          currencies={currencies}
          initialLoading={loadingRows}
          onSave={handleSave}
          onDelete={handleDelete}
        />
      </CardContent>
    </Card>
  )
}
