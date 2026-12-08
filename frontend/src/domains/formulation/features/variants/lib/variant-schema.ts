// src/domains/formulation/features/variants/lib/variant-schema.ts
import { z } from "zod"
import type { Variant } from "../types"

const CODE_RE = /^[A-Z0-9][A-Z0-9._-]{1,31}$/

// TODO(MP-610): `allVariants` (from useVariantsList, backed by GET
// /v1/variants/search) is loaded once per session and these superRefine
// checks run client-side against that in-memory snapshot — a name/code
// picked concurrently by another user won't be caught until submit rejects
// server-side (the backend enforces uniqueness — name within project, code
// globally — via DuplicateResourceException -> 409). This still works
// correctly against the real list, just not live/async. Move to a real
// async `isNameAvailable`/`isCodeAvailable` check (or surface the 409's
// ProblemDetail.detail onto the form field) if this becomes a problem in
// practice; out of scope for this pass.

/**
 * Schema factory for create. Closes over existing variants for uniqueness:
 *   - `name`  unique (case-insensitive) within parent project
 *   - `code`  unique globally
 */
export function buildCreateVariantSchema(existing: readonly Variant[]) {
  return z.object({
    projectId: z.string().min(1, "Project is required"),
    name: z.string().trim().min(1, "Name is required"),
    code: z.string().trim().min(1, "Code is required").regex(CODE_RE, "Use A-Z, 0-9, . _ - only"),
    shade: z.string(),
    description: z.string(),
  }).superRefine((val, ctx) => {
    const nameLower = val.name.toLowerCase()
    const dupName = existing.some((v) =>
      v.projectId === val.projectId && v.name.toLowerCase() === nameLower,
    )
    if (dupName) ctx.addIssue({
      code: "custom", path: ["name"],
      message: "A variant with this name already exists in the project",
    })
    if (existing.some((v) => v.code === val.code)) {
      ctx.addIssue({
        code: "custom", path: ["code"],
        message: "This variant code is already in use",
      })
    }
  })
}

export function buildEditVariantSchema(existing: readonly Variant[], editingId: string, projectId: string) {
  return z.object({
    name:        z.string().trim().min(1, "Name is required"),
    code:        z.string().trim().min(1, "Code is required").regex(CODE_RE, "Use A-Z, 0-9, . _ - only"),
    description: z.string(),
    shade:       z.string(),
    colourHex:   z.string().refine(
      (v) => v === "" || /^#[0-9a-f]{6}$/i.test(v),
      "Enter a 6-digit hex colour, e.g. #1A1A1A",
    ),
    texture:     z.string(),
    fragrance:   z.string(),
  }).superRefine((val, ctx) => {
    const nameLower = val.name.toLowerCase()
    const dupName = existing.some((v) =>
      v.id !== editingId && v.projectId === projectId && v.name.toLowerCase() === nameLower,
    )
    if (dupName) ctx.addIssue({
      code: "custom", path: ["name"],
      message: "A variant with this name already exists in the project",
    })
    if (existing.some((v) => v.id !== editingId && v.code === val.code)) {
      ctx.addIssue({
        code: "custom", path: ["code"],
        message: "This variant code is already in use",
      })
    }
  })
}
