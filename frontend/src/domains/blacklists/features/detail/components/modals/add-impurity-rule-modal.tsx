"use client"

import * as React from "react"
import { Search } from "lucide-react"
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
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Separator } from "@/shared/ui/separator"
import type { ImpurityRuleFormData, ImpurityRuleType, ImpurityUnit } from "@/domains/blacklists/types"
import { IMPURITY_UNITS } from "@/domains/blacklists/types"
import { mockSearchableImpurities } from "@/domains/blacklists/lib/mock-data"

interface AddImpurityRuleDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (data: ImpurityRuleFormData) => Promise<void>
}

const INITIAL_FORM: ImpurityRuleFormData = {
  impurityId: "",
  impurityName: "",
  casNumber: "",
  ruleType: "formula_total",
  maxValue: 10,
  unit: "ppm",
}

/**
 * Add Impurity Rule Modal (Mockup 4)
 *
 * Features:
 * - Impurity search with autocomplete
 * - Two rule types: Formula Total (Type A) / Per Raw Material (Type B)
 * - Maximum concentration with unit selection
 */
export function AddImpurityRuleDialog({
  open,
  onOpenChange,
  onSubmit,
}: AddImpurityRuleDialogProps) {
  const [formData, setFormData] = React.useState<ImpurityRuleFormData>(INITIAL_FORM)
  const [formErrors, setFormErrors] = React.useState<Record<string, string>>({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Search state
  const [impuritySearch, setImpuritySearch] = React.useState("")
  const [selectedImpurity, setSelectedImpurity] = React.useState<{
    id: string
    name: string
    casNumber: string
  } | null>(null)

  // Reset form when dialog opens/closes
  React.useEffect(() => {
    if (open) {
      setFormData(INITIAL_FORM)
      setFormErrors({})
      setImpuritySearch("")
      setSelectedImpurity(null)
    }
  }, [open])

  // Filter impurities based on search
  const filteredImpurities = React.useMemo(() => {
    if (!impuritySearch.trim()) return []
    const search = impuritySearch.toLowerCase()
    return mockSearchableImpurities
      .filter(
        (i) =>
          i.name.toLowerCase().includes(search) ||
          i.casNumber?.toLowerCase().includes(search)
      )
      .slice(0, 10)
  }, [impuritySearch])

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {}

    if (!selectedImpurity) {
      errors.impurity = "Select an impurity"
    }

    if (formData.maxValue <= 0) {
      errors.maxValue = "Maximum value must be greater than 0"
    }

    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async () => {
    if (!validateForm()) return

    setIsSubmitting(true)
    try {
      const submitData: ImpurityRuleFormData = {
        ...formData,
        impurityId: selectedImpurity!.id,
        impurityName: selectedImpurity!.name,
        casNumber: selectedImpurity!.casNumber,
      }
      await onSubmit(submitData)
    } catch (error) {
      console.error("Error adding impurity rule:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleSelectImpurity = (impurity: {
    id: string
    name: string
    casNumber: string
  }) => {
    setSelectedImpurity(impurity)
    setImpuritySearch("")
    if (formErrors.impurity) {
      setFormErrors((prev) => ({ ...prev, impurity: "" }))
    }
  }

  const handleClearImpurity = () => {
    setSelectedImpurity(null)
    setImpuritySearch("")
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>Add Impurity Rule</DialogTitle>
          <DialogDescription>
            Define maximum concentration limits for impurities in formulas.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6 py-4">
          {/* Target Impurity */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">
              Target Impurity <span className="text-destructive">*</span>
            </Label>

            {selectedImpurity ? (
              <div className="flex items-center justify-between p-3 bg-slate-50 rounded-md">
                <div>
                  <p className="font-medium text-sm">{selectedImpurity.name}</p>
                  <p className="text-xs text-slate-500">
                    CAS: {selectedImpurity.casNumber}
                  </p>
                </div>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={handleClearImpurity}
                  className="text-slate-500"
                >
                  Change
                </Button>
              </div>
            ) : (
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
                <Input
                  placeholder="Search by name or CAS number..."
                  value={impuritySearch}
                  onChange={(e) => setImpuritySearch(e.target.value)}
                  className={`pl-9 ${formErrors.impurity ? "border-destructive" : ""}`}
                />
                {filteredImpurities.length > 0 && (
                  <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-slate-200 rounded-md shadow-lg z-50 max-h-48 overflow-y-auto">
                    {filteredImpurities.map((impurity) => (
                      <button
                        key={impurity.id}
                        type="button"
                        className="w-full px-3 py-2 text-left text-sm hover:bg-slate-50 flex justify-between items-center"
                        onClick={() =>
                          handleSelectImpurity({
                            id: impurity.id,
                            name: impurity.name,
                            casNumber: impurity.casNumber || "",
                          })
                        }
                      >
                        <span className="font-medium">{impurity.name}</span>
                        <span className="text-slate-500 text-xs">
                          CAS: {impurity.casNumber}
                        </span>
                      </button>
                    ))}
                  </div>
                )}
              </div>
            )}

            {formErrors.impurity && (
              <p className="text-xs text-destructive">{formErrors.impurity}</p>
            )}
          </div>

          <Separator />

          {/* Rule Type */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">
              Rule Type <span className="text-destructive">*</span>
            </Label>
            <RadioGroup
              value={formData.ruleType}
              onValueChange={(value) =>
                setFormData((prev) => ({
                  ...prev,
                  ruleType: value as ImpurityRuleType,
                }))
              }
              className="space-y-3"
            >
              <div className="flex items-start space-x-3">
                <RadioGroupItem value="formula_total" id="formula_total" className="mt-1" />
                <div>
                  <Label htmlFor="formula_total" className="font-normal cursor-pointer">
                    Type A: Check total concentration in formula
                  </Label>
                  <p className="text-xs text-slate-500 mt-0.5">
                    Aggregates this impurity across all raw materials
                  </p>
                </div>
              </div>
              <div className="flex items-start space-x-3">
                <RadioGroupItem value="per_raw_material" id="per_raw_material" className="mt-1" />
                <div>
                  <Label htmlFor="per_raw_material" className="font-normal cursor-pointer">
                    Type B: Check maximum per single raw material
                  </Label>
                  <p className="text-xs text-slate-500 mt-0.5">
                    No individual raw material may exceed this limit
                  </p>
                </div>
              </div>
            </RadioGroup>
          </div>

          <Separator />

          {/* Maximum Concentration */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">
              Maximum Concentration <span className="text-destructive">*</span>
            </Label>
            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="maxValue" className="text-xs text-slate-500">
                  Value
                </Label>
                <Input
                  id="maxValue"
                  type="number"
                  min={0}
                  step={0.1}
                  value={formData.maxValue}
                  onChange={(e) =>
                    setFormData((prev) => ({
                      ...prev,
                      maxValue: parseFloat(e.target.value) || 0,
                    }))
                  }
                  className={formErrors.maxValue ? "border-destructive" : ""}
                />
                {formErrors.maxValue && (
                  <p className="text-xs text-destructive">{formErrors.maxValue}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="unit" className="text-xs text-slate-500">
                  Unit
                </Label>
                <Select
                  value={formData.unit}
                  onValueChange={(value) =>
                    setFormData((prev) => ({ ...prev, unit: value as ImpurityUnit }))
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {IMPURITY_UNITS.map((unit) => (
                      <SelectItem key={unit} value={unit}>
                        {unit.toUpperCase()}
                        {unit === "ppm" && " (parts per million)"}
                        {unit === "ppb" && " (parts per billion)"}
                        {unit === "percent" && " (%)"}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>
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
            {isSubmitting ? "Adding..." : "Add Rule"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
