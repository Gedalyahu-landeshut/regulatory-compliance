"use client"

import { useState, useRef, useEffect, useCallback, useMemo } from "react"
import {
  AlertTriangle,
  XCircle,
  Info,
  Trash2,
} from "lucide-react"
import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import type { FormulaItem, AlertType } from "../../../../types"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { InciExpansion } from "./inci-expansion"

interface FormulaRowProps {
  item: FormulaItem
  isLastAdded?: boolean
  isFocused?: boolean
  rowIndex: number
  onFocus: () => void
  onNavigateNext: () => void
  onNavigatePrev: () => void
}

// Lifecycle status styles for RM Code cell only
const lifecycleStyles = {
  authorized: {
    bg: "bg-green-50",
    dot: "bg-green-500",
    label: "Authorized",
    description: "Approved for production use",
  },
  experimental: {
    bg: "bg-yellow-50",
    dot: "bg-yellow-500",
    label: "Experimental",
    description: "Under evaluation - not yet approved",
  },
  restricted: {
    bg: "bg-orange-50",
    dot: "bg-orange-500",
    label: "Restricted",
    description: "Limited use - check regulations",
  },
} as const

// Editable field indices for Tab navigation within a row
const EDITABLE_FIELDS = ["phase", "percentage", "costPerKg", "lotNumber"] as const
type EditableField = typeof EDITABLE_FIELDS[number]

