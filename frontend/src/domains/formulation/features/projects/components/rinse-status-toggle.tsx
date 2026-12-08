// src/domains/formulation/features/projects/components/rinse-status-toggle.tsx
"use client"

import * as React from "react"
import { cn } from "@/shared/lib/utils"
import type { RinseStatus } from "../types"

interface RinseStatusToggleProps {
  options: RinseStatus[]
  value: string
  onValueChange: (id: string) => void
  disabled?: boolean
  id?: string
}

export function RinseStatusToggle({
  options,
  value,
  onValueChange,
  disabled,
  id,
}: RinseStatusToggleProps) {
  return (
    <div
      id={id}
      role="radiogroup"
      aria-label="Rinse status"
      className="inline-flex w-full overflow-hidden rounded-md border border-slate-300"
    >
      {options.map((opt) => {
        const active = value === opt.id
        return (
          <button
            key={opt.id}
            type="button"
            role="radio"
            aria-checked={active}
            disabled={disabled}
            onClick={() => onValueChange(opt.id)}
            className={cn(
              "flex-1 px-3 py-2 text-sm font-medium transition-colors",
              active
                ? "bg-slate-900 text-white"
                : "bg-white text-slate-600 hover:bg-slate-50",
              disabled && "cursor-not-allowed opacity-60",
            )}
          >
            {opt.name}
          </button>
        )
      })}
    </div>
  )
}
