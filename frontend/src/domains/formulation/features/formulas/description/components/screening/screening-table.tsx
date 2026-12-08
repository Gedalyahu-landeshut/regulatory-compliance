// src/domains/formulation/features/formulas/description/components/screening/screening-table.tsx
"use client"

import * as React from "react"
import type { ColumnDef } from "@tanstack/react-table"
import { SimpleDataTable } from "@/shared/components"
import { Button } from "@/shared/ui/button"
import { cn } from "@/shared/lib/utils"
import { ScreeningPictogram } from "./screening-pictogram"
import { RAW_MATERIAL_PANEL_ID } from "../composition/raw-material-panel"
import type { SelectedRawMaterial } from "../../../types"
import { alertVerdict } from "../../../lib/screening-verdict"
import type { AlertVerdict } from "../../../lib/screening-verdict"
import type {
  ScreeningAlertLabel,
  ScreeningCell,
  ScreeningCellStatus,
  ScreeningRawMaterialRow,
} from "../../../types/screening"

/**
 * The DOM id of the name button of one row, which `ScreeningTab` focuses again
 * when the side panel that button opened is closed (the Composition tab does
 * the same thing with `rawMaterialTriggerId`).
 */
export function screeningNameTriggerId(rawMaterialId: string): string {
  return `screening-name-${rawMaterialId}`
}

/** The verdict pill under a column header, and the summary's colour (AC7). */
const VERDICT_PILL: Record<AlertVerdict, string> = {
  RED: "bg-red-100 text-red-800",
  ORANGE: "bg-amber-100 text-amber-800",
  GREEN: "bg-emerald-100 text-emerald-800",
}

const VERDICT_WORD: Record<AlertVerdict, string> = {
  RED: "Alert",
  ORANGE: "To check",
  GREEN: "OK",
}

/**
 * The status of one raw material for one alert.
 *
 * A MISSING CELL IS `NOT_ENTERED` — it is not an error and not "OK". Nothing is
 * stored for a pair nobody has assessed, so the absence IS the state (AC6), and
 * AC7 counts it as orange.
 */
function cellStatus(
  cells: ReadonlyMap<string, ReadonlyMap<string, ScreeningCell>>,
  rawMaterialId: string,
  alertLabelId: string,
): ScreeningCell {
  const found = cells.get(rawMaterialId)?.get(alertLabelId)
  if (found !== undefined) return found
  return {
    rawMaterialId,
    alertLabelId,
    status: "NOT_ENTERED",
    notes: "",
    lastUpdatedAt: null,
  }
}

interface ScreeningTableProps {
  rows: ScreeningRawMaterialRow[]
  /** Every active alert, used to resolve a selected id to its name. */
  alertLabels: ScreeningAlertLabel[]
  selectedAlertIds: readonly string[]
  cellsByRawMaterial: ReadonlyMap<string, ReadonlyMap<string, ScreeningCell>>
  /** The material the side panel is open on, whose row is tinted. */
  selectedRawMaterialId: string | null
  onOpenRawMaterial: (material: SelectedRawMaterial) => void
  loading: boolean
}

/**
 * The raw materials × alerts matrix (AC2, AC6, AC7).
 *
 * `SimpleDataTable` with its columns BUILT AT RENDER, because the alert columns
 * are data: one per selected alert, named by the label and carrying that
 * alert's verdict under its header. A column factory in `lib/` would have to be
 * handed the labels, the selection and the whole cell map anyway, so it would
 * be the same function one indirection further from the table it describes.
 *
 * NO PAGINATION PROPS ARE PASSED, deliberately: the verdict per alert (AC7) and
 * the single-alert sentence (AC8) are computed over EVERY row, so a page of rows
 * would put a figure about the whole formula above a table showing part of it.
 * The aggregated list is one row per raw material of one formula — tens of rows,
 * not thousands.
 *
 * NOTHING IS PASSED THROUGH `meta`. `SimpleDataTable` reads
 * `meta.cellClassName` / `meta.headerClassName`, but `ColumnMeta` is not
 * module-augmented anywhere in this repo, so those keys do not type-check;
 * alignment lives in the cell renderers' own classes and width in `size`.
 */
