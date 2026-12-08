"use client"

import { useMemo } from "react"
import { FlaskConical, MapPin, Beaker, Tag, Layers, ChevronDown } from "lucide-react"
import { useWorkspace } from "../../../contexts/workspace-context"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { cn } from "@/shared/lib/utils"

/**
 * NavigationBanner - Hierarchical selection banner
 *
 * DESIGN: "World Class Dashboard - Unified Grid"
 * - Full Width, Two Rows.
 * - Unified Look: Both rows use the "PremiumSelect" premium style.
 * - Perfect Grid Alignment: Columns align vertically (Flex: 1 | 1.5 | 1.5).
 */
export function NavigationBanner() {
  const {
    state,
    selectBrand,
    selectProject,
    selectRoute,
    selectSite,
    selectTrial,
    selectBatch,
  } = useWorkspace()

  // Filter data based on hierarchy selection
  const filteredProjects = useMemo(() => {
    if (!state.selectedBrandId) return []
    return state.projects.filter((p) => p.brandId === state.selectedBrandId)
  }, [state.projects, state.selectedBrandId])

  const filteredRoutes = useMemo(() => {
    if (!state.selectedProjectId) return []
    return state.routes.filter((r) => r.projectId === state.selectedProjectId)
  }, [state.routes, state.selectedProjectId])

  const filteredTrials = useMemo(() => {
    if (!state.selectedRouteId || !state.selectedSiteId) return []
    return state.trials.filter(
      (t) => t.routeId === state.selectedRouteId && t.siteId === state.selectedSiteId
    )
  }, [state.trials, state.selectedRouteId, state.selectedSiteId])

  const filteredBatches = useMemo(() => {
    if (!state.selectedTrialId) return []
    return state.batches.filter((b) => b.trialId === state.selectedTrialId)
  }, [state.batches, state.selectedTrialId])

  // Get selected items for displaying codes
  const selectedProject = state.projects.find((p) => p.id === state.selectedProjectId)
  const selectedRoute = state.routes.find((r) => r.id === state.selectedRouteId)
  const selectedSite = state.sites.find((s) => s.id === state.selectedSiteId)
  const selectedTrial = state.trials.find((t) => t.id === state.selectedTrialId)
  const selectedBatch = state.batches.find((b) => b.id === state.selectedBatchId)
  const selectedBrand = state.brands.find((b) => b.id === state.selectedBrandId)

  return (
    <div className="flex flex-col w-full bg-background border-b shadow-[0_1px_3px_rgba(0,0,0,0.05)] z-20 relative">

      {/* LEVEL 1: STRATEGIC CONTEXT (Brand, Project, Route) */}
      <div className="flex items-stretch h-16 w-full border-b border-border/40 bg-muted/5">

        {/* Brand (Flex 1) */}
        <div className="flex-1 min-w-0 border-r border-border/40">
          <PremiumSelect
            label="BRAND"
            icon={<Layers className="w-4 h-4" />}
            value={state.selectedBrandId || ""}
            onValueChange={(val) => selectBrand(val || null)}
            placeholder="Select Brand"
            mainText={selectedBrand?.name}
            options={state.brands.map(b => ({ id: b.id, main: b.name }))}
            isActive={true}
          />
        </div>

        {/* Project (Flex 1.5) */}
        <div className="flex-[1.5] min-w-0 border-r border-border/40">
          <PremiumSelect
            label="PROJECT"
            icon={<FolderIcon className="w-4 h-4" />}
            value={state.selectedProjectId || ""}
            onValueChange={(val) => selectProject(val || null)}
            placeholder="Select Project"
            mainText={selectedProject?.name}
            code={selectedProject?.code}
            options={filteredProjects.map(p => ({ id: p.id, main: p.name, code: p.code }))}
            isActive={!!state.selectedBrandId}
            disabled={!state.selectedBrandId}
          />
        </div>

        {/* Route (Flex 1.5) */}
        <div className="flex-[1.5] min-w-0">
          <PremiumSelect
            label="ROUTE"
            icon={<FlaskConical className="w-4 h-4" />}
            value={state.selectedRouteId || ""}
            onValueChange={(val) => selectRoute(val || null)}
            placeholder="Select Route"
            mainText={selectedRoute?.name}
            code={selectedRoute?.code}
            options={filteredRoutes.map(r => ({ id: r.id, main: r.name, code: r.code }))}
            isActive={!!state.selectedProjectId}
            disabled={!state.selectedProjectId}
          />
        </div>
      </div>

      {/* LEVEL 2: OPERATIONAL CONTEXT (Site, Trial, Batch) */}
      {/* Same height (h-16) and same flex ratios for perfect alignment */}
      <div className="flex items-stretch h-16 w-full bg-background">

        {/* Site (Flex 1 - Aligns with Brand) */}
        <div className="flex-1 min-w-0 border-r border-border/40">
          <PremiumSelect
            label="SITE"
            icon={<MapPin className="w-4 h-4" />}
            value={state.selectedSiteId || ""}
            onValueChange={(val) => selectSite(val || null)}
            placeholder="Select Site"
            mainText={selectedSite?.city}
            code={selectedSite?.code}
            options={state.sites.map(s => ({ id: s.id, main: s.city, code: s.code }))}
            isActive={!!state.selectedRouteId}
            disabled={!state.selectedRouteId}
          />
        </div>

        {/* Trial (Flex 1.5 - Aligns with Project) */}
        <div className="flex-[1.5] min-w-0 border-r border-border/40">
          <PremiumSelect
            label="TRIAL"
            icon={<Beaker className="w-4 h-4" />}
            value={state.selectedTrialId || ""}
            onValueChange={(val) => selectTrial(val || null)}
            placeholder="Select Trial"
            mainText={selectedTrial?.name}
            code={selectedTrial?.code}
            options={filteredTrials.map(t => ({ id: t.id, main: t.name, code: t.code }))}
            isActive={!!state.selectedSiteId}
            disabled={!state.selectedSiteId}
          />
        </div>

        {/* Batch (Flex 1.5 - Aligns with Route) */}
        <div className="flex-[1.5] min-w-0">
          <PremiumSelect
            label="BATCH"
            icon={<Tag className="w-4 h-4" />}
            value={state.selectedBatchId || ""}
            onValueChange={(val) => selectBatch(val || null)}
            placeholder="Select Batch"
            mainText={selectedBatch?.code}
            options={filteredBatches.map(b => ({ id: b.id, main: b.code }))}
            isActive={!!state.selectedTrialId}
            disabled={!state.selectedTrialId}
          />
        </div>
      </div>
    </div>
  )
}

