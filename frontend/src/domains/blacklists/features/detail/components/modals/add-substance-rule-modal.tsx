"use client"

import * as React from "react"
import { Info, Search, X } from "lucide-react"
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
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Separator } from "@/shared/ui/separator"
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import type {
  SubstanceSelectionMethod,
  SubstanceRuleFormData,
  SubstanceRuleSubmitData,
} from "@/domains/blacklists/types"
import { SUBSTANCE_FAMILIES } from "@/domains/blacklists/types"
import { mockSearchableSubstances } from "@/domains/blacklists/lib/mock-data"

interface AddSubstanceRuleDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (rules: SubstanceRuleSubmitData[]) => Promise<void>
}

const INITIAL_FORM: SubstanceRuleFormData = {
  selectionMethod: "individual",
  keyword: "",
  family: "",
  maxPercentage: 0,
  minPercentage: undefined,
  comment: "",
}

/**
 * Add Substance Rule Modal (Mockup 3)
 *
 * Features:
 * - Three selection methods: Individual, Keyword, Family
 * - Dynamic form based on selection method
 * - Substance search with autocomplete
 * - Keyword matching preview
 * - Family dropdown selection
 * - Concentration limits (min/max %)
 */
export function AddSubstanceRuleDialog({
  open,
  onOpenChange,
  onSubmit,
}: AddSubstanceRuleDialogProps) {
  const [formData, setFormData] = React.useState<SubstanceRuleFormData>(INITIAL_FORM)
  const [formErrors, setFormErrors] = React.useState<Record<string, string>>({})
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Search state for individual substances
  const [substanceSearch, setSubstanceSearch] = React.useState("")
  const [selectedSubstances, setSelectedSubstances] = React.useState<
    { id: string; name: string }[]
  >([])

  // Keyword match preview state
  const [showKeywordPreview, setShowKeywordPreview] = React.useState(false)

  // Reset form when dialog opens/closes
  React.useEffect(() => {
    if (open) {
      setFormData(INITIAL_FORM)
      setFormErrors({})
      setSelectedSubstances([])
      setSubstanceSearch("")
      setShowKeywordPreview(false)
    }
  }, [open])

  // Filter substances based on search
  const filteredSubstances = React.useMemo(() => {
    if (!substanceSearch.trim()) return []
    const search = substanceSearch.toLowerCase()
    return mockSearchableSubstances
      .filter(
        (s) =>
          s.name.toLowerCase().includes(search) ||
          s.casNumber?.toLowerCase().includes(search)
      )
      .filter((s) => !selectedSubstances.some((sel) => sel.id === s.id))
      .slice(0, 10)
  }, [substanceSearch, selectedSubstances])

  // Keyword match count (mock)
  const keywordMatchCount = React.useMemo(() => {
    if (!formData.keyword?.trim()) return 0
    const keyword = formData.keyword.toLowerCase().replace(/\*/g, "")
    return mockSearchableSubstances.filter((s) =>
      s.name.toLowerCase().includes(keyword)
    ).length
  }, [formData.keyword])

  const validateForm = (): boolean => {
    const errors: Record<string, string> = {}

    if (formData.selectionMethod === "individual" && selectedSubstances.length === 0) {
      errors.substances = "Select at least one substance"
    }

    if (formData.selectionMethod === "keyword" && !formData.keyword?.trim()) {
      errors.keyword = "Keyword is required"
    }

    if (formData.selectionMethod === "family" && !formData.family?.trim()) {
      errors.family = "Select a substance family"
    }

    if (formData.maxPercentage < 0 || formData.maxPercentage > 100) {
      errors.maxPercentage = "Maximum % must be between 0 and 100"
    }

    if (
      formData.minPercentage !== undefined &&
      formData.minPercentage >= formData.maxPercentage
    ) {
      errors.minPercentage = "Minimum % must be less than maximum %"
    }

    setFormErrors(errors)
    return Object.keys(errors).length === 0
  }

  const handleSubmit = async () => {
    if (!validateForm()) return

    setIsSubmitting(true)
    try {
      // Resolve substances based on selection method
      let resolvedSubstances: { id: string; name: string }[] = []

      switch (formData.selectionMethod) {
        case "individual":
          resolvedSubstances = selectedSubstances
          break
        case "keyword":
          // Match substances by keyword in name
          const keyword = (formData.keyword || "").toLowerCase().replace(/\*/g, "")
          resolvedSubstances = mockSearchableSubstances
            .filter((s) => s.name.toLowerCase().includes(keyword))
            .map((s) => ({ id: s.id, name: s.name }))
          break
        case "family":
          // Match substances by family
          resolvedSubstances = mockSearchableSubstances
            .filter((s) => s.families?.includes(formData.family || ""))
            .map((s) => ({ id: s.id, name: s.name }))
          break
      }

      // Create one rule per resolved substance
      const rules: SubstanceRuleSubmitData[] = resolvedSubstances.map((substance) => ({
        substanceId: substance.id,
        maxPercentage: formData.maxPercentage,
        minPercentage: formData.minPercentage,
        comment: formData.comment,
      }))

      await onSubmit(rules)
      onOpenChange(false)
    } catch (error) {
      console.error("Error adding substance rule:", error)
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleAddSubstance = (substance: { id: string; name: string }) => {
    setSelectedSubstances((prev) => [...prev, substance])
    setSubstanceSearch("")
  }

  const handleRemoveSubstance = (id: string) => {
    setSelectedSubstances((prev) => prev.filter((s) => s.id !== id))
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>Add Substance Rule</DialogTitle>
          <DialogDescription>
            Define restrictions for substances based on individual items, keywords, or
            families.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6 py-4">
          {/* Selection Method */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">
              Selection Method <span className="text-destructive">*</span>
            </Label>
            <RadioGroup
              value={formData.selectionMethod}
              onValueChange={(value) =>
                setFormData((prev) => ({
                  ...prev,
                  selectionMethod: value as SubstanceSelectionMethod,
                }))
              }
              className="space-y-2"
            >
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="individual" id="individual" />
                <Label htmlFor="individual" className="font-normal cursor-pointer">
                  Individual Substance(s)
                </Label>
              </div>
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="keyword" id="keyword" />
                <Label htmlFor="keyword" className="font-normal cursor-pointer">
                  Keyword Match (INCI name)
                </Label>
              </div>
              <div className="flex items-center space-x-2">
                <RadioGroupItem value="family" id="family" />
                <Label htmlFor="family" className="font-normal cursor-pointer">
                  Substance Family
                </Label>
              </div>
            </RadioGroup>
          </div>

          <Separator />

          {/* Dynamic Section Based on Selection Method */}
          {formData.selectionMethod === "individual" && (
            <div className="space-y-3">
              <Label className="text-sm font-medium">Search Substances</Label>
              <div className="relative">
                <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
                <Input
                  placeholder="Search by name or CAS..."
                  value={substanceSearch}
                  onChange={(e) => setSubstanceSearch(e.target.value)}
                  className="pl-9"
                />
                {filteredSubstances.length > 0 && (
                  <div className="absolute top-full left-0 right-0 mt-1 bg-white border border-slate-200 rounded-md shadow-lg z-50 max-h-48 overflow-y-auto">
                    {filteredSubstances.map((substance) => (
                      <button
                        key={substance.id}
                        type="button"
                        className="w-full px-3 py-2 text-left text-sm hover:bg-slate-50 flex justify-between items-center"
                        onClick={() =>
                          handleAddSubstance({ id: substance.id, name: substance.name })
                        }
                      >
                        <span className="font-medium">{substance.name}</span>
                        {substance.casNumber && (
                          <span className="text-slate-500 text-xs">
                            CAS: {substance.casNumber}
                          </span>
                        )}
                      </button>
                    ))}
                  </div>
                )}
              </div>

              {/* Selected Substances */}
              {selectedSubstances.length > 0 && (
                <div className="space-y-2">
                  <Label className="text-xs text-slate-500">Selected:</Label>
                  <div className="flex flex-wrap gap-1">
                    {selectedSubstances.map((substance) => (
                      <Badge
                        key={substance.id}
                        variant="secondary"
                        className="text-xs bg-blue-50 text-blue-700 gap-1"
                      >
                        {substance.name}
                        <button
                          type="button"
                          onClick={() => handleRemoveSubstance(substance.id)}
                          className="hover:bg-blue-100 rounded-full p-0.5"
                        >
                          <X className="h-3 w-3" />
                        </button>
                      </Badge>
                    ))}
                  </div>
                </div>
              )}

              {formErrors.substances && (
                <p className="text-xs text-destructive">{formErrors.substances}</p>
              )}
            </div>
          )}

          {formData.selectionMethod === "keyword" && (
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Keyword <span className="text-destructive">*</span>
              </Label>
              <Input
                placeholder="e.g., sulfate, paraben, silicone"
                value={formData.keyword || ""}
                onChange={(e) =>
                  setFormData((prev) => ({ ...prev, keyword: e.target.value }))
                }
                className={formErrors.keyword ? "border-destructive" : ""}
              />
              {formErrors.keyword && (
                <p className="text-xs text-destructive">{formErrors.keyword}</p>
              )}

              {keywordMatchCount > 0 && (
                <div className="flex items-center gap-2 text-sm">
                  <Info className="h-4 w-4 text-blue-500" />
                  <span className="text-slate-600">
                    {keywordMatchCount} substances match this keyword
                  </span>

                  <Collapsible open={showKeywordPreview} onOpenChange={setShowKeywordPreview}>
                    <CollapsibleTrigger asChild>
                      <Button variant="link" size="sm" className="text-xs p-0 h-auto">
                        {showKeywordPreview ? "Hide preview" : "Preview matches"}
                      </Button>
                    </CollapsibleTrigger>
                    <CollapsibleContent className="mt-2">
                      <div className="bg-slate-50 rounded-md p-3 max-h-32 overflow-y-auto">
                        {mockSearchableSubstances
                          .filter((s) =>
                            s.name
                              .toLowerCase()
                              .includes((formData.keyword || "").toLowerCase().replace(/\*/g, ""))
                          )
                          .slice(0, 10)
                          .map((s) => (
                            <p key={s.id} className="text-xs text-slate-600">
                              {s.name}
                            </p>
                          ))}
                        {keywordMatchCount > 10 && (
                          <p className="text-xs text-slate-400 mt-1">
                            ...and {keywordMatchCount - 10} more
                          </p>
                        )}
                      </div>
                    </CollapsibleContent>
                  </Collapsible>
                </div>
              )}
            </div>
          )}

          {formData.selectionMethod === "family" && (
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Select Family <span className="text-destructive">*</span>
              </Label>
              <Select
                value={formData.family || ""}
                onValueChange={(value) =>
                  setFormData((prev) => ({ ...prev, family: value }))
                }
              >
                <SelectTrigger
                  className={formErrors.family ? "border-destructive" : ""}
                >
                  <SelectValue placeholder="Select a substance family..." />
                </SelectTrigger>
                <SelectContent>
                  {SUBSTANCE_FAMILIES.map((family) => (
                    <SelectItem key={family} value={family}>
                      {family}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              {formErrors.family && (
                <p className="text-xs text-destructive">{formErrors.family}</p>
              )}
            </div>
          )}

          <Separator />

          {/* Concentration Limits */}
          <div className="space-y-3">
            <Label className="text-sm font-medium">Concentration Limits</Label>
            <div className="grid gap-4 sm:grid-cols-2">
              <div className="space-y-2">
                <Label htmlFor="maxPercentage" className="text-xs text-slate-500">
                  Maximum % <span className="text-destructive">*</span>
                </Label>
                <Input
                  id="maxPercentage"
                  type="number"
                  min={0}
                  max={100}
                  step={0.000001}
                  value={formData.maxPercentage}
                  onChange={(e) =>
                    setFormData((prev) => ({
                      ...prev,
                      maxPercentage: parseFloat(e.target.value) || 0,
                    }))
                  }
                  className={formErrors.maxPercentage ? "border-destructive" : ""}
                />
                {formErrors.maxPercentage && (
                  <p className="text-xs text-destructive">{formErrors.maxPercentage}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="minPercentage" className="text-xs text-slate-500">
                  Minimum % (optional)
                </Label>
                <Input
                  id="minPercentage"
                  type="number"
                  min={0}
                  max={100}
                  step={0.000001}
                  value={formData.minPercentage ?? ""}
                  onChange={(e) =>
                    setFormData((prev) => ({
                      ...prev,
                      minPercentage: e.target.value
                        ? parseFloat(e.target.value)
                        : undefined,
                    }))
                  }
                  className={formErrors.minPercentage ? "border-destructive" : ""}
                />
                {formErrors.minPercentage && (
                  <p className="text-xs text-destructive">{formErrors.minPercentage}</p>
                )}
              </div>
            </div>
          </div>

          {/* Comment */}
          <div className="space-y-2">
            <Label htmlFor="comment" className="text-sm font-medium">
              Comment
            </Label>
            <Textarea
              id="comment"
              placeholder="Add notes about this rule..."
              value={formData.comment || ""}
              onChange={(e) =>
                setFormData((prev) => ({ ...prev, comment: e.target.value }))
              }
              className="min-h-[60px]"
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
            {isSubmitting ? "Adding..." : "Add Rule"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
