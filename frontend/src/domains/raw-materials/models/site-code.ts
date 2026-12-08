/**
 * Site Code Domain Models
 *
 * Types and interfaces for the Supply & Pricing feature.
 * Handles site-specific raw material codes and code history.
 *
 * @see API: /v1/raw-materials/{id}/sites
 * @see API: /v1/reference-data/raw-materials/sites
 */

// Re-export API types for convenience
export type {
  Site as SiteReference,
  RawMaterialSite,
  CreateRawMaterialSiteRequest,
  UpdateRawMaterialSiteRequest,
} from "@/domains/raw-materials/api/sites"

// ============================================================================
// View Models (UI-specific types)
// ============================================================================

/**
 * Combined view model for the site codes table
 * Merges site reference data with raw material site association
 */
export interface SiteCodeRow {
  /** Site reference data */
  site: {
    id: string
    code: string
    name: string
  }
  /** Association data (null if no code assigned) */
  association: {
    id: string
    rawmaterialCode: string | null
    createdDate: string
    modifiedDate: string
    createdBy: string
    modifiedBy: string
  } | null
  /** UI state */
  isEditing: boolean
  isSaving: boolean
}

/**
 * Payload for saving one Sites & Suppliers row (create or update).
 *
 * A single named object rather than positional arguments: `unitId`, `supplierCompanyId` and
 * `currencyCode` are adjacent `string | null` values, and transposing two of them type-checks
 * at every layer while failing at the database as a foreign-key error.
 *
 * Shared by `SiteCodesTable`'s `onSave` prop, `useSiteCodesTable.handleSave` and
 * `useSiteCodes.saveCode`, so the three stay in step by construction.
 */
export interface SiteCodeSaveInput {
  /** Site the association belongs to */
  siteId: string
  /** Site-specific raw material code (trimmed, non-empty) */
  code: string
  /**
   * Standard price. `null` CLEARS a stored price — `pricePerUnit` is the one component of
   * `UpdateRawmaterialSiteRequest` with replacement semantics, so it is written exactly as
   * sent. The row editor always submits the field, so an untouched price is preserved by
   * being resent, not by being omitted.
   */
  price: number | null
  /**
   * Price unit id, or `null` when the editor has none selected. On UPDATE `null` is a no-op,
   * not a wipe: `unitId` is an `Optional` partial-update component server-side, and Jackson
   * cannot distinguish an explicit `null` from an absent key, so a stored unit survives. The
   * unit is deliberately not clearable through this endpoint (see the DTO's Javadoc); the
   * consequence is that a row can keep a unit after its price is cleared.
   */
  unitId: string | null
  /** Supplier company id, or null when none is selected (partial update: null leaves it) */
  supplierCompanyId: string | null
  /** ISO 4217 currency code, or null when none is selected (partial update: null leaves it) */
  currencyCode: string | null
}

/**
 * Props for inline row editing
 */
export interface SiteCodeRowEditState {
  siteId: string
  rawmaterialCode: string
  isEditing: boolean
  isSaving: boolean
  error: string | null
}

// ============================================================================
// Code History (Placeholder - Backend not ready)
// ============================================================================

/**
 * Code history entry (placeholder for future backend support)
 */
export interface CodeHistoryEntry {
  id: string
  siteId: string
  siteName: string
  previousCode: string
  notes: string
  createdDate: string
  createdBy: string
}

// ============================================================================
// Alternative Suppliers (Placeholder - Backend not ready)
// ============================================================================

/**
 * REACH status values (placeholder for future backend support)
 */
export type ReachStatus =
  | "exempt_polymer"
  | "exempt_tonnage_below_1t"
  | "registered_1_10t"
  | "registered_10_100t"
  | "registered_100_1000t"
  | "registered_above_1000t"

/**
 * Alternative supplier entry (placeholder for future backend support)
 */
export interface AlternativeSupplier {
  id: string
  siteId: string
  siteName: string
  supplierId: string
  supplierName: string
  manufacturerId?: string
  manufacturerName?: string
  distributorId?: string
  distributorName?: string
  tradeName: string
  supplierCode?: string
  reachStatus?: ReachStatus
  packSize?: number
  moq?: number
  unitId?: string
  unitName?: string
  averagePrice?: number
  priceUpdateDate?: string
  dossierUpdatedDate?: string
  leadTimeDays?: number
  status: "active" | "inactive"
  csarCode?: string
  chinaManufacturer?: string
  chinaRmName?: string
  createdDate: string
  modifiedDate: string
  createdBy: string
  modifiedBy: string
}

// ============================================================================
// Helper Functions
// ============================================================================

/**
 * Creates an empty site code row for display
 */
export function createEmptySiteCodeRow(site: {
  id: string
  code: string
  name: string
}): SiteCodeRow {
  return {
    site,
    association: null,
    isEditing: false,
    isSaving: false,
  }
}

/**
 * Converts a RawMaterialSite to a SiteCodeRow
 */
export function toSiteCodeRow(
  site: { id: string; code: string; name: string },
  association: {
    id: string
    rawmaterialCode: string | null
    createdDate: string
    modifiedDate: string
    createdBy: string
    modifiedBy: string
  } | null
): SiteCodeRow {
  return {
    site,
    association,
    isEditing: false,
    isSaving: false,
  }
}
