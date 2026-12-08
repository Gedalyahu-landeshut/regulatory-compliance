"use client"

import * as React from "react"
import { Check, X, Pencil, Sparkles, Trash2, Loader2 } from "lucide-react"

import type { Site, RawMaterialSite } from "@/domains/raw-materials/api/sites"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { CurrencyResponse } from "@/domains/raw-materials/api/currencies"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { SiteCodeRowValues } from "@/domains/raw-materials/models"
import type { RowState } from "@/domains/raw-materials/hooks/code-pricing/use-site-codes-table"
import { useSiteCodeRowForm } from "@/domains/raw-materials/hooks/code-pricing/site-codes-card"
import { useCodeGeneration } from "@/domains/raw-materials/hooks/dashboard"

import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { TableCell, TableRow } from "@/shared/ui/table"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormMessage,
} from "@/shared/ui/form"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// Types
// ============================================================================

interface SiteCodeTableRowProps {
  /** The site this row represents */
  site: Site
  /** Existing association for the site, or null when no code is assigned yet */
  association: RawMaterialSite | null
  /** Editing / saving flags, owned by useSiteCodesTable */
  state: RowState
  /**
   * Units the Price Unit dropdown may OFFER — already narrowed by the card to weight and
   * volume units (MP-656), and empty when the unit reference data could not be loaded.
   */
  units: Unit[]
  /** Available supplier companies for the dropdown */
  supplierCompanies: CompaniesResponse[]
  /** Available currencies for the dropdown */
  currencies: CurrencyResponse[]
  /** Opens the row for editing */
  onStartEdit: (siteId: string) => void
  /** Closes the row without saving */
  onCancelEdit: (siteId: string) => void
  /** Persists the validated row */
  onSave: (siteId: string, values: SiteCodeRowValues) => Promise<void>
  /** Asks the table to open its delete confirmation for this site */
  onRequestDelete: (siteId: string) => void
  /** Formats an audit date for display */
  formatDate: (dateString: string | null | undefined) => string
}

// ============================================================================
// Component
// ============================================================================

/**
 * One row of the Sites & Suppliers table.
 *
 * Each row owns its own react-hook-form instance (via `useSiteCodeRowForm`), so several rows
 * can be edited at once without one row's values leaking into — or being discarded by — another.
 * `<Form>` is react-hook-form's FormProvider, a context provider that emits no DOM element, so
 * wrapping a `<tr>` in it produces valid table markup and no HTML `<form>` is involved.
 */
