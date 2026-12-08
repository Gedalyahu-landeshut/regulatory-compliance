"use client"

import { Clock } from "lucide-react"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"

interface AuditInfoPopoverProps {
  createdAt: Date | string | null | undefined
  createdBy: string | null | undefined
  modifiedAt: Date | string | null | undefined
  modifiedBy: string | null | undefined
  align?: "start" | "center" | "end"
  className?: string
}

/**
 * Shared component for displaying audit information (created/modified)
 * in a compact popover format.
 *
 * Used across impurity and substance domains for consistent audit trail display.
 */
export function AuditInfoPopover({
  createdAt,
  createdBy,
  modifiedAt,
  modifiedBy,
  align = "end",
  className = "",
}: AuditInfoPopoverProps) {
  const getRelativeTime = (date: Date | string | null | undefined) => {
    if (!date) return "—"
    const d = typeof date === "string" ? new Date(date) : date
    const now = new Date()
    const diffMs = now.getTime() - d.getTime()
    const diffSecs = Math.floor(diffMs / 1000)
    const diffMins = Math.floor(diffSecs / 60)
    const diffHours = Math.floor(diffMins / 60)
    const diffDays = Math.floor(diffHours / 24)

    if (diffSecs < 60) return "just now"
    if (diffMins < 60) return `${diffMins} minute${diffMins !== 1 ? "s" : ""} ago`
    if (diffHours < 24) return `${diffHours} hour${diffHours !== 1 ? "s" : ""} ago`
    if (diffDays < 7) return `${diffDays} day${diffDays !== 1 ? "s" : ""} ago`
    return d.toLocaleDateString()
  }

  const formatDateFull = (date: Date | string | null | undefined) => {
    if (!date) return "—"
    const d = typeof date === "string" ? new Date(date) : date
    return new Intl.DateTimeFormat("en-US", {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    }).format(d)
  }

  return (
    <Popover>
      <PopoverTrigger asChild>
        <button
          className={`flex items-center gap-1.5 text-xs text-slate-500 hover:text-slate-700 transition-colors cursor-pointer ${className}`}
        >
          <Clock className="h-3.5 w-3.5" />
          <span>Modified {getRelativeTime(modifiedAt)}</span>
        </button>
      </PopoverTrigger>
      <PopoverContent align={align} className="w-64">
        <div className="space-y-4">
          <div className="space-y-1">
            <h4 className="text-sm font-semibold text-slate-900">Last Modified</h4>
            <p className="text-xs text-slate-600">{formatDateFull(modifiedAt)}</p>
            <p className="text-xs text-slate-500">by {modifiedBy || "Unknown"}</p>
          </div>
          <div className="border-t pt-4 space-y-1">
            <h4 className="text-sm font-semibold text-slate-900">Created</h4>
            <p className="text-xs text-slate-600">{formatDateFull(createdAt)}</p>
            <p className="text-xs text-slate-500">by {createdBy || "Unknown"}</p>
          </div>
        </div>
      </PopoverContent>
    </Popover>
  )
}
