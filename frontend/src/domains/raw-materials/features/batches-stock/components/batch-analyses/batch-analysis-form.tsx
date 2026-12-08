"use client"

/**
 * Batch analysis form fields (MP-689). Dumb component — fully controlled by the RHF form handed
 * in by `useBatchAnalysisForm`. The wrapper is a `<div>`, not a `<form>`: submission is triggered
 * from the dialog footer.
 *
 * A full-width table, one row per parameter. A half-column inline grid was explicitly rejected —
 * it is unreadable at 6–20 parameters.
 */

import { Plus, Trash2 } from "lucide-react"

import type { UseBatchAnalysisFormResult } from "@/domains/raw-materials/hooks/batches-stock/use-batch-analysis-form"
import { formatSpecification } from "@/domains/raw-materials/lib/batch-analysis-verdict"
import { AnalysisValueFields } from "@/domains/raw-materials/components/analysis-value-fields"
import { AnalysisVerdictBadge, ParameterVerdictLabel } from "./analysis-verdict-badge"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"
import { Button } from "@/shared/ui/button"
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
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { cn } from "@/shared/lib/utils"

interface BatchAnalysisFormProps {
  controller: UseBatchAnalysisFormResult
}

export function BatchAnalysisForm({ controller }: BatchAnalysisFormProps) {
  const {
    form,
    fields,
    rows,
    rowVerdicts,
    liveVerdict,
    versions,
    versionsLoading,
    selectedVersionId,
    selectVersion,
    pendingVersionChange,
    confirmVersionChange,
    cancelVersionChange,
    analysisTypes,
    analysisTypesLoading,
    addableDefinitions,
    addParameter,
    removeParameter,
  } = controller

  const hasVersions = versions.length > 0
  const discardedCount = pendingVersionChange?.parameterNames.length ?? 0

  return (
    <Form {...form}>
      <div className="space-y-5">
        {/* Header — the analysis event itself */}
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <FormField
            control={form.control}
            name="analysisDate"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Date *</FormLabel>
                <FormControl>
                  <Input type="date" {...field} />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />

          <FormField
            control={form.control}
            name="performedBy"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Performed by *</FormLabel>
                <FormControl>
                  <Input {...field} placeholder="e.g. QC lab — J. Martin" />
                </FormControl>
                <FormMessage />
              </FormItem>
            )}
          />

          <FormField
            control={form.control}
            name="type"
            render={({ field }) => (
              <FormItem>
                <FormLabel>Type *</FormLabel>
                {/* Admin-managed reference data, so the options are served, not hardcoded. */}
                <Select
                  value={field.value}
                  onValueChange={field.onChange}
                  disabled={analysisTypes.length === 0}
                >
                  <FormControl>
                    <SelectTrigger>
                      <SelectValue
                        placeholder={analysisTypesLoading ? "Loading…" : "No type available"}
                      />
                    </SelectTrigger>
                  </FormControl>
                  <SelectContent>
                    {analysisTypes.map((analysisType) => (
                      <SelectItem key={analysisType.id} value={analysisType.code}>
                        {analysisType.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                <FormMessage />
              </FormItem>
            )}
          />

          <div className="space-y-2">
            <FormLabel>Specification version *</FormLabel>
            <Select
              value={selectedVersionId}
              onValueChange={selectVersion}
              disabled={!hasVersions}
            >
              <SelectTrigger>
                <SelectValue
                  placeholder={versionsLoading ? "Loading…" : "No version available"}
                />
              </SelectTrigger>
              <SelectContent>
                {versions
                  .slice()
                  .reverse()
                  .map((version) => (
                    <SelectItem key={version.id} value={version.id}>
                      Version {version.versionNumber} ({version.rows.length} parameters)
                    </SelectItem>
                  ))}
              </SelectContent>
            </Select>
            <p className="text-xs text-slate-500">
              Defaults to the latest. The pinned version is what keeps this analysis&apos;s verdict
              stable when a newer version is created.
            </p>
          </div>
        </div>

        {!hasVersions && !versionsLoading && (
          <Alert className="border-amber-200 bg-amber-50">
            <AlertDescription className="text-sm text-amber-800">
              This raw material has no specification version yet. Create one in the Technical
              Specifications tab before recording an analysis.
            </AlertDescription>
          </Alert>
        )}

        {/* Results — one row per parameter of the pinned version */}
        <div className="overflow-x-auto rounded-md border">
          <Table>
            <TableHeader>
              <TableRow className="bg-slate-50">
                <TableHead className="min-w-[160px] font-semibold">Parameter</TableHead>
                <TableHead className="min-w-[130px] font-semibold">Specification</TableHead>
                <TableHead className="min-w-[180px] font-semibold">Result</TableHead>
                <TableHead className="min-w-[110px] font-semibold">Verdict</TableHead>
                <TableHead className="min-w-[160px] font-semibold">Comment</TableHead>
                <TableHead className="w-[52px]" />
              </TableRow>
            </TableHeader>
            <TableBody>
              {fields.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={6} className="h-20 text-center text-sm text-slate-500">
                    The selected specification version has no parameters. Add one below to record a
                    result anyway.
                  </TableCell>
                </TableRow>
              ) : (
                fields.map((field, index) => {
                  const row = rows[index]
                  if (!row) return null
                  // A manual verdict only means something once a result has been recorded, so the
                  // Pass/Fail toggle stays locked until then (the verdict rules ignore it anyway).
                  const manualVerdictLocked = !row.textValue?.trim()
                  return (
                    <TableRow key={field.id} className="align-top">
                      <TableCell className="font-medium text-slate-900">
                        {row.analysisDefinitionName}
                      </TableCell>
                      <TableCell
                        className={cn(
                          "text-sm",
                          row.specified ? "text-slate-700" : "italic text-slate-400"
                        )}
                      >
                        {formatSpecification(row)}
                      </TableCell>
                      <TableCell>
                        <div className="space-y-2">
                          {/* Values live in the field array, so `setValue` writes straight to
                              the form store — no registered input needed, same as the manual
                              verdict below. `rows` comes from `useWatch`, so the widget re-renders
                              on every keystroke and the verdict beside it updates live. */}
                          <AnalysisValueFields
                            mode="result"
                            resultType={row.resultType}
                            controlledValues={row.specControlledValues}
                            unitCode={row.unitCode}
                            ariaLabel={`Result for ${row.analysisDefinitionName}`}
                            value={{
                              numericValue: row.numericValue,
                              textValue: row.textValue,
                            }}
                            onChange={(next) => {
                              form.setValue(`rows.${index}.numericValue`, next.numericValue, {
                                shouldDirty: true,
                              })
                              form.setValue(`rows.${index}.textValue`, next.textValue, {
                                shouldDirty: true,
                              })
                              // A manual verdict judges the exact text that was in the cell when
                              // it was set. Editing that text invalidates the judgement, so it is
                              // cleared and the user must judge again — otherwise a Pass would be
                              // silently re-stamped onto a different measurement.
                              if (
                                row.resultType === "TEXT_FREE" &&
                                next.textValue !== row.textValue
                              ) {
                                form.setValue(`rows.${index}.manualVerdict`, null, {
                                  shouldDirty: true,
                                })
                              }
                            }}
                          />

                          {/* Free text is the only type whose verdict a human sets. No comparison
                              is ever made against the expected text. The toggle is disabled until
                              a result is entered: a Pass on an empty cell would otherwise freeze
                              the analysis as Conforming on a measurement nobody took. Editing the
                              result text clears the verdict again (see the `onChange` above), so
                              a verdict never outlives the text it judged. */}
                          {row.resultType === "TEXT_FREE" && row.specified && (
                            <div
                              className="flex items-center gap-1"
                              role="group"
                              aria-label={`Verdict for ${row.analysisDefinitionName}`}
                            >
                              <Button
                                type="button"
                                size="sm"
                                variant={row.manualVerdict === "PASS" ? "default" : "outline"}
                                className="h-7 px-2 text-xs"
                                disabled={manualVerdictLocked}
                                onClick={() =>
                                  form.setValue(
                                    `rows.${index}.manualVerdict`,
                                    row.manualVerdict === "PASS" ? null : "PASS",
                                    { shouldDirty: true }
                                  )
                                }
                              >
                                Pass
                              </Button>
                              <Button
                                type="button"
                                size="sm"
                                variant={row.manualVerdict === "FAIL" ? "destructive" : "outline"}
                                className="h-7 px-2 text-xs"
                                disabled={manualVerdictLocked}
                                onClick={() =>
                                  form.setValue(
                                    `rows.${index}.manualVerdict`,
                                    row.manualVerdict === "FAIL" ? null : "FAIL",
                                    { shouldDirty: true }
                                  )
                                }
                              >
                                Fail
                              </Button>
                              {manualVerdictLocked && (
                                <span className="text-xs text-slate-500">
                                  Record a result first
                                </span>
                              )}
                            </div>
                          )}
                        </div>
                      </TableCell>
                      <TableCell>
                        <ParameterVerdictLabel verdict={rowVerdicts[index] ?? null} />
                      </TableCell>
                      <TableCell>
                        <FormField
                          control={form.control}
                          name={`rows.${index}.comment`}
                          render={({ field: commentField }) => (
                            <FormItem className="space-y-0">
                              <FormControl>
                                <Input
                                  className="h-8"
                                  aria-label={`Comment for ${row.analysisDefinitionName}`}
                                  placeholder="Optional"
                                  value={commentField.value ?? ""}
                                  onChange={(e) => commentField.onChange(e.target.value)}
                                />
                              </FormControl>
                            </FormItem>
                          )}
                        />
                      </TableCell>
                      <TableCell className="text-right">
                        {!row.specified && (
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon"
                            className="h-7 w-7 text-red-600 hover:text-red-700"
                            aria-label={`Remove ${row.analysisDefinitionName}`}
                            onClick={() => removeParameter(index)}
                          >
                            <Trash2 className="h-3.5 w-3.5" />
                          </Button>
                        )}
                      </TableCell>
                    </TableRow>
                  )
                })
              )}
            </TableBody>
          </Table>
        </div>

        {/* Footer — add a parameter that is not in the pinned specification version + the live
            verdict */}
        <div className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="flex items-center gap-2">
            <Plus className="h-4 w-4 text-slate-400" />
            <Select
              value=""
              onValueChange={addParameter}
              disabled={addableDefinitions.length === 0}
            >
              <SelectTrigger className="h-8 w-64">
                <SelectValue
                  placeholder={
                    addableDefinitions.length === 0
                      ? "No other analysis available"
                      : "Add parameter…"
                  }
                />
              </SelectTrigger>
              <SelectContent>
                {addableDefinitions.map((definition) => (
                  <SelectItem key={definition.id} value={definition.id}>
                    {definition.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="flex items-center gap-2">
            <span className="text-sm text-slate-600">Analysis verdict</span>
            <AnalysisVerdictBadge verdict={liveVerdict} />
          </div>
        </div>

        {/* Switching the pinned version re-seeds the rows from the new version, which drops the
            results typed for parameters it does not specify. The hook holds the switch back and
            this asks first; declining keeps the current version and every result. */}
        <AlertDialog
          open={pendingVersionChange !== null}
          onOpenChange={(open) => {
            if (!open) cancelVersionChange()
          }}
        >
          <AlertDialogContent>
            <AlertDialogHeader>
              <AlertDialogTitle>
                Switch to version {pendingVersionChange?.versionNumber}?
              </AlertDialogTitle>
              <AlertDialogDescription>
                Version {pendingVersionChange?.versionNumber} does not specify{" "}
                {discardedCount === 1 ? "this parameter" : "these parameters"}, so the{" "}
                {discardedCount === 1 ? "result" : "results"} already recorded for{" "}
                {pendingVersionChange?.parameterNames.join(", ")} will be discarded.
              </AlertDialogDescription>
            </AlertDialogHeader>
            <AlertDialogFooter>
              <AlertDialogCancel>Keep current version</AlertDialogCancel>
              <AlertDialogAction onClick={confirmVersionChange}>
                Switch and discard
              </AlertDialogAction>
            </AlertDialogFooter>
          </AlertDialogContent>
        </AlertDialog>
      </div>
    </Form>
  )
}
