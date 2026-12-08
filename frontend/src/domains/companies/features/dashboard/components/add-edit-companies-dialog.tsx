"use client"

import * as React from "react"
import type {
  CompaniesResponse,
  CreateCompaniesRequest,
  CompanyType,
} from "@/domains/companies/types"
import { COMPANY_TYPES } from "@/domains/companies/types"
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
import { Checkbox } from "@/shared/ui/checkbox"
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface CompaniesFormValues {
  name: string
  web: string
  totalRevenue: string
  worldwideWorkforce: string
  companyCode: string
  isSubsidiary: boolean
  subsidiaryOfId: string
  companyTypes: CompanyType[]
  comment: string
}

const EMPTY_FORM: CompaniesFormValues = {
  name: "",
  web: "",
  totalRevenue: "",
  worldwideWorkforce: "",
  companyCode: "",
  isSubsidiary: false,
  subsidiaryOfId: "",
  companyTypes: [],
  comment: "",
}

interface AddEditCompaniesDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  editingEntry: CompaniesResponse | null
  onSubmit: (data: CreateCompaniesRequest) => Promise<void>
  allCompanies?: CompaniesResponse[]
}

export function AddEditCompaniesDialog({
  open,
  onOpenChange,
  editingEntry,
  onSubmit,
  allCompanies = [],
}: AddEditCompaniesDialogProps) {
  const [formValues, setFormValues] = React.useState<CompaniesFormValues>(EMPTY_FORM)
  const [formErrors, setFormErrors] = React.useState<
    Partial<Record<keyof CompaniesFormValues, string>>
  >({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const mode = editingEntry ? "edit" : "add"

  // Parent company options (exclude self when editing)
  const parentOptions = React.useMemo(
    () =>
      allCompanies.filter(
        (c) => c.id !== editingEntry?.id && !c.isSubsidiary
      ),
    [allCompanies, editingEntry]
  )

  React.useEffect(() => {
    if (open) {
      if (editingEntry) {
        setFormValues({
          name: editingEntry.name,
          web: editingEntry.web || "",
          totalRevenue: editingEntry.totalRevenue || "",
          worldwideWorkforce: editingEntry.worldwideWorkforce || "",
          companyCode: editingEntry.companyCode || "",
          isSubsidiary: editingEntry.isSubsidiary,
          subsidiaryOfId: editingEntry.subsidiaryOfId || "",
          companyTypes: [...editingEntry.companyTypes],
          comment: editingEntry.comment || "",
        })
      } else {
        setFormValues(EMPTY_FORM)
      }
      setFormErrors({})
    }
  }, [open, editingEntry])

  const validateForm = (): boolean => {
    const errors: Partial<Record<keyof CompaniesFormValues, string>> = {}
    if (!formValues.name.trim()) errors.name = "Name is required"
    if (formValues.isSubsidiary && !formValues.subsidiaryOfId) {
      errors.subsidiaryOfId = "Parent company is required for subsidiaries"
    }
    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async () => {
    if (!validateForm()) return
    setIsSubmitting(true)
    try {
      const data: CreateCompaniesRequest = {
        name: formValues.name.trim(),
        web: formValues.web.trim() || undefined,
        totalRevenue: formValues.totalRevenue.trim() || undefined,
        worldwideWorkforce: formValues.worldwideWorkforce.trim() || undefined,
        companyCode: formValues.companyCode.trim() || undefined,
        isSubsidiary: formValues.isSubsidiary,
        subsidiaryOfId: formValues.isSubsidiary
          ? formValues.subsidiaryOfId || undefined
          : undefined,
        companyTypes: formValues.companyTypes,
        comment: formValues.comment.trim() || undefined,
      }
      await onSubmit(data)
      setFormValues(EMPTY_FORM)
      setFormErrors({})
    } catch {
      // Error handling done in parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleInputChange = (field: keyof CompaniesFormValues, value: string) => {
    setFormValues((prev) => ({ ...prev, [field]: value }))
    if (formErrors[field]) {
      setFormErrors((prev) => ({ ...prev, [field]: undefined }))
    }
  }

  const handleTypeToggle = (type: CompanyType, checked: boolean) => {
    setFormValues((prev) => ({
      ...prev,
      companyTypes: checked
        ? [...prev.companyTypes, type]
        : prev.companyTypes.filter((t) => t !== type),
    }))
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>
            {mode === "edit" ? "Edit Company" : "New Company"}
          </DialogTitle>
          <DialogDescription>
            {mode === "edit"
              ? "Update the company details"
              : "Add a new company to the system"}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Name */}
          <div className="space-y-2">
            <Label htmlFor="name">
              Name <span className="text-destructive">*</span>
            </Label>
            <Input
              id="name"
              value={formValues.name}
              onChange={(e) => handleInputChange("name", e.target.value)}
              placeholder="Company name"
              className={formErrors.name ? "border-destructive" : ""}
            />
            {formErrors.name && (
              <p className="text-xs text-destructive">{formErrors.name}</p>
            )}
          </div>

          {/* Company Code + Web */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="companyCode">Company Code</Label>
              <Input
                id="companyCode"
                value={formValues.companyCode}
                onChange={(e) => handleInputChange("companyCode", e.target.value)}
                placeholder="e.g. SYM"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="web">Web</Label>
              <Input
                id="web"
                value={formValues.web}
                onChange={(e) => handleInputChange("web", e.target.value)}
                placeholder="https://www.example.com"
              />
            </div>
          </div>

          {/* Revenue + Workforce */}
          <div className="grid grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="totalRevenue">Total Revenue</Label>
              <Input
                id="totalRevenue"
                value={formValues.totalRevenue}
                onChange={(e) => handleInputChange("totalRevenue", e.target.value)}
                placeholder="e.g. 4.6B EUR"
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="worldwideWorkforce">Worldwide Workforce</Label>
              <Input
                id="worldwideWorkforce"
                value={formValues.worldwideWorkforce}
                onChange={(e) =>
                  handleInputChange("worldwideWorkforce", e.target.value)
                }
                placeholder="e.g. 11,000"
              />
            </div>
          </div>

          {/* Subsidiary */}
          <div className="space-y-3">
            <Label>Company Structure</Label>
            <RadioGroup
              value={formValues.isSubsidiary ? "subsidiary" : "independent"}
              onValueChange={(val) => {
                const isSub = val === "subsidiary"
                setFormValues((prev) => ({
                  ...prev,
                  isSubsidiary: isSub,
                  subsidiaryOfId: isSub ? prev.subsidiaryOfId : "",
                }))
                if (formErrors.subsidiaryOfId) {
                  setFormErrors((prev) => ({ ...prev, subsidiaryOfId: undefined }))
                }
              }}
              className="flex gap-4"
            >
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="independent" id="independent" />
                <Label htmlFor="independent" className="font-normal cursor-pointer">
                  Independent
                </Label>
              </div>
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="subsidiary" id="subsidiary" />
                <Label htmlFor="subsidiary" className="font-normal cursor-pointer">
                  Subsidiary
                </Label>
              </div>
            </RadioGroup>
            {formValues.isSubsidiary && (
              <div className="space-y-2">
                <Label htmlFor="subsidiaryOfId">
                  Parent Company <span className="text-destructive">*</span>
                </Label>
                <Select
                  value={formValues.subsidiaryOfId}
                  onValueChange={(val) => {
                    setFormValues((prev) => ({ ...prev, subsidiaryOfId: val }))
                    if (formErrors.subsidiaryOfId) {
                      setFormErrors((prev) => ({
                        ...prev,
                        subsidiaryOfId: undefined,
                      }))
                    }
                  }}
                >
                  <SelectTrigger
                    className={
                      formErrors.subsidiaryOfId ? "border-destructive" : ""
                    }
                  >
                    <SelectValue placeholder="Select parent company" />
                  </SelectTrigger>
                  <SelectContent>
                    {parentOptions.map((c) => (
                      <SelectItem key={c.id} value={c.id}>
                        {c.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                {formErrors.subsidiaryOfId && (
                  <p className="text-xs text-destructive">
                    {formErrors.subsidiaryOfId}
                  </p>
                )}
              </div>
            )}
          </div>

          {/* Company Types */}
          <div className="space-y-3">
            <Label>Company Types</Label>
            <div className="flex flex-wrap gap-4">
              {COMPANY_TYPES.map((type) => (
                <div key={type} className="flex items-center space-x-2">
                  <Checkbox
                    id={`type-${type}`}
                    checked={formValues.companyTypes.includes(type)}
                    onCheckedChange={(checked) =>
                      handleTypeToggle(type, checked === true)
                    }
                  />
                  <Label
                    htmlFor={`type-${type}`}
                    className="font-normal cursor-pointer text-sm"
                  >
                    {type}
                  </Label>
                </div>
              ))}
            </div>
          </div>

          {/* Comment */}
          <div className="space-y-2">
            <Label htmlFor="comment">Comment</Label>
            <Textarea
              id="comment"
              value={formValues.comment}
              onChange={(e) => handleInputChange("comment", e.target.value)}
              placeholder="Add a comment..."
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
          <Button type="button" onClick={handleSubmit} disabled={isSubmitting}>
            {isSubmitting ? "Saving..." : mode === "edit" ? "Update" : "Create"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
