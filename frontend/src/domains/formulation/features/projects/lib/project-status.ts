// src/domains/formulation/features/projects/lib/project-status.ts
import type { ProjectStatus } from "../types"

export interface ProjectStatusMeta {
  label: string
  /** Admin-settable hex color (ProjectStatus.color). Drives badge background + progress fill. */
  color: string
  /** Black or white, computed for contrast against `color`. */
  textColor: string
}

const DEFAULT_META: ProjectStatusMeta = {
  label: "Unknown",
  color: "#94a3b8", // slate-400
  textColor: "#FFFFFF",
}

/** Resolves a project status by name against the loaded ProjectStatus list. */
export function projectStatusMeta(
  statusName: string,
  statuses: ProjectStatus[],
): ProjectStatusMeta {
  const status = statuses.find((s) => s.name === statusName)
  if (!status) return DEFAULT_META
  return {
    label: status.name,
    color: status.color,
    textColor: getContrastColor(status.color),
  }
}

/** Active = not a terminal status. "Completed"/"Cancelled" are terminal by convention (mirrors ProjectService). */
export function isActiveStatus(statusName: string): boolean {
  return statusName !== "Completed" && statusName !== "Cancelled"
}

/**
 * Statuses that prompt for an optional reason in the status editor.
 * Mirrors `ProjectService#statusRequiresReason` server-side — keep symmetric.
 */
export function statusRequiresReason(statusName: string): boolean {
  return statusName === "On Hold" || statusName === "Cancelled"
}

/**
 * Calculate contrasting text color (black or white) for a hex background,
 * using the WCAG relative-luminance formula. Duplicated locally (rather than
 * cross-imported from `@/domains/raw-materials/utils/contrast-color`) to keep
 * this feature free of a cross-domain dependency for one small pure function.
 */
function getContrastColor(hexColor: string): string {
  let hex = hexColor.replace("#", "")
  if (hex.length === 3) {
    hex = hex.split("").map((c) => c + c).join("")
  }
  const r = parseInt(hex.substring(0, 2), 16)
  const g = parseInt(hex.substring(2, 4), 16)
  const b = parseInt(hex.substring(4, 6), 16)
  const [rs, gs, bs] = [r, g, b].map((v) => {
    const n = v / 255
    return n <= 0.03928 ? n / 12.92 : Math.pow((n + 0.055) / 1.055, 2.4)
  })
  const luminance = 0.2126 * rs + 0.7152 * gs + 0.0722 * bs
  return luminance > 0.5 ? "#000000" : "#FFFFFF"
}
