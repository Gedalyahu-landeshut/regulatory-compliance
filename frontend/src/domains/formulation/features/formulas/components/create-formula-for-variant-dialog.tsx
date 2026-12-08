// src/domains/formulation/features/formulas/components/create-formula-for-variant-dialog.tsx
"use client"

import type { Variant } from "@/domains/formulation/features/variants/types"
import { useCreateFormulaForVariant } from "../hooks/use-create-formula-for-variant"
import { CreateFormulaDialog } from "./create-formula-dialog"

interface CreateFormulaForVariantDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  /** The variant the new formula belongs to — pre-filled and read-only in the form. */
  variant: Variant
}

/**
 * MP-612's creation dialog, opened from a Variant surface with that Variant
 * (and therefore its Project) pre-filled and locked (MP-693 §A/§C). There is
 * deliberately no second creation form: `lockedVariantId` is the same prop the
 * formula detail page's "+ New Formula" uses, and it disables the
 * Project · Variant combobox and hides the inline "create new variant" link.
 *
 * `variants={[variant]}` is the whole catalog the locked combobox needs — it
 * only has to resolve the one selected option's label. No formula list is
 * passed at all: since MP-682 code uniqueness is a server-side
 * `code-available` check and the duplicate-source picker searches the server.
 * On success MP-612's dialog navigates to the new formula's detail page (§3.3),
 * so no caller refetches.
 */
export function CreateFormulaForVariantDialog({
  open, onOpenChange, variant,
}: CreateFormulaForVariantDialogProps) {
  const { projects, sites, teamMembers, statuses, currentFormulatorId, create } =
    useCreateFormulaForVariant(open)

  return (
    <CreateFormulaDialog
      open={open}
      onOpenChange={onOpenChange}
      variants={[variant]}
      projects={projects}
      sites={sites}
      teamMembers={teamMembers}
      statuses={statuses}
      defaultFormulatorId={currentFormulatorId}
      // Both callers are live, so this conditional is load-bearing, not
      // defensive. MP-687's Formulas tab opens this dialog for ANY variant,
      // including one that already has formulas, where "Duplicate from last
      // formula of this Variant" — the dialog default — is the right start.
      // The Overview tab's Latest-formula card opens it only for a variant with
      // NO formula, where that default has nothing to duplicate: it renders
      // disabled and its schema rule rejects the submit, so start on "Blank
      // formula" instead.
      defaultSource={variant.latestFormula ? "duplicate-last" : "blank"}
      lockedVariantId={variant.id}
      // Unreachable while the Variant is locked — the form hides its inline
      // "+ Create new variant" link in that mode — but the prop is required.
      onVariantCreated={() => {}}
      onCreate={create}
    />
  )
}
