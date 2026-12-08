// src/domains/formulation/features/formulas/description/components/screening/screening-tab.tsx
"use client"

import * as React from "react"
import { ErrorState } from "@/shared/components/states"
import { Skeleton } from "@/shared/ui/skeleton"
import { AlertSelector } from "./alert-selector"
import { ScreeningSummary } from "./screening-summary"
import { ScreeningTable, screeningNameTriggerId } from "./screening-table"
import { RawMaterialPanelHost } from "../composition/raw-material-panel-host"
import type { SelectedRawMaterial } from "../../../types"
import { useFormulaScreening } from "../../hooks/use-formula-screening"
import { summariseAlert } from "../../../lib/screening-verdict"
import type { ScreeningCellStatus } from "../../../types/screening"

interface ScreeningTabProps {
  formulaId: string
  /**
   * The raw material the side panel is showing, owned by
   * `FormulaDescriptionPage` and passed straight through — the same selection
   * the Composition tab uses, so a material opened from one tab is still open
   * on the other (AC9 asks for the SAME panel, not a second one).
   */
  selectedRawMaterial: SelectedRawMaterial | null
  /** Reports this tab's panel choice to the page. */
  onSelectRawMaterial: (material: SelectedRawMaterial | null) => void
}

/**
 * The Screening tab: the alert selection, the single-alert sentence, the raw
 * materials × alerts matrix and the raw-material side panel (MP-727, Ticket 1).
 *
 * IT TAKES NO `mode` AND NO `locked` PROP, and that is the point of AC1: the
 * view is read-only in every mode and every status. There is nothing here to
 * lock — alerts are entered on each raw material's own page and cannot be
 * edited from this tab — so a lock banner or an Edit toggle would describe a
 * capability the tab does not have. The Composition tab's two independent
 * sources of read-only (§4.4's status lock and its own Read mode) have no
 * counterpart here.
 *
 * THE LAYOUT MIRRORS `CompositionTab`'s, so the panel is a drawer the table
 * sits BESIDE rather than under (AC9: "the Screening table stays visible next
 * to it"): the same `flex flex-col gap-4 xl:flex-row` row with a
 * `min-w-0 flex-1` content column, and the width the fixed drawer covers is
 * reserved by the PAGE — which already does it for any tab, keyed only on there
 * being a selection.
 */
export function ScreeningTab({
  formulaId,
  selectedRawMaterial,
  onSelectRawMaterial,
}: ScreeningTabProps) {
  const {
    rows,
    alertLabels,
    selectedAlertIds,
    toggleAlert,
    cellsByRawMaterial,
    loading,
    error,
    refetch,
  } = useFormulaScreening(formulaId)

  /**
   * The raw material whose name button opened the panel, so focus can go back
   * there when it closes.
   *
   * A REF, not state: nothing renders from it. Kept in this tab rather than in
   * the panel host for the same reason the Composition tab keeps its own — the
   * two tabs return focus to different elements, and a tab that has been
   * unmounted by a tab switch has no element to return it to, which is exactly
   * what an empty ref says.
   */
  const panelOpenerIdRef = React.useRef<string | null>(null)

  const handleOpenRawMaterial = React.useCallback(
    (material: SelectedRawMaterial) => {
      panelOpenerIdRef.current = material.id
      onSelectRawMaterial(material)
    },
    [onSelectRawMaterial],
  )

  /**
   * Starts the panel's exit and puts focus back on the name button that opened
   * it — the X button and Escape are both about to leave the accessibility tree
   * (the exiting panel is `aria-hidden` and takes no pointer events), and focus
   * would otherwise fall to `<body>`.
   */
  const handleClosePanel = React.useCallback(() => {
    const rawMaterialId = panelOpenerIdRef.current
    panelOpenerIdRef.current = null
    onSelectRawMaterial(null)
    if (rawMaterialId === null) return
    const trigger = document.getElementById(screeningNameTriggerId(rawMaterialId))
    if (trigger instanceof HTMLElement) trigger.focus()
  }, [onSelectRawMaterial])

  /**
   * AC8's sentence, and ONLY when exactly one alert is selected.
   *
   * Computed here rather than in the table because it is a statement about the
   * whole set — the same reason the table is not paginated. With two alerts
   * selected there is no sentence at all: AC7 gives each alert its own verdict
   * and refuses to combine them, so a combined count would report something the
   * data does not support.
   */
  const singleAlert = React.useMemo(() => {
    if (selectedAlertIds.length !== 1) return null
    const label = alertLabels.find((candidate) => candidate.id === selectedAlertIds[0])
    if (label === undefined) return null
    const statuses: ScreeningCellStatus[] = rows.map(
      (row) => cellsByRawMaterial.get(row.rawMaterialId)?.get(label.id)?.status ?? "NOT_ENTERED",
    )
    return { name: label.name, summary: summariseAlert(statuses) }
  }, [alertLabels, cellsByRawMaterial, rows, selectedAlertIds])

  return (
    <div className="p-6">
      <div className="flex flex-col gap-4 xl:flex-row">
        <div className="min-w-0 flex-1 space-y-4">
          {error ? (
            <ErrorState
              error={error}
              title="Couldn't load the screening"
              onRetry={() => void refetch()}
              isRetrying={loading}
            />
          ) : loading ? (
            <div className="space-y-2" aria-busy="true" aria-label="Loading screening">
              <Skeleton className="h-16 w-full" />
              <Skeleton className="h-9 w-full" />
              <Skeleton className="h-64 w-full" />
            </div>
          ) : (
            <>
              <AlertSelector
                labels={alertLabels}
                selectedIds={selectedAlertIds}
                onToggle={toggleAlert}
              />
              {singleAlert === null ? null : (
                <ScreeningSummary alertName={singleAlert.name} summary={singleAlert.summary} />
              )}
              <ScreeningTable
                rows={rows}
                alertLabels={alertLabels}
                selectedAlertIds={selectedAlertIds}
                cellsByRawMaterial={cellsByRawMaterial}
                selectedRawMaterialId={selectedRawMaterial?.id ?? null}
                onOpenRawMaterial={handleOpenRawMaterial}
                loading={false}
              />
            </>
          )}
        </div>

        {/* The same side panel the composition grid opens in read mode (AC9),
            mounted from the shared host so both tabs share one exit lifecycle.
            Kept OUTSIDE the loading / error gate above: a refetch of the
            screening says nothing about the material being read. */}
        <RawMaterialPanelHost selected={selectedRawMaterial} onClosed={handleClosePanel} />
      </div>
    </div>
  )
}
