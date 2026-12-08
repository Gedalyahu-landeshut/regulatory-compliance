"use client"

import { Pencil } from "lucide-react"

import type { CompaniesResponse } from "@/domains/companies/types"
import type { BatchView } from "@/domains/raw-materials/types/batches"
import { formatBatchDate } from "@/domains/raw-materials/lib/batches-date-utils"
import type { UseIdentificationEditResult } from "@/domains/raw-materials/hooks/batches-stock/use-identification-edit"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface IdentificationFormProps extends UseIdentificationEditResult {
  batch: BatchView
  suppliers: CompaniesResponse[]
}

function ReadField({
  label,
  value,
  mono,
}: {
  label: string
  value: string
  mono?: boolean
}) {
  return (
    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
      <p className="text-xs font-medium uppercase tracking-wide text-slate-600">{label}</p>
      <p className={`mt-1 text-sm font-semibold text-slate-900 ${mono ? "font-mono" : ""}`}>
        {value || "—"}
      </p>
    </div>
  )
}

/**
 * Identification section body (§6.2) — dumb component. Renders the read fields and the inline
 * edit form purely from props; all state lives in `useIdentificationEdit` in the smart wrapper.
 * Site is not shown here — a batch is scoped to one site (§1) and stays read-only in the header.
 */
export function IdentificationForm({
  batch,
  suppliers,
  isEditing,
  draft,
  setField,
  saving,
  error,
  start,
  cancel,
  save,
}: IdentificationFormProps) {
  return (
    <section className="space-y-3">
      <div className="flex items-center justify-between">
        <h3 className="text-sm font-semibold text-slate-700">Identification</h3>
        {!isEditing && (
          <Button variant="outline" size="sm" className="h-7 gap-1" onClick={start}>
            <Pencil className="h-3.5 w-3.5" />
            Edit
          </Button>
        )}
      </div>

      {!isEditing ? (
        <div className="grid gap-3 sm:grid-cols-2">
          <ReadField label="Supplier Lot No." value={batch.supplierLotNo} mono />
          <ReadField label="Internal Lot No." value={batch.internalLotNo} mono />
          <ReadField label="Supplier" value={batch.supplierName} />
          <ReadField label="Receipt Date" value={formatBatchDate(batch.receiptDate)} />
        </div>
      ) : (
        <div className="space-y-3">
          <div className="grid gap-3 sm:grid-cols-2">
            <div className="space-y-1">
              <Label className="text-xs">Supplier Lot No. *</Label>
              <Input
                className="font-mono"
                value={draft.supplierLotNo}
                onChange={(e) => setField("supplierLotNo", e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Internal Lot No.</Label>
              <Input
                className="font-mono"
                placeholder="Defaults to supplier lot no."
                value={draft.internalLotNo}
                onChange={(e) => setField("internalLotNo", e.target.value)}
              />
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Supplier *</Label>
              <Select
                value={draft.supplierId}
                onValueChange={(v) => setField("supplierId", v)}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a supplier" />
                </SelectTrigger>
                <SelectContent>
                  {suppliers.map((s) => (
                    <SelectItem key={s.id} value={s.id}>
                      {s.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-1">
              <Label className="text-xs">Receipt Date *</Label>
              <Input
                type="date"
                value={draft.receiptDate}
                onChange={(e) => setField("receiptDate", e.target.value)}
              />
            </div>
          </div>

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
