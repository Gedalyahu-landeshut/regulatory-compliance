"use client"

import * as React from "react"
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from "@/shared/ui/dialog"
import { EditVariantForm } from "./edit-variant-form"
import type { UpdateVariantInput, Variant } from "../types"

interface Props {
  open: boolean
  onOpenChange: (open: boolean) => void
  variant: Variant
  existing: readonly Variant[]
  onSubmit: (input: UpdateVariantInput) => Promise<void>
}

export function EditVariantDialog({ open, onOpenChange, variant, existing, onSubmit }: Props) {
  const formKey = open ? variant.id : "closed"
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[540px]">
        <DialogHeader>
          <DialogTitle>Edit variant</DialogTitle>
          <DialogDescription>Update name, code, and own attributes.</DialogDescription>
        </DialogHeader>
        <EditVariantForm
          key={formKey}
          variant={variant}
          existing={existing}
          onCancel={() => onOpenChange(false)}
          onSubmit={async (input) => {
            await onSubmit(input)
            onOpenChange(false)
          }}
        />
      </DialogContent>
    </Dialog>
  )
}
