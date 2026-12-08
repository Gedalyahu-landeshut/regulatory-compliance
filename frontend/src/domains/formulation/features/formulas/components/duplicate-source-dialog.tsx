// src/domains/formulation/features/formulas/components/duplicate-source-dialog.tsx
"use client"

import * as React from "react"
import { FlaskConical } from "lucide-react"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { EmptyState } from "@/shared/components/states"
import { SearchInput } from "@/shared/components/search-input"
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/shared/ui/dialog"
import { FormulaStatusBadge } from "./formula-status-badge"
import { useFormulaSearch } from "../hooks/use-formula-search"
import type { Formula, FormulaStatusRef } from "../types"

/** How many candidates one page of the picker shows. */
const RESULT_LIMIT = 50

interface DuplicateSourceDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  variantsById: Map<string, Variant>
  /** The loaded status reference rows — supply each result pill's label and colour. */
  statuses: readonly FormulaStatusRef[]
  onPick: (formula: Formula) => void
}

/**
 * §3.2's "duplicate from another formula" picker. Searches EVERY formula in the
 * system — across all Projects and Variants — server-side (MP-682), so it no
 * longer needs the whole table handed to it as a prop. The server's `search`
 * also matches the parent variant's and grandparent project's codes and names,
 * which is strictly more than the old client-side filter could see.
 */
export function DuplicateSourceDialog({
  open, onOpenChange, variantsById, statuses, onPick,
}: DuplicateSourceDialogProps) {
  const [search, setSearch] = React.useState("")
  // A closed picker fetches nothing.
  const { formulas: results, loading } = useFormulaSearch({
    search,
    size: RESULT_LIMIT,
    enabled: open,
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[560px]">
        <DialogHeader>
          <DialogTitle>Duplicate from another formula</DialogTitle>
          <DialogDescription>
            Search any formula across all projects and variants. Its composition is copied; the
            source is not modified.
          </DialogDescription>
        </DialogHeader>

        <SearchInput
          value={search}
          onChange={setSearch}
          placeholder="Search by formula, variant or project code / name…"
        />

        <div className="max-h-[320px] overflow-y-auto rounded-md border border-slate-200">
          {loading ? (
            <div className="p-6 text-center text-[12px] text-slate-500">Searching…</div>
          ) : results.length === 0 ? (
            <div className="p-6">
              <EmptyState
                icon={FlaskConical}
                title="No formula matches"
                description="Try a different formula, variant or project code or name."
              />
            </div>
          ) : (
            <ul className="divide-y divide-slate-100">
              {results.map((f) => {
                const variant = variantsById.get(f.variantId)
                return (
                  <li key={f.id}>
                    <button
                      type="button"
                      onClick={() => { onPick(f); onOpenChange(false) }}
                      className="flex w-full items-center justify-between gap-3 px-3 py-2 text-left hover:bg-slate-50"
                    >
                      <span className="min-w-0">
                        <span className="block font-mono text-[12px] font-semibold text-slate-900">
                          {f.code}
                        </span>
                        <span className="block truncate text-[12px] text-slate-500">
                          {f.name || "Unnamed"} ·{" "}
                          {variant ? `${variant.code} · ${variant.name}` : f.variantCode || "—"}
                        </span>
                      </span>
                      <FormulaStatusBadge status={f.status} statuses={statuses} className="shrink-0" />
                    </button>
                  </li>
                )
              })}
            </ul>
          )}
        </div>
      </DialogContent>
    </Dialog>
  )
}
