// src/domains/formulation/features/variants/description/components/formulas/formulas-tab.tsx
"use client"

import * as React from "react"
import { FlaskConical, Plus } from "lucide-react"
import { CreateFormulaForVariantDialog } from "@/domains/formulation/features/formulas/components/create-formula-for-variant-dialog"
import type { FormulaStatusRef } from "@/domains/formulation/features/formulas/types"
import { EmptyState, ErrorState } from "@/shared/components/states"
import { Button } from "@/shared/ui/button"
import { useVariantFormulas } from "../../hooks/use-variant-formulas"
import { VariantFormulasTable } from "./variant-formulas-table"
import type { Variant } from "../../../types"

interface FormulasTabProps {
  variant: Variant
  statuses: readonly FormulaStatusRef[]
}

/**
 * The variant's version history (MP-687): every formula it has had, newest
 * created first, with the one in production tinted and marked in its own
 * chronological position and archived versions dimmed rather than hidden.
 *
 * This is the ONLY place in the product that shows which formula is
 * manufactured — MP-693 deliberately made every other surface show the LATEST
 * formula instead, so "which one do we make?" is answered here and nowhere else.
 *
 * It lists and it links: no status change, no attribute edit, no delete.
 */
export function FormulasTab({ variant, statuses }: FormulasTabProps) {
  const [creating, setCreating] = React.useState(false)
  const history = useVariantFormulas(variant.id)

  const isEmpty = !history.loading && !history.error && history.totalElements === 0

  return (
    <div className="flex min-h-0 flex-1 flex-col px-7 py-5">
      {/* Rendered before the branch below, so creating the next version stays
          reachable in every state — including the error state. */}
      <div className="mb-4 flex items-center justify-between gap-3">
        <div>
          <h2 className="text-base font-semibold text-slate-900">Formulas</h2>
          <p className="text-[12.5px] text-slate-500">
            {history.loading
              ? "Loading…"
              : history.error
                ? // Don't claim a count the failed read never produced.
                  "Couldn't load the version history"
                : `${history.totalElements} version${history.totalElements === 1 ? "" : "s"}, newest first`}
          </p>
        </div>
        <Button size="sm" className="gap-1.5" onClick={() => setCreating(true)}>
          <Plus className="h-3.5 w-3.5" /> New formula
        </Button>
      </div>

      {history.error ? (
        <ErrorState
          error={history.error}
          title="Couldn't load this variant's formulas"
          onRetry={history.refetch}
        />
      ) : isEmpty ? (
        <EmptyState
          icon={FlaskConical}
          title="No formula yet"
          description="This variant has no formula. Create the first version to start its history."
          actionText="New formula"
          onAction={() => setCreating(true)}
        />
      ) : (
        <div className="flex min-h-0 flex-1 flex-col">
          <VariantFormulasTable
            formulas={history.formulas}
            loading={history.loading}
            statuses={statuses}
            currentPage={history.currentPage}
            totalPages={history.totalPages}
            pageSize={history.pageSize}
            totalElements={history.totalElements}
            onNextPage={history.nextPage}
            onPreviousPage={history.previousPage}
            onPageSizeChange={history.setPageSize}
          />
        </div>
      )}

      {/* MP-612's creation dialog, wrapped by MP-693 with `lockedVariantId` so
          Project and Variant are pre-filled and read-only. There is no second
          creation form, and the `defaultSource` switch ("blank" for a variant
          with no formula) lives in that wrapper — not here. On success it
          navigates to the new formula's page, so nothing refetches. */}
      <CreateFormulaForVariantDialog
        open={creating}
        onOpenChange={setCreating}
        variant={variant}
      />
    </div>
  )
}
