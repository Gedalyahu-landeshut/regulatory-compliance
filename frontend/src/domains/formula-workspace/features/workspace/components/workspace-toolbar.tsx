
"use client"

import { Plus, Search, Filter, Layers, ShieldCheck, PanelRightOpen } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { useWorkspace } from "../../../contexts/workspace-context"

export function WorkspaceToolbar() {
  const { state, openSearch, setSelectedPhase, openComplianceModal, togglePanel, setWorkspaceTab } = useWorkspace()

  const phases = state.trial?.phases || []

  return (
    <div className="flex h-12 items-center justify-between border-b bg-muted/30 px-4">
      {/* Left: Add + Search */}
      <div className="flex items-center gap-2">
        <Button
          variant="default"
          size="sm"
          className="gap-2"
          onClick={() => openSearch(state.selectedPhase)}
        >
          <Plus className="h-4 w-4" />
          Add Ingredient
        </Button>

        {/* New Compliance Button */}
        <Button variant="outline" size="sm" onClick={() => setWorkspaceTab("compliance")}>
          <ShieldCheck className="mr-2 h-4 w-4" />
          Compliance
        </Button>

        {/* New Toggle Panel Button */}
        <Button variant="outline" size="sm" onClick={togglePanel}>
          <PanelRightOpen className="h-4 w-4" />
        </Button>

        <Button
          variant="outline"
          size="sm"
          className="gap-2 w-64 justify-start text-muted-foreground"
          onClick={() => openSearch()}
        >
          <Search className="h-4 w-4" />
          <span>Search ingredients...</span>
          <kbd className="ml-auto pointer-events-none inline-flex h-5 select-none items-center gap-1 rounded border bg-muted px-1.5 font-mono text-[10px] font-medium text-muted-foreground">
            <span className="text-xs">⌘</span>K
          </kbd>
        </Button>
      </div>

      {/* Right: Filters */}
      <div className="flex items-center gap-2">
        {/* Phase Filter */}
        <div className="flex items-center gap-2">
          <Filter className="h-4 w-4 text-muted-foreground" />
          <Select
            value={state.selectedPhase || "all"}
            onValueChange={(value) =>
              setSelectedPhase(value === "all" ? null : value)
            }
          >
            <SelectTrigger className="w-32 h-8 text-xs">
              <SelectValue placeholder="All Phases" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Phases</SelectItem>
              {phases.map((phase) => (
                <SelectItem key={phase.name} value={phase.name}>
                  Phase {phase.name} ({phase.itemCount})
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        {/* Group by Phase indicator */}
        <div className="flex items-center gap-1.5 px-2 py-1 rounded-md bg-muted text-xs text-muted-foreground">
          <Layers className="h-3.5 w-3.5" />
          <span>Grouped by Phase</span>
        </div>
      </div>
    </div>
  )
}
