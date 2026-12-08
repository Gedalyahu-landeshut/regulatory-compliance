"use client"

import * as React from "react"
import { ChevronDown, ChevronRight, Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import { cn } from "@/shared/lib/utils"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { CurrencyResponse } from "@/domains/raw-materials/api/currencies"
import type { PackagingTypeResponse } from "@/domains/raw-materials/api/packaging-types"
import type { PricingGridSiteSummary, Packaging } from "@/domains/raw-materials/api/price-brackets"
import { usePricingGridSite } from "@/domains/raw-materials/hooks/code-pricing/use-pricing-grid"
import { OfferDetailsBar } from "./offer-details-bar"
import { EditOfferDialog } from "./edit-offer-dialog"
import { PackagingBlock } from "./packaging-block"
import { AddPackagingDialog } from "./add-packaging-dialog"

// ============================================================================
// Types
// ============================================================================

interface PerSiteSubBlockProps {
  rawmaterialSiteId: string
  siteName: string
  rawmaterialCode: string | null
  summary: PricingGridSiteSummary | undefined
  units: Unit[]
  currencies: CurrencyResponse[]
  packagingTypes: PackagingTypeResponse[]
  /** Called after any mutation so the parent can refresh the summary data */
  onSummaryRefetch?: () => Promise<void>
}

// ============================================================================
// Collapsed summary line
// ============================================================================

function SummaryLine({
  summary,
  siteName,
  rawmaterialCode,
}: {
  summary: PricingGridSiteSummary | undefined
  siteName: string
  rawmaterialCode: string | null
}) {
  const label = [siteName, rawmaterialCode].filter(Boolean).join(" — ")

  if (!summary || summary.packagingCount === 0) {
    return (
      <span className="text-sm text-muted-foreground">
        {label} — <span className="italic">no packagings</span>
      </span>
    )
  }

  const parts: string[] = [
    `${summary.packagingCount} packaging${summary.packagingCount !== 1 ? "s" : ""}`,
  ]

  if (summary.bestPrice !== null && summary.bestPrice !== undefined && summary.bestPriceCurrencyCode) {
    parts.push(
      `best: ${Number(summary.bestPrice).toFixed(2)} ${summary.bestPriceCurrencyCode}${
        summary.bestPriceUnitCode ? `/${summary.bestPriceUnitCode}` : ""
      }`
    )
  }

  return (
    <span className="text-sm text-slate-700">
      <span className="font-medium">{label}</span>
      {" — "}
      {parts.join("  |  ")}
    </span>
  )
}

// ============================================================================
// Component
// ============================================================================

export function PerSiteSubBlock({
  rawmaterialSiteId,
  siteName,
  rawmaterialCode,
  summary,
  units,
  currencies,
  packagingTypes,
  onSummaryRefetch,
}: PerSiteSubBlockProps) {
  const [expanded, setExpanded] = React.useState(false)
  const [editOfferOpen, setEditOfferOpen] = React.useState(false)
  const [editPackaging, setEditPackaging] = React.useState<Packaging | null>(null)
  const [addPackagingOpen, setAddPackagingOpen] = React.useState(false)

  // Lazy-load site detail only when expanded
  const {
    offer,
    packagings,
    loading,
    handleSaveOffer,
    handleUpdateOffer,
    handleCreatePackaging,
    handleUpdatePackaging,
    handleDeletePackaging,
    handleCreateBracket,
    handleUpdateBracket,
    handleDeleteBracket,
  } = usePricingGridSite(rawmaterialSiteId, expanded)

  const withSummaryRefetch = React.useCallback(
    async (action: () => Promise<void>) => {
      await action()
      await onSummaryRefetch?.()
    },
    [onSummaryRefetch]
  )

  const handleEditPackagingSubmit = async (
    input: import("@/domains/raw-materials/api/price-brackets").UpdatePackagingInput
  ) => {
    if (!editPackaging) return
    await withSummaryRefetch(() => handleUpdatePackaging(editPackaging.id, input))
    setEditPackaging(null)
  }

  return (
    <div className="border rounded-md overflow-hidden">
      {/* Header / toggle */}
      <Button
        variant="ghost"
        className={cn(
          "w-full justify-start gap-2 px-4 py-2.5 h-auto rounded-none text-left",
          expanded && "bg-slate-50"
        )}
        onClick={() => setExpanded((p) => !p)}
      >
        {expanded ? (
          <ChevronDown className="h-4 w-4 shrink-0 text-slate-500" />
        ) : (
          <ChevronRight className="h-4 w-4 shrink-0 text-slate-500" />
        )}
        <SummaryLine summary={summary} siteName={siteName} rawmaterialCode={rawmaterialCode} />
      </Button>

      {/* Expanded content */}
      {expanded && (
        <div className="px-4 pb-4 pt-2 space-y-3 border-t border-slate-100">
          {loading ? (
            <div className="space-y-2">
              <Skeleton className="h-8 w-full" />
              <Skeleton className="h-24 w-full" />
            </div>
          ) : (
            <>
              {/* Offer details bar — always shown (shows "create offer" state when null) */}
              {offer ? (
                <OfferDetailsBar offer={offer} onEditClick={() => setEditOfferOpen(true)} />
              ) : (
                <div className="flex items-center gap-2 rounded-md border border-dashed border-slate-200 bg-slate-50 px-3 py-2 text-sm text-slate-500">
                  <span className="italic">No offer configured.</span>
                  <Button
                    variant="ghost"
                    size="sm"
                    className="h-7 text-xs"
                    onClick={() => setEditOfferOpen(true)}
                  >
                    Create offer
                  </Button>
                </div>
              )}

              {/* Packaging blocks */}
              {offer && (
                <div className="space-y-2">
                  {packagings.map((pkg) => (
                    <PackagingBlock
                      key={pkg.id}
                      packaging={pkg}
                      onEdit={(p) => setEditPackaging(p)}
                      onDelete={(id) => withSummaryRefetch(() => handleDeletePackaging(id))}
                      onAddBracket={(packagingId, input) => withSummaryRefetch(() => handleCreateBracket(packagingId, input))}
                      onUpdateBracket={(bracketId, input) => withSummaryRefetch(() => handleUpdateBracket(bracketId, input))}
                      onDeleteBracket={(bracketId) => withSummaryRefetch(() => handleDeleteBracket(bracketId))}
                    />
                  ))}

                  <Button
                    variant="outline"
                    size="sm"
                    className="gap-1 text-xs"
                    onClick={() => setAddPackagingOpen(true)}
                  >
                    <Plus className="h-3.5 w-3.5" />
                    Add packaging
                  </Button>
                </div>
              )}
            </>
          )}
        </div>
      )}

      {/* Dialogs */}
      <EditOfferDialog
        open={editOfferOpen}
        onOpenChange={setEditOfferOpen}
        offer={offer}
        currencies={currencies}
        units={units}
        packagingCount={packagings.length}
        onSubmit={offer ? handleUpdateOffer : handleSaveOffer}
      />

      {/* Both packaging dialogs require an offer: the pack-size unit is inherited from the
          offer's price unit, so there is nothing to inherit until one exists. */}
      {offer && (
        <AddPackagingDialog
          open={addPackagingOpen}
          onOpenChange={setAddPackagingOpen}
          packagingTypes={packagingTypes}
          offerPriceUnitId={offer.priceUnitId}
          offerPriceUnitCode={offer.priceUnitCode}
          onSubmit={(input) => withSummaryRefetch(() => handleCreatePackaging(input))}
        />
      )}

      {/* Edit packaging dialog — same component, seeded with the row being edited */}
      {offer && editPackaging && (
        <AddPackagingDialog
          open={!!editPackaging}
          onOpenChange={(open) => { if (!open) setEditPackaging(null) }}
          packagingTypes={packagingTypes}
          offerPriceUnitId={offer.priceUnitId}
          offerPriceUnitCode={offer.priceUnitCode}
          packaging={editPackaging}
          onSubmit={handleEditPackagingSubmit}
        />
      )}
    </div>
  )
}
