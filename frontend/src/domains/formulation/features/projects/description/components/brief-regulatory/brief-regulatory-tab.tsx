"use client"

import * as React from "react"
import { useProjectReferenceData } from "../../../hooks/use-project-reference-data"
import type { UseProjectDescriptionReturn } from "../../hooks/use-project-description"
import type { Project } from "../../../types"
import { BriefCard } from "./brief-card"
import { BlackListsCard } from "./black-lists-card"
import { AttachmentCard } from "./attachment-card"
import { RegulatoryCard } from "./regulatory-card"

interface BriefRegulatoryTabProps {
  project: Project
  /** Shared hook instance from the page — see ProjectDescriptionTabs for why. */
  description: UseProjectDescriptionReturn
}

export function BriefRegulatoryTab({ project, description }: BriefRegulatoryTabProps) {
  const { update } = description
  const { rinseStatuses } = useProjectReferenceData()
  const [editingKey, setEditingKey] = React.useState<string | null>(null)

  const isDisabled = (key: string) => editingKey !== null && editingKey !== key
  const onEditingChange = (key: string) => (editing: boolean) =>
    setEditingKey(editing ? key : null)

  return (
    <div className="space-y-4">
      <BriefCard
        brief={project.brief}
        update={update}
        disabled={isDisabled("brief")}
        onEditingChange={onEditingChange("brief")}
      />
      <BlackListsCard
        disabled={isDisabled("blacklists")}
        onEditingChange={onEditingChange("blacklists")}
      />
      <AttachmentCard projectId={project.id} disabled={editingKey !== null} />
      <RegulatoryCard
        project={project}
        rinseStatuses={rinseStatuses}
        update={update}
        disabled={isDisabled("regulatory")}
        onEditingChange={onEditingChange("regulatory")}
      />
    </div>
  )
}
