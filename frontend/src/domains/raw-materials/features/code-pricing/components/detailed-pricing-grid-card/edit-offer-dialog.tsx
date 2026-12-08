"use client";

import * as React from "react";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from "@/shared/ui/dialog";
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form";
import { Input } from "@/shared/ui/input";
import { Button } from "@/shared/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog";
import { useUnitTypesReference } from "@/domains/raw-materials/hooks/code-pricing/use-unit-types-reference";
import type {
  Offer,
  CreateOfferInput,
} from "@/domains/raw-materials/api/price-brackets";
import type { CurrencyResponse } from "@/domains/raw-materials/api/currencies";
import type { Unit } from "@/domains/raw-materials/api/units";

// ============================================================================
// Schema
// ============================================================================

const schema = z.object({
  currencyCode: z.string().length(3, "Currency code must be 3 characters"),
  priceUnitId: z.string().min(1, "Price unit is required"),
  leadTimeDays: z
    .union([z.number().int().min(0), z.nan()])
    .optional()
    .nullable(),
  validFrom: z.string().optional().nullable(),
  validTo: z.string().optional().nullable(),
});

type FormValues = z.infer<typeof schema>;

/**
 * A price is always expressed per unit of weight or volume, so the offer asks the server for
 * exactly these two types rather than fetching every type and filtering here. Same rule, and same
 * constant name, as `site-codes-card`'s Standard Price unit — keep the two in step.
 *
 * Matched on the unit type's `code`, never on its `name`: `unit_type` is admin-managed
 * reference data, so a type can be renamed at any time while its code stays stable.
 */
const PRICE_UNIT_TYPE_CODES: readonly string[] = ["WEIGHT", "VOLUME"];

/**
 * Normalises a numeric form value for the API: an emptied `type="number"` input produces NaN,
 * which must be sent as `null`. Zero is preserved — a same-day lead time is legitimate.
 */
function cleanNumber(value: number | null | undefined): number | null {
  if (value === null || value === undefined || Number.isNaN(value)) return null;
  return value;
}

// ============================================================================
// Component
// ============================================================================

interface EditOfferDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  offer: Offer | null;
  currencies: CurrencyResponse[];
  units: Unit[];
  /** How many packagings hang off this offer — they inherit its price unit. */
  packagingCount: number;
  onSubmit: (input: CreateOfferInput) => Promise<void>;
}

