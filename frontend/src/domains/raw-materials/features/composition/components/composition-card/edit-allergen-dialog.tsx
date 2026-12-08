"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { Loader2, AlertCircle } from "lucide-react"

import type {
  AllergenCompositionResponse,
  UpdateAllergenRequest,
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
import { Badge } from "@/shared/ui/badge"
import { Checkbox } from "@/shared/ui/checkbox"
import { Alert, AlertDescription } from "@/shared/ui/alert"

// ============================================================================
// Validation Schema
// ============================================================================

const editAllergenSchema = z.object({
  selectedIdentifierId: z.string().optional(),
  hasIdentifiers: z.boolean(),
  // MP-731 (AC3): optional, the same way the add dialog has it. An allergen with no min, no max and
  // no % used is a saveable entry, so requiring this unconditionally is what the ticket fixes; when
  // a min or a max IS entered, the shared rule below makes it required.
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
  includeInMainIngredients: z.boolean(),
}).superRefine((data, ctx) => {
  if (data.hasIdentifiers && !data.selectedIdentifierId) {
    ctx.addIssue({
      code: z.ZodIssueCode.custom,
      message: "Identifier is required",
      path: ["selectedIdentifierId"],
    })
  }

  // MP-731: % used required as soon as a min or a max is entered, and min <= used <= max.
  // Runs for the include-in-main-ingredients submit too, which the server now validates as well.
  addPercentageRuleIssues(data, ctx)
})

type FormData = z.infer<typeof editAllergenSchema>

// ============================================================================
// Types
// ============================================================================

interface EditAllergenDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  allergen: AllergenCompositionResponse | null
  onSubmit: (data: UpdateAllergenRequest) => Promise<boolean>
}

// ============================================================================
// Component
// ============================================================================

export function EditAllergenDialog({
  open,
  onOpenChange,
  allergen,
  onSubmit,
}: EditAllergenDialogProps) {
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  // Main origins for dropdown
  const { mainOrigins, loading: originsLoading } = useMainOrigins()

  const form = useForm<FormData>({
    resolver: zodResolver(editAllergenSchema),
    defaultValues: {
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

  // Reset form when allergen changes
  React.useEffect(() => {
    if (allergen) {
      form.reset({
        selectedIdentifierId: allergen.selectedIdentifierId ?? "",
        hasIdentifiers: allergen.identifiers.length > 0,
        // MP-731 (AC5): show what is stored, repairing nothing. A row saved before the rule with a
        // min/max and no % used opens with the field empty — `String(null)` used to render it as
        // the string "null" — and the rule asks the user to fix it when they save.
        percentageUsed: allergen.percentageUsed != null ? String(allergen.percentageUsed) : "",
        percentageMin: allergen.percentageMin != null ? String(allergen.percentageMin) : "",
        percentageMax: allergen.percentageMax != null ? String(allergen.percentageMax) : "",
        origins: allergen.origins ?? "",
        reachRegistrationNumber: allergen.reachRegistrationNumber ?? "",
        includeInMainIngredients: allergen.includeInMainIngredients,
      })
    }
  }, [allergen, form])

  // MP-731: the % used is required only once a min or a max is entered, so the label's asterisk
  // follows them rather than being hardcoded.
  const percentageMin = form.watch("percentageMin")
  const percentageMax = form.watch("percentageMax")
  const isPercentageUsedRequired = Boolean(
    percentageMin?.trim() || percentageMax?.trim()
  )

  // Submit handler
  const handleSubmit = async (data: FormData) => {
    setIsSubmitting(true)
    try {
      const request: UpdateAllergenRequest = {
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
        includeInMainIngredients: data.includeInMainIngredients,
      }

      await onSubmit(request)
    } finally {
      setIsSubmitting(false)
    }
  }

  if (!allergen) return null

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-xl">
        <DialogHeader>
          <DialogTitle>Edit Allergen</DialogTitle>
          <DialogDescription>
            Update the details for <strong>{allergen.inciNameEu}</strong>
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-4">
            {/* Substance Info (read-only) */}
            <div className="p-4 bg-orange-50 rounded-lg border border-orange-200">
              <div className="grid grid-cols-2 gap-4 mb-3">
                <div>
                  <label className="text-xs font-medium text-orange-700">INCI Name (EU)</label>
                  <p className="text-sm font-medium">{allergen.inciNameEu}</p>
                </div>
                <div>
                  <label className="text-xs font-medium text-orange-700">INCI Name (US)</label>
                  <p className="text-sm font-medium">{allergen.inciNameUs}</p>
                </div>
              </div>
              <div>
                <label className="text-xs font-medium text-orange-700">Allergen Groups</label>
                <div className="flex flex-wrap gap-1 mt-1">
                  {allergen.allergenGroupNames.map((group, idx) => (
                    <Badge
                      key={idx}
                      variant="outline"
                      className="text-xs bg-orange-100 text-orange-700 border-orange-300"
                    >
                      {group}
                    </Badge>
                  ))}
                </div>
              </div>
            </div>

            {/* Identifier Selection */}
            <FormField
              control={form.control}
              name="selectedIdentifierId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Identifier (CAS / EINECS){allergen.identifiers.length > 0 ? " *" : ""}</FormLabel>
                  <Select
                    onValueChange={field.onChange}
                    value={field.value}
                    disabled={allergen.identifiers.length === 0}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue
                          placeholder={
                            allergen.identifiers.length === 0
                              ? "-/-"
                              : "Select identifier"
                          }
                        />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {allergen.identifiers.map((identifier) => (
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

            {/* Include in Main Ingredients */}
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
                    <FormDescription className="text-orange-700">
                      {field.value
                        ? "This allergen WILL be included in the main ingredients table and counted in the 100% total"
                        : "This allergen will remain in the separate allergen table and NOT be counted in the main 100% total"}
                    </FormDescription>
                  </div>
                </FormItem>
              )}
            />

            {/* Warning if toggling */}
            {form.watch("includeInMainIngredients") !== allergen.includeInMainIngredients && (
              <Alert className="bg-amber-50 border-amber-200">
                <AlertCircle className="h-4 w-4 text-amber-600" />
                <AlertDescription className="text-amber-800">
                  Changing this setting will move the allergen{" "}
                  {form.watch("includeInMainIngredients")
                    ? "to the main ingredients table"
                    : "back to the allergen table"}
                  .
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
