"use client"

import { useCallback, useMemo, useState } from "react"
import { useParams } from "next/navigation"
import { Plus } from "lucide-react"

import type { BatchView } from "@/domains/raw-materials/types/batches"
import type { BatchAnalysis } from "@/domains/raw-materials/types/batch-analyses"
import { useBatches } from "@/domains/raw-materials/hooks/batches-stock/use-batches"
import { useBatchAnalyses } from "@/domains/raw-materials/hooks/batches-stock/use-batch-analyses"
import type {
  NewBatchSubmitResult,
  SupplierSuggestion,
} from "@/domains/raw-materials/hooks/batches-stock/use-new-batch-form"
import { useSitesReference } from "@/domains/raw-materials/hooks/code-pricing/use-sites-reference"
import { useBatchSuppliersReference } from "@/domains/raw-materials/hooks/batches-stock/use-batch-suppliers-reference"
import { useUnitsReference } from "@/domains/raw-materials/hooks/code-pricing/use-units-reference"
import { BatchFilters } from "../components/batch-filters"
import { BatchListTable } from "../components/batch-list-table"
import { NewBatchDialog } from "../components/new-batch-dialog"
import { SupplierSuggestionDialog } from "../components/supplier-suggestion-dialog"
import { BatchDetailPanel } from "../components/batch-detail-panel/batch-detail-panel"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

/**
 * Batches & Stock tab (MP-604). Orchestrator: wires the `useBatches` data hook to the filter
 * bar, list table, detail panel and dialogs, and owns UI-only state (filters, selection,
 * dialogs). Batch data is wired to the real backend (see `api/batches.ts`); sites/units are
 * fetched live via the shared `useSitesReference`/`useUnitsReference` hooks, while suppliers come
 * from `useBatchSuppliersReference` (Company filtered to `companyTypes: ["Supplier"]`) — matching
 * `rawmaterial_batch.supplier_id`'s FK to `company(id)`.
 */
/** Stable empty array so a batch with no analyses doesn't hand the panel a new array each render. */
const EMPTY_ANALYSES: BatchAnalysis[] = []

