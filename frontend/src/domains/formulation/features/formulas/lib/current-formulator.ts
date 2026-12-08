// src/domains/formulation/features/formulas/lib/current-formulator.ts
import type { TeamMember } from "@/domains/formulation/features/projects/types"

/**
 * The connected user as a `TeamMember.id`, for pre-filling the Formulator field
 * (§2.1 "Pre-filled with the connected user"). Matches the session's preferred
 * username against the project team catalog and returns "" when there is no
 * match, in which case the user picks a formulator manually.
 *
 * Shared by both creation entry points — the list page and the detail header's
 * `+ New Formula` — so they can never resolve the connected user differently.
 *
 * This lookup stays now that the Formula endpoints have shipped:
 * `CreateFormulaRequest.formulatorId` is required, because the formulator is an
 * editable attribute merely PRE-FILLED with the connected user (§2.1) — not
 * derived from the authenticated principal. The server resolves the *acting*
 * user for the audit trail from the JWT; that is a different field.
 */
export function resolveCurrentFormulatorId(
  preferredUsername: string | undefined,
  teamMembers: readonly TeamMember[],
): string {
  if (!preferredUsername) return ""
  return teamMembers.find((m) => m.username === preferredUsername)?.id ?? ""
}
