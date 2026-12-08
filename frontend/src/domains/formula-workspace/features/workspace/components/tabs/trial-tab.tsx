"use client"

import { useWorkspace } from "../../../../contexts/workspace-context"
import { FormulationGrid } from "../formulation-grid/formulation-grid"
import { TotalsFooter } from "../totals-footer"
import { WorkspaceSidebar } from "../sidebar/workspace-sidebar"
import { TrialHeader } from "./trial-header"
import { cn } from "@/shared/lib/utils"
import { ChevronLeft, ChevronRight } from "lucide-react"

/**
 * TrialTab - Formula composition view
 *
 * Main trial/formulation view containing:
 * - Formula ingredients grid
 * - Totals footer (percentage, cost)
 * - Sidebar panel (compliance, instructions)
 */
export function TrialTab() {
  const { state, togglePanel } = useWorkspace()

  if (!state.trial) {
    return (
      <div className="flex flex-1 items-center justify-center">
        <p className="text-muted-foreground">No trial selected</p>
      </div>
    )
  }

  return (
    <div className="flex flex-1 flex-col overflow-hidden bg-background">
      {/* Top Section: Instructions & Notes */}
      <TrialHeader />

      {/* Main Content Area */}
      <div className="flex flex-1 flex-row overflow-hidden relative">
        {/* Formula Grid & Footer */}
        <div className="flex flex-1 flex-col overflow-hidden min-w-0">
          <FormulationGrid />
          <TotalsFooter trial={state.trial} />
        </div>

        {/* Sidebar Panel */}
        <div
          className={cn(
            "border-l bg-background transition-all duration-300 flex flex-col relative",
            state.isPanelOpen ? "w-80" : "w-12"
          )}
        >
          {/* Toggle Button */}
          <button
            onClick={togglePanel}
            className="absolute -left-3 top-6 bg-background border rounded-full p-0.5 shadow-sm hover:bg-muted z-10"
          >
            {state.isPanelOpen ? (
              <ChevronRight className="h-4 w-4 text-muted-foreground" />
            ) : (
              <ChevronLeft className="h-4 w-4 text-muted-foreground" />
            )}
          </button>

          {state.isPanelOpen ? (
            <WorkspaceSidebar />
          ) : (
            <div
              className="flex flex-col items-center py-8 gap-4 flex-1 cursor-pointer hover:bg-muted/50 transition-colors w-full"
              onClick={togglePanel}
            >
              <div className="h-full flex items-center justify-center">
                <div className="-rotate-90 whitespace-nowrap text-xs font-medium text-muted-foreground tracking-wider uppercase">
                  Compliance & Instructions
                </div>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  )
}
