"use client"

import * as React from "react"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Input } from "@/shared/ui/input"
import { Label } from "@/shared/ui/label"
import { Textarea } from "@/shared/ui/textarea"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { getActiveBrandTypes } from "../api/brand"
import type { BrandSummaryResponse, BrandTypeRef, CreateBrandRequest } from "../types"

interface FormValues {
  name: string
  brandTypeId: string
  brandCode: string
  comment: string
}

const EMPTY_FORM: FormValues = {
  name: "",
  brandTypeId: "",
  brandCode: "",
  comment: "",
}

interface AddEditBrandDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingBrand: BrandSummaryResponse | null
  onSubmit: (data: CreateBrandRequest) => Promise<void>
}

export function AddEditBrandDialog({
  open,
  onOpenChange,
  editingBrand,
  onSubmit,
}: AddEditBrandDialogProps) {
  const [formValues, setFormValues] = React.useState<FormValues>(EMPTY_FORM)
  const [nameError, setNameError] = React.useState("")
  const [typeError, setTypeError] = React.useState("")
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [brandTypes, setBrandTypes] = React.useState<BrandTypeRef[]>([])

  const isEdit = editingBrand !== null

  React.useEffect(() => {
    getActiveBrandTypes().then(setBrandTypes).catch(() => {})
  }, [])

  React.useEffect(() => {
    if (open) {
      if (editingBrand) {
        setFormValues({
          name: editingBrand.name,
          brandTypeId: editingBrand.brandType.id,
          brandCode: editingBrand.brandCode ?? "",
          comment: "",
        })
      } else {
        setFormValues(EMPTY_FORM)
      }
      setNameError("")
      setTypeError("")
    }
  }, [open, editingBrand])

  const handleSubmit = async () => {
    let valid = true
    if (!formValues.name.trim()) {
      setNameError("Brand name is required")
      valid = false
    }
    if (!formValues.brandTypeId) {
      setTypeError("Type is required")
      valid = false
    }
    if (!valid) return

    setIsSubmitting(true)
    try {
      const payload: CreateBrandRequest = {
        name: formValues.name.trim(),
        brandTypeId: formValues.brandTypeId,
        brandCode: formValues.brandCode.trim() || undefined,
        comment: formValues.comment.trim() || undefined,
      }
      await onSubmit(payload)
    } catch {
      // error handled by hook toast
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{isEdit ? "Edit Brand" : "New Brand"}</DialogTitle>
          <DialogDescription>
            {isEdit
              ? "Update brand details"
              : "2 required fields · all other information can be added after creation"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-2">
          <div className="space-y-1.5">
            <Label htmlFor="brand-name">
              Brand Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="brand-name"
              value={formValues.name}
              onChange={(e) => {
                setFormValues((p) => ({ ...p, name: e.target.value }))
                if (nameError) setNameError("")
              }}
              placeholder="e.g. L'Oréal Paris"
              className={nameError ? "border-destructive" : ""}
            />
            {nameError && <p className="text-xs text-destructive">{nameError}</p>}
          </div>

          <div className="space-y-1.5">
            <Label>
              Type <span className="text-destructive">*</span>
            </Label>
            <Select
              value={formValues.brandTypeId || ""}
              onValueChange={(v) => {
                setFormValues((p) => ({ ...p, brandTypeId: v }))
                if (typeError) setTypeError("")
              }}
            >
              <SelectTrigger className={typeError ? "border-destructive" : ""}>
                <SelectValue placeholder="— select type —" />
              </SelectTrigger>
              <SelectContent>
                {brandTypes.map((t) => (
                  <SelectItem key={t.id} value={t.id}>
                    {t.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {typeError && <p className="text-xs text-destructive">{typeError}</p>}
          </div>

          <div className="flex items-center gap-3 py-1">
            <div className="flex-1 h-px bg-slate-200" />
            <span className="text-xs font-semibold uppercase tracking-wider text-slate-400">
              Optional
            </span>
            <div className="flex-1 h-px bg-slate-200" />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="brand-code">Brand Code</Label>
            <Input
              id="brand-code"
              value={formValues.brandCode}
              onChange={(e) => setFormValues((p) => ({ ...p, brandCode: e.target.value }))}
              placeholder="e.g. LOR-PAR"
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="brand-comment">Comment</Label>
            <Textarea
              id="brand-comment"
              value={formValues.comment}
              onChange={(e) => setFormValues((p) => ({ ...p, comment: e.target.value }))}
              placeholder="Optional notes about this brand or client…"
              className="min-h-[70px] resize-none"
            />
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={isSubmitting}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving…" : isEdit ? "Update" : "Create"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
