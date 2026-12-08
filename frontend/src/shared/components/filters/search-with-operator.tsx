"use client"

import * as React from "react"
import { Search, X, ArrowRight, Asterisk } from "lucide-react"
import { Input } from "@/shared/ui/input"
import {
  Tooltip,
  TooltipContent,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"

interface SearchWithOperatorProps {
  value: string
  onChange: (value: string) => void
  textOperator: "STARTS_WITH" | "CONTAINS"
  onTextOperatorChange: (value: "STARTS_WITH" | "CONTAINS") => void
  placeholder?: string
  ariaLabel?: string
  className?: string
}

/**
 * Reusable search input with text operator toggle
 *
 * Features:
 * - Search icon on the left
 * - Clear button (X) on the right when input has value
 * - Operator toggle button with visual icons:
 *   - ArrowRight (→) for STARTS_WITH mode (blue background)
 *   - Asterisk (*) for CONTAINS mode (gray background)
 * - Tooltip showing current mode
 * - Fully accessible with ARIA labels
 *
 * @example
 * ```tsx
 * const [search, setSearch] = useState("")
 * const [operator, setOperator] = useState<"STARTS_WITH" | "CONTAINS">("STARTS_WITH")
 *
 * <SearchWithOperator
 *   value={search}
 *   onChange={setSearch}
 *   textOperator={operator}
 *   onTextOperatorChange={setOperator}
 *   placeholder="Search..."
 *   ariaLabel="Search items"
 * />
 * ```
 */
export function SearchWithOperator({
  value,
  onChange,
  textOperator,
  onTextOperatorChange,
  placeholder = "Search...",
  ariaLabel = "Search",
  className,
}: SearchWithOperatorProps) {
  const toggleOperator = React.useCallback(() => {
    onTextOperatorChange(textOperator === "STARTS_WITH" ? "CONTAINS" : "STARTS_WITH")
  }, [textOperator, onTextOperatorChange])

  const handleClear = React.useCallback(() => {
    onChange("")
  }, [onChange])

  return (
    <div className={cn("relative flex w-full", className)}>
      <Search
        className="pointer-events-none absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground"
        aria-hidden
      />
      <Input
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        className="w-full rounded-md border border-slate-200 pl-9 pr-20"
        aria-label={ariaLabel}
      />
      {/* Inline operator toggle */}
      <div className="absolute right-2 top-1/2 -translate-y-1/2 flex items-center gap-1">
        {value && (
          <button
            type="button"
            onClick={handleClear}
            className="text-slate-400 hover:text-slate-600 transition-colors p-1"
            aria-label="Clear search"
          >
            <X className="h-3 w-3" />
          </button>
        )}
        <Tooltip>
          <TooltipTrigger asChild>
            <button
              type="button"
              onClick={toggleOperator}
              className={cn(
                "flex items-center justify-center h-6 w-6 rounded transition-colors",
                textOperator === "STARTS_WITH"
                  ? "bg-blue-100 text-blue-700 hover:bg-blue-200"
                  : "bg-slate-100 text-slate-700 hover:bg-slate-200"
              )}
              aria-label={`Search mode: ${textOperator === "STARTS_WITH" ? "Starts With" : "Contains"}`}
            >
              {textOperator === "STARTS_WITH" ? (
                <ArrowRight className="h-3.5 w-3.5" />
              ) : (
                <Asterisk className="h-3.5 w-3.5" />
              )}
            </button>
          </TooltipTrigger>
          <TooltipContent side="bottom" className="text-xs">
            <p className="font-medium">
              {textOperator === "STARTS_WITH" ? "Starts With" : "Contains"}
            </p>
            <p className="text-muted-foreground">Click to toggle</p>
          </TooltipContent>
        </Tooltip>
      </div>
    </div>
  )
}