// --- Component: Premium Select (Unified) ---

interface SelectProps {
  label: string
  icon: React.ReactNode
  value: string
  onValueChange: (val: string) => void
  placeholder: string
  mainText?: string
  code?: string | null
  badge?: string
  options: { id: string, main: string, code?: string, badge?: string }[]
  isActive: boolean
  disabled?: boolean
}

function PremiumSelect({
  label,
  icon,
  value,
  onValueChange,
  placeholder,
  mainText,
  code,
  badge,
  options,
  isActive,
  disabled,
}: SelectProps) {
  return (
    <div className={cn(
      "relative flex flex-col justify-center px-6 h-full transition-colors group",
      !disabled && "hover:bg-muted/40 cursor-pointer",
      disabled && "opacity-40 cursor-not-allowed grayscale bg-muted/10",
    )}>
      <Select value={value} onValueChange={onValueChange} disabled={disabled}>
        <SelectTrigger className="absolute inset-0 w-full h-full opacity-0 z-10 cursor-pointer disabled:cursor-not-allowed">
          <SelectValue placeholder={placeholder} />
        </SelectTrigger>

        <div className="flex flex-col gap-1 pointer-events-none">
          <div className="flex items-center gap-2 text-[11px] font-bold text-muted-foreground/80 tracking-widest uppercase">
            {icon}
            {label}
          </div>

          <div className="flex items-center gap-3">
            {value ? (
              <>
                <span className="font-semibold text-lg text-foreground truncate">
                  {mainText}
                </span>
                <div className="flex items-center gap-1.5">
                  {code && (
                    <span className="px-2 py-0.5 rounded-md bg-muted text-muted-foreground text-[11px] font-mono border border-border/50">
                      {code}
                    </span>
                  )}
                  {badge && (
                    <span className="px-2 py-0.5 rounded-md bg-violet-50 text-violet-700 text-[11px] font-mono font-medium border border-violet-200">
                      {badge}
                    </span>
                  )}
                </div>
              </>
            ) : (
              <span className="text-base text-muted-foreground/40 font-medium italic">
                {placeholder}
              </span>
            )}
          </div>
        </div>

        <SelectContent className="min-w-[300px]">
          {options.map((opt) => (
            <SelectItem key={opt.id} value={opt.id} className="py-3 cursor-pointer">
              <div className="flex flex-col gap-0.5">
                <div className="flex items-center justify-between gap-4">
                  <span className="font-medium text-base">{opt.main}</span>
                  {opt.badge && (
                    <span className="px-1.5 py-0.5 rounded bg-violet-50 text-violet-700 text-[10px] font-mono border border-violet-200">
                      {opt.badge}
                    </span>
                  )}
                </div>
                {opt.code && (
                  <span className="text-xs text-muted-foreground font-mono">
                    {opt.code}
                  </span>
                )}
              </div>
            </SelectItem>
          ))}
        </SelectContent>
      </Select>

      {!disabled && (
        <ChevronDown className="absolute right-4 top-1/2 -translate-y-1/2 w-5 h-5 text-muted-foreground/20 group-hover:text-muted-foreground/50 transition-colors" />
      )}
    </div>
  )
}

function FolderIcon({ className }: { className?: string }) {
  return (
    <svg
      xmlns="http://www.w3.org/2000/svg"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="2"
      strokeLinecap="round"
      strokeLinejoin="round"
      className={className}
    >
      <path d="M20 20a2 2 0 0 0 2-2V8a2 2 0 0 0-2-2h-7.9a2 2 0 0 1-1.69-.9L9.6 3.9A2 2 0 0 0 7.93 3H4a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2Z" />
    </svg>
  )
}