export function FormulaRow({
  item,
  isLastAdded,
  isFocused,
  rowIndex,
  onFocus,
  onNavigateNext,
  onNavigatePrev,
}: FormulaRowProps) {
  const { state, updateItem, deleteItem } = useWorkspace()
  const [isHovered, setIsHovered] = useState(false)
  const [activeField, setActiveField] = useState<EditableField | null>(null)

  // Refs for each editable field
  const phaseRef = useRef<HTMLInputElement>(null)
  const percentageRef = useRef<HTMLInputElement>(null)
  const costRef = useRef<HTMLInputElement>(null)
  const lotRef = useRef<HTMLInputElement>(null)
  const rowRef = useRef<HTMLDivElement>(null)

  // Memoize fieldRefs to prevent useCallback dependency changes on every render
  const fieldRefs = useMemo<Record<EditableField, React.RefObject<HTMLInputElement | null>>>(() => ({
    phase: phaseRef,
    percentage: percentageRef,
    costPerKg: costRef,
    lotNumber: lotRef,
  }), [])

  const isExpanded = state.expandedItems.has(item.id)
  const hasAlerts = item.alerts.length > 0
  const highestAlert = item.alerts.reduce<AlertType | null>((highest, alert) => {
    if (!highest) return alert.type
    if (alert.type === "error") return "error"
    if (alert.type === "warning" && highest !== "error") return "warning"
    return highest
  }, null)

  const hasInciComposition = item.inciComposition && item.inciComposition.length > 0

  // Focus first field when row becomes focused
  useEffect(() => {
    if (isFocused && !activeField) {
      phaseRef.current?.focus()
    }
  }, [isFocused, activeField])

  // Auto-focus phase field on last added item
  useEffect(() => {
    if (isLastAdded) {
      setTimeout(() => {
        phaseRef.current?.focus()
        phaseRef.current?.select()
      }, 50)
    }
  }, [isLastAdded])

  // Navigate to next/previous field or row
  const navigateField = useCallback((direction: "next" | "prev") => {
    if (!activeField) return

    const currentIndex = EDITABLE_FIELDS.indexOf(activeField)

    if (direction === "next") {
      if (currentIndex < EDITABLE_FIELDS.length - 1) {
        // Move to next field in same row
        const nextField = EDITABLE_FIELDS[currentIndex + 1]
        setActiveField(nextField)
        setTimeout(() => {
          fieldRefs[nextField].current?.focus()
          fieldRefs[nextField].current?.select()
        }, 10)
      } else {
        // Move to first field of next row
        onNavigateNext()
        setActiveField("phase")
      }
    } else {
      if (currentIndex > 0) {
        // Move to previous field in same row
        const prevField = EDITABLE_FIELDS[currentIndex - 1]
        setActiveField(prevField)
        setTimeout(() => {
          fieldRefs[prevField].current?.focus()
          fieldRefs[prevField].current?.select()
        }, 10)
      } else {
        // Move to last field of previous row
        onNavigatePrev()
        setActiveField("lotNumber")
      }
    }
  }, [activeField, fieldRefs, onNavigateNext, onNavigatePrev])

  // Handle keyboard navigation
  const handleKeyDown = useCallback((e: React.KeyboardEvent<HTMLInputElement>, field: EditableField) => {
    switch (e.key) {
      case "Tab":
        e.preventDefault()
        navigateField(e.shiftKey ? "prev" : "next")
        break

      case "Enter":
        e.preventDefault()
        navigateField("next")
        break

      case "Escape":
        e.preventDefault()
        e.currentTarget.blur()
        setActiveField(null)
        break

      case "ArrowDown":
        if (!e.shiftKey) {
          e.preventDefault()
          onNavigateNext()
        }
        break

      case "ArrowUp":
        if (!e.shiftKey) {
          e.preventDefault()
          onNavigatePrev()
        }
        break

      case "Delete":
        if (e.ctrlKey || e.metaKey) {
          e.preventDefault()
          deleteItem(item.id)
        }
        break
    }
  }, [navigateField, onNavigateNext, onNavigatePrev, deleteItem, item.id])

  // Handle focus on any field
  const handleFieldFocus = useCallback((field: EditableField) => {
    setActiveField(field)
    onFocus()
  }, [onFocus])

  // Handle blur
  const handleFieldBlur = useCallback(() => {
    setTimeout(() => {
      if (!rowRef.current?.contains(document.activeElement)) {
        setActiveField(null)
      }
    }, 10)
  }, [])

  // Get lifecycle style (default to authorized if not set)
  const lifecycle = item.lifecycleStatus || "authorized"
  const lifecycleStyle = lifecycleStyles[lifecycle]

  return (
    <div
      ref={rowRef}
      className={cn(
        "group transition-all",
        "hover:bg-muted/30",
        isFocused && "ring-2 ring-violet-500 ring-inset bg-violet-50/30"
      )}
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
      onClick={onFocus}
      role="row"
      aria-rowindex={rowIndex + 1}
    >
      {/* Main Row */}
      <div className="grid grid-cols-[40px_60px_50px_120px_60px_1fr_80px_40px_80px_150px_80px_80px_100px] gap-0 text-[11px] items-center border-b hover:bg-blue-50/50 transition-colors">
        {/* Order */}
        <div className="flex items-center justify-center border-r h-full py-1 text-muted-foreground">
          {item.displayOrder}
        </div>

        {/* Warnings */}
        <div className="flex items-center justify-center border-r h-full py-1 gap-1">
          {item.alerts.some(a => a.category === 'cmr') && (
            <TooltipProvider>
              <Tooltip>
                <TooltipTrigger>
                  <span className="bg-red-200 text-red-800 px-1 rounded text-[10px] font-bold">CMR</span>
                </TooltipTrigger>
                <TooltipContent>
                  <p className="text-xs">CMR substance detected</p>
                </TooltipContent>
              </Tooltip>
            </TooltipProvider>
          )}
          {item.alerts.some(a => a.category === 'blacklist') && (
            <TooltipProvider>
              <Tooltip>
                <TooltipTrigger>
                  <span className="bg-red-200 text-red-800 px-1 rounded text-[10px] font-bold">BL</span>
                </TooltipTrigger>
                <TooltipContent>
                  <p className="text-xs">Blacklisted ingredient</p>
                </TooltipContent>
              </Tooltip>
            </TooltipProvider>
          )}
        </div>

        {/* Phase - Editable */}
        <div className="flex items-center justify-center border-r h-full p-0">
          <input
            ref={phaseRef}
            className={cn(
              "w-full h-full text-center bg-transparent focus:bg-white focus:outline-none focus:ring-2 focus:ring-violet-500 focus:ring-inset font-medium uppercase transition-all",
              activeField === "phase" && "bg-white ring-2 ring-violet-500 ring-inset"
            )}
            value={item.phase}
            onChange={(e) => {
              const val = e.target.value.toUpperCase()
              if (val.length <= 2) {
                updateItem({ itemId: item.id, updates: { phase: val } })
              }
            }}
            onFocus={(e) => {
              handleFieldFocus("phase")
              e.target.select()
            }}
            onBlur={handleFieldBlur}
            onKeyDown={(e) => handleKeyDown(e, "phase")}
            maxLength={2}
            aria-label="Phase"
          />
        </div>

        {/* RM Code - Colored cell based on lifecycle status */}
        <TooltipProvider>
          <Tooltip>
            <TooltipTrigger asChild>
              <div className={cn(
                "flex items-center gap-1.5 border-r h-full px-2 py-1 cursor-default transition-colors",
                lifecycleStyle.bg
              )}>
                <div className={cn(
                  "w-2 h-2 rounded-full shrink-0 ring-1 ring-white/50",
                  lifecycleStyle.dot
                )} />
                <span className="font-mono truncate">{item.rawMaterialCode}</span>
              </div>
            </TooltipTrigger>
            <TooltipContent side="top" className="text-xs">
              <div className="flex items-center gap-2">
                <div className={cn("w-2 h-2 rounded-full", lifecycleStyle.dot)} />
                <div>
                  <p className="font-medium">{lifecycleStyle.label}</p>
                  <p className="text-muted-foreground">{lifecycleStyle.description}</p>
                </div>
              </div>
            </TooltipContent>
          </Tooltip>
        </TooltipProvider>

        {/* Intermedi */}
        <div className="border-r h-full bg-gray-50"></div>

        {/* Raw Material */}
        <div className="flex items-center border-r h-full px-2 py-1 font-medium truncate">
          {item.rawMaterialName}
        </div>

        {/* Quantity (calculated) */}
        <div className="flex items-center justify-end border-r h-full px-2 py-1 tabular-nums text-muted-foreground">
          {(item.percentage * 4).toFixed(5)}
        </div>

        {/* Unit */}
        <div className="flex items-center justify-center border-r h-full py-1 text-muted-foreground">
          g
        </div>

        {/* Percentage - Editable */}
        <div className="flex items-center justify-end border-r h-full p-0">
          <input
            ref={percentageRef}
            className={cn(
              "w-full h-full text-right px-2 bg-transparent focus:bg-white focus:outline-none focus:ring-2 focus:ring-violet-500 focus:ring-inset tabular-nums font-medium transition-all",
              activeField === "percentage" && "bg-white ring-2 ring-violet-500 ring-inset"
            )}
            type="number"
            step="0.00001"
            value={item.percentage}
            onChange={(e) => {
              const val = parseFloat(e.target.value)
              if (!isNaN(val)) {
                updateItem({ itemId: item.id, updates: { percentage: val } })
              }
            }}
            onFocus={(e) => {
              handleFieldFocus("percentage")
              e.target.select()
            }}
            onBlur={handleFieldBlur}
            onKeyDown={(e) => handleKeyDown(e, "percentage")}
            aria-label="Percentage"
          />
        </div>

        {/* Substance Identification */}
        <div className="flex items-center border-r h-full px-2 py-1 text-muted-foreground truncate">
          {item.inciName}
        </div>

        {/* Cost / kg - Editable */}
        <div className="flex items-center justify-end border-r h-full p-0">
          <input
            ref={costRef}
            className={cn(
              "w-full h-full text-right px-2 bg-transparent focus:bg-white focus:outline-none focus:ring-2 focus:ring-violet-500 focus:ring-inset tabular-nums transition-all",
              activeField === "costPerKg" && "bg-white ring-2 ring-violet-500 ring-inset"
            )}
            type="number"
            step="0.0001"
            value={item.costPerKg || 0}
            onChange={(e) => {
              const val = parseFloat(e.target.value)
              if (!isNaN(val)) {
                updateItem({ itemId: item.id, updates: { costPerKg: val } })
              }
            }}
            onFocus={(e) => {
              handleFieldFocus("costPerKg")
              e.target.select()
            }}
            onBlur={handleFieldBlur}
            onKeyDown={(e) => handleKeyDown(e, "costPerKg")}
            aria-label="Cost per kg"
          />
        </div>

        {/* Trial cost (calculated) */}
        <div className="flex items-center justify-end border-r h-full px-2 py-1 tabular-nums text-muted-foreground">
          {((item.costPerKg || 0) * (item.percentage / 100)).toFixed(4)}
        </div>

        {/* Lot Number - Editable */}
        <div className="flex items-center h-full p-0 relative group/lot">
          <input
            ref={lotRef}
            className={cn(
              "w-full h-full px-2 bg-transparent focus:bg-white focus:outline-none focus:ring-2 focus:ring-violet-500 focus:ring-inset text-muted-foreground truncate transition-all pr-8",
              activeField === "lotNumber" && "bg-white ring-2 ring-violet-500 ring-inset"
            )}
            value={item.lotNumber || ""}
            placeholder="L24-001"
            onChange={(e) => {
              updateItem({ itemId: item.id, updates: { lotNumber: e.target.value } })
            }}
            onFocus={(e) => {
              handleFieldFocus("lotNumber")
              e.target.select()
            }}
            onBlur={handleFieldBlur}
            onKeyDown={(e) => handleKeyDown(e, "lotNumber")}
            aria-label="Lot number"
          />

          {/* Delete button - visible on hover or focus */}
          <button
            className={cn(
              "absolute right-1 p-1 rounded text-muted-foreground/50 hover:text-red-500 hover:bg-red-50 transition-all opacity-0 group-hover/lot:opacity-100",
              isFocused && "opacity-100"
            )}
            onClick={(e) => {
              e.stopPropagation()
              deleteItem(item.id)
            }}
            tabIndex={-1}
            title="Delete ingredient (Ctrl+Delete)"
          >
            <Trash2 className="h-3.5 w-3.5" />
          </button>
        </div>
      </div>

      {/* INCI Expansion */}
      {isExpanded && hasInciComposition && (
        <InciExpansion components={item.inciComposition!} />
      )}

      {/* Alert Badges */}
      {hasAlerts && item.alerts.some((a) => a.category === "blacklist" || a.category === "cmr") && (
        <div className="flex items-center gap-2 px-3 pb-2 ml-10">
          {item.alerts
            .filter((a) => a.category === "blacklist" || a.category === "cmr")
            .map((alert) => (
              <Badge
                key={alert.id}
                variant="destructive"
                className="text-[10px] h-5"
              >
                {alert.category === "blacklist" ? "BLACKLIST" : "CMR"}
              </Badge>
            ))}
        </div>
      )}
    </div>
  )
}
