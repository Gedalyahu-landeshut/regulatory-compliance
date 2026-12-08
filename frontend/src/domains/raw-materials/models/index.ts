/**
 * Raw Materials Domain Models - Barrel Export
 *
 * Central point for importing all domain models and validation schemas.
 * Simplifies imports across the domain and maintains clear separation of concerns.
 *
 * @example
 * // Instead of:
 * import { RawMaterial } from '@/domains/raw-materials/models/raw-material'
 * import { RawMaterialFilterCriteria } from '@/domains/raw-materials/models/raw-material-filters'
 * import { createRawMaterialSchema } from '@/domains/raw-materials/models/validation'
 *
 * // Use:
 * import {
 *   RawMaterial,
 *   RawMaterialFilterCriteria,
 *   createRawMaterialSchema,
 * } from '@/domains/raw-materials/models'
 */

// ============================================================================
// Raw Material Types
// ============================================================================

export type {
  RawMaterialStatus,
  Site,
  Company,
  RawMaterial,
  RawMaterialDetailed,
  RawMaterialDescription,
  ProductType,
  RawMaterialProperty,
  CreateRawMaterialRequest,
  UpdateRawMaterialRequest,
} from "./raw-material"

export {
  isRawMaterial,
  isRawMaterialDetailed,
} from "./raw-material"

// ============================================================================
// Filter Types
// ============================================================================

export type {
  RawMaterialFilterCriteria,
  RawMaterialFilters,
  RawMaterialSortField,
  SortDirection,
  RawMaterialSort,
  RawMaterialQueryParams,
  PaginationState,
} from "./raw-material-filters"

export {
  createEmptyFilters,
  hasActiveFilters,
  countActiveFilters,
  resetFilter,
  resetAllFilters,
} from "./raw-material-filters"

// ============================================================================
// Validation Schemas & Types
// ============================================================================

export {
  createRawMaterialSchema,
  updateRawMaterialSchema,
  rawMaterialFiltersSchema,
  rawMaterialSearchSchema,
  paginationSchema,
  validateCreateRawMaterial,
  validateUpdateRawMaterial,
  validateFilters,
} from "./validation"

export type {
  CreateRawMaterialFormData,
  UpdateRawMaterialFormData,
  RawMaterialFiltersFormData,
  RawMaterialSearchFormData,
  PaginationFormData,
} from "./validation"

// ============================================================================
// Site Code Types (Supply & Pricing Feature)
// ============================================================================

export type {
  SiteReference,
  RawMaterialSite,
  CreateRawMaterialSiteRequest,
  UpdateRawMaterialSiteRequest,
  SiteCodeRow,
  SiteCodeRowEditState,
  SiteCodeSaveInput,
  CodeHistoryEntry,
  ReachStatus,
  AlternativeSupplier,
} from "./site-code"

export {
  createEmptySiteCodeRow,
  toSiteCodeRow,
} from "./site-code"

export {
  siteCodeRowSchema,
  EMPTY_SITE_CODE_ROW,
} from "./site-code-row-schema"

export type { SiteCodeRowValues } from "./site-code-row-schema"

// ============================================================================
// Composition Types & Utilities
// ============================================================================

export type {
  CompositionRow,
  CompositionFilterType,
} from "./composition"

export {
  formatPercentage,
  formatIdentifierLabel,
  getSelectedIdentifierDisplay,
  getSelectedCasDisplay,
  getSelectedEinecsDisplay,
  mergeCompositionRows,
  filterCompositionRows,
  countExcludedAllergens,
  isAllergenInIngredients,
  isAllergenInAllergenTable,
  shouldShowAllergenToggle,
  getAllergenToggleTooltip,
} from "./composition"
