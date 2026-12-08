export type FieldType =
  | "text"
  | "textarea"
  | "number"
  | "color"
  | "boolean"
  | "select"
  | "display-order"
  | "tags"
  | "relation"

/**
 * Declares where a "relation" field's dropdown options come from: an async-fetched
 * reference-data list rather than a static `options` array.
 *
 * `apiPath` must be a full `/v1/...` path (same convention as `apiClient` calls elsewhere —
 * no `/api` prefix). The dialog fetches this list once when it opens and resolves
 * `valueField`/`labelField` off each item to build the `{value,label}` options.
 */
export interface RelationSource {
  apiPath: string
  valueField: string
  labelField: string
}

export interface FieldDef {
  key: string
  label: string
  type: FieldType
  required?: boolean
  placeholder?: string
  options?: Array<{ value: string; label: string }> // for "select"
  optionsFrom?: RelationSource // for "relation" — async-fetched options
  min?: number
  max?: number
  maxLength?: number
  /** Conditionally show this field only when the named field equals the given value. */
  showWhen?: { field: string; value: string }
  /** Default applied in the create form only (edit mode uses the item's value). */
  defaultValue?: string | number | boolean
  /**
   * Rendered in the edit form only. For a field the create endpoint ignores, so the
   * Add dialog does not offer a control whose value would be dropped. The create
   * payload still carries the field's default.
   */
  editOnly?: boolean
}

export type EntityGroup = "substance" | "raw-material" | "shared" | "formulation"

export interface EntityConfig {
  slug: string // URL segment
  apiPath: string // Backend path
  label: string // Singular
  pluralLabel: string // Plural
  group: EntityGroup
  description?: string
  idField: string // PK field: "id" for most, "code" for countries
  nameField: string // Used in delete dialog
  fields: FieldDef[] // Form fields (drives Zod schema + form renderer)
  extraColumns?: Array<{
    key: string
    label: string
    width?: number
    /**
     * For a "relation" field's column: the sibling response field that already carries the
     * resolved display name (e.g. "unitTypeName" alongside "unitTypeId"), so the list page
     * doesn't need a second fetch to show a label instead of a raw id.
     */
    resolvedLabelKey?: string
  }>
  /** Shown as a callout in the Add dialog only (not Edit) — for entities where creating a row here has an
   *  out-of-band consequence the admin should know about before submitting. */
  createWarning?: string
  /**
   * Mock-first entities: when true, CRUD is served by a local mock store instead of
   * `apiClient` (data the backend cannot serve yet). See api/reference-data.ts.
   */
  mock?: boolean
  /**
   * When true, the entity is left out of the admin menu (`ENTITY_GROUPS`). Its page stays
   * reachable at `/admin/{slug}` because `ENTITY_CONFIG_MAP` still holds it.
   */
  hiddenFromNav?: boolean
  /**
   * Name of a boolean item field that marks a row as system-managed. Such rows are
   * rendered read-only (no edit/delete action) in the table.
   */
  lockedRowField?: string
  /** Badge text shown in place of the actions on a locked row (default "System"). */
  lockedBadgeLabel?: string
  /**
   * Config for the "managed" extra column's badge. Declares which boolean item fields mark a
   * row as system-only vs. standard-managed, plus the three label strings. When absent, a
   * "managed" column renders nothing entity-specific (stays generic).
   */
  managedBadge?: {
    /** Item field whose truthiness renders the `systemLabel` badge (highest priority). */
    systemField: string
    /** Item field whose truthiness renders the `standardLabel` badge. */
    standardField: string
    systemLabel: string
    standardLabel: string
    customLabel: string
  }
}

export interface ReferenceDataItem {
  id?: string
  code?: string
  name?: string
  username?: string
  displayName?: string
  initials?: string
  email?: string
  description?: string
  displayOrder?: number
  active?: boolean
  color?: string
  colorCode?: string
  /** Batch Status (MP-647): true for the four standard statuses (read-only). */
  standard?: boolean
  /** Batch Status (MP-647): true only for EXPIRED (system-only, never manually set). */
  system?: boolean
  statusValue?: string
  statusJustification?: string
  assessmentMethod?: string
  results?: string
  type?: string
  isDefault?: boolean
  region?: string
  category?: string
  createdDate?: string
  createdBy?: string
  modifiedDate?: string
  modifiedBy?: string
  [key: string]: unknown
}

export interface ReferenceDataSearchCriteria {
  search?: string
  page?: number
  size?: number
}
