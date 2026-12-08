"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"

import type {
  SpecRowResponse,
  CreateSpecRowRequest,
} from "@/domains/raw-materials/api/specification-versions"
import type { AnalysisResultType } from "@/domains/raw-materials/types/batch-analyses"
import {
  isControlledVocabularyMissing,
  specificationRowSchema,
  type SpecificationRowFormValues,
} from "@/domains/raw-materials/lib/specification-row-schema"
import { AnalysisValueFields } from "@/domains/raw-materials/components/analysis-value-fields"
import { Button } from "@/shared/ui/button"
import {
  Dialog,
  DialogContent,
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
import { Textarea } from "@/shared/ui/textarea"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Separator } from "@/shared/ui/separator"
import {
  getAllAnalysisDefinitions,
  type AnalysisDefinitionResponse,
} from "@/domains/raw-materials/api/analysis-definitions"
import { useUnitsReference } from "@/domains/raw-materials/hooks/code-pricing/use-units-reference"
import { useUnitTypesReference } from "@/domains/raw-materials/hooks/code-pricing/use-unit-types-reference"

// ============================================================================
// Validation Schema
// ============================================================================
//
// The schema and its inferred type live in `lib/specification-row-schema.ts` so the shared
// `AnalysisValueFields` component can type its `form` prop exactly (MP-689). Unchanged otherwise.

// ============================================================================
// Props
// ============================================================================

interface AddEditSpecificationDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  initialValues?: Partial<SpecRowResponse>
  onSubmit: (data: CreateSpecRowRequest) => void
  /** All rows already in the current specification version — used to keep the analysis
   * picker from offering an analysis that's already used by another row (backend rejects
   * this with a 409 on submit; we filter proactively instead). */
  existingRowsInVersion?: SpecRowResponse[]
}

// ============================================================================
// Component
// ============================================================================

