"use client"

import * as React from "react"
import { ArrowDown, ArrowUp, Plus, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { MilestoneLabelCombobox } from "../../components/milestone-label-combobox"
import type { MilestoneLabel } from "../../types"

interface MilestoneLabelsEditorProps {
  value: string[]
  onChange: (next: string[]) => void
  disabled?: boolean
  /** Milestone-label library to autocomplete each step against (MP-642). */
  labels: MilestoneLabel[]
  /** Create-if-absent; returns the created/selected label name. */
  onCreateLabel: (name: string) => Promise<string>
}

export function MilestoneLabelsEditor({
  value,
  onChange,
  disabled,
  labels,
  onCreateLabel,
}: MilestoneLabelsEditorProps) {
  const update = (idx: number, label: string) => {
    onChange(value.map((v, i) => (i === idx ? label : v)))
  }

  const move = (idx: number, dir: -1 | 1) => {
    const target = idx + dir
    if (target < 0 || target >= value.length) return
    const next = [...value]
    ;[next[idx], next[target]] = [next[target], next[idx]]
    onChange(next)
  }

  const remove = (idx: number) => {
    onChange(value.filter((_, i) => i !== idx))
  }

  const add = () => {
    onChange([...value, ""])
  }

  return (
    <div className="space-y-2">
      <ul className="space-y-2">
        {value.map((label, idx) => (
          <li key={idx} className="flex items-center gap-2">
            <span className="w-6 text-right font-mono text-xs text-slate-400">{idx + 1}.</span>
            <div className="flex-1">
              <MilestoneLabelCombobox
                labels={labels}
                value={label}
                onChange={(next) => update(idx, next)}
                onCreate={onCreateLabel}
                disabled={disabled}
                placeholder={`Milestone ${idx + 1}`}
              />
            </div>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              onClick={() => move(idx, -1)}
              disabled={disabled || idx === 0}
              aria-label="Move up"
            >
              <ArrowUp className="h-4 w-4" />
            </Button>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              onClick={() => move(idx, 1)}
              disabled={disabled || idx === value.length - 1}
              aria-label="Move down"
            >
              <ArrowDown className="h-4 w-4" />
            </Button>
            <Button
              type="button"
              variant="ghost"
              size="icon"
              onClick={() => remove(idx)}
              disabled={disabled || value.length <= 1}
              aria-label="Remove milestone"
            >
              <Trash2 className="h-4 w-4 text-red-500" />
            </Button>
          </li>
        ))}
      </ul>
      <Button
        type="button"
        variant="outline"
        size="sm"
        onClick={add}
        disabled={disabled}
        className="w-full"
      >
        <Plus className="mr-1.5 h-3.5 w-3.5" /> Add milestone
      </Button>
    </div>
  )
}
