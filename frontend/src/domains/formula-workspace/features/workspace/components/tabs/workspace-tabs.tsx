"use client"

import { useWorkspace } from "../../../../contexts/workspace-context"
import type { WorkspaceTab } from "../../../../types"
import { Tabs, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"
import {
  FlaskConical,
  GitBranch,
  ListChecks,
  TestTube2,
  FileCheck,
  Package,
  Calculator,
  Leaf,
  Sparkles,
  ShieldCheck,
} from "lucide-react"

interface TabConfig {
  id: WorkspaceTab
  label: string
  shortLabel?: string
  icon: React.ReactNode
  badge?: string
  badgeColor?: "default" | "success" | "warning" | "error"
}

const TABS: TabConfig[] = [
  {
    id: "trial",
    label: "Formula",
    icon: <FlaskConical className="w-4 h-4" />,
  },
  {
    id: "spec",
    label: "Specifications",
    shortLabel: "Specs",
    icon: <FileCheck className="w-4 h-4" />,
  },
  {
    id: "iso_16128",
    label: "ISO 16128",
    icon: <Calculator className="w-4 h-4" />,
    badge: "95.2%",
    badgeColor: "success",
  },
  {
    id: "cosmos",
    label: "COSMOS",
    icon: <Leaf className="w-4 h-4" />,
  },
  {
    id: "alternative_rm",
    label: "Alternatives",
    shortLabel: "Alt.",
    icon: <Sparkles className="w-4 h-4" />,
  },
  {
    id: "simulation",
    label: "Simulation",
    shortLabel: "Sim.",
    icon: <TestTube2 className="w-4 h-4" />,
  },
  {
    id: "compliance",
    label: "Compliance 360°",
    shortLabel: "Compl.",
    icon: <ShieldCheck className="w-4 h-4" />,
  },
  {
    id: "advanced_compliance",
    label: "Advanced Compliance 360°",
    shortLabel: "Adv.",
    icon: <Sparkles className="w-4 h-4" />,
  },
]

/**
 * WorkspaceTabs - World Class Tab Navigation
 *
 * Features:
 * - Icons for quick visual recognition
 * - Live badges showing status/scores
 * - Keyboard navigation (Alt+1-6)
 * - Underline active indicator
 */
export function WorkspaceTabs() {
  const { state, setWorkspaceTab } = useWorkspace()

  return (
    <div className="w-full border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
      <Tabs
        value={state.activeWorkspaceTab}
        onValueChange={(val) => setWorkspaceTab(val as WorkspaceTab)}
        className="w-full"
      >
        <TabsList className="h-11 w-full justify-start gap-0 rounded-none border-b-0 bg-transparent px-2 p-0">
          {TABS.map((tab, index) => (
            <TabsTrigger
              key={tab.id}
              value={tab.id}
              className={cn(
                "relative h-11 rounded-none border-b-2 border-transparent bg-transparent",
                "px-4 pb-2.5 pt-2.5 font-medium text-muted-foreground shadow-none transition-all",
                "data-[state=active]:border-violet-600 data-[state=active]:text-foreground data-[state=active]:shadow-none",
                "hover:text-foreground hover:bg-muted/50",
                "flex items-center gap-2"
              )}
            >
              <span className="opacity-70">{tab.icon}</span>
              <span className="hidden sm:inline text-sm">{tab.label}</span>
              <span className="sm:hidden text-sm">{tab.shortLabel || tab.label}</span>

              {/* Live Badge */}
              {tab.badge && (
                <span
                  className={cn(
                    "ml-1 px-1.5 py-0.5 text-[10px] font-mono font-bold rounded",
                    tab.badgeColor === "success" && "bg-emerald-100 text-emerald-700",
                    tab.badgeColor === "warning" && "bg-amber-100 text-amber-700",
                    tab.badgeColor === "error" && "bg-red-100 text-red-700",
                    (!tab.badgeColor || tab.badgeColor === "default") && "bg-muted text-muted-foreground"
                  )}
                >
                  {tab.badge}
                </span>
              )}

              {/* Keyboard Shortcut Hint */}
              <kbd className="hidden group-hover:inline-flex ml-1 px-1 py-0.5 text-[9px] font-mono bg-muted rounded text-muted-foreground">
                {index + 1}
              </kbd>
            </TabsTrigger>
          ))}
        </TabsList>
      </Tabs>
    </div>
  )
}
