"use client"

import * as React from "react"

import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"

import type { Site, RawMaterialSite } from "@/domains/raw-materials/api/sites"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { CurrencyResponse } from "@/domains/raw-materials/api/currencies"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { SiteCodeRowValues, SiteCodeSaveInput } from "@/domains/raw-materials/models"
import { useSiteCodesTable } from "@/domains/raw-materials/hooks/code-pricing/use-site-codes-table"

import { SiteCodeTableRow } from "./site-code-table-row"

// ============================================================================
// Types
// ============================================================================

interface SiteCodesTableProps {
  /** All available sites from reference data */
  sites: Site[]
  /** Existing site code associations for this raw material */
  siteCodes: RawMaterialSite[]
  /** Units the Price Unit dropdown may offer — already narrowed by the card (MP-656) */
  units: Unit[]
  /** Available supplier companies for dropdown */
  supplierCompanies: CompaniesResponse[]
  /** Available currencies for dropdown */
  currencies: CurrencyResponse[]
  /**
   * True only while there is nothing to render yet — the first load of the sites and their
   * codes. It is NOT "a request is in flight": it swaps the rows for a skeleton, and every row
   * owns the react-hook-form instance holding what the user has typed into it, so raising this
   * during a refetch throws that input away (MP-656). The card derives it accordingly.
   */
  initialLoading?: boolean
  /** Called when saving a code for a site */
  onSave: (input: SiteCodeSaveInput) => Promise<void>
  /** Called when deleting a code for a site */
  onDelete: (siteId: string) => Promise<void>
}

// ============================================================================
// Component
// ============================================================================

export function SiteCodesTable({
  sites,
  siteCodes,
  units,
  supplierCompanies,
  currencies,
  initialLoading = false,
  onSave,
  onDelete,
}: SiteCodesTableProps) {
  const [pendingDeleteSiteId, setPendingDeleteSiteId] = React.useState<string | null>(null)
  const pendingDeleteSite = pendingDeleteSiteId ? sites.find((s) => s.id === pendingDeleteSiteId) : null

  // Use hook for table row state management
  const {
    getRowState,
    handleStartEdit,
    handleCancelEdit,
    handleSave: handleSaveRow,
    handleDelete: handleDeleteRow,
    formatDate,
  } = useSiteCodesTable()

  const handleRowSave = React.useCallback(
    (siteId: string, values: SiteCodeRowValues) => handleSaveRow(siteId, values, onSave),
    [handleSaveRow, onSave]
  )

  // Get the association for a site
  const getAssociation = (siteId: string): RawMaterialSite | null => {
    return siteCodes.find((sc) => sc.siteId === siteId) || null
  }

  // Only the first load takes this branch. Returning early here unmounts every
  // `SiteCodeTableRow`, and a row's unsaved edits live in the react-hook-form instance that row
  // owns — so this must stay unreachable once rows are on screen, whatever is being refetched.
  if (initialLoading) {
    return (
      <div className="rounded-md border max-h-[200px] overflow-auto">
        <Table containerClassName="">
          <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
            <TableRow>
              <TableHead className="w-[160px]">Site</TableHead>
              <TableHead className="w-[160px]">RM Code</TableHead>
              <TableHead className="w-[180px]">Supplier</TableHead>
              <TableHead className="w-[100px]">Standard Price</TableHead>
              <TableHead className="w-[80px]">Currency</TableHead>
              <TableHead className="w-[100px]">Price Unit</TableHead>
              <TableHead className="w-[100px]">Updated</TableHead>
              <TableHead className="w-[120px] text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {[...Array(5)].map((_, i) => (
              <TableRow key={i}>
                <TableCell><Skeleton className="h-4 w-28" /></TableCell>
                <TableCell><Skeleton className="h-4 w-24" /></TableCell>
                <TableCell><Skeleton className="h-4 w-32" /></TableCell>
                <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                <TableCell><Skeleton className="h-4 w-10" /></TableCell>
                <TableCell><Skeleton className="h-4 w-10" /></TableCell>
                <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                <TableCell><Skeleton className="h-8 w-20 ml-auto" /></TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </div>
    )
  }

  return (
    <>
      <div className="rounded-md border max-h-[200px] overflow-auto">
        <Table containerClassName="">
          <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
            <TableRow>
              <TableHead className="w-[160px]">Site</TableHead>
              <TableHead className="w-[160px]">RM Code</TableHead>
              <TableHead className="w-[180px]">Supplier</TableHead>
              <TableHead className="w-[100px]">Standard Price</TableHead>
              <TableHead className="w-[80px]">Currency</TableHead>
              <TableHead className="w-[100px]">Price Unit</TableHead>
              <TableHead className="w-[100px]">Updated</TableHead>
              <TableHead className="w-[120px] text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {sites.length === 0 ? (
              <TableRow>
                <TableCell colSpan={8} className="h-24 text-center text-slate-500">
                  No sites available
                </TableCell>
              </TableRow>
            ) : (
              sites.map((site) => (
                <SiteCodeTableRow
                  key={site.id}
                  site={site}
                  association={getAssociation(site.id)}
                  state={getRowState(site.id)}
                  units={units}
                  supplierCompanies={supplierCompanies}
                  currencies={currencies}
                  onStartEdit={handleStartEdit}
                  onCancelEdit={handleCancelEdit}
                  onSave={handleRowSave}
                  onRequestDelete={setPendingDeleteSiteId}
                  formatDate={formatDate}
                />
              ))
            )}
          </TableBody>
        </Table>
      </div>
      <AlertDialog
        open={!!pendingDeleteSiteId}
        onOpenChange={(open) => { if (!open) setPendingDeleteSiteId(null) }}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Remove site code?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove the raw material code for{" "}
              <strong>{pendingDeleteSite?.name ?? "this site"}</strong> and delete all associated
              pricing data (offer, packagings, and price brackets). This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              className="bg-red-600 hover:bg-red-700"
              onClick={() => {
                if (pendingDeleteSiteId) {
                  handleDeleteRow(pendingDeleteSiteId, onDelete)
                  setPendingDeleteSiteId(null)
                }
              }}
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