export function ScreeningTable({
  rows,
  alertLabels,
  selectedAlertIds,
  cellsByRawMaterial,
  selectedRawMaterialId,
  onOpenRawMaterial,
  loading,
}: ScreeningTableProps) {
  const columns = React.useMemo<ColumnDef<ScreeningRawMaterialRow>[]>(() => {
    const base: ColumnDef<ScreeningRawMaterialRow>[] = [
      {
        id: "commercialName",
        header: () => <span>Raw material</span>,
        cell: ({ row }) => {
          const material = row.original
          const panelOpen = selectedRawMaterialId === material.rawMaterialId
          return (
            <Button
              type="button"
              variant="link"
              id={screeningNameTriggerId(material.rawMaterialId)}
              // The same pair the grid's raw-material cell uses: the button
              // names the panel it opened, and only while that panel is
              // actually rendered — `aria-controls` pointing at a node that is
              // not in the document is worse than none.
              aria-expanded={panelOpen}
              aria-controls={panelOpen ? RAW_MATERIAL_PANEL_ID : undefined}
              className="h-auto justify-start whitespace-normal p-0 text-left text-[13px] font-medium text-slate-900 underline-offset-4 hover:underline"
              onClick={() =>
                onOpenRawMaterial({
                  id: material.rawMaterialId,
                  name: material.commercialName,
                  // The screened row holds no site-resolved RM code — the
                  // aggregation is per formula, not per site — and
                  // `SelectedRawMaterial` documents `""` as "show no code
                  // chip", which is the same state the grid uses for a material
                  // with no code at the formula's site.
                  code: "",
                })
              }
            >
              {material.commercialName || "Unnamed raw material"}
            </Button>
          )
        },
      },
      {
        id: "totalPercentage",
        size: 110,
        header: () => <span className="block text-right">Total %</span>,
        cell: ({ row }) => (
          <span className="block text-right text-[13px] tabular-nums text-slate-900">
            {row.original.totalPercentage.toFixed(2)} %
          </span>
        ),
      },
      {
        id: "phases",
        size: 190,
        header: () => <span>Phases</span>,
        cell: ({ row }) => {
          const material = row.original
          return (
            <div className="text-[13px] text-slate-900">
              <span>{material.phases.length > 0 ? material.phases.join(", ") : "—"}</span>
              {material.viaPremixCodes.length > 0 ? (
                <p className="text-[11.5px] text-slate-600">
                  via pre-mix {material.viaPremixCodes.join(", ")}
                </p>
              ) : null}
            </div>
          )
        },
      },
    ]

    const alertColumns = selectedAlertIds
      .map((alertLabelId) => alertLabels.find((label) => label.id === alertLabelId))
      .filter((label): label is ScreeningAlertLabel => label !== undefined)
      .map<ColumnDef<ScreeningRawMaterialRow>>((label) => {
        // The verdict is a fact about the WHOLE column, so it is computed once
        // here rather than inside the header renderer, which runs per render
        // pass and per header group.
        const statuses: ScreeningCellStatus[] = rows.map(
          (row) => cellStatus(cellsByRawMaterial, row.rawMaterialId, label.id).status,
        )
        const verdict = alertVerdict(statuses)
        return {
          id: `alert-${label.id}`,
          size: 132,
          header: () => (
            <div className="flex flex-col items-center gap-1 py-0.5 text-center">
              <span className="text-[12px] font-medium leading-tight text-slate-900">
                {label.name}
              </span>
              <span
                className={cn(
                  "rounded-full px-1.5 py-0.5 text-[10.5px] font-semibold uppercase tracking-wide",
                  VERDICT_PILL[verdict],
                )}
              >
                {VERDICT_WORD[verdict]}
              </span>
            </div>
          ),
          cell: ({ row }) => {
            const cell = cellStatus(cellsByRawMaterial, row.original.rawMaterialId, label.id)
            return (
              <div className="flex justify-center">
                <ScreeningPictogram
                  status={cell.status}
                  alertName={label.name}
                  rawMaterialName={row.original.commercialName}
                  notes={cell.notes}
                  lastUpdatedAt={cell.lastUpdatedAt}
                />
              </div>
            )
          },
        }
      })

    return [...base, ...alertColumns]
  }, [alertLabels, cellsByRawMaterial, onOpenRawMaterial, rows, selectedAlertIds, selectedRawMaterialId])

  return (
    <SimpleDataTable<ScreeningRawMaterialRow, unknown>
      columns={columns}
      data={rows}
      loading={loading}
      emptyMessage="This formula has no raw material to screen."
      // The row the panel is open on is tinted, and the hover variant is
      // repeated because `TableRow`'s own `hover:bg-muted/50` would otherwise
      // wash it out under the cursor.
      rowClassName={(row) =>
        row.rawMaterialId === selectedRawMaterialId ? "bg-slate-50 hover:bg-slate-50" : ""
      }
    />
  )
}
