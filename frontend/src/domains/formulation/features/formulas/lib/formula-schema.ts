// src/domains/formulation/features/formulas/lib/formula-schema.ts
import { z } from "zod"

const CODE_RE = /^[A-Z0-9][A-Z0-9._-]{1,39}$/

/**
 * Create-dialog schema (§3.3). FORMAT AND REQUIREDNESS ONLY.
 *
 * Code uniqueness is NOT checked here. It is global, so it can only be answered
 * by the server: the form asks `GET /v1/formulas/code-available` as the user
 * types (see `use-formula-code-availability.ts`) and sets the error on the `code`
 * field, and `POST /v1/formulas` is the authority that backstops the race
 * between that check and the save.
 */
export function buildCreateFormulaSchema() {
  return z
    .object({
      variantId: z.string().min(1, "Variant is required"),
      code: z
        .string()
        .trim()
        .min(1, "Formula code is required")
        .regex(CODE_RE, "Use A-Z, 0-9, . _ - only"),
      externalCode: z.string(),
      name: z.string(),
      industrialSiteId: z.string().min(1, "Industrial site is required"),
      formulatorId: z.string().min(1, "Formulator is required"),
      // One line by definition, and capped at 255 to match the backend column.
      // The lab-notebook `notes` field is deliberately absent from creation.
      versionReason: z.string().max(255, "Keep the reason under 255 characters"),
      source: z.enum(["blank", "duplicate-last", "duplicate-other"]),
      sourceFormulaId: z.string().nullable(),
    })
    .superRefine((val, ctx) => {
      if (val.source === "duplicate-other" && !val.sourceFormulaId) {
        ctx.addIssue({
          code: "custom",
          path: ["sourceFormulaId"],
          message: "Choose the formula to duplicate",
        })
      }
      if (val.source === "duplicate-last" && !val.sourceFormulaId) {
        ctx.addIssue({
          code: "custom",
          path: ["source"],
          message: "This Variant has no formula to duplicate yet",
        })
      }
    })
}

/**
 * Schema for the eight attributes §6.2 records as "Formula attribute modified".
 * Used by the attributes dialog, which renders seven of them, and by the detail
 * page's inline Notes card, which submits the same shape with only `notes`
 * changed. FORMAT AND REQUIREDNESS ONLY, same as the create schema — code
 * uniqueness is answered server-side, not by a closure over a loaded list.
 */
export function buildEditFormulaSchema() {
  return z.object({
    code: z
      .string()
      .trim()
      .min(1, "Formula code is required")
      .regex(CODE_RE, "Use A-Z, 0-9, . _ - only"),
    externalCode: z.string(),
    name: z.string(),
    industrialSiteId: z.string().min(1, "Industrial site is required"),
    formulatorId: z.string().min(1, "Formulator is required"),
    // Edited in the attributes dialog; 255 mirrors the backend column.
    versionReason: z.string().max(255, "Keep the reason under 255 characters"),
    // Unbounded on purpose: `notes` is the lab notebook and grows over the
    // formula's life. The attributes dialog does not render it — the detail
    // page's Notes card edits it and submits it through this same schema.
    notes: z.string(),
    isPremix: z.boolean(),
  })
}
