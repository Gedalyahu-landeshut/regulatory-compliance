// src/domains/formulation/features/projects/templates/lib/template-schema.ts
import * as z from "zod"
import type { MilestoneTemplate } from "../../types"

/**
 * Returns a fresh schema each time so the resolver closes over the latest
 * template list (for case-insensitive uniqueness on `name`).
 * Pass `editingId` so an edited template doesn't clash with itself.
 */
export function buildTemplateSchema(
  existing: MilestoneTemplate[],
  editingId?: string,
) {
  return z.object({
    name: z
      .string()
      .trim()
      .min(1, "Name is required")
      .refine(
        (val) =>
          !existing.some(
            (t) =>
              t.id !== editingId &&
              t.name.trim().toLowerCase() === val.toLowerCase(),
          ),
        { message: "A template with this name already exists" },
      ),
    milestoneLabels: z
      .array(z.string().trim().min(1, "Label can't be empty"))
      .min(1, "At least one milestone is required"),
    active: z.boolean(),
  })
}

export type TemplateFormValues = z.infer<ReturnType<typeof buildTemplateSchema>>
