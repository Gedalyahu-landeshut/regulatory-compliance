// src/domains/formulation/features/variants/components/variant-expanded-panel.tsx
"use client"

import Link from "next/link"
import { AlertCircle } from "lucide-react"
import { Button } from "@/shared/ui/button"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { ColourSwatch } from "./colour-swatch"
import { LatestFormulaCell } from "./latest-formula-cell"
import type { Variant } from "../types"

interface Props {
  variant: Variant
  /** Fetched status reference rows for the Latest-formula pill. */
  statuses: readonly FormulaStatusRef[]
}

export function VariantExpandedPanel({ variant, statuses }: Props) {
  const detailHref = `/formulation/projects/${variant.projectId}/variants/${variant.id}`
  return (
    <div className="rounded-md border border-blue-200 bg-white p-3">
      <div className="grid grid-cols-3 gap-x-5 gap-y-3">
        <Field label="Latest formula">
          {/* Same component as the list column and the project Overview table
              (MP-693) — the code links straight to the formula, which is why
              there is no separate "Open formula" button below any more. */}
          <LatestFormulaCell variant={variant} statuses={statuses} />
        </Field>
        <Field label="Shade / Colour">
          <span className="inline-flex items-center gap-1.5">
            <ColourSwatch colourHex={variant.colourHex} />
            {variant.shade || variant.colourHex || "—"}
          </span>
        </Field>
        <Field label="Texture">{variant.texture || "—"}</Field>
        {/* Est. cost is computed by the server (MP-729); "—" when the variant
            has no formula or none of its lines can be priced. Lab batches and
            Reg. alert have no VariantResponse counterpart and are stubbed to
            0/null (see api/variants.ts), so they read "0 batches" / "—". */}
        <Field label="Est. cost">
          {variant.estCostPerKg !== null && variant.estCostCurrencyCode !== null
            ? `≈ ${variant.estCostPerKg.toFixed(2)} ${variant.estCostCurrencyCode}/kg`
            : "—"}
        </Field>
        <Field label="Lab batches">{`${variant.batchCount} batches`}</Field>
        <Field label="Reg. alert">
          {variant.regAlertMarket ? (
            <span className="inline-flex items-center gap-1 text-red-600">
              <AlertCircle className="h-3.5 w-3.5" /> {variant.regAlertMarket}
            </span>
          ) : "—"}
        </Field>
      </div>
      <div className="mt-3 flex gap-2">
        <Button asChild size="sm">
          <Link href={detailHref}>Open variant →</Link>
        </Button>
      </div>
    </div>
  )
}

function Field({ label, children }: { label: string; children: React.ReactNode }) {
  return (
    <div>
      <div className="text-[10px] font-bold uppercase tracking-wider text-slate-400">
        {label}
      </div>
      <div className="mt-0.5 text-[12.5px] font-medium text-slate-900">{children}</div>
    </div>
  )
}
