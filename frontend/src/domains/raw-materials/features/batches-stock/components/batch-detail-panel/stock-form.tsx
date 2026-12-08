"use client"

import { AlertTriangle, Pencil } from "lucide-react"

import type { BatchView } from "@/domains/raw-materials/types/batches"
import type { Unit } from "@/domains/raw-materials/api/units"
import { formatBatchDate } from "@/domains/raw-materials/lib/batches-date-utils"
import type { UseStockEditResult } from "@/domains/raw-materials/hooks/batches-stock/use-stock-edit"
import { StockBar } from "../stock-bar"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Checkbox } from "@/shared/ui/checkbox"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { cn } from "@/shared/lib/utils"

interface StockFormProps extends UseStockEditResult {
  batch: BatchView
  /** Expiration within the next 90 days — shows the amber warning affordance in read mode. */
  expWarn: boolean
  /** Retest date already in the past — highlights the retest value in read mode. */
  retestPast: boolean
  /** Live-fetched quantity units (`useUnitsReference`), for the edit-mode Unit select. */
  units: Unit[]
}

/**
 * Stock section body (§6.3) — dumb component. Renders the read view (stock bar + dates) and the
 * inline edit form purely from props; all state lives in `useStockEdit` in the smart wrapper.
 */
export function StockForm({
  batch,
  expWarn,
  retestPast,
  units,
  isEditing,
  draft,
  setField,
  saving,
  error,
  warning,
  start,
  cancel,
  save,
}: StockFormProps) {
  return (
    <section className="space-y-3">
      <div className="flex items-center justify-between">
        <h3 className="text-sm font-semibold text-slate-700">Stock</h3>
        {!isEditing && (
          <Button variant="outline" size="sm" className="h-7 gap-1" onClick={start}>
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
        )}
      </div>

      {!isEditing ? (
        <div className="space-y-4">
          <StockBar
            qtyAvailable={batch.qtyAvailable}
            qtyInitial={batch.qtyInitial}
            unit={batch.unitCode}
          />
          <div className="grid gap-3 sm:grid-cols-2">
            <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                Expiration Date
              </p>
              <p
                className={cn(
                  "mt-1 inline-flex items-center gap-1 text-sm font-semibold text-slate-900",
                  expWarn && "text-orange-600"
                )}
              >
                {expWarn && <AlertTriangle className="h-3.5 w-3.5" />}
                {formatBatchDate(batch.expirationDate)}
              </p>
            </div>
            <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
              <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                Retest Date
              </p>
              <p
                className={cn(
                  "mt-1 text-sm font-semibold text-slate-900",
                  retestPast && "text-orange-600"
                )}
              >
                {formatBatchDate(batch.retestDate)}
              </p>
            </div>
          </div>
        </div>
      ) : (
        <div className="space-y-3">
          <div className="grid gap-3 sm:grid-cols-2">
            <div className="space-y-1">
              <Label className="text-xs">Qty Available</Label>
              <Input
                type="number"
                step="any"
                min="0"
                value={draft.qtyAvailable}
                onChange={(e) => setField("qtyAvailable", e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Unit</Label>
              <Select value={draft.unitId} onValueChange={(v) => setField("unitId", v)}>
                <SelectTrigger>
                  <SelectValue placeholder="Unit" />
                </SelectTrigger>
                <SelectContent>
                  {units.map((u) => (
                    <SelectItem key={u.id} value={u.id}>
                      {u.code}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Expiration Date</Label>
              <Input
                type="date"
                disabled={draft.noExpirationDate}
                value={draft.expirationDate}
                onChange={(e) => setField("expirationDate", e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Retest Date</Label>
              <Input
                type="date"
                value={draft.retestDate}
                onChange={(e) => setField("retestDate", e.target.value)}
              />
            </div>
          </div>

          <div className="flex items-center gap-2">
            <Checkbox
              id="stock-no-expiration"
              checked={draft.noExpirationDate}
              onCheckedChange={(v) => setField("noExpirationDate", v === true)}
            />
            <Label htmlFor="stock-no-expiration" className="cursor-pointer text-sm font-normal">
              No expiration date
            </Label>
          </div>

          {warning && (
            <div className="flex items-center gap-2 rounded-md border border-orange-200 bg-orange-50 px-3 py-2 text-sm text-orange-700">
              <AlertTriangle className="h-4 w-4 flex-shrink-0" />
              {warning}
            </div>
          )}
          {error && <p className="text-sm text-red-600">{error}</p>}

          <div className="flex justify-end gap-2">
            <Button variant="outline" size="sm" onClick={cancel} disabled={saving}>
              Cancel
            </Button>
            <Button size="sm" onClick={save} disabled={saving}>
              {saving ? "Saving…" : "Save"}
            </Button>
          </div>
        </div>
      )}
    </section>
  )
}
