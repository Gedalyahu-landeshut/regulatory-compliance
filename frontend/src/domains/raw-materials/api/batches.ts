/**
 * Batches & Stock — API layer (MP-604, flipped to the real backend)
 *
 * Thin wrappers over `apiClient`. The real `BatchResponse` already resolves
 * site/supplier/status display fields server-side, so the only client-side derivation left is
 * expiry state (`toView`) — every consumer depends on `BatchView` (`isExpired` /
 * `effectiveStatus`), so that mapping stays in the read path.
 *
 * Status create/change calls take a status **code** (e.g. "QUARANTINE") from the UI — matching
 * the static `BATCH_STATUSES` lookup table the tab's dropdowns/filters still use (wiring that
 * list to the real admin-managed source is ticket MP-649, explicitly out of scope here) — but
 * the real endpoints require a status **id** (UUID). `resolveStatusId` bridges that gap by
 * resolving the code against the real (now-flipped, MP-647) batch-statuses reference-data
 * endpoint, purely as an internal implementation detail of this api layer.
 */

import apiClient from "@/shared/lib/api-client"
import type { SpringPageResponse } from "@/shared/types"
import type { RawMaterialSite } from "@/domains/raw-materials/api/sites"
import type {
  Batch,
  BatchAuditEntry,
  BatchView,
  CreateBatchRequest,
  UpdateBatchIdentificationRequest,
  UpdateBatchNotesRequest,
  UpdateBatchStatusRequest,
  UpdateBatchStockRequest,
} from "@/domains/raw-materials/types/batches"
import { STATUS_EXPIRED } from "@/domains/raw-materials/lib/batches-reference-data"
import { parseLocalDate } from "@/domains/raw-materials/lib/batches-date-utils"

/** Shape of a batch-statuses reference-data row, just the fields this module needs. */
interface BatchStatusRefItem {
  id: string
  code: string
}

/** Today's date at local midnight — used to derive expiry as a client-side safety net. */
function startOfToday(): Date {
  const d = new Date()
  d.setHours(0, 0, 0, 0)
  return d
}

/**
 * Resolve the expiry state for read responses.
 *
 * The backend's scheduled job (§8.1) persists `EXPIRED` into `statusCode` once
 * `expirationDate` has passed, so the common case is simply reading `statusCode` through.
 * `isExpired` also re-derives from the date directly (local-midnight comparison) as a safety net
 * for the window between the date passing and the daily job running, so the UI doesn't have to
 * wait for the job to show the warning styling.
 */
function toView(batch: Batch, auditTrail: BatchAuditEntry[]): BatchView {
  const expDate = parseLocalDate(batch.expirationDate)
  const isExpired =
    batch.statusCode === STATUS_EXPIRED || (expDate !== null && expDate < startOfToday())
  return {
    ...batch,
    auditTrail,
    isExpired,
    effectiveStatus: isExpired ? STATUS_EXPIRED : batch.statusCode,
  }
}

/**
 * Resolve a batch status CODE (e.g. "QUARANTINE") to its real UUID id via the MP-647
 * batch-statuses reference-data endpoint. Fetches a large-enough page once per call site; the
 * status list is small (four standard + a handful of custom rows), so no caching layer is
 * warranted yet.
 */
async function resolveStatusId(code: string): Promise<string> {
  const response = await apiClient.get<SpringPageResponse<BatchStatusRefItem>>(
    "/v1/reference-data/raw-materials/batch-statuses",
    { params: { size: 100 } }
  )
  const match = response.data.content.find((s) => s.code === code)
  if (!match) {
    throw Object.assign(new Error(`Unknown batch status code "${code}"`), { status: 404 })
  }
  return match.id
}

async function fetchAuditTrail(batchId: string): Promise<BatchAuditEntry[]> {
  const response = await apiClient.get<BatchAuditEntry[]>(`/v1/batches/${batchId}/audit-trail`)
  return response.data
}

// ---------------------------------------------------------------------------
// Reads
// ---------------------------------------------------------------------------