export default function BatchesStockPage() {
  const params = useParams()
  const rawMaterialId = params.id as string

  const {
    batches,
    loading,
    error,
    refetch,
    createEntry,
    updateStock,
    updateIdentification,
    updateNotes,
    updateStatus,
    deleteEntry,
    getSiteDefault,
    applySiteDefault,
  } = useBatches(rawMaterialId)

  const {
    analyses,
    loading: analysesLoading,
    error: analysesError,
    refetch: refetchAnalyses,
    createAnalysis,
    updateAnalysis,
    cancelAnalysis,
    releaseUnderConcession,
  } = useBatchAnalyses(rawMaterialId)

  const { sites } = useSitesReference()
  const { suppliers } = useBatchSuppliersReference()
  const { units } = useUnitsReference()
  const getSiteName = useCallback(
    (id: string) => sites.find((s) => s.id === id)?.name ?? id,
    [sites]
  )
  const getSupplierName = useCallback(
    (id: string) => suppliers.find((s) => s.id === id)?.name ?? id,
    [suppliers]
  )

  // UI state
  const [search, setSearch] = useState("")
  const [siteFilter, setSiteFilter] = useState("")
  const [statusFilter, setStatusFilter] = useState("")
  const [showExpired, setShowExpired] = useState(false)
  const [selectedId, setSelectedId] = useState<string | null>(null)
  // Set when the list row's Edit (✏️) action is used, so the panel opens in edit mode (§3.2).
  const [editIntentId, setEditIntentId] = useState<string | null>(null)
  const [newDialogOpen, setNewDialogOpen] = useState(false)
  const [deleteTarget, setDeleteTarget] = useState<BatchView | null>(null)
  const [suggestion, setSuggestion] = useState<SupplierSuggestion>(null)

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase()
    return batches.filter((b) => {
      if (q) {
        const hit =
          b.supplierLotNo.toLowerCase().includes(q) ||
          b.internalLotNo.toLowerCase().includes(q)
        if (!hit) return false
      }
      if (siteFilter && b.siteId !== siteFilter) return false
      if (statusFilter && b.effectiveStatus !== statusFilter) return false
      if (!showExpired && b.isExpired) return false
      return true
    })
  }, [batches, search, siteFilter, statusFilter, showExpired])

  // "Active" = non-expired batches in the current filtered set (spec §3).
  const activeCount = useMemo(() => filtered.filter((b) => !b.isExpired).length, [filtered])

  // The selected batch is derived from the live list so the panel reflects mutations.
  const selectedBatch = useMemo(
    () => batches.find((b) => b.id === selectedId) ?? null,
    [batches, selectedId]
  )

  // One raw-material-scoped fetch feeds both the list column and the detail panel (MP-689).
  const analysesByBatch = useMemo(() => {
    const grouped = new Map<string, BatchAnalysis[]>()
    for (const analysis of analyses) {
      const bucket = grouped.get(analysis.batchId)
      if (bucket) bucket.push(analysis)
      else grouped.set(analysis.batchId, [analysis])
    }
    return grouped
  }, [analyses])

  const handleRowClick = (batch: BatchView) => {
    // A plain row click never triggers edit mode — only the Edit (✏️) action does.
    setEditIntentId(null)
    setSelectedId((current) => (current === batch.id ? null : batch.id))
  }

  // List row Edit (✏️) action: open the panel for this batch directly in Identification edit
  // mode (§3.2 — distinct from a plain row click, which only opens the read view).
  const handleEdit = (batch: BatchView) => {
    setSelectedId(batch.id)
    setEditIntentId(batch.id)
  }

  const handleNewResult = (result: NewBatchSubmitResult) => {
    setSelectedId(result.created.id)
    if (result.suggestion) setSuggestion(result.suggestion)
  }

  const handleConfirmSuggestion = async (s: NonNullable<SupplierSuggestion>) => {
    await applySiteDefault(s.siteId, s.supplierId, s.batchId)
    setSuggestion(null)
  }

  const handleDelete = async () => {
    if (!deleteTarget) return
    const id = deleteTarget.id
    await deleteEntry(id)
    if (selectedId === id) setSelectedId(null)
    setDeleteTarget(null)
  }

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader className="flex flex-row items-center justify-between">
          <CardTitle>Batches &amp; Stock</CardTitle>
          <Button className="gap-1" onClick={() => setNewDialogOpen(true)}>
            <Plus className="h-4 w-4" />
            New Batch
          </Button>
        </CardHeader>
        <CardContent className="space-y-4">
          <BatchFilters
            search={search}
            onSearchChange={setSearch}
            siteId={siteFilter}
            onSiteChange={setSiteFilter}
            statusId={statusFilter}
            onStatusChange={setStatusFilter}
            showExpired={showExpired}
            onShowExpiredChange={setShowExpired}
            totalCount={filtered.length}
            activeCount={activeCount}
            sites={sites}
          />

          {/* The analyses load is separate from the batches load and fails separately: without
              this the Analyses column would just come back empty, which reads as "not analysed". */}
          {analysesError && (
            <div className="flex flex-col items-center gap-3 rounded-md border border-destructive/30 bg-destructive/5 px-4 py-4 text-center">
              <p className="text-sm text-destructive">
                Failed to load analyses: {analysesError.message}
              </p>
              <Button variant="outline" onClick={() => refetchAnalyses()}>
                Retry
              </Button>
            </div>
          )}

          {error ? (
            <div className="flex flex-col items-center gap-3 py-10 text-center">
              <p className="text-sm text-destructive">
                Failed to load batches: {error.message}
              </p>
              <Button variant="outline" onClick={() => refetch()}>
                Retry
              </Button>
            </div>
          ) : (
            <BatchListTable
              batches={filtered}
              selectedId={selectedId}
              onRowClick={handleRowClick}
              onEdit={handleEdit}
              onDelete={(b) => setDeleteTarget(b)}
              loading={loading}
              analysesByBatch={analysesByBatch}
            />
          )}
        </CardContent>
      </Card>

      {selectedBatch && (
        <BatchDetailPanel
          batch={selectedBatch}
          onClose={() => {
            setEditIntentId(null)
            setSelectedId(null)
          }}
          onChangeStatus={async (statusId) => {
            await updateStatus(selectedBatch.id, { status: statusId })
          }}
          onSaveStock={async (data) => {
            await updateStock(selectedBatch.id, data)
          }}
          onSaveIdentification={async (data) => {
            await updateIdentification(selectedBatch.id, data)
          }}
          onSaveNotes={async (notes) => {
            await updateNotes(selectedBatch.id, { notes })
          }}
          suppliers={suppliers}
          autoEditIdentification={editIntentId === selectedBatch.id}
          onAutoEditConsumed={() => setEditIntentId(null)}
          analyses={analysesByBatch.get(selectedBatch.id) ?? EMPTY_ANALYSES}
          analysesLoading={analysesLoading}
          analysesError={analysesError}
          rawMaterialId={rawMaterialId}
          onCreateAnalysis={createAnalysis}
          onUpdateAnalysis={updateAnalysis}
          onCancelAnalysis={cancelAnalysis}
          onReleaseUnderConcession={async (reason) => {
            // The endpoint stores the concession and releases the batch atomically, so the only
            // follow-up is refreshing the batches: `releasedUnderConcession`, `concessionReason`
            // and the new status all live on `BatchResponse`. Refetching is also why the
            // status is not read off the concession response — that particular response carries
            // a null `statusCode` (pre-existing MP-604 mapper behaviour).
            await releaseUnderConcession(selectedBatch.id, reason)
            await refetch()
          }}
          onSetRetestDate={async (date) => {
            // Retest date is an existing batch field with a real endpoint — the other stock
            // values are passed through unchanged so nothing else is overwritten.
            await updateStock(selectedBatch.id, {
              qtyAvailable: selectedBatch.qtyAvailable,
              unitId: selectedBatch.unitId,
              expirationDate: selectedBatch.expirationDate,
              retestDate: date,
            })
          }}
        />
      )}

      <NewBatchDialog
        open={newDialogOpen}
        onOpenChange={setNewDialogOpen}
        resolveSiteDefault={getSiteDefault}
        createEntry={createEntry}
        onResult={handleNewResult}
        sites={sites}
        suppliers={suppliers}
        units={units}
        getSiteName={getSiteName}
        getSupplierName={getSupplierName}
      />

      <SupplierSuggestionDialog
        suggestion={suggestion}
        onConfirm={handleConfirmSuggestion}
        onDismiss={() => setSuggestion(null)}
      />

      <DeleteConfirmationDialog
        open={deleteTarget !== null}
        onOpenChange={(o) => !o && setDeleteTarget(null)}
        entry={deleteTarget}
        onConfirm={handleDelete}
        getEntityType={() => "Batch"}
        getEntityName={(b: BatchView) => `${b.supplierLotNo} · ${b.supplierName}`}
        warningMessage="This will permanently delete the batch and its history. This action cannot be undone."
      />
    </div>
  )
}
