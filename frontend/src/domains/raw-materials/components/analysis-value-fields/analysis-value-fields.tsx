"use client"

/**
 * AnalysisValueFields — the one place that decides which input widget an analysis result type
 * gets (MP-689).
 *
 * Two screens need that decision and they need different halves of it:
 *
 * - `mode="specification"` — the Technical Specifications tab defines the **expected** value: an
 *   exact value or a min/max range, a free-text value, or a controlled vocabulary plus the value
 *   chosen from it. These branches were moved here verbatim from
 *   `add-edit-specification-dialog.tsx`; that screen's behaviour is unchanged.
 * - `mode="result"` — the batch analysis dialog captures what the lab **measured**: a single
 *   number, a free-text string, or one value picked from the row's pinned vocabulary — falling
 *   back to free text when that row has no vocabulary. Compact, label-less, sized to live in a
 *   table cell.
 *
 * `PASS_FAIL` is deliberately not a case: the backend enum lost it in 4.3 (MP-594) and migration
 * V025 remapped those parameters to `TEXT_FREE`, which is exactly the type whose verdict the user
 * sets by hand.
 */

import * as React from "react"
import type { UseFormReturn } from "react-hook-form"

import type { AnalysisResultType } from "@/domains/raw-materials/types/batch-analyses"
import {
  CONTROLLED_VOCABULARY_REQUIRED_MESSAGE,
  isControlledVocabularyMissing,
  type SpecificationRowFormValues,
} from "@/domains/raw-materials/lib/specification-row-schema"
import { Badge } from "@/shared/ui/badge"
import {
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
import { TagInput } from "@/shared/ui/tag-input"

/** The measured value of a single parameter. Exactly one of the two is ever populated. */
export interface AnalysisResultValue {
  numericValue: number | null
  textValue: string | null
}

interface SpecificationModeProps {
  mode: "specification"
  resultType: AnalysisResultType
  form: UseFormReturn<SpecificationRowFormValues>
  /** Vocabulary chips already saved on the row — locked, add-only (MP-650 Change 1). */
  existingControlledValues: string[]
}

interface ResultModeProps {
  mode: "result"
  resultType: AnalysisResultType
  /** The vocabulary pinned from the specification row (TEXT_CONTROLLED only). */
  controlledValues: string[]
  value: AnalysisResultValue
  onChange: (next: AnalysisResultValue) => void
  unitCode?: string | null
  disabled?: boolean
  /** Required — the widget carries no visible label inside a table cell. */
  ariaLabel: string
}

export type AnalysisValueFieldsProps = SpecificationModeProps | ResultModeProps

export function AnalysisValueFields(props: AnalysisValueFieldsProps) {
  switch (props.resultType) {
    case "NUMERIC":
      return props.mode === "specification" ? (
        <SpecificationNumericFields form={props.form} />
      ) : (
        <ResultNumericInput {...props} />
      )
    case "TEXT_FREE":
      return props.mode === "specification" ? (
        <SpecificationTextFreeField form={props.form} />
      ) : (
        <ResultTextInput {...props} />
      )
    case "TEXT_CONTROLLED":
      return props.mode === "specification" ? (
        <SpecificationTextControlledFields
          form={props.form}
          existingControlledValues={props.existingControlledValues}
        />
      ) : (
        <ResultControlledSelect {...props} />
      )
  }
}

// ===========================================================================
// Specification mode — the expected value (moved verbatim from the spec dialog)
// ===========================================================================

interface SpecificationFieldsProps {
  form: UseFormReturn<SpecificationRowFormValues>
}

/** NUMERIC: exact value OR min/max range — mutually exclusive. */
function SpecificationNumericFields({ form }: SpecificationFieldsProps) {
  const numericValue = form.watch("numericValue")
  const minValue = form.watch("minValue")
  const maxValue = form.watch("maxValue")

  const hasExact = numericValue !== null && numericValue !== undefined
  const hasRange =
    (minValue !== null && minValue !== undefined) || (maxValue !== null && maxValue !== undefined)

  return (
    <div className="space-y-4">
      <FormField
        control={form.control}
        name="numericValue"
        render={({ field }) => (
          <FormItem>
            <FormLabel className={hasRange ? "text-slate-400" : ""}>
              Exact Value{" "}
              <span className="text-xs font-normal text-slate-500">
                (mutually exclusive with range)
              </span>
            </FormLabel>
            <FormControl>
              <Input
                type="number"
                step="0.000001"
                disabled={hasRange}
                placeholder={hasRange ? "Not applicable when range is set" : "e.g., 5.5"}
                value={field.value ?? ""}
                onChange={(e) => {
                  const val = e.target.value
                  field.onChange(val === "" ? null : parseFloat(val))
                }}
              />
            </FormControl>
            <FormMessage />
          </FormItem>
        )}
      />
      <div className="grid grid-cols-2 gap-4">
        <FormField
          control={form.control}
          name="minValue"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={hasExact ? "text-slate-400" : ""}>Min</FormLabel>
              <FormControl>
                <Input
                  type="number"
                  step="0.000001"
                  disabled={hasExact}
                  placeholder={hasExact ? "Not applicable" : "e.g., 4.5"}
                  value={field.value ?? ""}
                  onChange={(e) => {
                    const val = e.target.value
                    field.onChange(val === "" ? null : parseFloat(val))
                  }}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <FormField
          control={form.control}
          name="maxValue"
          render={({ field }) => (
            <FormItem>
              <FormLabel className={hasExact ? "text-slate-400" : ""}>Max</FormLabel>
              <FormControl>
                <Input
                  type="number"
                  step="0.000001"
                  disabled={hasExact}
                  placeholder={hasExact ? "Not applicable" : "e.g., 6.5"}
                  value={field.value ?? ""}
                  onChange={(e) => {
                    const val = e.target.value
                    field.onChange(val === "" ? null : parseFloat(val))
                  }}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
      </div>
    </div>
  )
}

/** TEXT_FREE: plain text input. */
function SpecificationTextFreeField({ form }: SpecificationFieldsProps) {
  return (
    <FormField
      control={form.control}
      name="textValue"
      render={({ field }) => (
        <FormItem>
          <FormLabel>Value</FormLabel>
          <FormControl>
            <Input
              {...field}
              value={field.value ?? ""}
              placeholder="e.g., Clear liquid, Characteristic odor, pH 5.5"
            />
          </FormControl>
          <FormMessage />
        </FormItem>
      )}
    />
  )
}

interface SpecificationTextControlledFieldsProps extends SpecificationFieldsProps {
  existingControlledValues: string[]
}

/**
 * TEXT_CONTROLLED: this row's own vocabulary (MP-650 Change 1) — add-only chips; existing (saved)
 * chips are locked, at least one is required overall.
 */
function SpecificationTextControlledFields({
  form,
  existingControlledValues,
}: SpecificationTextControlledFieldsProps) {
  const newControlledValues = form.watch("newControlledValues") ?? []
  const totalControlledValues = existingControlledValues.length + newControlledValues.length

  return (
    <div className="space-y-4">
      {existingControlledValues.length > 0 && (
        <div className="space-y-1.5">
          <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
            Existing values (locked)
          </p>
          <div className="flex flex-wrap gap-1.5">
            {existingControlledValues.map((val) => (
              <Badge key={val} variant="secondary" className="font-mono text-xs">
                {val}
              </Badge>
            ))}
          </div>
        </div>
      )}

      <FormField
        control={form.control}
        name="newControlledValues"
        render={({ field }) => (
          <FormItem>
            <FormLabel>Add New Values</FormLabel>
            <FormControl>
              <TagInput
                value={field.value ?? []}
                onChange={field.onChange}
                placeholder="Type a value and press Enter to add…"
              />
            </FormControl>
            {/* Same rule the dialog disables Save on — one owner, two renderings. */}
            {isControlledVocabularyMissing("TEXT_CONTROLLED", totalControlledValues) && (
              <p className="text-xs text-destructive">
                {CONTROLLED_VOCABULARY_REQUIRED_MESSAGE}
              </p>
            )}
            <FormMessage />
          </FormItem>
        )}
      />

      <FormField
        control={form.control}
        name="textValue"
        render={({ field }) => (
          <FormItem>
            <FormLabel>Value</FormLabel>
            <Select value={field.value ?? ""} onValueChange={field.onChange}>
              <FormControl>
                <SelectTrigger>
                  <SelectValue placeholder="Select a value…" />
                </SelectTrigger>
              </FormControl>
              <SelectContent>
                {[...existingControlledValues, ...newControlledValues].map((val) => (
                  <SelectItem key={val} value={val}>
                    {val}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            <FormMessage />
          </FormItem>
        )}
      />
    </div>
  )
}

// ===========================================================================
// Result mode — the measured value
// ===========================================================================

function ResultNumericInput({ value, onChange, unitCode, disabled, ariaLabel }: ResultModeProps) {
  return (
    <div className="flex items-center gap-1.5">
      <Input
        type="number"
        // Matches `numeric_value NUMERIC(20,6)`: a value with more decimals would be silently
        // rounded server-side and read back different from what was typed. The specification
        // inputs above use the same step.
        step="0.000001"
        inputMode="decimal"
        className="h-8 w-28"
        aria-label={ariaLabel}
        disabled={disabled}
        placeholder="Value"
        value={value.numericValue ?? ""}
        onChange={(e) => {
          const raw = e.target.value
          const parsed = raw === "" ? null : Number(raw)
          // `Number.isFinite`, not `Number.isNaN`: a number input accepts "1e999", which parses
          // to Infinity rather than NaN. Left through, it would drive a live Fail verdict and
          // then serialise to `null` on the wire — a recorded failure turning into "no result".
          onChange({
            numericValue: parsed !== null && !Number.isFinite(parsed) ? null : parsed,
            textValue: null,
          })
        }}
      />
      {unitCode && <span className="text-xs text-slate-500">{unitCode}</span>}
    </div>
  )
}

function ResultTextInput({ value, onChange, disabled, ariaLabel }: ResultModeProps) {
  return (
    <Input
      className="h-8"
      aria-label={ariaLabel}
      disabled={disabled}
      placeholder="Observed result"
      value={value.textValue ?? ""}
      onChange={(e) => onChange({ numericValue: null, textValue: e.target.value })}
    />
  )
}

function ResultControlledSelect(props: ResultModeProps) {
  const { controlledValues, value, onChange, disabled, ariaLabel } = props

  if (controlledValues.length === 0) {
    // No vocabulary to choose from. This is always the case for a parameter added by hand: the
    // vocabulary belongs to the specification row, and such a parameter has none. Falling back to
    // the free-text input keeps the cell usable — the value is unconstrained either way, and a
    // hand-added parameter is `specified: false`, so its verdict stays "—" and can never move the
    // analysis verdict.
    return <ResultTextInput {...props} />
  }

  return (
    <Select
      value={value.textValue ?? ""}
      onValueChange={(next) => onChange({ numericValue: null, textValue: next })}
      disabled={disabled}
    >
      <SelectTrigger className="h-8" aria-label={ariaLabel}>
        <SelectValue placeholder="Select…" />
      </SelectTrigger>
      <SelectContent>
        {controlledValues.map((val) => (
          <SelectItem key={val} value={val}>
            {val}
          </SelectItem>
        ))}
      </SelectContent>
    </Select>
  )
}
