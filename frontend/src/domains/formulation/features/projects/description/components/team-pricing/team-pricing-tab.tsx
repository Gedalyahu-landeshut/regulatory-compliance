"use client"

import * as React from "react"
import { useProjectReferenceData } from "../../../hooks/use-project-reference-data"
import type { UseProjectDescriptionReturn } from "../../hooks/use-project-description"
import type { Project } from "../../../types"
import { LabTeamCard } from "./lab-team-card"
import { PricingCard } from "./pricing-card"
import { SamplesCard } from "./samples-card"
import { StatusHistoryCard } from "./status-history-card"

interface TeamPricingTabProps {
  project: Project
  /** Shared hook instance from the page — see ProjectDescriptionTabs for why. */
  description: UseProjectDescriptionReturn
}

export function TeamPricingTab({ project, description }: TeamPricingTabProps) {
  const { update } = description
  const { statuses } = useProjectReferenceData()
  const [editingKey, setEditingKey] = React.useState<string | null>(null)

  const isDisabled = (key: string) => editingKey !== null && editingKey !== key
  const setKey = (key: string) => (editing: boolean) =>
    setEditingKey(editing ? key : null)

  return (
    <div className="space-y-4">
      <LabTeamCard
        project={project}
        update={update}
        disabled={isDisabled("lab-team")}
        onEditingChange={setKey("lab-team")}
      />
      <PricingCard
        pricing={project.pricing}
        update={update}
        disabled={isDisabled("pricing")}
        onEditingChange={setKey("pricing")}
      />
      <SamplesCard
        samples={project.samples}
        update={update}
        disabled={isDisabled("samples")}
        onEditingChange={setKey("samples")}
      />
      <StatusHistoryCard history={project.statusHistory} statuses={statuses} />
    </div>
  )
}