export function EditOfferDialog({
  open,
  onOpenChange,
  offer,
  currencies,
  units,
  packagingCount,
  onSubmit,
}: EditOfferDialogProps) {
  const [saving, setSaving] = React.useState(false);
  /** Form values held back pending cascade confirmation; `null` when no prompt is open. */
  const [pendingValues, setPendingValues] = React.useState<FormValues | null>(
    null,
  );
  // Server-filtered: only weight and volume come back, so there is nothing to narrow here.
  const { unitTypes: priceUnitTypes, loading: loadingUnitTypes } =
    useUnitTypesReference(PRICE_UNIT_TYPE_CODES);

  /**
   * Unit-type choice only narrows the unit list client-side — it is never submitted, and the
   * offer stores `priceUnitId` alone. Mirrors `add-edit-specification-dialog`.
   */
  const [unitTypeFilter, setUnitTypeFilter] = React.useState<string>("");

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      currencyCode: offer?.currencyCode ?? "",
      priceUnitId: offer?.priceUnitId ?? "",
      leadTimeDays: offer?.leadTimeDays ?? undefined,
      validFrom: offer?.validFrom ?? "",
      validTo: offer?.validTo ?? "",
    },
  });

  // The unit list is narrowed by the same rule, not just by the chosen type: with no type
  // selected it must still exclude units the type dropdown would never let you reach.
  // Declared above the reset effect, which reads `priceUnits`.
  const priceUnits = React.useMemo(() => {
    const allowedTypeIds = new Set(priceUnitTypes.map((ut) => ut.id));
    return units.filter((u) => allowedTypeIds.has(u.unitTypeId));
  }, [units, priceUnitTypes]);

  React.useEffect(() => {
    if (open) {
      form.reset({
        currencyCode: offer?.currencyCode ?? "",
        priceUnitId: offer?.priceUnitId ?? "",
        leadTimeDays: offer?.leadTimeDays ?? undefined,
        validFrom: offer?.validFrom ?? "",
        validTo: offer?.validTo ?? "",
      });
      // Back-derive the type filter from the saved unit so reopening shows it pre-selected.
      // Only if that type is one the dropdown actually offers: an offer saved before this
      // restriction could sit on some other type, and pre-selecting it would blank the trigger
      // and empty the unit list. Leaving the filter clear shows every price unit instead.
      const initialUnit = priceUnits.find((u) => u.id === offer?.priceUnitId);
      setUnitTypeFilter(initialUnit?.unitTypeId ?? "");
      setPendingValues(null);
    }
  }, [open, offer, priceUnits, form]);

  // An empty filter shows every price unit, so choosing a type stays optional.
  const filteredUnits = React.useMemo(
    () =>
      unitTypeFilter
        ? priceUnits.filter((u) => u.unitTypeId === unitTypeFilter)
        : priceUnits,
    [priceUnits, unitTypeFilter],
  );

  // Unit codes for the cascade prompt. Fall back to the offer's own resolved code, which the
  // response carries even when the unit is missing from the reference list.
  const previousUnitCode =
    units.find((u) => u.id === offer?.priceUnitId)?.code ??
    offer?.priceUnitCode ??
    null;
  const pendingUnitCode = pendingValues
    ? (units.find((u) => u.id === pendingValues.priceUnitId)?.code ?? null)
    : null;

  const save = async (values: FormValues) => {
    setSaving(true);
    try {
      await onSubmit({
        currencyCode: values.currencyCode,
        priceUnitId: values.priceUnitId,
        // An emptied number input yields NaN, which must be sent as null — but 0 is a
        // legitimate same-day lead time, so this cannot be a truthiness check.
        leadTimeDays: cleanNumber(values.leadTimeDays),
        validFrom: values.validFrom || null,
        validTo: values.validTo || null,
      });
      onOpenChange(false);
    } finally {
      setSaving(false);
    }
  };

  /**
   * Saving a changed price unit re-labels every packaging (and its brackets) of this offer,
   * server-side, in the same transaction. That rewrites existing rows, so it is confirmed
   * first. The gate is skipped when nothing would be re-labelled: a new offer, an unchanged
   * unit, or an offer with no packagings.
   */
  const handleSubmit = async (values: FormValues) => {
    const unitChanged = !!offer && values.priceUnitId !== offer.priceUnitId;
    if (unitChanged && packagingCount > 0) {
      setPendingValues(values);
      return;
    }
    await save(values);
  };

  return (
    <>
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="max-w-md">
          <DialogHeader>
            <DialogTitle>{offer ? "Edit Offer" : "Create Offer"}</DialogTitle>
          </DialogHeader>

          <Form {...form}>
            <form
              onSubmit={form.handleSubmit(handleSubmit)}
              className="space-y-4"
            >
              {/* Currency */}
              <FormField
                control={form.control}
                name="currencyCode"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Currency</FormLabel>
                    <Select value={field.value} onValueChange={field.onChange}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select currency…" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {currencies.map((c) => (
                          <SelectItem
                            key={c.code}
                            value={c.code}
                            disabled={!c.active}
                          >
                            {c.code}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Unit type is a UI-only filter for the dropdown below; only priceUnitId is saved. */}
              <div className="space-y-1.5">
                <FormLabel>Unit type</FormLabel>
                <Select
                  value={unitTypeFilter}
                  onValueChange={setUnitTypeFilter}
                >
                  <SelectTrigger>
                    <SelectValue
                      placeholder={
                        loadingUnitTypes ? "Loading…" : "Filter by unit type…"
                      }
                    />
                  </SelectTrigger>
                  <SelectContent>
                    {priceUnitTypes.map((ut) => (
                      <SelectItem key={ut.id} value={ut.id}>
                        {ut.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                <p className="text-xs text-slate-500">
                  Narrows the unit list below — not saved on the offer.
                </p>
              </div>

              {/* Price unit */}
              <FormField
                control={form.control}
                name="priceUnitId"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Price unit</FormLabel>
                    <Select value={field.value} onValueChange={field.onChange}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select unit…" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {filteredUnits.map((u) => (
                          <SelectItem
                            key={u.id}
                            value={u.id}
                            disabled={u.active === false}
                          >
                            {u.code}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Lead time */}
              <FormField
                control={form.control}
                name="leadTimeDays"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Lead time (days)</FormLabel>
                    <FormControl>
                      {/* Not spread with {...field}: onChange must emit a number, not a string. */}
                      <Input
                        type="number"
                        step="1"
                        min="0"
                        placeholder="Days"
                        value={field.value ?? ""}
                        onChange={(e) => field.onChange(e.target.valueAsNumber)}
                        onBlur={field.onBlur}
                        name={field.name}
                        ref={field.ref}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              {/* Valid from / to */}
              <div className="grid grid-cols-2 gap-3">
                <FormField
                  control={form.control}
                  name="validFrom"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Valid from</FormLabel>
                      <FormControl>
                        <Input
                          type="date"
                          {...field}
                          value={field.value ?? ""}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="validTo"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Valid to</FormLabel>
                      <FormControl>
                        <Input
                          type="date"
                          {...field}
                          value={field.value ?? ""}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => onOpenChange(false)}
                  disabled={saving}
                >
                  Cancel
                </Button>
                <Button type="submit" disabled={saving}>
                  {saving ? "Saving…" : "Save"}
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </DialogContent>
      </Dialog>

      {/* Cascade confirmation — a sibling of the Dialog, not nested inside it: Radix renders
          each in its own portal, and nesting puts this one under the Dialog's overlay. */}
      <AlertDialog
        open={!!pendingValues}
        onOpenChange={(isOpen) => {
          if (!isOpen) setPendingValues(null);
        }}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Change the price unit?</AlertDialogTitle>
            <AlertDialogDescription>
              {packagingCount === 1
                ? "This offer has 1 packaging, which is measured in the offer's unit."
                : `This offer has ${packagingCount} packagings, which are measured in the offer's unit.`}{" "}
              Saving will switch{" "}
              {packagingCount === 1
                ? "it and its price brackets"
                : "them and their price brackets"}{" "}
              from <strong>{previousUnitCode ?? "the current unit"}</strong> to{" "}
              <strong>{pendingUnitCode ?? "the new unit"}</strong>.
              <br />
              <br />
              Quantities are <strong>not converted</strong> — a pack size of 10{" "}
              {previousUnitCode ?? ""} becomes 10 {pendingUnitCode ?? ""}. Check
              the pack sizes and bracket quantities afterwards.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={saving}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (pendingValues) {
                  const values = pendingValues;
                  setPendingValues(null);
                  void save(values);
                }
              }}
              disabled={saving}
            >
              {saving ? "Saving…" : "Change unit"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  );
}
