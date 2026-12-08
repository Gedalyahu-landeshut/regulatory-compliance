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
import { Badge } from "@/shared/ui/badge"
import { X } from "lucide-react"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { mockBrandOptions } from "@/domains/blacklists/lib/mock-data"

interface CreateBlacklistDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (data: CreateBlacklistFormData) => Promise<void>
}

export interface CreateBlacklistFormData {
  name: string
  brands: string[]
  comments: string
}

const EMPTY_FORM: CreateBlacklistFormData = {
  name: "",
  brands: [],
  comments: "",
}

/**
 * Dialog for creating a new blacklist
 *
 * Features:
 * - Name input (required)
 * - Brand selection (multi-select with badges)
 * - Comments textarea
 * - Validation
 */
export function CreateBlacklistDialog({
  open,
  onOpenChange,
  onSubmit,
}: CreateBlacklistDialogProps) {
  const [formValues, setFormValues] = React.useState<CreateBlacklistFormData>(EMPTY_FORM)
  const [formErrors, setFormErrors] = React.useState<
    Partial<Record<keyof CreateBlacklistFormData, string>>
  >({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Reset form when dialog opens/closes
  React.useEffect(() => {
    if (open) {
      setFormValues(EMPTY_FORM)
      setFormErrors({})
    }
  }, [open])

  const validateForm = (): boolean => {
    const errors: Partial<Record<keyof CreateBlacklistFormData, string>> = {}

    if (!formValues.name.trim()) {
      errors.name = "Blacklist name is required"
    }

    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async () => {
    if (!validateForm()) return

    setIsSubmitting(true)
    try {
      await onSubmit(formValues)
      setFormValues(EMPTY_FORM)
      setFormErrors({})
      onOpenChange(false)
    } catch (error) {
      console.error("Error creating blacklist:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleInputChange = (
    field: keyof CreateBlacklistFormData,
    value: string | string[]
  ) => {
    setFormValues((prev) => ({ ...prev, [field]: value }))
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: undefined }))
    }
  }

  const handleAddBrand = (brand: string) => {
    if (brand && !formValues.brands.includes(brand)) {
      handleInputChange("brands", [...formValues.brands, brand])
    }
  }

  const handleRemoveBrand = (brand: string) => {
    handleInputChange(
      "brands",
      formValues.brands.filter((b) => b !== brand)
    )
  }

  // Get available brands (exclude already selected)
  const availableBrands = mockBrandOptions.filter(
    (b) => !formValues.brands.includes(b.name)
  )

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Create New Blacklist</DialogTitle>
          <DialogDescription>
            Create a new blacklist to define custom rules for substances, impurities, and
            compliance requirements.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Name */}
          <div className="space-y-2">
            <Label htmlFor="name">
              Blacklist Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="name"
              value={formValues.name}
              onChange={(e) => handleInputChange("name", e.target.value)}
              placeholder="e.g., BL Clarins 2024 V1"
              className={formErrors.name ? "border-destructive" : ""}
            />
            {formErrors.name && (
              <p className="text-xs text-destructive">{formErrors.name}</p>
            )}
          </div>

          {/* Brands */}
          <div className="space-y-2">
            <Label htmlFor="brands">Associated Brands</Label>
            <Select
              value=""
              onValueChange={(value) => handleAddBrand(value)}
            >
              <SelectTrigger>
                <SelectValue placeholder="Select brands to associate..." />
              </SelectTrigger>
              <SelectContent>
                {availableBrands.length > 0 ? (
                  availableBrands.map((brand) => (
                    <SelectItem key={brand.id} value={brand.name}>
                      {brand.name}
                    </SelectItem>
                  ))
                ) : (
                  <div className="px-2 py-1.5 text-sm text-slate-500">
                    All brands selected
                  </div>
                )}
              </SelectContent>
            </Select>

            {/* Selected brands */}
            {formValues.brands.length > 0 && (
              <div className="flex flex-wrap gap-1 mt-2">
                {formValues.brands.map((brand) => (
                  <Badge
                    key={brand}
                    variant="secondary"
                    className="text-xs bg-blue-50 text-blue-700 gap-1"
                  >
                    {brand}
                    <button
                      type="button"
                      onClick={() => handleRemoveBrand(brand)}
                      className="hover:bg-blue-100 rounded-full p-0.5"
                    >
                      <X className="h-3 w-3" />
                    </button>
                  </Badge>
                ))}
              </div>
            )}
            <p className="text-xs text-muted-foreground">
              Optional. Associate this blacklist with specific brands.
            </p>
          </div>

          {/* Comments */}
          <div className="space-y-2">
            <Label htmlFor="comments">Comments</Label>
            <Textarea
              id="comments"
              value={formValues.comments}
              onChange={(e) => handleInputChange("comments", e.target.value)}
              placeholder="Add notes about this blacklist..."
              className="min-h-[80px]"
            />
          </div>
        </div>

        <DialogFooter>
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
            disabled={isSubmitting}
          >
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Creating..." : "Create Blacklist"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
