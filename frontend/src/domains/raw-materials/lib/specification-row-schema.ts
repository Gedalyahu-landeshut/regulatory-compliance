/**
 * Specification row form schema (MP-594/MP-650).
 *
 * Moved out of `add-edit-specification-dialog.tsx` unchanged so that the shared
 * `AnalysisValueFields` component can type its `form` prop exactly, without generics or casts.
 * The dialog and the shared component both import from here; neither imports the other.
 */

import * as z from "zod"

import type { AnalysisResultType } from "@/domains/raw-materials/types/batch-analyses"

export const specificationRowSchema = z
  .object({
    analysisDefinitionId: z.string().min(1, "Analysis is required"),
    textValue: z.string().nullable().optional(),
    numericValue: z.union([z.number(), z.null()]).optional(),
    minValue: z.union([z.number(), z.null()]).optional(),
    maxValue: z.union([z.number(), z.null()]).optional(),
    referenceMethod: z.string().nullable().optional(),
    method: z.string().nullable().optional(),
    comment: z.string().nullable().optional(),
    unitId: z.string().nullable().optional(),
    // New TEXT_CONTROLLED vocabulary chips added in this session (existing ones are locked,
    // add-only per MP-650 Change 1). Validated conditionally below.
    newControlledValues: z.array(z.string()).optional(),
  })
  .refine(
    (data) => {
      const hasExact = data.numericValue !== null && data.numericValue !== undefined
      const hasRange =
        (data.minValue !== null && data.minValue !== undefined) ||
        (data.maxValue !== null && data.maxValue !== undefined)
      return !(hasExact && hasRange)
    },
    {
      message: "Use either an exact value or a Min/Max range — not both.",
      path: ["numericValue"],
    }
  )

export type SpecificationRowFormValues = z.infer<typeof specificationRowSchema>

/**
 * The single statement of the TEXT_CONTROLLED vocabulary rule (MP-650 Change 1): a
 * controlled-vocabulary row cannot be saved without at least one value to choose from.
 *
 * Two sites act on it — `AnalysisValueFields` renders the message under the chips, the add/edit
 * dialog disables Save — and both derive from here so they cannot drift apart.
 */
export const CONTROLLED_VOCABULARY_REQUIRED_MESSAGE =
  "At least one value is required to save this row."

/**
 * `totalControlledValues` is the row's saved (locked) chips plus the ones added in this session:
 * either kind satisfies the rule.
 */
export function isControlledVocabularyMissing(
  resultType: AnalysisResultType | null,
  totalControlledValues: number
): boolean {
  return resultType === "TEXT_CONTROLLED" && totalControlledValues === 0
}
