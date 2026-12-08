"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import type { Project, RinseStatus } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import { useRegulatoryOptions } from "../../../hooks/use-project-field-options"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { RegulatoryCardForm } from "./regulatory-card-form"

interface RegulatoryCardProps {
  project: Project
  rinseStatuses: RinseStatus[]
  update: UseProjectDescriptionReturn["update"]
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

export function RegulatoryCard({ project, rinseStatuses, update, disabled, onEditingChange }: RegulatoryCardProps) {
  const [editing, setEditing] = React.useState(false)
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  const { applicationUses } = project.regulatory
  const { targetMarkets } = project
  const saved = React.useMemo(
    () => ({
      applicationUses: applicationUses.map((a) => ({ value: a.id, label: a.name })),
      targetMarkets: targetMarkets.map((m) => ({ value: m.code, label: `${m.name} (${m.code})` })),
    }),
    [applicationUses, targetMarkets],
  )
  const { applicationUseOptions, targetMarketOptions, loading, error } = useRegulatoryOptions(editing, saved)

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Regulatory</CardTitle>
        {!editing ? (
          <Button variant="outline" size="sm" disabled={disabled} onClick={() => setEditing(true)}>
            <Pencil className="mr-1.5 h-3.5 w-3.5" /> Edit
          </Button>
        ) : null}
      </CardHeader>
      <CardContent>
        {editing ? (
          <RegulatoryCardForm
            initial={{
              rinseStatusId: project.rinseStatusId,
              applicationUseIds: applicationUses.map((a) => a.id),
              targetMarketCodes: targetMarkets.map((m) => m.code),
            }}
            rinseStatuses={rinseStatuses}
            applicationUseOptions={applicationUseOptions}
            targetMarketOptions={targetMarketOptions}
            optionsLoading={loading}
            optionsFailed={error !== null}
            onSubmit={async (values) => {
              try {
                await update(values)
                setEditing(false)
              } catch {
                // The error is already shown; stay in edit mode so the choice is not lost.
              }
            }}
            onCancel={() => setEditing(false)}
          />
        ) : (
          <div className="space-y-3">
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Rinse status</div>
              <div className="mt-0.5 text-sm text-slate-900">{project.rinseStatusName}</div>
            </div>
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Application & use</div>
              <div className="mt-0.5 flex flex-wrap gap-1.5">
                {applicationUses.length === 0 ? (
                  <span className="text-sm text-slate-400">Not specified</span>
                ) : (
                  applicationUses.map((a) => (
                    <span key={a.id} className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">{a.name}</span>
                  ))
                )}
              </div>
            </div>
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Target markets</div>
              <div className="mt-0.5 flex flex-wrap gap-1.5">
                {targetMarkets.length === 0 ? (
                  <span className="text-sm text-slate-400">Not specified</span>
                ) : (
                  targetMarkets.map((m) => (
                    <span key={m.code} className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">{m.name}</span>
                  ))
                )}
              </div>
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  )
}
