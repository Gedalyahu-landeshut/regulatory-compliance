// src/domains/formulation/features/projects/lib/project-progress.ts
import type { ProjectMilestone } from "../types"

export interface ProjectProgress {
  /** Most-recently-activated milestone label, or "No milestones defined" when empty. */
  label: string
  /** Done / total × 100, rounded. 0 when empty. */
  percentage: number
  /** False when there are zero milestones — used to grey out the bar. */
  hasMilestones: boolean
}

/**
 * Spec (MP-606): progress = (done / total) × 100. Label = the most-recently-activated
 * milestone (last set to "in-progress" or "done"). With no per-milestone status timestamps,
 * we approximate "most recently activated" by sortOrder: the last in-progress wins; if none
 * are in progress, the last done wins; if none are activated, fall back to the first label.
 */
export function computeProjectProgress(
  milestones: ProjectMilestone[],
): ProjectProgress {
  if (milestones.length === 0) {
    return { label: "No milestones defined", percentage: 0, hasMilestones: false }
  }
  const sorted = [...milestones].sort((a, b) => a.sortOrder - b.sortOrder)
  const total = sorted.length
  const done = sorted.filter((m) => m.milestoneStatusName === "Done").length
  const percentage = Math.round((done / total) * 100)

  const lastInProgress = [...sorted].reverse().find((m) => m.milestoneStatusName === "In Progress")
  const lastDone = [...sorted].reverse().find((m) => m.milestoneStatusName === "Done")
  const label = lastInProgress?.label ?? lastDone?.label ?? sorted[0].label

  return { label, percentage, hasMilestones: true }
}

/**
 * Same as {@link computeProjectProgress} but from the precomputed summary fields the
 * backend's lightweight list DTO (`ProjectSummaryResponse`) sends for grid/list cards,
 * which don't carry the full `milestones[]` array.
 */
export function computeProjectProgressFromSummary(summary: {
  doneMilestonesCount: number
  totalMilestonesCount: number
  currentMilestoneLabel: string | null
}): ProjectProgress {
  if (summary.totalMilestonesCount === 0) {
    return { label: "No milestones defined", percentage: 0, hasMilestones: false }
  }
  const percentage = Math.round(
    (summary.doneMilestonesCount / summary.totalMilestonesCount) * 100,
  )
  return {
    label: summary.currentMilestoneLabel ?? "",
    percentage,
    hasMilestones: true,
  }
}
