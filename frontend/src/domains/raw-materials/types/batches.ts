/**
 * Batches & Stock — Types (MP-604)
 *
 * TypeScript contracts mirroring the real Java backend's `BatchResponse` /
 * `BatchAuditEntryResponse` records exactly (see
 * `backend/.../dto/rawmaterial/{BatchResponse,BatchAuditEntryResponse}.java`). The backend
 * resolves site/supplier/status/unit to id + display fields server-side, so the frontend never
 * needs a second lookup to render the list or detail panel for those. `status` throughout this
 * module refers to the status **code** (e.g. "QUARANTINE") — the stable identifier the static
 * `BATCH_STATUSES` lookup table and all UI dropdowns key on; the underlying status **id** (a
 * UUID) is an internal `api/batches.ts` concern resolved just before a create/status-change call.
 * The quantity unit, by contrast, is a real admin-managed reference entity (`Unit` in
 * `api/units.ts`, fetched live via `useUnitsReference`) — the write shape takes `unitId`
 * directly, no code→id resolution needed.
 */

/** Standard, system-managed status identifiers. Custom statuses use their own string codes. */
export type StandardBatchStatusId = "QUARANTINE" | "RELEASED" | "REJECTED" | "EXPIRED"

/** A status id is either a standard one or an admin-defined custom code. */
export type BatchStatusId = StandardBatchStatusId | string

export interface BatchStatus {
  id: BatchStatusId
  label: string
  /** Tailwind classes for the colored badge. */
  colorClass: string
  /** True for the four standard statuses (§4.1). */
  standard: boolean
  /** True only for EXPIRED — system-managed, never manually selectable (§4.1/§4.2). */
  system: boolean
}

export interface Site {
  id: string
  name: string
}

export interface Supplier {
  id: string
  name: string
}

/**
 * Codes of `batch_audit_event_type`. The last three are MP-689's, seeded by migration V030 and
 * raised by the analysis endpoints. Their display strings are not listed here on purpose: every
 * entry carries a server-projected `eventTypeLabel`, which is what the history dialog renders.
 */
export type BatchAuditEventType =
  | "CREATED"
  | "STATUS_CHANGED"
  | "QUANTITY_UPDATED"
  | "EXPIRATION_UPDATED"
  | "RETEST_UPDATED"
  | "NOTES_UPDATED"
  | "IDENTIFICATION_UPDATED"
  | "SITECODE_SUPPLIER_UPDATED"
  | "ANALYSIS_RECORDED"
  | "ANALYSIS_CANCELLED"
  | "RELEASED_UNDER_CONCESSION"

/**
 * A single audit trail entry, matching `BatchAuditEntryResponse` field-for-field. `userId` is
 * `null` for entries written by the scheduled expiry job (system-generated).
 */
export interface BatchAuditEntry {
  id: string
  batchId: string
  eventTypeCode: BatchAuditEventType
  eventTypeLabel: string
  /** ISO timestamp. */
  eventDate: string
  /** Display name/id of the actor, or null for system-generated events. */
  userId: string | null
  /** Human-readable description of the change, pre-rendered server-side. */
  description: string
}

/**
 * A physical lot (batch) of a raw material received at a site, matching `BatchResponse`
 * field-for-field. `statusCode`/`statusLabel`/`statusColor` and `unitCode`/`unitName` are
 * resolved server-side; `statusId`/`unitId` (UUIDs) are kept only to round-trip updates, never
 * displayed directly. `unitId`/`unitCode`/`unitName` are `null` together when the batch has no
 * unit recorded.
 *
 * The backend's scheduled expiry job (§8.1) persists `EXPIRED` into the batch's actual status
 * once `expirationDate` has passed, so `statusCode` reads `"EXPIRED"` directly for an expired
 * batch — there is no separate derived-vs-persisted distinction to reconcile beyond honouring
 * whatever `statusCode` the backend returns (see `toView` in `api/batches.ts`).
 */
export interface Batch {
  id: string
  rawMaterialId: string
  siteId: string
  siteName: string
  supplierId: string
  supplierName: string
  statusId: string
  statusCode: BatchStatusId
  statusLabel: string
  statusColor: string
  supplierLotNo: string
  internalLotNo: string
  qtyInitial: number | null
  qtyAvailable: number | null
  unitId: string | null
  /** Short display form (e.g. "kg") — read directly, never looked up client-side. */
  unitCode: string | null
  unitName: string | null
  /** ISO date (yyyy-MM-dd). */
  receiptDate: string
  /** ISO date, or null when "No expiration date" was selected. */
  expirationDate: string | null
  /** ISO date, or null. */
  retestDate: string | null
  notes: string
  /**
   * True when the batch was released despite a non-conformity (MP-689 AC8). An attribute of the
   * batch, **not** a fifth status: `BATCH_STATUSES` gains no entry and the status filter's options
   * are unchanged — `Under concession` renders as a separate badge beside the status.
   *
   * Written atomically with the release by `PATCH /v1/batches/{id}/concession`, and cleared by the
   * server on any later status change that is neither `RELEASED` nor `EXPIRED`.
   */
  releasedUnderConcession: boolean
  /** The mandatory justification; non-null exactly when `releasedUnderConcession` is true. */
  concessionReason: string | null
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

/**
 * A batch as returned by the read api: the derived expiry state is resolved so components can
 * render without re-deriving it, and the audit trail is attached (fetched separately from
 * `GET /v1/batches/{id}/audit-trail` and merged in by `api/batches.ts`).
 */
export interface BatchView extends Batch {
  /**
   * True when the batch is expired: either `expirationDate` is set and in the past (local
   * midnight comparison, matching the backend job's own day boundary), or the backend already
   * persisted `EXPIRED` into `statusCode`.
   */
  isExpired: boolean
  /** `EXPIRED` when `isExpired`, otherwise `statusCode`. */
  effectiveStatus: BatchStatusId
  auditTrail: BatchAuditEntry[]
}

export interface CreateBatchRequest {
  supplierLotNo: string
  /** Optional — defaults to `supplierLotNo` on save (§5.2 / §8.2). */
  internalLotNo?: string
  siteId: string
  supplierId: string
  receiptDate: string
  /** Only Quarantine or Released are allowed at creation (§5.2) — a status CODE, not the id. */
  status: Extract<StandardBatchStatusId, "QUARANTINE" | "RELEASED">
  qtyInitial?: number | null
  unitId?: string | null
  /** null when "No expiration date" is checked. */
  expirationDate: string | null
  retestDate?: string | null
  notes?: string
}

export interface UpdateBatchStockRequest {
  qtyAvailable: number | null
  unitId: string | null
  expirationDate: string | null
  retestDate: string | null
}

/**
 * Correctable identification fields (§6.2). Site is intentionally excluded — a batch is scoped
 * to one site (§1), so it stays read-only. `internalLotNo` may be blank on submit; the backend
 * defaults it to `supplierLotNo` server-side (§8.2), mirroring create.
 */
export interface UpdateBatchIdentificationRequest {
  supplierLotNo: string
  internalLotNo: string
  supplierId: string
  receiptDate: string
}

export interface UpdateBatchNotesRequest {
  notes: string
}

/** `status` is a status CODE (e.g. "QUARANTINE"); `api/batches.ts` resolves it to a UUID. */
export interface UpdateBatchStatusRequest {
  status: BatchStatusId
}