export function AddEditSpecificationDialog({
  open,
  onOpenChange,
  initialValues,
  onSubmit,
  existingRowsInVersion = [],
}: AddEditSpecificationDialogProps) {
  const isEdit = !!initialValues?.analysisDefinitionId

  // Analysis definitions already used by another row in this version — the backend rejects
  // (409) adding a row whose analysis is already used elsewhere in the same version. Excludes
  // the row currently being edited (though the analysis field is locked in edit mode anyway,
  // see isEdit disabled state below, so this only ever filters the "add new row" flow).
  const usedElsewhereAnalysisIds = React.useMemo(() => {
    const ids = new Set(existingRowsInVersion.map((r) => r.analysisDefinitionId))
    if (initialValues?.analysisDefinitionId) {
      ids.delete(initialValues.analysisDefinitionId)
    }
    return ids
  }, [existingRowsInVersion, initialValues?.analysisDefinitionId])

  const [analysisDefinitions, setAnalysisDefinitions] = React.useState<AnalysisDefinitionResponse[]>([])
  const [loadingDefinitions, setLoadingDefinitions] = React.useState(false)

  // Existing vocabulary chips carried over from initialValues — read-only, add-only rule
  // (MP-650 Change 1): once saved, a chip can never be edited or deleted from this dialog.
  const existingControlledValues = initialValues?.controlledValues ?? []

  const { units, loading: loadingUnits } = useUnitsReference()
  const { unitTypes, loading: loadingUnitTypes } = useUnitTypesReference()
  // UI-only filter — narrows the unit dropdown client-side, never submitted/persisted.
  const [unitTypeFilter, setUnitTypeFilter] = React.useState<string>("")

  React.useEffect(() => {
    setLoadingDefinitions(true)
    getAllAnalysisDefinitions()
      .then(setAnalysisDefinitions)
      .catch(() => setAnalysisDefinitions([])
      )
      .finally(() => setLoadingDefinitions(false))
  }, [])

  const form = useForm<SpecificationRowFormValues>({
    resolver: zodResolver(specificationRowSchema),
    defaultValues: {
      analysisDefinitionId: "",
      textValue: null,
      numericValue: null,
      minValue: null,
      maxValue: null,
      referenceMethod: "",
      method: "",
      comment: "",
      unitId: null,
      newControlledValues: [],
    },
  })

  React.useEffect(() => {
    if (open) {
      form.reset({
        analysisDefinitionId: initialValues?.analysisDefinitionId ?? "",
        textValue: initialValues?.textValue ?? null,
        numericValue: initialValues?.numericValue ?? null,
        minValue: initialValues?.minValue ?? null,
        maxValue: initialValues?.maxValue ?? null,
        referenceMethod: initialValues?.referenceMethod ?? "",
        method: initialValues?.method ?? "",
        comment: initialValues?.comment ?? "",
        unitId: initialValues?.unitId ?? null,
        newControlledValues: [],
      })
      // Re-derive the unit-type filter's initial state from the saved unit's own type when
      // reopening the row for edit (no separate column persists what was filtered by).
      const initialUnit = units.find((u) => u.id === initialValues?.unitId)
      setUnitTypeFilter(initialUnit?.unitTypeId ?? "")
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [open, initialValues, form])

  const handleSubmit = (data: SpecificationRowFormValues) => {
    onSubmit({
      analysisDefinitionId: data.analysisDefinitionId,
      textValue: data.textValue?.trim() || null,
      numericValue: data.numericValue ?? null,
      minValue: data.minValue ?? null,
      maxValue: data.maxValue ?? null,
      referenceMethod: data.referenceMethod?.trim() || null,
      method: data.method?.trim() || null,
      comment: data.comment?.trim() || null,
      unitId: data.unitId ?? null,
      // Merge existing (locked) + newly added chips — the row's full vocabulary going forward.
      controlledValues: [...existingControlledValues, ...(data.newControlledValues ?? [])],
    })
  }

  // Derive the selected definition to show type-specific fields. The exact-value / min-max
  // mutual exclusion now lives inside AnalysisValueFields, which watches the same form.
  const selectedId = form.watch("analysisDefinitionId")

  const selectedDefinition = analysisDefinitions.find((d) => d.id === selectedId) ?? null
  const resultType: AnalysisResultType | null = selectedDefinition?.resultType ?? null

  // Unit-type choice only narrows this list client-side — it is never submitted.
  const filteredUnits = React.useMemo(
    () => (unitTypeFilter ? units.filter((u) => u.unitTypeId === unitTypeFilter) : units),
    [units, unitTypeFilter]
  )

  const newControlledValues = form.watch("newControlledValues") ?? []
  const totalControlledValues = existingControlledValues.length + newControlledValues.length
  const selectedUnitId = form.watch("unitId")

  const controlledVocabularyMissing = isControlledVocabularyMissing(
    resultType,
    totalControlledValues
  )
  const isRequiredUnitMissing = !!selectedDefinition?.hasUnit && !selectedUnitId

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle>
            {isEdit ? "Edit Specification Row" : "Add Specification Row"}
          </DialogTitle>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleSubmit)} className="space-y-5">

            {/* Step 1 — Analysis selection */}
            <FormField
              control={form.control}
              name="analysisDefinitionId"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>
                    Analysis <span className="text-destructive">*</span>
                  </FormLabel>
                  <Select
                    value={field.value}
                    onValueChange={(val) => {
                      field.onChange(val)
                      // Clear value fields when switching analysis
                      form.setValue("textValue", null)
                      form.setValue("numericValue", null)
                      form.setValue("minValue", null)
                      form.setValue("maxValue", null)
                    }}
                    disabled={isEdit || loadingDefinitions}
                  >
                    <FormControl>
                      <SelectTrigger>
                        <SelectValue
                          placeholder={
                            loadingDefinitions ? "Loading…" : "Select an analysis parameter…"
                          }
                        />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {analysisDefinitions.length === 0 && !loadingDefinitions ? (
                        <div className="px-2 py-1.5 text-sm text-slate-500">
                          No analyses available.
                        </div>
                      ) : (
                        analysisDefinitions.map((def) => {
                          const isUsedElsewhere = usedElsewhereAnalysisIds.has(def.id)
                          return (
                            <SelectItem
                              key={def.id}
                              value={def.id}
                              disabled={def.active === false || isUsedElsewhere}
                            >
                              {def.name}
                              {isUsedElsewhere && " (already used in this version)"}
                            </SelectItem>
                          )
                        })
                      )}
                    </SelectContent>
                  </Select>
                  {isEdit ? (
                    <p className="text-xs text-slate-500 mt-1">
                      Analysis cannot be changed after creation.
                    </p>
                  ) : (
                    !loadingDefinitions &&
                    usedElsewhereAnalysisIds.size > 0 &&
                    (usedElsewhereAnalysisIds.size >=
                    analysisDefinitions.filter((d) => d.active !== false).length ? (
                      <p className="text-xs text-amber-600 mt-1">
                        Every active analysis is already used in this version — create a new
                        version to reuse one, or add an analysis definition first.
                      </p>
                    ) : (
                      <p className="text-xs text-slate-500 mt-1">
                        Analyses already used by another row in this version are greyed out.
                      </p>
                    ))
                  )}
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Step 2 — Type-specific value fields (shown once analysis is selected) */}
            {selectedDefinition && resultType && (
              <>
                <Separator />

                {/* Type-specific value fields. All three result-type branches live in the shared
                    `AnalysisValueFields` component (MP-689) so the batch-analysis dialog reuses
                    the same decision instead of restating it. */}
                <AnalysisValueFields
                  mode="specification"
                  resultType={resultType}
                  form={form}
                  existingControlledValues={existingControlledValues}
                />

                {/* Unit — shown only when the selected definition requires one (has_unit).
                    Unit type is a UI-only filter for the second dropdown; only unitId is saved. */}
                {selectedDefinition.hasUnit && (
                  <div className="space-y-4">
                    <div className="space-y-1.5">
                      <FormLabel>Unit Type</FormLabel>
                      <Select value={unitTypeFilter} onValueChange={setUnitTypeFilter}>
                        <SelectTrigger>
                          <SelectValue
                            placeholder={loadingUnitTypes ? "Loading…" : "Filter by unit type…"}
                          />
                        </SelectTrigger>
                        <SelectContent>
                          {unitTypes.map((ut) => (
                            <SelectItem key={ut.id} value={ut.id}>
                              {ut.name}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <p className="text-xs text-slate-500">
                        Narrows the unit list below — not saved on the row.
                      </p>
                    </div>

                    <FormField
                      control={form.control}
                      name="unitId"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel>
                            Unit <span className="text-destructive">*</span>
                          </FormLabel>
                          <Select
                            value={field.value ?? ""}
                            onValueChange={field.onChange}
                          >
                            <FormControl>
                              <SelectTrigger>
                                <SelectValue
                                  placeholder={loadingUnits ? "Loading…" : "Select a unit…"}
                                />
                              </SelectTrigger>
                            </FormControl>
                            <SelectContent>
                              {filteredUnits.map((u) => (
                                <SelectItem key={u.id} value={u.id}>
                                  {u.name} ({u.code})
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                )}

                {/* Step 3 — Common fields */}
                <Separator />

                <FormField
                  control={form.control}
                  name="referenceMethod"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Reference Method</FormLabel>
                      <FormControl>
                        <Input
                          {...field}
                          value={field.value ?? ""}
                          placeholder="e.g., ISO 1234, USP 42, Internal Method A"
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={form.control}
                  name="method"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Method</FormLabel>
                      <FormControl>
                        <Input
                          {...field}
                          value={field.value ?? ""}
                          placeholder="Additional procedural details or internal references"
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={form.control}
                  name="comment"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Comment</FormLabel>
                      <FormControl>
                        <Textarea
                          {...field}
                          value={field.value ?? ""}
                          rows={3}
                          className="resize-none"
                          placeholder="Complementary remarks about the analysis or result interpretation"
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </>
            )}

            <DialogFooter>
              <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                Cancel
              </Button>
              <Button
                type="submit"
                disabled={
                  !selectedDefinition || controlledVocabularyMissing || isRequiredUnitMissing
                }
              >
                {isEdit ? "Save Changes" : "Add Specification"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
