"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { RinseStatusToggle } from "../../../../components/rinse-status-toggle"
import type { RinseStatus } from "../../../../types"
import type { FieldOption } from "../../../hooks/use-project-field-options"
import { OPTIONS_LOAD_ERROR } from "../../../../lib/project-detail-fields"

export interface RegulatoryFormValues {
  rinseStatusId: string
  applicationUseIds: string[]
  targetMarketCodes: string[]
}

interface RegulatoryCardFormProps {
  initial: RegulatoryFormValues
  rinseStatuses: RinseStatus[]
  applicationUseOptions: FieldOption[]
  targetMarketOptions: FieldOption[]
  /** True while the option lists load. */
  optionsLoading: boolean
  /** True when the option lists failed to load. */
  optionsFailed: boolean
  onSubmit: (values: RegulatoryFormValues) => Promise<void>
  onCancel: () => void
}

const sameSet = (a: string[], b: string[]) =>
  a.length === b.length && a.every((v) => b.includes(v))

export function RegulatoryCardForm({
  initial,
  rinseStatuses,
  applicationUseOptions,
  targetMarketOptions,
  optionsLoading,
  optionsFailed,
  onSubmit,
  onCancel,
}: RegulatoryCardFormProps) {
  const [rinseStatusId, setRinseStatusId] = React.useState<string>(initial.rinseStatusId)
  const [appUses, setAppUses] = React.useState<string[]>(initial.applicationUseIds)
  const [markets, setMarkets] = React.useState<string[]>(initial.targetMarketCodes)
  const [saving, setSaving] = React.useState(false)

  const dirty =
    rinseStatusId !== initial.rinseStatusId ||
    !sameSet(appUses, initial.applicationUseIds) ||
    !sameSet(markets, initial.targetMarketCodes)

  const submit = async () => {
    setSaving(true)
    try {
      await onSubmit({ rinseStatusId, applicationUseIds: appUses, targetMarketCodes: markets })
    } finally {
      setSaving(false)
    }
  }

  return (
    <div className="space-y-4">
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Rinse status</div>
        <RinseStatusToggle options={rinseStatuses} value={rinseStatusId} onValueChange={setRinseStatusId} />
      </div>
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Application & use</div>
        <MultiCombobox
          options={applicationUseOptions}
          value={appUses}
          onValueChange={setAppUses}
          emptyText={optionsLoading ? "Loading…" : optionsFailed ? OPTIONS_LOAD_ERROR : "No applications or uses"}
          placeholder="Select applications…"
        />
      </div>
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Target markets</div>
        <MultiCombobox
          options={targetMarketOptions}
          value={markets}
          onValueChange={setMarkets}
          emptyText={optionsLoading ? "Loading…" : optionsFailed ? OPTIONS_LOAD_ERROR : "No countries"}
          placeholder="Select markets…"
        />
      </div>
      {optionsFailed ? <p className="text-xs text-red-600">{OPTIONS_LOAD_ERROR}</p> : null}
      <div className="flex justify-end gap-2 pt-1">
        <Button type="button" variant="ghost" size="sm" onClick={onCancel}>Cancel</Button>
        <Button type="button" size="sm" disabled={!dirty || saving} onClick={() => void submit()}>Save</Button>
      </div>
    </div>
  )
}
