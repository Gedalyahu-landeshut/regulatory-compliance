"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { useProjectReferenceData } from "../../../../hooks/use-project-reference-data"
import type { Project } from "../../../../types"
import type { UseProjectDescriptionReturn } from "../../../hooks/use-project-description"
import { LabTeamCardForm } from "./lab-team-card-form"

interface LabTeamCardProps {
  project: Project
  update: UseProjectDescriptionReturn["update"]
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

export function LabTeamCard({ project, update, disabled, onEditingChange }: LabTeamCardProps) {
  const { labs, teamMembers } = useProjectReferenceData()
  const [editing, setEditing] = React.useState(false)
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Lab & team</CardTitle>
        {!editing ? (
          <Button variant="outline" size="sm" disabled={disabled} onClick={() => setEditing(true)}>
            <Pencil className="mr-1.5 h-3.5 w-3.5" /> Edit
          </Button>
        ) : null}
      </CardHeader>
      <CardContent>
        {editing ? (
          <LabTeamCardForm
            labs={labs}
            members={teamMembers}
            initial={{
              labId: project.labId ?? "",
              teamMemberIds: project.team.map((m) => m.teamMemberId),
            }}
            onSubmit={async (values) => {
              await update({ labId: values.labId || null, teamMemberIds: values.teamMemberIds })
              setEditing(false)
            }}
            onCancel={() => setEditing(false)}
          />
        ) : (
          <div className="space-y-3">
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Lab</div>
              <div className="mt-0.5 text-sm text-slate-900">{project.labName || <span className="text-slate-400">Not specified</span>}</div>
            </div>
            <div>
              <div className="text-xs uppercase tracking-wide text-slate-500">Team</div>
              {project.team.length === 0 ? (
                <span className="text-sm text-slate-400">No team members</span>
              ) : (
                <ul className="mt-1 space-y-1">
                  {project.team.map((m) => (
                    <li key={m.teamMemberId} className="flex items-center gap-2 text-sm">
                      <span className="inline-flex h-6 w-6 items-center justify-center rounded-full bg-slate-200 text-[11px] font-medium text-slate-700">
                        {m.initials}
                      </span>
                      <span className="text-slate-900">{m.displayName}</span>
                      {m.role ? <span className="text-[11px] text-slate-500">· {m.role}</span> : null}
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  )
}
