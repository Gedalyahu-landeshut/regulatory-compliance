"use client"

import type { Site } from "@/domains/raw-materials/api/sites"
import type { CompaniesResponse } from "@/domains/companies/types"
import type { Unit } from "@/domains/raw-materials/api/units"
import type { BatchView, CreateBatchRequest } from "@/domains/raw-materials/types/batches"
import {
  useNewBatchForm,
  type NewBatchSubmitResult,
} from "@/domains/raw-materials/hooks/batches-stock/use-new-batch-form"
import { NewBatchForm } from "./new-batch-form"
import {
  Dialog,
  DialogContent,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"

interface NewBatchDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  resolveSiteDefault: (siteId: string) => Promise<string | null>
  createEntry: (req: CreateBatchRequest) => Promise<BatchView>
  onResult: (result: NewBatchSubmitResult) => void
  sites: Site[]
  suppliers: CompaniesResponse[]
  units: Unit[]
  getSiteName: (id: string) => string
  getSupplierName: (id: string) => string
}

/**
 * New Batch modal (§5). Smart component: owns the RHF form via `useNewBatchForm`, submits
 * through the real batches api, then hands the created batch + any supplier-coherence suggestion
 * back to the page via `onResult`.
 */
export function NewBatchDialog({
  open,
  onOpenChange,
  resolveSiteDefault,
  createEntry,
  onResult,
  sites,
  suppliers,
  units,
  getSiteName,
  getSupplierName,
}: NewBatchDialogProps) {
  const { form, warning, submitting, buildSubmitHandler, noExpirationDate } = useNewBatchForm({
    open,
    resolveSiteDefault,
    createEntry,
    getSiteName,
    getSupplierName,
  })

  const handleSubmit = buildSubmitHandler((result) => {
    onOpenChange(false)
    onResult(result)
  })

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>New Batch</DialogTitle>
        </DialogHeader>

        <NewBatchForm
          form={form}
          warning={warning}
          noExpirationDate={noExpirationDate}
          sites={sites}
          suppliers={suppliers}
          units={units}
        />

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={submitting}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={submitting}>
            {submitting ? "Saving…" : "Create Batch"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
