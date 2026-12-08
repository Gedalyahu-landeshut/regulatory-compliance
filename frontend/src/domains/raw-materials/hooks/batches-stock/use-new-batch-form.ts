"use client"

/**
 * useNewBatchForm — form state for the New Batch modal (MP-604, §5).
 *
 * RHF + Zod 4. Cross-field validation (§8.4) uses an object-level `superRefine` that attaches
 * issues to specific fields via `ctx.addIssue({ path })` — in Zod 4 `ctx.path` is not
 * readable, but setting `path` on an added issue is supported and `zodResolver` surfaces it as
 * an inline field error. Retest-after-expiration is a NON-blocking warning (computed via
 * watch), not a zod error.
 */

import { useEffect, useMemo, useState } from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { format } from "date-fns"

import type { BatchView, CreateBatchRequest } from "@/domains/raw-materials/types/batches"
import {
  STATUS_QUARANTINE,
  STATUS_RELEASED,
} from "@/domains/raw-materials/lib/batches-reference-data"

export const newBatchSchema = z
  .object({
    supplierLotNo: z.string().trim().min(1, "Supplier lot number is required."),
    internalLotNo: z.string().optional(),
    siteId: z.string().min(1, "Please select a site."),
    supplierId: z.string().min(1, "Supplier is required for traceability."),
    receiptDate: z.string().min(1, "Receipt date is required."),
    status: z.enum([STATUS_QUARANTINE, STATUS_RELEASED]),
    qtyInitial: z.string().optional(),
    unitId: z.string().optional(),
    noExpirationDate: z.boolean(),
    expirationDate: z.string().optional(),
    retestDate: z.string().optional(),
    notes: z.string().max(2000, "Notes must be 2000 characters or fewer.").optional(),
  })
  .superRefine((data, ctx) => {
    // Expiration required unless "No expiration date" is checked.
    if (!data.noExpirationDate && !data.expirationDate) {
      ctx.addIssue({
        code: "custom",
        path: ["expirationDate"],
        message: 'Please enter an expiration date or check "No expiration date".',
      })
    }
    // Quantity rules — only when a quantity was entered.
    const raw = data.qtyInitial?.trim()
    if (raw) {
      const n = Number(raw)
      if (Number.isNaN(n) || n < 0) {
        ctx.addIssue({
          code: "custom",
          path: ["qtyInitial"],
          message: "Quantity must be a positive value.",
        })
      }
      if (!data.unitId) {
        ctx.addIssue({
          code: "custom",
          path: ["unitId"],
          message: "Please select a unit for the quantity.",
        })
      }
    }
  })

export type NewBatchFormValues = z.infer<typeof newBatchSchema>

export type SupplierSuggestion =
  | {
      scenario: 1 | 2
      siteId: string
      siteName: string
      supplierId: string
      supplierName: string
      /** The site's current default supplier (Scenario 1 only). */
      currentDefaultName: string | null
      batchId: string
    }
  | null

export interface NewBatchSubmitResult {
  created: BatchView
  suggestion: SupplierSuggestion
}

interface UseNewBatchFormParams {
  open: boolean
  resolveSiteDefault: (siteId: string) => Promise<string | null>
  createEntry: (req: CreateBatchRequest) => Promise<BatchView>
  /** Resolve a site/supplier id to its display name, backed by the live reference-data lists. */
  getSiteName: (id: string) => string
  getSupplierName: (id: string) => string
}

function defaultValues(): NewBatchFormValues {
  return {
    supplierLotNo: "",
    internalLotNo: "",
    siteId: "",
    supplierId: "",
    receiptDate: format(new Date(), "yyyy-MM-dd"),
    status: STATUS_QUARANTINE,
    qtyInitial: "",
    unitId: "",
    noExpirationDate: false,
    expirationDate: "",
    retestDate: "",
    notes: "",
  }
}

export function useNewBatchForm({
  open,
  resolveSiteDefault,
  createEntry,
  getSiteName,
  getSupplierName,
}: UseNewBatchFormParams) {
  const form = useForm<NewBatchFormValues>({
    resolver: zodResolver(newBatchSchema),
    defaultValues: defaultValues(),
  })
  const [submitting, setSubmitting] = useState(false)

  // Reset each time the dialog opens.
  useEffect(() => {
    if (open) form.reset(defaultValues())
  }, [open, form])

  const siteId = form.watch("siteId")
  const supplierId = form.watch("supplierId")
  const retestDate = form.watch("retestDate")
  const expirationDate = form.watch("expirationDate")
  const noExpirationDate = form.watch("noExpirationDate")

  // Pre-fill supplier from the site's default when the site changes and no supplier is set.
  useEffect(() => {
    let active = true
    if (!siteId) return
    resolveSiteDefault(siteId).then((defaultSupplier) => {
      if (!active) return
      if (defaultSupplier && !form.getValues("supplierId")) {
        form.setValue("supplierId", defaultSupplier, { shouldValidate: false })
      }
    })
    return () => {
      active = false
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [siteId])

  // Non-blocking warning: retest date after expiration date (§8.4).
  const warning = useMemo(() => {
    if (noExpirationDate || !retestDate || !expirationDate) return null
    if (new Date(retestDate) > new Date(expirationDate)) {
      return "The retest date is after the expiration date."
    }
    return null
  }, [retestDate, expirationDate, noExpirationDate])

  function buildSubmitHandler(onResult: (result: NewBatchSubmitResult) => void) {
    return form.handleSubmit(async (values) => {
      setSubmitting(true)
      try {
        const req: CreateBatchRequest = {
          supplierLotNo: values.supplierLotNo.trim(),
          internalLotNo: values.internalLotNo?.trim() || undefined,
          siteId: values.siteId,
          supplierId: values.supplierId,
          receiptDate: values.receiptDate,
          status: values.status,
          qtyInitial: values.qtyInitial?.trim() ? Number(values.qtyInitial) : null,
          unitId: values.qtyInitial?.trim() ? values.unitId ?? null : null,
          expirationDate: values.noExpirationDate ? null : values.expirationDate || null,
          retestDate: values.retestDate || null,
          notes: values.notes ?? "",
        }
        // Read the site's default BEFORE creating, to decide the coherence suggestion (§5.3).
        const currentDefault = await resolveSiteDefault(values.siteId)
        const created = await createEntry(req)

        let suggestion: SupplierSuggestion = null
        if (!currentDefault) {
          suggestion = {
            scenario: 2,
            siteId: values.siteId,
            siteName: getSiteName(values.siteId),
            supplierId: values.supplierId,
            supplierName: getSupplierName(values.supplierId),
            currentDefaultName: null,
            batchId: created.id,
          }
        } else if (currentDefault !== values.supplierId) {
          suggestion = {
            scenario: 1,
            siteId: values.siteId,
            siteName: getSiteName(values.siteId),
            supplierId: values.supplierId,
            supplierName: getSupplierName(values.supplierId),
            currentDefaultName: getSupplierName(currentDefault),
            batchId: created.id,
          }
        }
        onResult({ created, suggestion })
      } finally {
        setSubmitting(false)
      }
    })
  }

  return { form, warning, submitting, buildSubmitHandler, siteId, supplierId, noExpirationDate }
}
