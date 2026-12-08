"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import { Combobox } from "@/shared/ui/combobox"
import { TeamMemberPicker } from "../../../../components/team-member-picker"
import type { Lab, TeamMember } from "../../../../types"

interface LabTeamCardFormProps {
  labs: Lab[]
  members: TeamMember[]
  initial: { labId: string; teamMemberIds: string[] }
  onSubmit: (values: { labId: string; teamMemberIds: string[] }) => Promise<void>
  onCancel: () => void
}

export function LabTeamCardForm({ labs, members, initial, onSubmit, onCancel }: LabTeamCardFormProps) {
  const [labId, setLabId] = React.useState(initial.labId)
  const [teamIds, setTeamIds] = React.useState<string[]>(initial.teamMemberIds)

  const dirty =
    labId !== initial.labId ||
    teamIds.length !== initial.teamMemberIds.length ||
    teamIds.some((v, i) => v !== initial.teamMemberIds[i])

  return (
    <div className="space-y-4">
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Lab</div>
        <Combobox
          options={labs.map((l) => ({ value: l.id, label: l.name }))}
          value={labId}
          onValueChange={setLabId}
          emptyText="No labs"
        />
      </div>
      <div className="space-y-1">
        <div className="text-xs uppercase tracking-wide text-slate-500">Team members</div>
        <TeamMemberPicker options={members} value={teamIds} onValueChange={setTeamIds} />
      </div>
      <div className="flex justify-end gap-2">
        <Button type="button" variant="ghost" size="sm" onClick={onCancel}>Cancel</Button>
        <Button type="button" size="sm" disabled={!dirty} onClick={() => onSubmit({ labId, teamMemberIds: teamIds })}>Save</Button>
      </div>
    </div>
  )
}
