"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Search, AlertCircle, Loader2 } from "lucide-react"

import { useSubstanceSearch, formatSubstanceForDisplay, useMainOrigins } from "@/domains/raw-materials/hooks/composition"
import { formatIdentifierLabel } from "@/domains/raw-materials/models"
import type { AddSubstanceRequest } from "@/domains/raw-materials/api/composition"
import { addPercentageRuleIssues } from "../../lib/percentage-rules"

import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import { Badge } from "@/shared/ui/badge"
import { Checkbox } from "@/shared/ui/checkbox"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// Validation Schema
// ============================================================================

const addSubstanceSchema = z.object({
  substanceId: z.string().min(1, "Substance is required"),
  selectedIdentifierId: z.string().optional(),
  hasIdentifiers: z.boolean(), // tracks whether the selected substance has identifiers
  percentageUsed: z.string().optional().refine(
    (val) => {
      if (!val || val.trim() === "") return true // Allow empty
      const num = parseFloat(val)
      return !isNaN(num) && num >= 0 && num <= 100
    },
    { message: "Must be a number between 0 and 100" }
  ),
  percentageMin: z.string().optional(),
  percentageMax: z.string().optional(),
  origins: z.string().optional(),
  reachRegistrationNumber: z.string().optional(),
  includeInMainIngredients: z.boolean().optional(),
}).superRefine((data, ctx) => {
  if (data.hasIdentifiers && !data.selectedIdentifierId) {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Identifier is required",
      path: ["selectedIdentifierId"],
    })
  }

  // MP-731: % used required as soon as a min or a max is entered, and min <= used <= max.
  // Shared with the two edit dialogs and the allergen entry grid, and ordered as the server orders it.
  addPercentageRuleIssues(data, ctx)
})

type FormData = z.infer<typeof addSubstanceSchema>

// ============================================================================
// Types
// ============================================================================

interface AddSubstanceDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (data: AddSubstanceRequest) => Promise<boolean>
  existingSubstanceIds: string[]
}

// ============================================================================
// Component
// ============================================================================

