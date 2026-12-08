"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { MOCK_BLACKLISTS_REF } from "../../../../lib/mock-data"

interface BlackListsCardFormProps {
  initial: string[]
  onSubmit: (ids: string[]) => void
  onCancel: () => void
}

export function BlackListsCardForm({ initial, onSubmit, onCancel }: BlackListsCardFormProps) {
  const [value, setValue] = React.useState<string[]>(initial)
  const dirty = value.length !== initial.length || value.some((v, i) => v !== initial[i])

  return (
    <div className="space-y-3">
      <MultiCombobox
        options={MOCK_BLACKLISTS_REF.map((b) => ({ value: b.id, label: b.name }))}
        value={value}
        onValueChange={setValue}
        emptyText="No matching black lists"
        placeholder="Select black lists…"
      />
      <div className="flex justify-end gap-2">
        <Button type="button" variant="ghost" size="sm" onClick={onCancel}>Cancel</Button>
        <Button type="button" size="sm" disabled={!dirty} onClick={() => onSubmit(value)}>Save</Button>
      </div>
    </div>
  )
}
