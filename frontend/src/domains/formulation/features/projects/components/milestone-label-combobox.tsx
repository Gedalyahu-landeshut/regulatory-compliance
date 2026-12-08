// src/domains/formulation/features/projects/components/milestone-label-combobox.tsx
"use client"

import * as React from "react"
import { Combobox } from "@/shared/ui/combobox"
import type { MilestoneLabel } from "../types"

interface MilestoneLabelComboboxProps {
  /** The current milestone-label library to autocomplete against. */
  labels: MilestoneLabel[]
  /** Selected label name (labels are stored as text, not ids). */
  value: string
  onChange: (value: string) => void
  /** Create-if-absent; returns the created/selected label name. */
  onCreate: (name: string) => Promise<string>
  disabled?: boolean
  placeholder?: string
}

/**
 * Autocomplete over the shared milestone-label library with inline "create new"
 * (MP-642). Thin wrapper over the shared `Combobox` (`allowCreate`). Used by both
 * the milestone-template editor and the project milestone table, so the value is
 * the label *name* (matching how templates and project milestones store labels).
 */
export function MilestoneLabelCombobox({
  labels,
  value,
  onChange,
  onCreate,
  disabled,
  placeholder = "Select or type a label…",
}: MilestoneLabelComboboxProps) {
  const [isCreating, setIsCreating] = React.useState(false)

  const options = React.useMemo(() => {
    const opts = labels.map((l) => ({ value: l.name, label: l.name }))
    // Keep an existing text-copy label selectable even if it is no longer in the
    // library (renamed/deleted) — otherwise the combobox would show empty.
    if (value && !opts.some((o) => o.value === value)) {
      return [{ value, label: value }, ...opts]
    }
    return opts
  }, [labels, value])

  const handleCreate = async (name: string): Promise<string> => {
    setIsCreating(true)
    try {
      return await onCreate(name)
    } finally {
      setIsCreating(false)
    }
  }

  // The shared Combobox is backed by cmdk, which may echo a selected item's value
  // in a normalized (lower)case. Map any selection back to the canonical label
  // name so mixed-case labels ("Brief received") are stored verbatim. A freshly
  // created label arrives via onCreateOption with its exact case, unaffected here.
  const handleChange = (next: string) => {
    if (!next) {
      onChange("")
      return
    }
    const canonical = options.find((o) => o.value.toLowerCase() === next.toLowerCase())
    onChange(canonical ? canonical.value : next)
  }

  return (
    <Combobox
      options={options}
      value={value}
      onValueChange={handleChange}
      allowCreate
      onCreateOption={handleCreate}
      createOptionText={'Create "{value}"'}
      isCreating={isCreating}
      disabled={disabled}
      placeholder={placeholder}
      searchPlaceholder="Search or type a label…"
      emptyText="No labels yet — type to create one."
      className="w-full"
    />
  )
}