export function AddSubstanceDialog({
  open,
  onOpenChange,
  onSubmit,
  existingSubstanceIds,
}: AddSubstanceDialogProps) {
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [searchOpen, setSearchOpen] = React.useState(false)

  // Substance search
  const {
    substances,
    loading: searchLoading,
    search,
    clear,
  } = useSubstanceSearch()

  // Main origins for dropdown
  const { mainOrigins, loading: originsLoading } = useMainOrigins()

  // Selected substance state
  const [selectedSubstance, setSelectedSubstance] = React.useState<typeof substances[0] | null>(null)

  const form = useForm<FormData>({
    resolver: zodResolver(addSubstanceSchema),
    defaultValues: {
      substanceId: "",
      selectedIdentifierId: "",
      hasIdentifiers: false,
      percentageUsed: "",
      percentageMin: "",
      percentageMax: "",
      origins: "",
      reachRegistrationNumber: "",
      includeInMainIngredients: false,
    },
  })

  // Reset form when dialog opens/closes
  React.useEffect(() => {
    if (!open) {
      form.reset()
      setSelectedSubstance(null)
      clear()
    }
  }, [open, form, clear])

  // Handle substance selection
  const handleSubstanceSelect = React.useCallback((substance: typeof substances[0]) => {
    setSelectedSubstance(substance)
    form.setValue("substanceId", substance.id)
    form.setValue("hasIdentifiers", substance.identifiers.length > 0)

    // Auto-select identifier if only one available
    if (substance.identifiers.length === 1) {
      form.setValue("selectedIdentifierId", substance.identifiers[0].id)
    } else {
      form.setValue("selectedIdentifierId", "")
    }

    setSearchOpen(false)
  }, [form])

  // Watch form values
  const substanceId = form.watch("substanceId")
  const percentageMin = form.watch("percentageMin")
  const percentageMax = form.watch("percentageMax")

  // MP-731: the % used is required only once a min or a max is entered, so the label's asterisk
  // follows them rather than being hardcoded.
  const isPercentageUsedRequired = Boolean(
    percentageMin?.trim() || percentageMax?.trim()
  )

  // Check if substance already exists
  const isDuplicate = React.useMemo(() => {
    if (!substanceId) return false
    return existingSubstanceIds.includes(substanceId)
  }, [substanceId, existingSubstanceIds])

  // Submit handler
  const handleSubmit = async (data: FormData) => {
    if (isDuplicate) return

    setIsSubmitting(true)
    try {
      const request: AddSubstanceRequest = {
        substanceId: data.substanceId,
        selectedIdentifierId: data.selectedIdentifierId || undefined,
        percentageUsed: data.percentageUsed ? parseFloat(data.percentageUsed) : undefined,
        percentageMin: data.percentageMin ? parseFloat(data.percentageMin) : undefined,
        percentageMax: data.percentageMax ? parseFloat(data.percentageMax) : undefined,
        origins: data.origins || undefined,
        reachRegistrationNumber: data.reachRegistrationNumber || undefined,
        includeInMainIngredients: data.includeInMainIngredients,
      }

      await onSubmit(request)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-4xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>Add Substance to Composition</DialogTitle>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Substance Search */}
            <FormField
              control={form.control}
              name="substanceId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Substance (INCI Name) *</FormLabel>
                  <Popover open={searchOpen} onOpenChange={setSearchOpen}>
                    <PopoverTrigger asChild>
                      <FormControl>
                        <Button
                          variant="outline"
                          role="combobox"
                          className={cn(
                            "w-full justify-between",
                            !field.value && "text-muted-foreground"
                          )}
                        >
                          {selectedSubstance
                            ? formatSubstanceForDisplay(selectedSubstance)
                            : "Search by INCI name or CAS number..."}
                          <Search className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                        </Button>
                      </FormControl>
                    </PopoverTrigger>
                    <PopoverContent className="w-[700px] p-0" align="start">
                      <Command shouldFilter={false}>
                        <CommandInput
                          placeholder="Type to search substances..."
                          onValueChange={(value) => search(value)}
                        />
                        <CommandList>
                          {searchLoading && (
                            <div className="flex items-center justify-center py-6">
                              <Loader2 className="h-4 w-4 animate-spin" />
                              <span className="ml-2 text-sm">Searching...</span>
                            </div>
                          )}
                          {!searchLoading && substances.length === 0 && (
                            <CommandEmpty>
                              No substances found. Try a different search term.
                            </CommandEmpty>
                          )}
                          <CommandGroup>
                            {substances.map((substance) => (
                              <CommandItem
                                key={substance.id}
                                value={substance.id}
                                onSelect={() => handleSubstanceSelect(substance)}
                                className="flex flex-col items-start py-2"
                              >
                                <div className="flex items-center gap-2 w-full">
                                  <span className="font-medium">{substance.euName}</span>
                                  <span className="text-muted-foreground">/ {substance.usName}</span>
                                  {substance.allergens26 && (
                                    <Badge variant="outline" className="text-orange-600 border-orange-300 text-xs ml-auto">
                                      <AlertCircle className="h-3 w-3 mr-1" />
                                      Allergen
                                    </Badge>
                                  )}
                                </div>
                                {substance.casNumbers.length > 0 && (
                                  <span className="text-xs text-muted-foreground font-mono">
                                    CAS: {substance.casNumbers.slice(0, 3).join(", ")}
                                    {substance.casNumbers.length > 3 && "..."}
                                  </span>
                                )}
                              </CommandItem>
                            ))}
                          </CommandGroup>
                        </CommandList>
                      </Command>
                    </PopoverContent>
                  </Popover>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Allergen Warning */}
            {selectedSubstance?.allergens26 && (
              <Alert className="bg-orange-50 border-orange-200">
                <AlertCircle className="h-4 w-4 text-orange-600" />
                <AlertDescription className="text-orange-800">
                  <strong>Allergen Substance:</strong> This substance is classified as an allergen.
                  By default, it will be placed in the separate allergen table and excluded from
                  the main 100% total. Check &quot;Include in Main Ingredients&quot; below to override this behavior.
                </AlertDescription>
              </Alert>
            )}

            {/* Identifier Selection */}
            <FormField
              control={form.control}
              name="selectedIdentifierId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Identifier (CAS / EINECS){selectedSubstance && selectedSubstance.identifiers.length > 0 ? " *" : ""}</FormLabel>
                  <Select
                    onValueChange={field.onChange}
                    value={field.value}
                    disabled={!selectedSubstance || selectedSubstance.identifiers.length === 0}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue
                          placeholder={
                            selectedSubstance?.identifiers.length === 0
                              ? "-/-"
                              : "Select identifier"
                          }
                        />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {selectedSubstance?.identifiers.map((identifier) => (
                        <SelectItem key={identifier.id} value={identifier.id}>
                          {formatIdentifierLabel(identifier)}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Duplicate Warning */}
            {isDuplicate && (
              <Alert className="bg-red-50 border-red-200">
                <AlertCircle className="h-4 w-4 text-red-600" />
                <AlertDescription className="text-red-800">
                  This substance already exists in the composition.
                </AlertDescription>
              </Alert>
            )}

            {/* Percentage Fields */}
            <div className="grid grid-cols-3 gap-4">
              <FormField
                control={form.control}
                name="percentageUsed"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>% Used{isPercentageUsedRequired ? " *" : ""}</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.000001"
                        min="0"
                        max="100"
                        placeholder={isPercentageUsedRequired ? "Required" : "Optional"}
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="percentageMin"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>% Min</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.000001"
                        min="0"
                        max="100"
                        placeholder="Optional"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="percentageMax"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>% Max</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.000001"
                        min="0"
                        max="100"
                        placeholder="Optional"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Origins */}
            <FormField
              control={form.control}
              name="origins"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Origins</FormLabel>
                  <Select
                    onValueChange={field.onChange}
                    value={field.value || undefined}
                    disabled={originsLoading}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue placeholder={originsLoading ? "Loading..." : "Select origin"} />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {mainOrigins.map((origin) => (
                        <SelectItem key={origin.id} value={origin.id}>
                          {origin.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* REACH Registration Number */}
            <FormField
              control={form.control}
              name="reachRegistrationNumber"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>REACH Registration Number</FormLabel>
                  <FormControl>
                    <Input
                      placeholder="e.g., 01-2119457610-43-XXXX"
                      className="font-mono"
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Include in Main Ingredients (for allergens) */}
            {selectedSubstance?.allergens26 && (
              <FormField
                control={form.control}
                name="includeInMainIngredients"
                render={({ field }) => (
                  <FormItem className="flex flex-row items-start space-x-3 space-y-0 rounded-md border p-4 bg-orange-50 border-orange-200">
                    <FormControl>
                      <Checkbox
                        checked={field.value}
                        onCheckedChange={field.onChange}
                      />
                    </FormControl>
                    <div className="space-y-1 leading-none">
                      <FormLabel className="text-orange-800">
                        Include in Main Ingredients
                      </FormLabel>
                    </div>
                  </FormItem>
                )}
              />
            )}

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={isSubmitting}
              >
                Cancel
              </Button>
              <Button
                type="submit"
                disabled={isSubmitting || isDuplicate || !substanceId}
              >
                {isSubmitting ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Adding...
                  </>
                ) : (
                  "Add Substance"
                )}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
