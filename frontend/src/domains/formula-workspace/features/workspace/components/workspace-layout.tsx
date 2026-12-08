"use client"

import { useEffect } from "react"
import { useWorkspace } from "../../../contexts/workspace-context"
import { NavigationBanner } from "./navigation-banner"
import { WorkspaceTabs } from "./tabs/workspace-tabs"
import { TrialTab } from "./tabs/trial-tab"
import { SpecTab } from "./tabs/spec-tab"
import { Iso16128Tab } from "./tabs/iso16128-tab"
import { CosmosTab } from "./tabs/cosmos-tab"
import { AlternativeRmTab } from "./tabs/alternative-rm-tab"
import { SimulationTab } from "./tabs/simulation-tab"
import { SearchDialog } from "./ingredient-search/search-dialog"
import { ComplianceModal } from "./compliance/compliance-modal"
import { ComplianceMainTab } from "./tabs/compliance-main-tab"
import { AdvancedComplianceTab } from "./tabs/advanced-compliance-tab"
import { cn } from "@/shared/lib/utils"

export function WorkspaceLayout() {
  const { state, openSearch, undo, redo, canUndo, canRedo } = useWorkspace()

  // Keyboard shortcuts
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // Cmd/Ctrl + K: Open search
      if ((e.metaKey || e.ctrlKey) && e.key === "k") {
        e.preventDefault()
        openSearch()
      }

      // Cmd/Ctrl + Z: Undo
      if ((e.metaKey || e.ctrlKey) && e.key === "z" && !e.shiftKey) {
        e.preventDefault()
        if (canUndo) undo()
      }

      // Cmd/Ctrl + Shift + Z or Cmd/Ctrl + Y: Redo
      if (
        ((e.metaKey || e.ctrlKey) && e.shiftKey && e.key === "z") ||
        ((e.metaKey || e.ctrlKey) && e.key === "y")
      ) {
        e.preventDefault()
        if (canRedo) redo()
      }
    }

    window.addEventListener("keydown", handleKeyDown)
    return () => window.removeEventListener("keydown", handleKeyDown)
  }, [openSearch, undo, redo, canUndo, canRedo])

  return (
    <div className="flex h-full flex-col bg-background">
      {/* Navigation Banner - Hierarchy Selection (always visible) */}
      <NavigationBanner />

      {/* Show content only when a trial is selected */}
      {state.trial ? (
        <>
          {/* Workspace Tabs - Attached to Banner */}
          <WorkspaceTabs />

          {/* Tab Content */}
          {state.activeWorkspaceTab === "trial" && <TrialTab />}
          {state.activeWorkspaceTab === "spec" && <SpecTab />}
          {state.activeWorkspaceTab === "iso_16128" && <Iso16128Tab />}
          {state.activeWorkspaceTab === "cosmos" && <CosmosTab />}
          {state.activeWorkspaceTab === "alternative_rm" && <AlternativeRmTab />}
          {state.activeWorkspaceTab === "simulation" && <SimulationTab />}
          {state.activeWorkspaceTab === "compliance" && <ComplianceMainTab />}
          {state.activeWorkspaceTab === "advanced_compliance" && <AdvancedComplianceTab />}

          {/* Search Dialog */}
          <SearchDialog />
          <ComplianceModal />
        </>
      ) : (
        <div className="flex flex-1 items-center justify-center">
          <div className="text-center">
            <p className="text-lg font-medium text-muted-foreground">
              Select a trial to view formulation
            </p>
            <p className="text-sm text-muted-foreground/70 mt-1">
              Use the navigation above to select Brand → Project → Route → Site → Trial
            </p>
          </div>
        </div>
      )}
    </div>
  )
}