export async function listBatches(rawMaterialId: string): Promise<BatchView[]> {
  const response = await apiClient.get<Batch[]>(`/v1/raw-materials/${rawMaterialId}/batches`)
  return Promise.all(
    response.data.map(async (batch) => toView(batch, await fetchAuditTrail(batch.id)))
  )
}

/**
 * Site's default supplier for the (rawMaterialId, siteId) pair (§5.3).
 *
 * There is no dedicated "raw material site by (rawMaterialId, siteId)" endpoint —
 * `GET /v1/raw-materials/{rawMaterialId}/sites/{id}` looks up by the RawmaterialSite
 * association's OWN id (its "SiteCode" row PK), not by siteId, so passing a plain Site
 * reference-data id there 404s for any site that doesn't coincidentally share that id. Per
 * §5.3 Scenario 2, "no SiteCode defined yet for this site" is an expected, non-error state
 * (the user just hasn't set one), so we list the RM's associations and look for a match
 * instead of treating a missing one as a failure.
 */
export async function getSiteDefaultSupplier(
  rawMaterialId: string,
  siteId: string
): Promise<string | null> {
  const response = await apiClient.get<RawMaterialSite[]>(
    `/v1/raw-materials/${rawMaterialId}/sites`,
    { suppressToast: true }
  )
  const match = response.data.find((s) => s.siteId === siteId)
  return match?.supplierCompanyId ?? null
}

// ---------------------------------------------------------------------------
// Writes
// ---------------------------------------------------------------------------

export async function createBatch(
  rawMaterialId: string,
  req: CreateBatchRequest
): Promise<BatchView> {
  const statusId = await resolveStatusId(req.status)
  const response = await apiClient.post<Batch>(`/v1/raw-materials/${rawMaterialId}/batches`, {
    siteId: req.siteId,
    supplierId: req.supplierId,
    statusId,
    supplierLotNo: req.supplierLotNo,
    internalLotNo: req.internalLotNo,
    qtyInitial: req.qtyInitial ?? null,
    unitId: req.unitId ?? null,
    receiptDate: req.receiptDate,
    expirationDate: req.expirationDate,
    retestDate: req.retestDate ?? null,
    notes: req.notes ?? "",
  })
  return toView(response.data, await fetchAuditTrail(response.data.id))
}

export async function updateBatchStock(
  id: string,
  req: UpdateBatchStockRequest
): Promise<BatchView> {
  const response = await apiClient.patch<Batch>(`/v1/batches/${id}/stock`, req)
  return toView(response.data, await fetchAuditTrail(id))
}

export async function updateBatchIdentification(
  id: string,
  req: UpdateBatchIdentificationRequest
): Promise<BatchView> {
  const response = await apiClient.patch<Batch>(`/v1/batches/${id}/identification`, req)
  return toView(response.data, await fetchAuditTrail(id))
}

export async function updateBatchNotes(
  id: string,
  req: UpdateBatchNotesRequest
): Promise<BatchView> {
  const response = await apiClient.patch<Batch>(`/v1/batches/${id}/notes`, req)
  return toView(response.data, await fetchAuditTrail(id))
}

export async function updateBatchStatus(
  id: string,
  req: UpdateBatchStatusRequest
): Promise<BatchView> {
  const statusId = await resolveStatusId(req.status)
  const response = await apiClient.patch<Batch>(`/v1/batches/${id}/status`, { statusId })
  return toView(response.data, await fetchAuditTrail(id))
}

export async function deleteBatch(id: string): Promise<void> {
  await apiClient.delete<void>(`/v1/batches/${id}`)
}

/**
 * Confirm the supplier-coherence suggestion (§5.3): update the site's default supplier. The
 * batch's audit trail is updated server-side as part of the same call.
 */
export async function updateSiteDefaultSupplier(
  rawMaterialId: string,
  siteId: string,
  supplierId: string,
  batchId: string
): Promise<void> {
  await apiClient.patch<void>(`/v1/raw-materials/${rawMaterialId}/site-codes/${siteId}`, {
    supplierId,
    batchId,
  })
}
