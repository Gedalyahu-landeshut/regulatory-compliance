"use client"

import { ChevronDown, ChevronRight, Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import type { PhaseInfo, FormulaItem } from "../../../../types"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { FormulaRow } from "./formula-row"

interface PhaseGroupProps {
  phase: PhaseInfo
  items: FormulaItem[]
}

export function PhaseGroup({ phase, items }: PhaseGroupProps) {
  const { togglePhase, openSearch } = useWorkspace()

  const handleAddToPhase = () => {
    openSearch(phase.name)
  }

  return (
    <Collapsible
      open={!phase.isCollapsed}
      onOpenChange={() => togglePhase(phase.name)}
    >
      {/* Phase Header */}
      <div className="flex items-center justify-between rounded-lg bg-muted/50 px-3 py-2 group hover:bg-muted/70 transition-colors">
        <CollapsibleTrigger asChild>
          <button className="flex items-center gap-2 flex-1 text-left">
            {phase.isCollapsed ? (
              <ChevronRight className="h-4 w-4 text-muted-foreground" />
            ) : (
              <ChevronDown className="h-4 w-4 text-muted-foreground" />
            )}
            <span className="font-semibold text-sm">PHASE {phase.name}</span>
            <span className="text-xs text-muted-foreground">
              ({phase.itemCount} ingredient{phase.itemCount !== 1 ? "s" : ""})
            </span>
          </button>
        </CollapsibleTrigger>

        <div className="flex items-center gap-3">
          <span className="text-sm font-medium tabular-nums">
            {phase.totalPercentage.toFixed(2)}%
          </span>
          <Button
            variant="ghost"
            size="sm"
            className="h-7 gap-1 opacity-0 group-hover:opacity-100 transition-opacity"
            onClick={handleAddToPhase}
          >
            <Plus className="h-3.5 w-3.5" />
            <span className="text-xs">Add</span>
          </Button>
        </div>
      </div>

      {/* Phase Items */}
      <CollapsibleContent>
        <div className="space-y-0.5 py-1">
          {items
            .sort((a, b) => a.phaseOrder - b.phaseOrder)
            .map((item, index) => (
              <FormulaRow
                key={item.id}
                item={item}
                rowIndex={index}
                onFocus={() => {}}
                onNavigateNext={() => {}}
                onNavigatePrev={() => {}}
              />
            ))}

          {/* Add to phase button at bottom */}
          <button
            className="w-full flex items-center justify-center gap-2 py-2 text-xs text-muted-foreground hover:text-foreground hover:bg-muted/30 rounded transition-colors"
            onClick={handleAddToPhase}
          >
            <Plus className="h-3.5 w-3.5" />
            Add to Phase {phase.name}
          </button>
        </div>
      </CollapsibleContent>
    </Collapsible>
  )
}
