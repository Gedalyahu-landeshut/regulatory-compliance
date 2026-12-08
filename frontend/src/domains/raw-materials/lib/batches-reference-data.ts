/**
 * Batches & Stock — Static reference data (MP-604)
 *
 * A finite, immutable lookup list (statuses). Per `frontend/CLAUDE.md` ("Static lookups are
 * different"), immutable code lists like this live as a static array in `lib/` and are NOT
 * fetched from the backend.
 *
 * Sites, suppliers, and quantity units are NOT static here — the real backend requires real UUID
 * ids (see `SiteReferenceDataRepository` / `company` / the `unit` reference-data entity), so the
 * tab fetches them live via `useSitesReference` / `useUnitsReference` (the same hooks
 * `code-pricing` already uses) and `useBatchSuppliersReference` (`Company` filtered to
 * `companyTypes: ["Supplier"]`, matching `rawmaterial_batch.supplier_id`'s FK to `company(id)`).
 * `BATCH_STATUSES` stays a static list on purpose: wiring it to the real admin-managed
 * `/v1/reference-data/raw-materials/batch-statuses` source is ticket MP-649, deliberately
 * deferred — see `raw-materials/CLAUDE.md`.
 */

import type { BatchStatus, BatchStatusId } from "@/domains/raw-materials/types/batches"

// ---------------------------------------------------------------------------
// Statuses (standard + seeded custom, §4.1 / §4.2)
// ---------------------------------------------------------------------------

export const STATUS_QUARANTINE = "QUARANTINE"
export const STATUS_RELEASED = "RELEASED"
export const STATUS_REJECTED = "REJECTED"
export const STATUS_EXPIRED = "EXPIRED"

export const BATCH_STATUSES: readonly BatchStatus[] = [
  {
    id: STATUS_QUARANTINE,
    label: "Quarantine",
    colorClass: "bg-yellow-100 text-yellow-800 border-yellow-200",
    standard: true,
    system: false,
  },
  {
    id: STATUS_RELEASED,
    label: "Released",
    colorClass: "bg-green-100 text-green-800 border-green-200",
    standard: true,
    system: false,
  },
  {
    id: STATUS_REJECTED,
    label: "Rejected",
    colorClass: "bg-red-100 text-red-800 border-red-200",
    standard: true,
    system: false,
  },
  {
    id: STATUS_EXPIRED,
    label: "Expired",
    colorClass: "bg-slate-200 text-slate-600 border-slate-300",
    standard: true,
    system: true,
  },
  // No custom statuses are listed here. "On Hold"/"Sampling" existed only as mock-data demo
  // rows before the backend existed and were never seeded into the real `batch_status` table
  // (V027 seeds only the four standard rows) — selecting them 404'd on resolveStatusId. Real
  // custom statuses, once created via the admin console, only become selectable here once
  // MP-649 wires this list to the live `/v1/reference-data/raw-materials/batch-statuses`
  // source; until then this list must contain only statuses that actually exist backend-side.
] as const

/** Statuses selectable in the New Batch modal (§5.2 — Quarantine default or Released). */
export const CREATION_STATUS_IDS = [STATUS_QUARANTINE, STATUS_RELEASED] as const

// ---------------------------------------------------------------------------
// Lookup helpers
// ---------------------------------------------------------------------------

const FALLBACK_STATUS: BatchStatus = {
  id: "unknown",
  label: "Unknown",
  colorClass: "bg-slate-100 text-slate-600 border-slate-200",
  standard: false,
  system: false,
}

export function getStatus(id: BatchStatusId): BatchStatus {
  return BATCH_STATUSES.find((s) => s.id === id) ?? { ...FALLBACK_STATUS, id, label: id }
}

/**
 * Allowed manual status transitions (§4.3). EXPIRED is terminal (no manual transition). Any
 * non-expired standard status may move to the other standard statuses (except EXPIRED, which
 * is system-only) plus any custom status.
 */
export function getAllowedTransitions(fromId: BatchStatusId): BatchStatus[] {
  if (fromId === STATUS_EXPIRED) return []
  return BATCH_STATUSES.filter((s) => {
    if (s.id === fromId) return false
    if (s.id === STATUS_EXPIRED) return false // system-managed, never manual
    return true
  })
}
