"use client"

import { useState, useCallback, useRef, useMemo } from "react"
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogDescription,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { ScrollArea } from "@/shared/ui/scroll-area"
import {
  AlertTriangle,
  XCircle,
  Search,
  Plus,
  Check,
  Keyboard,
  ArrowRight,
} from "lucide-react"
import { cn } from "@/shared/lib/utils"
import { useWorkspace } from "../../../../contexts/workspace-context"
import {
  searchRawMaterials,
  MOCK_RAW_MATERIALS_DB,
} from "../../../../lib/mock-data"
import type { RawMaterialSearchResult } from "../../../../types"

interface QuickAddDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
}

type FieldStep = "search" | "phase" | "percentage" | "lot"

const PHASES = ["A", "B", "C", "D", "E", "F"]

export function QuickAddDialog({ open, onOpenChange }: QuickAddDialogProps) {
  const { state, addItem } = useWorkspace()

  // Form state
  const [search, setSearch] = useState("")
  const [selectedMaterial, setSelectedMaterial] = useState<RawMaterialSearchResult | null>(null)
  const [phase, setPhase] = useState(state.searchTargetPhase || "A")
  const [percentage, setPercentage] = useState("1.0")
  const [lotNumber, setLotNumber] = useState("")
  const [activeStep, setActiveStep] = useState<FieldStep>("search")
  const [highlightedIndex, setHighlightedIndex] = useState(0)

  // Refs for field focus
  const searchInputRef = useRef<HTMLInputElement>(null)
  const phaseInputRef = useRef<HTMLInputElement>(null)
  const percentageInputRef = useRef<HTMLInputElement>(null)
  const lotInputRef = useRef<HTMLInputElement>(null)
  const addButtonRef = useRef<HTMLButtonElement>(null)
  const addContinueButtonRef = useRef<HTMLButtonElement>(null)

  // Already used materials
  const currentItemIds = useMemo(() => {
    return state.trial?.items.map((item) => item.rawMaterialId) || []
  }, [state.trial])

  // Search results
  const searchResults = useMemo(() => {
    if (!search.trim()) {
      return MOCK_RAW_MATERIALS_DB.filter(rm => !currentItemIds.includes(rm.id)).slice(0, 8)
    }
    return searchRawMaterials(search, {
      textOperator: "CONTAINS",
      excludeIds: currentItemIds,
    }).slice(0, 8)
  }, [search, currentItemIds])

  // Derive a safe highlighted index - clamp to valid range
  const safeHighlightedIndex = useMemo(() => {
    if (searchResults.length === 0) return 0
    return Math.min(highlightedIndex, searchResults.length - 1)
  }, [highlightedIndex, searchResults.length])

  // Reset form when dialog opens - use onOpenChange wrapper
  const handleOpenChange = useCallback((newOpen: boolean) => {
    if (newOpen) {
      // Reset form state when opening
      setSearch("")
      setSelectedMaterial(null)
      setPhase(state.searchTargetPhase || "A")
      setPercentage("1.0")
      setLotNumber("")
      setActiveStep("search")
      setHighlightedIndex(0)
      // Focus search input after a brief delay
      setTimeout(() => searchInputRef.current?.focus(), 50)
    }
    onOpenChange(newOpen)
  }, [state.searchTargetPhase, onOpenChange])

  // Handle material selection
  const selectMaterial = useCallback((material: RawMaterialSearchResult) => {
    setSelectedMaterial(material)
    setSearch(material.name)
    setActiveStep("phase")
    setTimeout(() => phaseInputRef.current?.focus(), 10)
  }, [])

  // Handle form submission
  const handleSubmit = useCallback((continueAdding: boolean = false) => {
    if (!selectedMaterial) return

    const pctValue = parseFloat(percentage)
    if (isNaN(pctValue) || pctValue <= 0) return

    addItem({
      rawMaterial: selectedMaterial,
      phase: phase.toUpperCase(),
      percentage: pctValue,
    })

    // If lot number was entered, update it (would need context action)
    // For now, we add the item and lot can be edited inline

    if (continueAdding) {
      // Reset for next addition
      setSearch("")
      setSelectedMaterial(null)
      setPhase(phase) // Keep same phase
      setPercentage("1.0")
      setLotNumber("")
      setActiveStep("search")
      setHighlightedIndex(0)
      setTimeout(() => searchInputRef.current?.focus(), 10)
    } else {
      // Just close - no need to reset since we'll reset on next open
      onOpenChange(false)
    }
  }, [selectedMaterial, phase, percentage, addItem, onOpenChange])

  // Keyboard navigation
  const handleKeyDown = useCallback((e: React.KeyboardEvent) => {
    // Global shortcuts
    if (e.key === "Escape") {
      e.preventDefault()
      handleOpenChange(false)
      return
    }

    // Submit shortcuts
    if ((e.metaKey || e.ctrlKey) && e.key === "Enter") {
      e.preventDefault()
      if (selectedMaterial) {
        handleSubmit(true) // Add and continue
      }
      return
    }

    if (e.key === "Enter" && activeStep !== "search" && selectedMaterial) {
      e.preventDefault()
      handleSubmit(false)
      return
    }

    // Search-specific navigation (arrow keys and enter to select)
    if (activeStep === "search") {
      if (e.key === "ArrowDown") {
        e.preventDefault()
        setHighlightedIndex(prev =>
          Math.min(prev + 1, searchResults.length - 1)
        )
        return
      } else if (e.key === "ArrowUp") {
        e.preventDefault()
        setHighlightedIndex(prev => Math.max(prev - 1, 0))
        return
      } else if (e.key === "Enter" && searchResults.length > 0) {
        e.preventDefault()
        selectMaterial(searchResults[safeHighlightedIndex])
        return
      } else if (e.key === "Tab" && !e.shiftKey && selectedMaterial) {
        e.preventDefault()
        setActiveStep("phase")
        setTimeout(() => phaseInputRef.current?.focus(), 10)
        return
      }
    }

    // Tab navigation between fields (for non-search steps)
    if (e.key === "Tab" && activeStep !== "search") {
      e.preventDefault()

      if (e.shiftKey) {
        // Backward navigation
        if (activeStep === "phase") {
          setActiveStep("search")
          setSelectedMaterial(null)
          setSearch("")
          setTimeout(() => searchInputRef.current?.focus(), 10)
        } else if (activeStep === "percentage") {
          setActiveStep("phase")
          setTimeout(() => phaseInputRef.current?.focus(), 10)
        } else if (activeStep === "lot") {
          setActiveStep("percentage")
          setTimeout(() => percentageInputRef.current?.focus(), 10)
        }
      } else {
        // Forward navigation
        if (activeStep === "phase") {
          setActiveStep("percentage")
          setTimeout(() => percentageInputRef.current?.focus(), 10)
        } else if (activeStep === "percentage") {
          setActiveStep("lot")
          setTimeout(() => lotInputRef.current?.focus(), 10)
        } else if (activeStep === "lot") {
          setTimeout(() => addButtonRef.current?.focus(), 10)
        }
      }
    }
  }, [activeStep, selectedMaterial, searchResults, safeHighlightedIndex, selectMaterial, handleSubmit, handleOpenChange])

  // Phase keyboard shortcuts
  const handlePhaseKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    // Allow direct phase selection with A-F keys
    const key = e.key.toUpperCase()
    if (PHASES.includes(key)) {
      setPhase(key)
    }
  }

  const isFormValid = selectedMaterial && phase && parseFloat(percentage) > 0

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent
        className="sm:max-w-[800px] p-0 gap-0"
        onKeyDown={handleKeyDown}
      >
        <DialogHeader className="px-6 pt-6 pb-4 border-b bg-muted/30">
          <DialogTitle className="flex items-center gap-2">
            <Plus className="h-5 w-5 text-violet-600" />
            Quick Add Ingredient
          </DialogTitle>
          <DialogDescription className="flex items-center gap-4 text-xs mt-2">
            <span className="flex items-center gap-1">
              <Keyboard className="h-3 w-3" />
              Tab to navigate
            </span>
            <span className="flex items-center gap-1">
              <kbd className="px-1.5 py-0.5 bg-muted rounded text-[10px] font-mono">↑↓</kbd>
              Select ingredient
            </span>
            <span className="flex items-center gap-1">
              <kbd className="px-1.5 py-0.5 bg-muted rounded text-[10px] font-mono">Enter</kbd>
              Add
            </span>
            <span className="flex items-center gap-1">
              <kbd className="px-1.5 py-0.5 bg-muted rounded text-[10px] font-mono">⌘+Enter</kbd>
              Add & Continue
            </span>
          </DialogDescription>
        </DialogHeader>

        <div className="p-6 space-y-6">
          {/* Progress indicator */}
          <div className="flex items-center gap-2 text-xs">
            <StepIndicator
              step={1}
              label="Ingredient"
              active={activeStep === "search"}
              completed={!!selectedMaterial}
            />
            <ArrowRight className="h-3 w-3 text-muted-foreground" />
            <StepIndicator
              step={2}
              label="Phase"
              active={activeStep === "phase"}
              completed={activeStep !== "search" && !!phase}
            />
            <ArrowRight className="h-3 w-3 text-muted-foreground" />
            <StepIndicator
              step={3}
              label="%"
              active={activeStep === "percentage"}
              completed={activeStep === "lot" && parseFloat(percentage) > 0}
            />
            <ArrowRight className="h-3 w-3 text-muted-foreground" />
            <StepIndicator
              step={4}
              label="Lot"
              active={activeStep === "lot"}
              completed={false}
              optional
            />
          </div>

          {/* Search Field */}
          <div className="space-y-2">
            <Label htmlFor="search" className="text-sm font-medium flex items-center gap-2">
              <span className={cn(
                "w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-bold",
                activeStep === "search" ? "bg-violet-600 text-white" : "bg-muted text-muted-foreground"
              )}>
                1
              </span>
              Raw Material
              {selectedMaterial && (
                <Badge variant="secondary" className="ml-2 text-[10px]">
                  <Check className="h-3 w-3 mr-1" />
                  Selected
                </Badge>
              )}
            </Label>
            <div className="relative">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
              <Input
                ref={searchInputRef}
                id="search"
                placeholder="Type to search by code, name, or INCI..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value)
                  setSelectedMaterial(null)
                  setActiveStep("search")
                }}
                onFocus={() => setActiveStep("search")}
                className={cn(
                  "pl-10 h-11",
                  activeStep === "search" && "ring-2 ring-violet-500 border-violet-500"
                )}
              />
            </div>

            {/* Search Results */}
            {activeStep === "search" && !selectedMaterial && (
              <ScrollArea className="h-[200px] rounded-md border">
                <div className="p-1">
                  {searchResults.length === 0 ? (
                    <div className="px-4 py-8 text-center text-muted-foreground text-sm">
                      No ingredients found
                    </div>
                  ) : (
                    searchResults.map((rm, index) => (
                      <button
                        key={rm.id}
                        type="button"
                        onClick={() => selectMaterial(rm)}
                        className={cn(
                          "w-full flex items-center justify-between px-3 py-2.5 text-left rounded-md transition-colors",
                          index === safeHighlightedIndex
                            ? "bg-violet-100 text-violet-900"
                            : "hover:bg-muted/50"
                        )}
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          <div className="flex flex-col gap-0.5">
                            {rm.isBlacklisted && <XCircle className="h-3.5 w-3.5 text-red-500" />}
                            {rm.isCmr && <XCircle className="h-3.5 w-3.5 text-red-500" />}
                            {rm.hasRestrictions && !rm.isBlacklisted && (
                              <AlertTriangle className="h-3.5 w-3.5 text-amber-500" />
                            )}
                          </div>
                          <div className="flex flex-col min-w-0">
                            <div className="flex items-center gap-2">
                              <span className="font-mono text-xs text-muted-foreground">{rm.code}</span>
                              <span className="font-medium text-sm truncate">{rm.name}</span>
                            </div>
                            <span className="text-xs text-muted-foreground truncate">{rm.inciName}</span>
                          </div>
                        </div>
                        <div className="flex items-center gap-2 flex-shrink-0">
                          {rm.costPerKg !== null && (
                            <span className="text-xs tabular-nums text-muted-foreground">
                              {rm.costPerKg.toFixed(2)} €/kg
                            </span>
                          )}
                          {rm.isBlacklisted && (
                            <Badge variant="destructive" className="text-[9px] h-4">BLACKLIST</Badge>
                          )}
                          {rm.isCmr && (
                            <Badge variant="destructive" className="text-[9px] h-4">CMR</Badge>
                          )}
                        </div>
                      </button>
                    ))
                  )}
                </div>
              </ScrollArea>
            )}

            {/* Selected Material Preview */}
            {selectedMaterial && (
              <div className="flex items-center gap-3 p-3 rounded-md bg-violet-50 border border-violet-200">
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <span className="font-mono text-xs text-violet-600">{selectedMaterial.code}</span>
                    <span className="font-medium text-sm truncate">{selectedMaterial.name}</span>
                  </div>
                  <span className="text-xs text-muted-foreground">{selectedMaterial.inciName}</span>
                </div>
                <Button
                  type="button"
                  variant="ghost"
                  size="sm"
                  onClick={() => {
                    setSelectedMaterial(null)
                    setSearch("")
                    setActiveStep("search")
                    setTimeout(() => searchInputRef.current?.focus(), 10)
                  }}
                  className="text-xs h-7"
                >
                  Change
                </Button>
              </div>
            )}
          </div>

          {/* Phase, Percentage, Lot - Inline */}
          <div className="grid grid-cols-3 gap-4">
            {/* Phase */}
            <div className="space-y-2">
              <Label htmlFor="phase" className="text-sm font-medium flex items-center gap-2">
                <span className={cn(
                  "w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-bold",
                  activeStep === "phase" ? "bg-violet-600 text-white" : "bg-muted text-muted-foreground"
                )}>
                  2
                </span>
                Phase
              </Label>
              <Input
                ref={phaseInputRef}
                id="phase"
                value={phase}
                onChange={(e) => setPhase(e.target.value.toUpperCase().slice(0, 2))}
                onFocus={() => setActiveStep("phase")}
                onKeyDown={handlePhaseKeyDown}
                placeholder="A"
                maxLength={2}
                disabled={!selectedMaterial}
                className={cn(
                  "text-center font-medium h-11 text-lg",
                  activeStep === "phase" && "ring-2 ring-violet-500 border-violet-500"
                )}
              />
              <div className="flex gap-1 justify-center">
                {PHASES.map((p) => (
                  <button
                    key={p}
                    type="button"
                    onClick={() => {
                      setPhase(p)
                      setActiveStep("percentage")
                      setTimeout(() => percentageInputRef.current?.focus(), 10)
                    }}
                    disabled={!selectedMaterial}
                    className={cn(
                      "w-7 h-7 rounded text-xs font-medium transition-colors",
                      phase === p
                        ? "bg-violet-600 text-white"
                        : "bg-muted hover:bg-muted/80 disabled:opacity-50"
                    )}
                  >
                    {p}
                  </button>
                ))}
              </div>
            </div>

            {/* Percentage */}
            <div className="space-y-2">
              <Label htmlFor="percentage" className="text-sm font-medium flex items-center gap-2">
                <span className={cn(
                  "w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-bold",
                  activeStep === "percentage" ? "bg-violet-600 text-white" : "bg-muted text-muted-foreground"
                )}>
                  3
                </span>
                Percentage
              </Label>
              <div className="relative">
                <Input
                  ref={percentageInputRef}
                  id="percentage"
                  type="number"
                  step="0.001"
                  min="0"
                  max="100"
                  value={percentage}
                  onChange={(e) => setPercentage(e.target.value)}
                  onFocus={(e) => {
                    setActiveStep("percentage")
                    e.target.select()
                  }}
                  disabled={!selectedMaterial}
                  className={cn(
                    "text-right pr-8 font-mono h-11 text-lg",
                    activeStep === "percentage" && "ring-2 ring-violet-500 border-violet-500"
                  )}
                />
                <span className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground">%</span>
              </div>
              {/* Quick percentage buttons */}
              <div className="flex gap-1 justify-center">
                {[0.5, 1, 5, 10, 25].map((p) => (
                  <button
                    key={p}
                    type="button"
                    onClick={() => {
                      setPercentage(p.toString())
                      setActiveStep("lot")
                      setTimeout(() => lotInputRef.current?.focus(), 10)
                    }}
                    disabled={!selectedMaterial}
                    className={cn(
                      "px-2 h-7 rounded text-xs font-medium transition-colors",
                      parseFloat(percentage) === p
                        ? "bg-violet-600 text-white"
                        : "bg-muted hover:bg-muted/80 disabled:opacity-50"
                    )}
                  >
                    {p}%
                  </button>
                ))}
              </div>
            </div>

            {/* Lot Number */}
            <div className="space-y-2">
              <Label htmlFor="lot" className="text-sm font-medium flex items-center gap-2">
                <span className={cn(
                  "w-5 h-5 rounded-full flex items-center justify-center text-[10px] font-bold",
                  activeStep === "lot" ? "bg-violet-600 text-white" : "bg-muted text-muted-foreground"
                )}>
                  4
                </span>
                Lot Number
                <span className="text-muted-foreground font-normal">(optional)</span>
              </Label>
              <Input
                ref={lotInputRef}
                id="lot"
                value={lotNumber}
                onChange={(e) => setLotNumber(e.target.value)}
                onFocus={() => setActiveStep("lot")}
                placeholder="L24-001"
                disabled={!selectedMaterial}
                className={cn(
                  "h-11",
                  activeStep === "lot" && "ring-2 ring-violet-500 border-violet-500"
                )}
              />
            </div>
          </div>
        </div>

        {/* Footer Actions */}
        <div className="flex items-center justify-between px-6 py-4 border-t bg-muted/30">
          <div className="text-xs text-muted-foreground">
            {selectedMaterial && (
              <span>
                Cost: <span className="font-medium tabular-nums">
                  {selectedMaterial.costPerKg !== null
                    ? `${(selectedMaterial.costPerKg * parseFloat(percentage || "0") / 100).toFixed(4)} €/kg formula`
                    : "N/A"
                  }
                </span>
              </span>
            )}
          </div>
          <div className="flex items-center gap-2">
            <Button
              type="button"
              variant="outline"
              onClick={() => handleOpenChange(false)}
            >
              Cancel
              <kbd className="ml-2 px-1.5 py-0.5 bg-muted rounded text-[10px] font-mono">Esc</kbd>
            </Button>
            <Button
              ref={addContinueButtonRef}
              type="button"
              variant="secondary"
              onClick={() => handleSubmit(true)}
              disabled={!isFormValid}
            >
              Add & Continue
              <kbd className="ml-2 px-1.5 py-0.5 bg-muted rounded text-[10px] font-mono">⌘↵</kbd>
            </Button>
            <Button
              ref={addButtonRef}
              type="button"
              onClick={() => handleSubmit(false)}
              disabled={!isFormValid}
              className="bg-violet-600 hover:bg-violet-700"
            >
              <Plus className="h-4 w-4 mr-1" />
              Add Ingredient
              <kbd className="ml-2 px-1.5 py-0.5 bg-violet-500 rounded text-[10px] font-mono">↵</kbd>
            </Button>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  )
}

// Step indicator component
function StepIndicator({
  step,
  label,
  active,
  completed,
  optional
}: {
  step: number
  label: string
  active: boolean
  completed: boolean
  optional?: boolean
}) {
  return (
    <div className={cn(
      "flex items-center gap-1.5 px-2 py-1 rounded-full transition-colors",
      active && "bg-violet-100 text-violet-700",
      completed && !active && "text-green-600",
      !active && !completed && "text-muted-foreground"
    )}>
      <span className={cn(
        "w-4 h-4 rounded-full flex items-center justify-center text-[10px] font-bold",
        active && "bg-violet-600 text-white",
        completed && !active && "bg-green-600 text-white",
        !active && !completed && "bg-muted"
      )}>
        {completed && !active ? <Check className="h-2.5 w-2.5" /> : step}
      </span>
      <span className="text-[11px] font-medium">{label}</span>
      {optional && <span className="text-[9px] text-muted-foreground">(opt)</span>}
    </div>
  )
}
