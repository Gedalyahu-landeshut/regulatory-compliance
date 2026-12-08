"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Loader2, AlertCircle, AlertTriangle } from "lucide-react"

import type {
  IngredientCompositionResponse,
  UpdateIngredientRequest,
} from "@/domains/raw-materials/api/composition"
import { useMainOrigins } from "@/domains/raw-materials/hooks/composition"
import { formatIdentifierLabel } from "@/domains/raw-materials/models"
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
  FormDescription,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Checkbox } from "@/shared/ui/checkbox"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import { Badge } from "@/shared/ui/badge"

// ============================================================================
// Validation Schema
// ============================================================================

const editIngredientSchema = z.object({
  selectedIdentifierId: z.string().optional(),
  hasIdentifiers: z.boolean(),
  // MP-731 (AC3): optional, the same way the add dialog has it. An ingredient with no min, no max
  // and no % used is a saveable entry, so requiring this unconditionally is what the ticket fixes;
  // when a min or a max IS entered, the shared rule below makes it required.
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
  // For allergen substances in ingredient table - can toggle to move back to allergen table
  excludeFromMainIngredients: z.boolean().optional(),
}).superRefine((data, ctx) => {
  if (data.hasIdentifiers && !data.selectedIdentifierId) {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Identifier is required",
      path: ["selectedIdentifierId"],
    })
  }

  // MP-731: % used required as soon as a min or a max is entered, and min <= used <= max.
  // Runs for the move-to-allergen-table submit too, which the server now validates as well.
  addPercentageRuleIssues(data, ctx)
})

type FormData = z.infer<typeof editIngredientSchema>

// ============================================================================
// Types
// ============================================================================

interface EditIngredientDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  ingredient: IngredientCompositionResponse | null
  onSubmit: (data: UpdateIngredientRequest) => Promise<boolean>
  onMoveToAllergenTable?: (ingredientId: string) => Promise<boolean>
}

// ============================================================================
// Component
// ============================================================================

