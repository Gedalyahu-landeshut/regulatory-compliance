"use client"

import * as React from "react"
import Link from "next/link"
import { format } from "date-fns"
import { ExternalLink } from "lucide-react"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { FormulaStatusBadge } from "@/domains/formulation/features/formulas/components/formula-status-badge"
import { CreateFormulaForVariantDialog } from "@/domains/formulation/features/formulas/components/create-formula-for-variant-dialog"
import { formulaHref } from "@/domains/formulation/features/formulas/lib/formula-routes"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { LatestFormulaCell } from "../../../components/latest-formula-cell"
import type { Variant } from "../../../types"

interface Props {
  variant: Variant
  statuses: readonly FormulaStatusRef[]
}

const TERM_CLASS = "text-[10.5px] font-bold uppercase tracking-wider text-slate-400"

/**
 * The variant's most recently created formula (MP-693) — whatever its status.
 * Which formula is in production is answered on the Formulas tab (MP-687).
 *
 * `Est. cost / kg` is computed by the server (MP-729) and reads "—" when the
 * formula cannot be priced. `Lab batches` is a placeholder with a known horizon
 * (the lab-batch level), not a dead field: it stays visible and stubbed on purpose.
 */
export function LatestFormulaCard({ variant, statuses }: Props) {
  const [creating, setCreating] = React.useState(false)
  const latest = variant.latestFormula

  if (!latest) {
    return (
      <>
        <Card className="border-slate-200 bg-white">
          <CardHeader><CardTitle className="text-base">Latest formula</CardTitle></CardHeader>
          <CardContent>
            <div className="flex flex-col items-center gap-3 rounded-md border border-dashed border-slate-200 bg-slate-50/60 p-6 text-center">
              {/* Same component, and the same create action, as the project
                  Overview table's empty cell. */}
              <LatestFormulaCell
                variant={variant}
                statuses={statuses}
                onCreateFormula={() => setCreating(true)}
              />
            </div>
          </CardContent>
        </Card>
        <CreateFormulaForVariantDialog
          open={creating}
          onOpenChange={setCreating}
          variant={variant}
        />
      </>
    )
  }

  return (
    <Card className="border-blue-200 bg-blue-50/30">
      <CardHeader className="flex flex-row items-center justify-between">
        <CardTitle className="text-base">Latest formula</CardTitle>
        <FormulaStatusBadge status={latest.status} statuses={statuses} />
      </CardHeader>
      <CardContent className="space-y-3">
        <div>
          <div className="font-mono text-xl font-semibold text-slate-900">{latest.code}</div>
          {latest.name ? (
            <div className="mt-0.5 text-[13px] text-slate-600">{latest.name}</div>
          ) : null}
        </div>
        <dl className="grid grid-cols-2 gap-3 text-[13px]">
          <div>
            {/* The FORMULA's creation date. It used to render the variant's.
                `createdAt` is "" when the served `createdDate` is null (a row
                written by a system operation), which must render as a dash
                rather than "Invalid Date". */}
            <dt className={TERM_CLASS}>Created</dt>
            <dd className="mt-0.5 text-slate-900">
              {latest.createdAt ? format(new Date(latest.createdAt), "d MMM yyyy") : "—"}
            </dd>
          </div>
          <div>
            <dt className={TERM_CLASS}>Est. cost / kg</dt>
            <dd className="mt-0.5 text-slate-900">
              {variant.estCostPerKg !== null && variant.estCostCurrencyCode !== null
                ? `≈ ${variant.estCostPerKg.toFixed(2)} ${variant.estCostCurrencyCode}/kg`
                : "—"}
            </dd>
          </div>
          <div>
            <dt className={TERM_CLASS}>Lab batches</dt>
            <dd className="mt-0.5 text-slate-900">{variant.batchCount}</dd>
          </div>
        </dl>
        <div className="pt-1">
          <Button asChild variant="outline" size="sm" className="gap-1.5">
            <Link href={formulaHref(latest.id)}>
              Open formula <ExternalLink className="h-3.5 w-3.5" />
            </Link>
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}
