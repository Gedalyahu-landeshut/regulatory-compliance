// src/domains/formulation/features/projects/my-work/components/activity-item.tsx
"use client"

import * as React from "react"
import Link from "next/link"
import { formatDistanceToNow } from "date-fns"
import {
  AlertCircle,
  AlertTriangle,
  ClipboardList,
  FlaskConical,
  Info,
  type LucideIcon,
} from "lucide-react"
import { cn } from "@/shared/lib/utils"
import type { ActionIconKind, ActivityItem as ActivityItemType } from "../lib/types"

interface ActivityItemProps {
  activity: ActivityItemType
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

function relativeTime(iso: string): string {
  try {
    return formatDistanceToNow(new Date(iso), { addSuffix: true })
  } catch {
    return iso
  }
}

export function ActivityItem({ activity }: ActivityItemProps) {
  const Icon = ICON_MAP[activity.iconKind]
  return (
    <Link
      href={activity.href}
      aria-label={activity.title}
      className="block rounded-lg border border-slate-200 bg-white p-3 transition-colors hover:border-slate-400"
    >
      <div className="flex items-center gap-3">
        <div
          className={cn(
            "flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-md",
            TILE_CLASS[activity.iconKind],
          )}
        >
          <Icon className="h-4 w-4" aria-hidden />
        </div>
        <div className="min-w-0 flex-1">
          <div className="truncate text-[13px] font-medium text-slate-900">
            {activity.title}
          </div>
          <div className="truncate text-[11.5px] text-slate-500">
            {activity.subtitle}
          </div>
        </div>
        <div className="flex-shrink-0 text-[11.5px] text-slate-500">
          {relativeTime(activity.timestamp)}
        </div>
      </div>
    </Link>
  )
}