export function EditIngredientDialog({
  open,
  onOpenChange,
  ingredient,
  onSubmit,
  onMoveToAllergenTable,
}: EditIngredientDialogProps) {
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Main origins for dropdown
  const { mainOrigins, loading: originsLoading } = useMainOrigins()

  const form = useForm<FormData>({
    resolver: zodResolver(editIngredientSchema),
    defaultValues: {
      selectedIdentifierId: "",
      hasIdentifiers: false,
      percentageUsed: "",
      percentageMin: "",
      percentageMax: "",
      origins: "",
      reachRegistrationNumber: "",
      excludeFromMainIngredients: false,
    },
  })

  // Reset form when ingredient changes
  React.useEffect(() => {
    if (ingredient) {
      form.reset({
        selectedIdentifierId: ingredient.selectedIdentifierId ?? "",
        hasIdentifiers: ingredient.identifiers.length > 0,
        // MP-731 (AC5): show what is stored, repairing nothing. A row saved before the rule with a
        // min/max and no % used opens with the field empty — `String(null)` used to render it as
        // the string "null" — and the rule asks the user to fix it when they save.
        percentageUsed: ingredient.percentageUsed != null ? String(ingredient.percentageUsed) : "",
        percentageMin: ingredient.percentageMin != null ? String(ingredient.percentageMin) : "",
        percentageMax: ingredient.percentageMax != null ? String(ingredient.percentageMax) : "",
        origins: ingredient.origins ?? "",
        reachRegistrationNumber: ingredient.reachRegistrationNumber ?? "",
        excludeFromMainIngredients: false,
      })
    }
  }, [ingredient, form])

  // MP-731: the % used is required only once a min or a max is entered, so the label's asterisk
  // follows them rather than being hardcoded.
  const percentageMin = form.watch("percentageMin")
  const percentageMax = form.watch("percentageMax")
  const isPercentageUsedRequired = Boolean(
    percentageMin?.trim() || percentageMax?.trim()
  )

  // Submit handler
  const handleSubmit = async (data: FormData) => {
    if (!ingredient) return

    setIsSubmitting(true)
    try {
      // If user wants to move allergen back to allergen table
      if (data.excludeFromMainIngredients && ingredient.isAllergenSubstance && onMoveToAllergenTable) {
        await onMoveToAllergenTable(ingredient.id)
        return
      }

      const request: UpdateIngredientRequest = {
        selectedIdentifierId: data.selectedIdentifierId || undefined,
        // MP-731: the three percentages are a replacement, not a partial update — the value sent is
        // the value stored and `null` clears the column. So an empty field sends `null` rather than
        // being omitted (that is what makes emptying all three fields save three nulls, the rule's
        // repair path), and all three always travel together so no save wipes a stored min or max.
        percentageUsed: data.percentageUsed ? parseFloat(data.percentageUsed) : null,
        percentageMin: data.percentageMin ? parseFloat(data.percentageMin) : null,
        percentageMax: data.percentageMax ? parseFloat(data.percentageMax) : null,
        origins: data.origins || null,
        reachRegistrationNumber: data.reachRegistrationNumber || null,
      }

      await onSubmit(request)
    } finally {
      setIsSubmitting(false)
    }
  }

  if (!ingredient) return null

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-xl">
        <DialogHeader>
          <DialogTitle>Edit Ingredient</DialogTitle>
          <DialogDescription>
            Update the details for <strong>{ingredient.inciNameEu}</strong>
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Substance Info (read-only) */}
            <div className={`grid grid-cols-2 gap-4 p-4 rounded-lg ${ingredient.isAllergenSubstance ? 'bg-amber-50 border border-amber-200' : 'bg-slate-50'}`}>
              <div>
                <label className={`text-xs font-medium ${ingredient.isAllergenSubstance ? 'text-amber-700' : 'text-muted-foreground'}`}>INCI Name (EU)</label>
                <p className="text-sm font-medium">{ingredient.inciNameEu}</p>
              </div>
              <div>
                <label className={`text-xs font-medium ${ingredient.isAllergenSubstance ? 'text-amber-700' : 'text-muted-foreground'}`}>INCI Name (US)</label>
                <p className="text-sm font-medium">{ingredient.inciNameUs}</p>
              </div>
              {ingredient.isAllergenSubstance && (
                <div className="col-span-2">
                  <Badge variant="outline" className="bg-amber-100 text-amber-700 border-amber-300">
                    <AlertTriangle className="h-3 w-3 mr-1" />
                    Allergen Substance (included in 100% total)
                  </Badge>
                </div>
              )}
            </div>

            {/* Identifier Selection */}
            <FormField
              control={form.control}
              name="selectedIdentifierId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Identifier (CAS / EINECS){ingredient.identifiers.length > 0 ? " *" : ""}</FormLabel>
                  <Select
                    onValueChange={field.onChange}
                    value={field.value}
                    disabled={ingredient.identifiers.length === 0}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue
                          placeholder={
                            ingredient.identifiers.length === 0
                              ? "-/-"
                              : "Select identifier"
                          }
                        />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {ingredient.identifiers.map((identifier) => (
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

            {/* Exclude from Main Ingredients (for allergen substances) */}
            {ingredient.isAllergenSubstance && onMoveToAllergenTable && (
              <FormField
                control={form.control}
                name="excludeFromMainIngredients"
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
                        Move to Allergen Table
                      </FormLabel>
                      <FormDescription className="text-orange-700">
                        Check this to move this allergen to the separate allergen table (excluded from 100% total)
                      </FormDescription>
                    </div>
                  </FormItem>
                )}
              />
            )}

            {/* Warning if toggling */}
            {form.watch("excludeFromMainIngredients") && ingredient.isAllergenSubstance && (
              <Alert className="bg-amber-50 border-amber-200">
                <AlertCircle className="h-4 w-4 text-amber-600" />
                <AlertDescription className="text-amber-800">
                  This allergen will be moved to the allergen table and will no longer be counted in the 100% total.
                </AlertDescription>
              </Alert>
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
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? (
                  <>
                    <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                    Saving...
                  </>
                ) : (
                  "Save Changes"
                )}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
