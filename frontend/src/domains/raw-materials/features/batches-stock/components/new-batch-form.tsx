"use client"

import type { UseFormReturn } from "react-hook-form"
import { AlertTriangle } from "lucide-react"

import type { Site } from "@/domains/raw-materials/api/sites"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { NewBatchFormValues } from "@/domains/raw-materials/hooks/batches-stock/use-new-batch-form"
import {
  CREATION_STATUS_IDS,
  getStatus,
} from "@/domains/raw-materials/lib/batches-reference-data"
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
import { Checkbox } from "@/shared/ui/checkbox"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

interface NewBatchFormProps {
  form: UseFormReturn<NewBatchFormValues>
  warning: string | null
  noExpirationDate: boolean
  sites: Site[]
  suppliers: CompaniesResponse[]
  units: Unit[]
}

/**
 * New Batch form fields (§5.2). Dumb component — fully controlled by the RHF `form` passed in.
 * The wrapper is a `<div>` (not `<form>`); submission is triggered from the dialog footer.
 */
export function NewBatchForm({
  form,
  warning,
  noExpirationDate,
  sites,
  suppliers,
  units,
}: NewBatchFormProps) {
  return (
    <Form {...form}>
      <div className="grid gap-4 sm:grid-cols-2">
        <FormField
          control={form.control}
          name="supplierLotNo"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Supplier Lot No. *</FormLabel>
              <FormControl>
                <Input {...field} placeholder="e.g. BR-2026-0481" />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="internalLotNo"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Internal Lot No.</FormLabel>
              <FormControl>
                <Input {...field} placeholder="Defaults to supplier lot no." />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="siteId"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Site *</FormLabel>
              <Select value={field.value} onValueChange={field.onChange}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue placeholder="Select a site" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {sites.map((s) => (
                    <SelectItem key={s.id} value={s.id}>
                      {s.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="supplierId"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Supplier *</FormLabel>
              <Select value={field.value} onValueChange={field.onChange}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue placeholder="Select a supplier" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {suppliers.map((s) => (
                    <SelectItem key={s.id} value={s.id}>
                      {s.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="receiptDate"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Receipt Date *</FormLabel>
              <FormControl>
                <Input type="date" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="status"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Initial Status *</FormLabel>
              <Select value={field.value} onValueChange={field.onChange}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {CREATION_STATUS_IDS.map((id) => (
                    <SelectItem key={id} value={id}>
                      {getStatus(id).label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="qtyInitial"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Initial Quantity</FormLabel>
              <FormControl>
                <Input
                  type="number"
                  step="any"
                  min="0"
                  placeholder="e.g. 50"
                  {...field}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="unitId"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Quantity Unit</FormLabel>
              <Select value={field.value} onValueChange={field.onChange}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue placeholder="Unit" />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {units.map((u) => (
                    <SelectItem key={u.id} value={u.id}>
                      {u.code}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="expirationDate"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Expiration Date {noExpirationDate ? "" : "*"}</FormLabel>
              <FormControl>
                <Input type="date" disabled={noExpirationDate} {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="retestDate"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Retest Date</FormLabel>
              <FormControl>
                <Input type="date" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="noExpirationDate"
          render={({ field }) => (
            <FormItem className="sm:col-span-2">
              <div className="flex items-center gap-2">
                <FormControl>
                  <Checkbox
                    checked={field.value}
                    onCheckedChange={(v) => field.onChange(v === true)}
                  />
                </FormControl>
                <FormLabel className="!mt-0 cursor-pointer font-normal">
                  No expiration date
                </FormLabel>
              </div>
              <FormMessage />
            </FormItem>
          )}
        />

        <FormField
          control={form.control}
          name="notes"
          render={({ field }) => (
            <FormItem className="sm:col-span-2">
              <FormLabel>Notes</FormLabel>
              <FormControl>
                <Textarea
                  rows={3}
                  maxLength={2000}
                  placeholder="e.g. Received with CoA, visual inspection OK"
                  {...field}
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
      </div>

      {warning && (
        <div className="mt-3 flex items-center gap-2 rounded-md border border-orange-200 bg-orange-50 px-3 py-2 text-sm text-orange-700">
          <AlertTriangle className="h-4 w-4 flex-shrink-0" />
          {warning}
        </div>
      )}
    </Form>
  )
}
