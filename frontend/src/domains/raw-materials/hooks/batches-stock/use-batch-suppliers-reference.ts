"use client"

/**
 * useBatchSuppliersReference — supplier dropdown data for the Batches & Stock tab (MP-604 fix).
 *
 * `rawmaterial_batch.supplier_id` now FKs `company(id)` instead of the legacy `supplier(id)`
 * table (matching how `RawmaterialSite.supplierCompanyId` already worked — see
 * `site-codes-card.tsx`), so this tab must source its supplier options from `Company` filtered to
 * `companyTypes: ["Supplier"]` via `getCompaniesEntries`, not the old `useSuppliersReference`
 * (`Supplier` reference-data table). `useSuppliersReference` is still used elsewhere (Alternative
 * Suppliers) against the legacy table, so it is intentionally left untouched — this is a small,
 * batches-tab-local hook instead, mirroring `raw-materials/api/manufacturer.ts`'s
 * `getManufacturers()` precedent.
 */

import { useCallback, useEffect, useState } from "react"
import { toast } from "sonner"

import { getCompaniesEntries } from "@/domains/companies/api/companies"
import type { CompaniesResponse } from "@/domains/companies/types"

interface UseBatchSuppliersReferenceReturn {
  /** Companies of type Supplier, for the batch supplier dropdown. */
  suppliers: CompaniesResponse[]
  loading: boolean
  error: Error | null
  refetch: () => Promise<void>
}

export function useBatchSuppliersReference(): UseBatchSuppliersReferenceReturn {
  const [suppliers, setSuppliers] = useState<CompaniesResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<Error | null>(null)

  const fetchSuppliers = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const response = await getCompaniesEntries(
        { companyTypes: ["Supplier"] },
        0,
        200,
        "name",
        "asc"
      )
      setSuppliers(response.content)
    } catch (err) {
      const error = err instanceof Error ? err : new Error("Failed to fetch suppliers")
      setError(error)
      toast.error(error.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchSuppliers()
  }, [fetchSuppliers])

  return {
    suppliers,
    loading,
    error,
    refetch: fetchSuppliers,
  }
}
