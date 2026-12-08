/**
 * Zod validation schemas for Impurities Management
 */

import { z } from "zod"

// ============================================================================
// Impurity Reference Schema
// ============================================================================

export const impuritySchema = z.object({
  name: z
    .string()
    .min(1, "Impurity name is required")
    .max(200, "Impurity name must not exceed 200 characters")
    .refine((val) => val.trim().length > 0, {
      message: "Impurity name cannot be only whitespace",
    }),
  casNumbers: z
    .array(
      z.string().regex(/^\d{2,7}-\d{2}-\d$/, "Invalid CAS format (e.g., 7439-92-1)")
    )
    .optional(),
  comment: z
    .string()
    .max(1000, "Comment must not exceed 1000 characters")
    .optional()
    .or(z.literal(""))
    .nullable(),
})

export type ImpurityFormSchema = z.infer<typeof impuritySchema>

// ============================================================================
// Impurity Restriction Schema
// ============================================================================

const concentrationValueSchema = z.object({
  value: z.number(),
  unit: z.enum(["PPM", "PPB", "%"]),
})

export const restrictionSchema = z
  .object({
    impurityId: z.string().min(1, "Please select an impurity"),
    restrictionList: z.string().min(1, "Restriction list is required"),
    applicationsAndUses: z.array(z.string()).optional(),
    maxConcentration: concentrationValueSchema.optional().nullable(),
    comment: z
      .string()
      .max(1000, "Comment must not exceed 1000 characters")
      .optional()
      .or(z.literal(""))
      .nullable(),
  })
  .refine(
    (data) => {
      // If maxConcentration exists, both value and unit must be present
      if (data.maxConcentration) {
        return (
          data.maxConcentration.value !== undefined &&
          data.maxConcentration.unit !== undefined
        )
      }
      return true
    },
    {
      message: "Please provide both concentration value and unit",
      path: ["maxConcentration"],
    }
  )

export type RestrictionFormSchema = z.infer<typeof restrictionSchema>
