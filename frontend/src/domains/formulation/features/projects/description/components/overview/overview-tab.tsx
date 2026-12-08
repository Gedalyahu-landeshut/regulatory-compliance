"use client"

import { useMilestoneLabelPicker } from "../../../labels/hooks/use-milestone-labels"
import { useProjectReferenceData } from "../../../hooks/use-project-reference-data"
import type { UseProjectDescriptionReturn } from "../../hooks/use-project-description"
import type { Project } from "../../../types"
import { RegulatoryAlertsBanner } from "./regulatory-alerts-banner"
import { MilestonesCard } from "./milestones-card"
import { VariantsCard } from "./variants-card"

interface OverviewTabProps {
  project: Project
  /** Shared hook instance from the page — see ProjectDescriptionTabs for why. */
  description: UseProjectDescriptionReturn
}

export function OverviewTab({ project, description }: OverviewTabProps) {
  const { templates, applyTemplate, addMilestone, updateMilestone, deleteMilestone, reorderMilestones } = description
  const { labels, createLabel } = useMilestoneLabelPicker()
  const { milestoneStatuses } = useProjectReferenceData()

  return (
    <div className="space-y-4">
      <RegulatoryAlertsBanner alerts={project.regulatoryAlerts} />
      <MilestonesCard
        milestones={project.milestones}
        templates={templates}
        applyTemplate={applyTemplate}
        addMilestone={addMilestone}
        updateMilestone={updateMilestone}
        deleteMilestone={deleteMilestone}
        reorderMilestones={reorderMilestones}
        labels={labels}
        onCreateLabel={createLabel}
        milestoneStatuses={milestoneStatuses}
      />
      <VariantsCard project={project} />
    </div>
  )
}
