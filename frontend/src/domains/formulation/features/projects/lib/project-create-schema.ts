// src/domains/formulation/features/projects/lib/project-create-schema.ts
import { z } from "zod"
import type { CreateProjectInput } from "../types"

/**
 * Zod schema for CreateProjectInput. Format/required validation only — name and
 * code uniqueness are enforced server-side (409 Conflict via
 * `exception.duplicate.project.name`/`.code`) and surfaced through the shared
 * apiClient error toast, since the full project catalog is no longer loaded
 * client-side once search moved server-side.
 *
 * `code`'s PRJ#### format is only ever an auto-suggestion — the user can freely
 * edit it, so only presence + the backend's max length (20) are validated here.
 */
export const createProjectSchema = z.object({
  name: z.string().trim().min(1, "Project name is required"),
  code: z.string().trim().min(1, "Project code is required").max(20, "Project code must not exceed 20 characters"),
  rinseStatusId: z.string().min(1, "Rinse status is required"),
  brandId: z.string().nullable(),
  productTypeId: z.string().nullable(),
  labId: z.string().nullable(),
  subcontractorId: z.string().nullable(),
  teamMemberIds: z.array(z.string()),
  targetLaunchDate: z.string().nullable(),
  templateId: z.string().nullable(),
}) satisfies z.ZodType<CreateProjectInput>

export type CreateProjectSchema = typeof createProjectSchema