export function SiteCodeTableRow({
  site,
  association,
  state,
  units,
  supplierCompanies,
  currencies,
  onStartEdit,
  onCancelEdit,
  onSave,
  onRequestDelete,
  formatDate,
}: SiteCodeTableRowProps) {
  const { form, startEdit, cancelEdit, submit, isSubmitting } = useSiteCodeRowForm({
    siteId: site.id,
    association,
    onStartEdit,
    onCancelEdit,
    onSave,
  })

  const hasCode = !!association?.rawmaterialCode
  const isBusy = state.isSaving || isSubmitting

  /**
   * Suggests a code into the RM Code field and persists NOTHING (MP-708): `generateCodePreview`
   * reserves no code and creates no association, so the row's own Save is still what records it
   * — together with the supplier, price, currency and unit typed in the same pass — and Cancel
   * discards it with the rest.
   */
  const { isGenerating, generateCode } = useCodeGeneration()

  const handleGenerateCode = async () => {
    try {
      const generatedCode = await generateCode()
      form.setValue("code", generatedCode, { shouldValidate: true, shouldDirty: true })
    } catch {
      // useCodeGeneration has already surfaced the failure via toast.
    }
  }

  /**
   * The stored unit's code, taken from the row itself: `RawmaterialSiteResponse` resolves
   * `unitCode`/`unitName` server-side off the `unit` association, the same way it resolves
   * `siteCode`/`supplierCompanyName` (and the same way `BatchResponse` does).
   *
   * Deliberately NOT an id→code lookup in `units`, nor in the full unit reference list: both
   * can only name a unit the units endpoint happened to return, whereas the served code names
   * whatever the row actually points at — including a unit that is inactive, retired, or of a
   * type the dropdown never offers. `unitId`, `unitCode` and `unitName` are null together, so
   * `null` here means the row genuinely has no unit.
   */
  const storedUnitId = association?.unitId ?? ""
  const storedUnitCode = association?.unitCode ?? null
  const storedUnitIsOffered = units.some((unit) => unit.id === storedUnitId)

  return (
    <Form {...form}>
      <TableRow
        className={cn(state.isEditing && "bg-slate-50", state.isSaving && "opacity-70")}
      >
        {/* Site Name */}
        <TableCell className="font-medium">{site.name}</TableCell>

        {/* Raw Material Code */}
        <TableCell>
          {state.isEditing ? (
            <FormField
              control={form.control}
              name="code"
              render={({ field }) => (
                <FormItem>
                  {/* `FormControl` stays wrapped around the Input alone, not around this
                      layout div: it is what puts the field's id and its `aria-invalid` /
                      `aria-describedby` on the control itself, so wrapping the div instead
                      would move the `FormMessage` association off the input. */}
                  <div className="flex w-full max-w-[180px] items-center gap-1">
                    <FormControl>
                      <Input
                        {...field}
                        onKeyDown={(e) => {
                          if (e.key === "Enter") {
                            e.preventDefault()
                            submit()
                          } else if (e.key === "Escape") {
                            e.preventDefault()
                            cancelEdit()
                          }
                        }}
                        placeholder="Enter code..."
                        className="h-8 min-w-0 flex-1"
                        disabled={isBusy}
                        autoFocus
                      />
                    </FormControl>
                    {/* Disabled — not hidden — once the field carries a code, so the
                        affordance stays where the user found it and clearing the field
                        offers it again (PO decision, 2026-09-25). */}
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon"
                      className="h-8 w-8 shrink-0"
                      onClick={handleGenerateCode}
                      disabled={isBusy || isGenerating || field.value.trim() !== ""}
                      title="Generate sample code"
                    >
                      {isGenerating ? (
                        <Loader2 className="h-4 w-4 animate-spin" />
                      ) : (
                        <Sparkles className="h-4 w-4" />
                      )}
                      <span className="sr-only">Generate sample code</span>
                    </Button>
                  </div>
                  <FormMessage className="text-xs" />
                </FormItem>
              )}
            />
          ) : (
            <span className={cn("text-sm", !hasCode && "text-slate-400 italic")}>
              {association?.rawmaterialCode || "Not assigned"}
            </span>
          )}
        </TableCell>

        {/* Supplier */}
        <TableCell>
          {state.isEditing ? (
            <FormField
              control={form.control}
              name="supplierCompanyId"
              render={({ field }) => (
                <FormItem>
                  <Select
                    value={field.value}
                    onValueChange={field.onChange}
                    disabled={isBusy}
                  >
                    <FormControl>
                      <SelectTrigger className="h-8 w-full max-w-[160px]">
                        <SelectValue placeholder="Supplier" />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {supplierCompanies.map((supplier) => (
                        <SelectItem key={supplier.id} value={supplier.id}>
                          {supplier.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  {/* No <FormMessage/>: siteCodeRowSchema raises no issue on this path, so a
                      message element here could never render. */}
                </FormItem>
              )}
            />
          ) : (
            <span
              className={cn("text-sm", !association?.supplierCompanyName && "text-slate-400 italic")}
            >
              {association?.supplierCompanyName || "-"}
            </span>
          )}
        </TableCell>

        {/* Standard Price */}
        <TableCell>
          {state.isEditing ? (
            <FormField
              control={form.control}
              name="pricePerUnit"
              render={({ field }) => (
                <FormItem>
                  <FormControl>
                    {/* Deliberately type="text" + inputMode="decimal", not type="number":
                        a number input sanitises anything it cannot parse to "", which turns a
                        pasted comma decimal ("1,5") into a silently priceless row and makes the
                        schema's "Enter a valid number" check unreachable. */}
                    <Input
                      {...field}
                      type="text"
                      inputMode="decimal"
                      placeholder="0.00"
                      className="h-8 w-full max-w-[90px]"
                      disabled={isBusy}
                    />
                  </FormControl>
                  <FormMessage className="text-xs" />
                </FormItem>
              )}
            />
          ) : (
            <span className="text-sm">
              {association?.pricePerUnit != null
                ? Number(association.pricePerUnit).toFixed(2)
                : "-"}
            </span>
          )}
        </TableCell>

        {/* Currency */}
        <TableCell>
          {state.isEditing ? (
            <FormField
              control={form.control}
              name="currencyCode"
              render={({ field }) => (
                <FormItem>
                  <Select
                    value={field.value}
                    onValueChange={field.onChange}
                    disabled={isBusy}
                  >
                    <FormControl>
                      {/* 80px, not 70: a SelectTrigger spends ~50px of its width on border,
                          padding and the chevron, so 70px left 20px for the value and clipped
                          even a plain 3-letter ISO 4217 code ("EUR" rendered as "EUI" —
                          measured, 25px of text in a 20px box). `max-w` only caps: the trigger
                          is `w-full`, so it still shrinks with the column. */}
                      <SelectTrigger className="h-8 w-full max-w-[80px]">
                        <SelectValue placeholder="EUR" />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {currencies.map((currency) => (
                        <SelectItem
                          key={currency.code}
                          value={currency.code}
                          disabled={currency.active === false}
                        >
                          {currency.code}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage className="text-xs" />
                </FormItem>
              )}
            />
          ) : (
            <span className="text-sm">{association?.currencyCode || "-"}</span>
          )}
        </TableCell>

        {/* Price Unit */}
        <TableCell>
          {state.isEditing ? (
            <FormField
              control={form.control}
              name="unitId"
              render={({ field }) => (
                <FormItem>
                  <Select
                    value={field.value}
                    onValueChange={field.onChange}
                    disabled={isBusy}
                  >
                    <FormControl>
                      {/* Wider than the Currency trigger because a unit code is not a fixed
                          3 characters: at 70px only 20px was left for the value and `g/cm3`
                          (40px of text) rendered as `g/c`. 100px leaves ~50px, enough for the
                          5–6 character codes real unit data carries — including a stored unit
                          the dropdown no longer offers, which this cell exists to keep
                          visible. Still `w-full`, so a narrow column shrinks it rather than
                          overflowing. */}
                      <SelectTrigger className="h-8 w-full max-w-[100px]">
                        <SelectValue placeholder="Unit" />
                      </SelectTrigger>
                    </FormControl>
                    <SelectContent>
                      {/* The stored unit, when the dropdown does not offer it: without an
                          item to match, Radix shows the placeholder and the row reads as
                          having no unit. Disabled, so it can be seen and replaced but not
                          re-picked once dropped; rendered only while it is still the
                          selected value. Labelled from the served `unitCode`, which names
                          the unit even when the units endpoint never returned it.
                          "Current unit" is a guard, not a normal path: the response
                          contract makes `unitId` and `unitCode` null together, so it can
                          only show if a server sends one without the other. */}
                      {storedUnitId !== "" &&
                        !storedUnitIsOffered &&
                        field.value === storedUnitId && (
                          <SelectItem value={storedUnitId} disabled>
                            {storedUnitCode ?? "Current unit"}
                          </SelectItem>
                        )}
                      {units.map((unit) => (
                        <SelectItem
                          key={unit.id}
                          value={unit.id}
                          disabled={unit.active === false}
                        >
                          {unit.code}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <FormMessage className="text-xs" />
                </FormItem>
              )}
            />
          ) : (
            <span className="text-sm">{storedUnitCode ?? "-"}</span>
          )}
        </TableCell>

        {/* Updated Date */}
        <TableCell className="text-sm text-slate-600">
          {formatDate(association?.modifiedDate)}
        </TableCell>

        {/* Actions */}
        <TableCell className="text-right">
          <div className="flex items-center justify-end gap-1">
            {state.isEditing ? (
              <>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8 text-green-600 hover:text-green-700 hover:bg-green-50"
                  onClick={() => submit()}
                  disabled={isBusy}
                >
                  <Check className="h-4 w-4" />
                  <span className="sr-only">Save</span>
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8 text-slate-500 hover:text-slate-700"
                  onClick={() => cancelEdit()}
                  disabled={isBusy}
                >
                  <X className="h-4 w-4" />
                  <span className="sr-only">Cancel</span>
                </Button>
              </>
            ) : (
              <>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8"
                  onClick={() => startEdit()}
                >
                  <Pencil className="h-4 w-4" />
                  <span className="sr-only">{hasCode ? "Edit" : "Add"} code</span>
                </Button>
                {hasCode && (
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8 text-red-500 hover:text-red-700 hover:bg-red-50"
                    onClick={() => onRequestDelete(site.id)}
                  >
                    <Trash2 className="h-4 w-4" />
                    <span className="sr-only">Delete code</span>
                  </Button>
                )}
              </>
            )}
          </div>
        </TableCell>
      </TableRow>
    </Form>
  )
}
