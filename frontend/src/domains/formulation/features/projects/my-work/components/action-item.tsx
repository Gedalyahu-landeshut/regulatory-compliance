// src/domains/formulation/features/projects/my-work/components/action-item.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import {
  AlertCircle,
  AlertTriangle,
  ClipboardList,
  FlaskConical,
  Info,
  type LucideIcon,
} from "lucide-react"
import { cn } from "@/shared/lib/utils"
import type { ActionIconKind, ActionItem as ActionItemType } from "../lib/types"

interface ActionItemProps {
  action: ActionItemType
}

const ICON_MAP: Record<ActionIconKind, LucideIcon> = {
  review: ClipboardList,
  submit: FlaskConical,
  alert: AlertTriangle,
  warning: AlertCircle,
  info: Info,
}

const TILE_CLASS: Record<ActionIconKind, string> = {
  review: "bg-amber-100 text-amber-700",
  submit: "bg-blue-100 text-blue-700",
  alert: "bg-red-100 text-red-700",
  warning: "bg-amber-100 text-amber-700",
  info: "bg-slate-100 text-slate-700",
}

export function ActionItem({ action }: ActionItemProps) {
  const Icon = ICON_MAP[action.iconKind]
  return (
    <Link
      href={action.href}
      aria-label={action.title}
      className="block rounded-lg border border-slate-200 bg-white p-3 transition-colors hover:border-slate-400"
    >
      <div className="flex items-center gap-3">
        <div
          className={cn(
            "flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-md",
            TILE_CLASS[action.iconKind],
          )}
        >
          <Icon className="h-4 w-4" aria-hidden />
        </div>
        <div className="min-w-0 flex-1">
          <div className="truncate text-[13px] font-medium text-slate-900">
            {action.title}
          </div>
          <div className="truncate text-[11.5px] text-slate-500">
            {action.subtitle}
          </div>
        </div>
        <div
          className={cn(
            "flex-shrink-0 text-[11.5px]",
            action.urgency === "urgent"
              ? "font-semibold text-red-500"
              : "text-slate-500",
          )}
        >
          {action.urgencyLabel}
        </div>
      </div>
    </Link>
  )
}
