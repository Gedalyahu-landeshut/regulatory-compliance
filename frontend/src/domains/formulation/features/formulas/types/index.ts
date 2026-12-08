// src/domains/formulation/features/formulas/types/index.ts
//
// THIS FILE IMPORTS NOTHING FROM THE FEATURE. It is the lowest layer — every
// `api/`, `lib/` and component module imports it — so every arrow in the
// feature points DOWN at it. MP-690's side-panel identity type was declared
// beside the panel that renders it and read from here with an erased
// `import type`; that pointed the lowest layer at a `"use client"` leaf and gave
// the type two canonical import paths, so `SelectedRawMaterial` is declared HERE
// (below, beside `SelectedFormula`) and the panel imports it like everyone else.

/**
 * A Formula status, identified by its stable backend **code** (UPPER_SNAKE, e.g.
 * `VALIDATED_ACTIVE`). Statuses are admin-managed reference data served by
 * `GET /v1/reference-data/formulation/formula-statuses`, so this is a `string`
 * rather than a closed union: an admin may add a custom status at runtime and
 * every formula carrying it must still render and behave correctly.
 *
 * Presentation (label, colour) is resolved against the fetched
 * `FormulaStatusRef` list — see `lib/formula-status.ts#formulaStatusMeta`. The
 * §4.4 composition lock is NEVER inferred from this code: it is read from the
 * `locksComposition` flag the backend serves on both the status row and every
 * `Formula`.
 *
 * This is the ONLY formula-status vocabulary in the app. `features/variants`
 * used to export a same-named `FormulaStatus` — the Variant's denormalized
 * "formula situation" lane (MP-610), whose values included lab-process states
 * (`in-stability`, `on-hold`) that are not Formula statuses at all. MP-693
 * deleted it: `Variant.latestFormula.status` now carries a code from THIS
 * vocabulary, resolved for display against the fetched reference list. What
 * remains for MP-686 is only what becomes of those two lab-process values.
 */
export type FormulaStatus = string

/** The seven standard status codes (§4.1), seeded by the backend. */
export const FORMULA_STATUS_CODES = {
  DEVELOPMENT: "DEVELOPMENT",
  IN_SUBMISSION: "IN_SUBMISSION",
  SUBMISSION_ACCEPTED: "SUBMISSION_ACCEPTED",
  SUBMISSION_REJECTED: "SUBMISSION_REJECTED",
  VALIDATED: "VALIDATED",
  VALIDATED_ACTIVE: "VALIDATED_ACTIVE",
  ARCHIVED: "ARCHIVED",
} as const

/**
 * An admin-managed formula status row (§4.1), as served by the reference-data
 * endpoint. `color` is an admin-settable hex used for the status pill, and
 * `locksComposition` is the single source of truth for the §4.4 lock.
 */
export interface FormulaStatusRef {
  id: string
  code: string
  label: string
  /** Admin-settable hex, e.g. "#DBEAFE". Drives the status pill background. */
  color: string
  /** Whether the composition is locked in this status (§4.4). Never inferred. */
  locksComposition: boolean
  displayOrder: number
  /** True for the seven statuses seeded with the product; they cannot be deleted. */
  standard: boolean
  active: boolean
}

export interface Formula {
  id: string
  /** Parent Variant. The Project is resolved through the Variant. */
  variantId: string
  /** Globally unique. Suggested as `[VariantCode].[NN]`, e.g. "PRJ5234MA-1.04". */
  code: string
  /** Optional ERP / industrial-system code. "" when unset. Rendered monospace. */
  externalCode: string
  /** Optional free-text name. "" when unset. */
  name: string
  /** Mandatory. `IndustrialSite.id`. */
  industrialSiteId: string
  /** Site name resolved server-side. "" when the backend could not resolve it. */
  industrialSiteName: string
  /** Mandatory. `TeamMember.id`. */
  formulatorId: string
  /** Formulator display name resolved server-side. "" when unresolved. */
  formulatorName: string
  /** The parent Variant's code, resolved server-side. "" when unresolved. */
  variantCode: string
  /** The status's stable code (§4.1). Presentation resolves against the loaded statuses. */
  status: FormulaStatus
  /** The status's id, for callers that need the reference row rather than the code. */
  statusId: string
  /** The status's display label, resolved server-side from the status reference row. */
  statusLabel: string
  /**
   * Whether the composition is locked in this formula's current status (§4.4).
   * Read from the status reference row server-side, NEVER inferred from
   * `status` — a custom status added by an admin must behave correctly.
   */
  locksComposition: boolean
  /**
   * Batch weight used to compute quantities to weigh. Defaults to 100 g.
   *
   * THE COMPOSITION GRID READS ITS OWN COPY, NOT THIS ONE. It is the same stored
   * column (`formula.reference_weight_g`), but the grid footer's editor writes it
   * through `PATCH /v1/formulas/{id}/reference-weight`, whose response is the
   * composition — so this field, loaded with the formula, is stale after such an
   * edit until the formula is reloaded. Read `composition.referenceWeightG` for
   * the live value, which is what the detail page passes to the header.
   */
  referenceWeightG: number
  /**
   * ONE-LINE explanation of why THIS version exists ("Reason for this version").
   * Offered at creation and editable from the attributes dialog; capped at 255
   * chars server-side. This is the field MP-687's version-history column renders,
   * which is why it is short — do not put running observations here, they belong
   * in `notes`. "" when unset.
   */
  versionReason: string
  /**
   * The formulator's LAB NOTEBOOK for this formula: free-length, unbounded text
   * that accumulates over the formula's whole life. Edited inline from the Notes
   * card on the detail page (never from the attributes dialog), so recording an
   * observation costs one click. Distinct from `versionReason`, which is the
   * one-line reason the version exists. "" when unset.
   */
  notes: string
  /** When true this formula can be used as an ingredient in other formulas (§5). */
  isPremix: boolean
  /** Read-only, set at creation when created by duplication. Source formula code. */
  duplicatedFromCode: string | null
  createdAt: string // ISO date-time
  createdBy: string // username
  updatedAt: string // ISO date-time
  updatedBy: string // username
}

/** How a new formula is initialised (§3.2). */
export type FormulaCreationSource = "blank" | "duplicate-last" | "duplicate-other"

/**
 * Audit event types (§6.2), identified by the backend's stable UPPER_SNAKE code.
 * Like statuses these are admin-managed reference data
 * (`GET /v1/reference-data/formulation/formula-audit-event-types`), so this is a
 * `string` rather than a closed union — the server also sends a ready-to-render
 * `typeLabel` alongside it.
 */
export type FormulaAuditEventType = string

/** The six standard audit event codes (§6.2), seeded by the backend. */
export const FORMULA_AUDIT_EVENT_CODES = {
  CREATED: "CREATED",
  STATUS_CHANGED: "STATUS_CHANGED",
  COMPOSITION_UNLOCKED: "COMPOSITION_UNLOCKED",
  ATTRIBUTE_MODIFIED: "ATTRIBUTE_MODIFIED",
  INGREDIENT_ADDED: "INGREDIENT_ADDED",
  INGREDIENT_REMOVED: "INGREDIENT_REMOVED",
} as const

export interface FormulaAuditEvent {
  id: string
  formulaId: string
  /** The event type's stable code, e.g. "STATUS_CHANGED". */
  type: FormulaAuditEventType
  /** Display label resolved server-side from the event-type reference row. */
  typeLabel: string
  at: string // ISO date-time
  /** Username, or "System" for events triggered automatically (§6.3). */
  by: string
  /** Status CODE, not a label — resolved for display against the loaded statuses. */
  fromStatus: FormulaStatus | null
  toStatus: FormulaStatus | null
  /** Which attribute changed, for `ATTRIBUTE_MODIFIED`. The request field key. */
  attribute: string | null
  /** Already display-ready: the backend resolves ids to names when writing the entry. */
  previousValue: string | null
  newValue: string | null
  reason: string | null
  /** Free-form detail, e.g. "Duplicated from PRJ5234MA-1.03". */
  detail: string | null
}

/**
 * Manufacturing site. Determines which site-specific RM codes/prices load in the
 * grid. Served by the shared `GET /v1/reference-data/shared/sites` endpoint —
 * there is no separate formulation-site reference table.
 */
export interface IndustrialSite {
  id: string
  code: string
  name: string
  active: boolean
}

export interface CreateFormulaInput {
  variantId: string
  code: string
  externalCode: string
  name: string
  industrialSiteId: string
  formulatorId: string
  /**
   * One-line "Reason for this version" (max 255). The only note-shaped field
   * offered at creation: the lab-notebook `notes` starts empty and is filled
   * later from the detail page's Notes card, so it is not part of this payload.
   */
  versionReason: string
  source: FormulaCreationSource
  /** The formula being duplicated. Null for a blank formula. */
  sourceFormulaId: string | null
}

/**
 * Outcome of `createFormula`. A duplicate code is a first-class result rather
 * than a thrown error, so the dialog can surface it as a `code` field error
 * instead of a toast.
 *
 * It is the BACKSTOP for the check-then-submit race, not the primary check:
 * `GET /v1/formulas/code-available` reserves nothing, so a code it reports free
 * can be taken between the check and the save. `create` is the authority.
 */
export type CreateFormulaResult =
  | { outcome: "created"; formula: Formula }
  | { outcome: "duplicate-code"; message: string }

/**
 * The eight attributes §6.2 records as "Formula attribute modified". The whole
 * set is sent on every update, but it is written from TWO different places:
 * the attributes dialog owns the first seven, while `notes` is owned by the
 * detail page's inline Notes card (which sends the other seven unchanged).
 */
export interface UpdateFormulaInput {
  code: string
  externalCode: string
  name: string
  industrialSiteId: string
  formulatorId: string
  /** One-line "Reason for this version" (max 255). Edited in the attributes dialog. */
  versionReason: string
  /** The lab notebook — unbounded. Edited inline from the Notes card, not the dialog. */
  notes: string
  isPremix: boolean
}

/**
 * Outcome of `updateFormula`. A refused write is a first-class result rather
 * than a thrown error or a silent partial save, so the caller can tell the user
 * *why* nothing was written instead of showing a success toast. `refused` names
 * the offending field; nothing is persisted and no audit event is recorded.
 */
export type UpdateFormulaResult =
  | { outcome: "updated"; formula: Formula }
  | { outcome: "not-found" }
  | { outcome: "refused"; field: keyof UpdateFormulaInput; message: string }

/**
 * The §3.1 list filters. Every one is applied SERVER-SIDE (MP-682): the shape is
 * pushed into `GET /v1/formulas/search` query params by
 * `api/formulas.ts#searchFormulas`, and nothing here is evaluated in the
 * browser. A null / empty / `false` member is omitted from the request rather
 * than sent, so it contributes no predicate at all.
 */
export interface FormulaFilters {
  /**
   * Free-text term matched server-side, case-insensitively, against the formula
   * code, external code, name, the parent Variant's code, and the grandparent
   * Project's code and name.
   */
  search: string
  variantId: string | null
  /** Walks Formula -> Variant -> Project server-side; a Formula carries no project column. */
  projectId: string | null
  /** Walks Formula -> Variant -> Project -> Brand; a brand-less project matches no brandId. */
  brandId: string | null
  /** A single status, named by its stable `code` (not its id). */
  status: FormulaStatus | null
  industrialSiteId: string | null
  formulatorId: string | null
  /** One-way toggle: `true` restricts to pre-mixes, `false` imposes no restriction. */
  premixOnly: boolean
}

export const EMPTY_FORMULA_FILTERS: FormulaFilters = {
  search: "",
  variantId: null,
  projectId: null,
  brandId: null,
  status: null,
  industrialSiteId: null,
  formulatorId: null,
  premixOnly: false,
}

// ---------------------------------------------------------------------------
// Composition grid (MP-690, Ticket 2)
// ---------------------------------------------------------------------------

/**
 * Where a "Not included" ingredient disappears (MP-691 §5.3).
 *
 * There are exactly these two choices, and the question is only asked on a line
 * of a formula that is ITSELF a pre-mix: `THIS_PREMIX` means the ingredient
 * disappears at the pre-mix level, `FINAL_FORMULA` that it disappears only in
 * the formula that uses the pre-mix. On any other formula the level is null,
 * because the question has no meaning there (AC11).
 *
 * UPPER_SNAKE, like every other code this feature exchanges with the backend.
 */
export type NotIncludedLevel = "THIS_PREMIX" | "FINAL_FORMULA"

/**
 * THE TWO LEVELS IN THE USER'S WORDS — THE ONE DECLARATION (AC11).
 *
 * Three surfaces state the same stored value: `NotIncludedLevelDialog`, where
 * the formulator chooses it; the grid row, which shows what was chosen; and the
 * read-only (+) detail row beneath it, which states a nested ingredient's own
 * exclusion (AC-E2). They sit in ONE grid, one above the other, so a second
 * wording of the same code reads as a second meaning — which is exactly what
 * happened while the row said "Final formula" and the detail row under it said
 * "The final formula" for the same value.
 *
 * It lives beside the union rather than in a component because it is TOTAL over
 * it: `Record<NotIncludedLevel, string>` makes a third level impossible to add
 * without giving it a label, which no per-component copy could enforce.
 */
export const NOT_INCLUDED_LEVEL_LABELS: Record<NotIncludedLevel, string> = {
  THIS_PREMIX: "This pre-mix",
  FINAL_FORMULA: "The final formula",
}

/**
 * The identifier of the INCI name variant shown in the grid's INCI column
 * (AC18). It is deliberately a `string`, NEVER a closed union of literals: the
 * options are the two built-ins below plus EVERY substance alias type, which is
 * admin-managed reference data served by `SubstanceAliasTypeController`. A type
 * added there must appear in the selector with no code change.
 *
 * Same reasoning as `FormulaStatus` one screen up — see the note on the status
 * model in this feature's CLAUDE.md.
 */
export type InciNameTypeId = string

/** One option of the INCI column's name selector: an identifier and its label. */
export interface InciNameTypeOption {
  id: InciNameTypeId
  label: string
}

/**
 * One substance of a raw material's aggregated ACTIVE composition (AC17).
 *
 * `namesByType` holds every name OTHER than the EU one, keyed by
 * `InciNameTypeId` — `"US"` plus one entry per substance alias type the
 * substance has a value for. A missing or blank entry means the substance has
 * no name of that type, and the column falls back to `euName` in the muted
 * style rather than rendering a blank (AC18). `euName` is separate and required
 * precisely because it is that fallback.
 */
export interface InciEntry {
  substanceId: string
  /** The EU INCI name. Always present; the fallback for every other type. */
  euName: string
  /** Name by type identifier. Never contains the EU entry — `euName` is it. */
  namesByType: Record<InciNameTypeId, string>
  /**
   * The substance's concentration in the raw material. NOT DISPLAYED (AC17
   * keeps concentrations out of this view) — it is the column's sort key, and
   * `lib/inci-names.ts#resolveInciNames` is the one place that reads it.
   */
  percentageUsed: number
}

/**
 * The status of a batch a composition line is linked to, as served on the line
 * (`LineBatchResponse.statusId/statusCode/statusLabel/statusColor`). It is the
 * batch's CURRENT status, read on every load — not a snapshot taken when the
 * line was linked (AC21).
 */
export interface FormulaLineBatchStatus {
  id: string
  /** Stable code, e.g. "RELEASED". What `BatchStatusBadge` keys on. */
  code: string
  label: string
  color: string
}

/**
 * A raw-material batch as the composition grid knows it: the batch a line is
 * linked to (`FormulaLine.batch`), and each Lot suggestion (AC20). One
 * shape for both, so a picked suggestion and a loaded link render identically.
 */
export interface FormulaLineBatch {
  id: string
  supplierLotNo: string
  internalLotNo: string
  /** The site holding the batch. Compared with the formula's site for AC23. */
  siteId: string
  status: FormulaLineBatchStatus
}

/**
 * One line of a formula's composition. The percentage is the formulator's input;
 * everything site-dependent (code, price, INCI) is NOT stored here — it is
 * resolved separately per industrial site (see `RawMaterialSiteData`), because
 * changing the formula's site must change those values without rewriting rows.
 *
 * Mapped from `FormulaLineResponse` by `api/formula-composition.ts`. The backend
 * stores phases as their own table with lines inside them; the grid keeps the
 * flat, phase-contiguous list it always worked on, and `phase` is the phase's
 * label.
 *
 * WHAT A LINE POINTS AT IS ITS REFERENCE FIELDS, AND NOTHING ELSE. There is no
 * discriminator: `rawMaterialId` identifies a raw-material line,
 * `premixFormulaId` a pre-mix line, both null a legal empty row (MP-691 §5.1,
 * AC7). The question "is this a pre-mix line?" is answered in exactly one place,
 * `lib/composition-math.ts#isPremixLine`, so two fields can never disagree about
 * it.
 */
export interface FormulaLine {
  id: string
  formulaId: string
  /** Null on a freshly created, not-yet-filled row, and on a pre-mix row. */
  rawMaterialId: string | null
  /** Derived server-side from `rawMaterialId`; "" on an empty row. */
  commercialName: string
  /**
   * The id of the PHASE this line belongs to — served on every line
   * (`FormulaLineResponse.phaseId`) and carried here since MP-723, because the
   * operating procedures and the phase rename are keyed by it.
   *
   * NOT the label. `phase` below is free text a rename changes; this identity
   * survives it, which is what AC6 means by "the phase keeps … its procedure".
   */
  phaseId: string
  /**
   * The pre-mix formula this line references, or null (MP-691 §5.1).
   *
   * EXACTLY ONE of this and `rawMaterialId` is non-null on a filled line (AC7).
   * Both null is an empty row, which can be neither priced nor expanded.
   */
  premixFormulaId: string | null
  /** The pre-mix's code, derived server-side from `premixFormulaId`; "" when absent. */
  premixCode: string
  /** The pre-mix's name, derived server-side from `premixFormulaId`; "" when absent. */
  premixName: string
  /** Free text. Rows sharing a label are grouped under one header (§Footer). */
  phase: string
  /** Null on an empty row. Ignored when `isQsp` — a QSP row's percentage is derived. */
  percentage: number | null
  /**
   * The "quantum satis" row that fills the formula up to 100%. At most one per
   * formula; its effective percentage is `100 - T`, where T is the sum of the
   * other rows.
   */
  isQsp: boolean
  /**
   * The TYPED lot: free text the formulator entered rather than picked (AC22).
   * `""` when there is none — including on a line linked to a batch, whose lot
   * is `batch` instead. The server's `null` is mapped to `""` in exactly one
   * place, `api/formula-composition.ts` (`lotFromResponse` / `lotToRequest`).
   *
   * This column is a deliberate shortcut for formulators who never create a lab
   * batch record and work only in the formula screen — it lets them note the lot
   * they actually weighed, in place. It must NOT be removed now that batches can
   * be linked.
   *
   * Never carried over when a formula is duplicated: `POST /v1/formulas` copies
   * the composition server-side without lots or batches, because the previous
   * version's lots are usually finished or expired, and wrong traceability is
   * worse than none.
   */
  lot: string
  /**
   * The batch this line is linked to (AC21), or null. Set by picking a Lot
   * suggestion; never set at the same time as a typed `lot`. Its `siteId` may
   * differ from the formula's site, which the row flags as "Lot from another
   * site" (AC23).
   */
  batch: FormulaLineBatch | null
  /**
   * The ingredient is weighed in the lab but EXCLUDED from regulatory documents
   * (MP-691 §5.3). Available on every line, raw material or pre-mix alike.
   */
  notIncluded: boolean
  /**
   * Where the exclusion applies. Non-null ONLY when `notIncluded` is true on a
   * line of a formula that is itself a pre-mix — the question has no meaning
   * anywhere else, and the choice is then mandatory (AC11).
   */
  notIncludedLevel: NotIncludedLevel | null
  /**
   * Position in the flat row order: the line's index in the served list, which
   * the backend orders by phase then by line.
   */
  sortOrder: number
}

/**
 * Everything the grid shows about a raw material, resolved for ONE industrial
 * site. Re-resolved whenever the formula's site changes, which is how a row can
 * go from priced to "no code for this site" without the row itself changing.
 *
 * `pricePerUnit` is the price of the raw-material↔site association, with its own
 * currency and unit. It is deliberately NOT the Detailed Pricing Grid: a bracket
 * price depends on a purchase quantity a formula does not know.
 */
export interface RawMaterialSiteData {
  rawMaterialId: string
  commercialName: string
  /**
   * The RAW MATERIAL's code at this site, null when it has none here.
   *
   * NOT the site's own code, and the name says so. Repo-wide `siteCode` means
   * the second thing — `raw-materials/api/sites.ts` carries both on one row and
   * names them apart (`rawmaterialCode: string | null // Site-specific raw
   * material code` vs `siteCode: string // From Site reference`), and this
   * feature itself uses the site sense for `CompositionTab#siteCode` and
   * `defaultSiteCode`. Calling this one `siteCode` invited a backend author to
   * map `siteCode` -> `siteCode` in `RawmaterialSiteDataResponse`, which would put the SITE's code
   * (`PAR`) in every row of the Site-code column, rank code-first autocomplete
   * matches against the site instead of the material, and make AC9's "No code
   * for this site" unreachable — the site's own code is never null.
   */
  rawMaterialSiteCode: string | null
  /**
   * Whether this material's ACTIVE composition is KNOWN — which is NOT the same
   * question as whether it has any entries.
   *
   * Three states, and `inci: []` alone can only express two of them:
   *   * `compositionKnown: false`            the source cannot say what the
   *     material's composition is. The column renders "—" and makes NO claim.
   *   * `compositionKnown: true, inci: []`   the source says there is nothing:
   *     no ACTIVE composition, or an ACTIVE composition with no ingredients and
   *     no allergens. AC19's "composition has not been filled in" marker. Both
   *     cases render identically, by design.
   *   * `compositionKnown: true, inci: [...]` the aggregated list.
   *
   * Collapsing the first two would print a regulatory claim about a material
   * that may well have a full composition, in the same amber register as the
   * FACTUAL "No code for this site" note beside it. The nearest sibling keeps
   * the states apart the same way (`raw-materials/hooks/use-description.ts`
   * carries `exists` next to its data; see frontend/CLAUDE.md's three tiers).
   */
  compositionKnown: boolean
  /**
   * The raw material's aggregated ACTIVE composition: all ingredients PLUS all
   * allergens, `includeInMainIngredients` ignored, most concentrated first
   * (AC17). Never null — see `compositionKnown` for the "unknown" state.
   *
   * Aggregated SERVER-SIDE by `POST /v1/raw-materials/site-data` (and served the
   * same way by `GET /v1/raw-materials/formula-candidates`); `lib/inci-names.ts#resolveInciNames`
   * re-asserts the order at render.
   */
  inci: InciEntry[]
  supplierName: string | null
  casNumber: string | null
  /**
   * The raw material's internal status, as the admin-editable CODE the
   * reference row carries — null when the source does not know it.
   *
   * A string and not a union, because `rm-internal-statuses` is admin-managed
   * reference data: `admin-console/config/entities.ts` gives it a required
   * `code` text field, so an admin renames a code or adds one at runtime and
   * every material carrying it must still render. A closed
   * `"ACTIVE" | "EXPERIMENTAL"` union would make the suggestion list render
   * NOTHING for any status an admin adds.
   *
   * THERE IS NO SEPARATE LABEL, and that is measured rather than an omission:
   * the reference entity has `nameField: "code"` and no name column, so the
   * rendered string IS the code (MP-690 DELTA 2 says exactly this). Mirrors
   * `FormulaStatus` + `FormulaStatusRef` one screen up, minus the label the
   * formula statuses do have.
   */
  internalStatusCode: string | null
  /** The status's admin-settable hex, as `RawMaterial.internalStatusColorCode`. Null when unknown. */
  internalStatusColorCode: string | null
  pricePerUnit: number | null
  currencyCode: string | null
  /** e.g. "kg", "L". Only kilogram-priced rows can enter the cost total. */
  unitCode: string | null
  /**
   * MP-733 — the material's manufacturer company, null when it has none.
   *
   * GLOBAL PER MATERIAL, not per site ("The manufacturer is the same for all
   * sites"), which is why neither manufacturer field is site-qualified. Same
   * field names as `raw-materials/api/manufacturer.ts`.
   */
  manufacturerName: string | null
  /** The manufacturer site's name, else its city. Null when there is no manufacturer site. */
  manufacturerSiteName: string | null
  /**
   * MP-733 — the Function Inventory entry names of the substances of the
   * material's ACTIVE composition, EACH LISTED ONCE, in INCI order (most
   * concentrated substance first). De-duplicated server-side, so no cell has to
   * do it. Never null; empty when there is nothing to show.
   *
   * MP-732 will narrow the list to the functions selected in the formula, which
   * is a change of data source and not of this shape.
   */
  functions: string[]
  /** MP-733 — the material's main origins with their share, in display order. Never null. */
  origins: RawMaterialOriginShare[]
}

/**
 * One main origin of a raw material with its share, as the Origins column shows
 * it (MP-733). `percentage` is null when it was never filled in — the cell then
 * shows the name alone. Mirrors the backend's `RawMaterialOriginShareResponse`.
 */
export interface RawMaterialOriginShare {
  name: string
  percentage: number | null
}

/**
 * One autocomplete result (`GET /v1/raw-materials/formula-candidates`). Identical
 * in shape to `RawMaterialSiteData` because
 * the search is always performed for the formula's industrial site, so a result
 * already carries that site's code and price and can populate a row with no
 * second round trip.
 */
export type RawMaterialCandidate = RawMaterialSiteData

// ---------------------------------------------------------------------------
// Pre-mix as an ingredient (MP-691, Ticket 3)
// ---------------------------------------------------------------------------

/**
 * One pre-mix offered by the grid's ingredient search (AC1).
 *
 * A pre-mix is offered WHATEVER ITS STATUS, Development included, so the status
 * is carried for display only and gates nothing. `statusColor` is the
 * admin-settable hex `FormulaStatusRef.color` carries, rendered behind the chip
 * with a contrast foreground exactly as `FormulaStatusBadge` does — there is no
 * hardcoded class, because the colour is runtime data.
 */
export interface PremixCandidate {
  kind: "PREMIX"
  premixFormulaId: string
  code: string
  name: string
  statusCode: string
  statusLabel: string
  statusColor: string
  /** The pre-mix's own total, AS ENTERED. Never normalised to 100 (AC5). */
  premixTotalPercent: number
}

/**
 * What the grid's ingredient search returns: raw materials and pre-mixes in ONE
 * list, discriminated on `kind`, so a single `SuggestInput` serves both of the
 * grid's material cells and both kinds of result (AC1).
 *
 * `RawMaterialCandidate` itself is unchanged — the discriminator is added by the
 * search when it merges the two lists, so MP-690's live candidate shape and its
 * endpoint are untouched.
 */
export type CompositionCandidate =
  | (RawMaterialCandidate & { kind: "RAW_MATERIAL" })
  | PremixCandidate

/**
 * One ingredient inside a pre-mix, as the (+) detail view and the price
 * resolution see it (§5.2). A node is either a leaf (a raw material) or a nested
 * pre-mix with its own `children`.
 *
 * `percentInPremix` is the share inside its OWN parent, as entered. The
 * percentage in the FINAL formula is derived by compounding it through each
 * level (`lib/composition-math.ts#premixDetailRows`) and is never stored.
 *
 * The price fields are resolved for the EDITING formula's industrial site, which
 * is why they live on the node and not on the raw material: the same pre-mix
 * priced at another site is a different tree, and that is exactly what AC3 asks
 * for.
 */
export interface PremixIngredientNode {
  nodeId: string
  /** 1 for a direct ingredient of the pre-mix the line references. */
  depth: number
  /**
   * Which of the two a node is, is its reference fields — exactly as on a
   * composition line: `rawMaterialId` on a leaf, `premixFormulaId` on a nested
   * pre-mix. There is no discriminator to disagree with them.
   */
  rawMaterialId: string | null
  premixFormulaId: string | null
  name: string
  /** The ingredient's INCI names, already resolved and ordered server-side. */
  inciNames: string[]
  percentInPremix: number
  /**
   * Whether a percentage was actually TYPED on this ingredient's line (MP-691
   * AC15).
   *
   * `false` ONLY for an EMPTY percentage cell. A typed `0 %` is `true` — the
   * ticket says so explicitly, and the two are different facts: `0 %` is a
   * decision, an empty cell is an omission, and only the second one makes the
   * pre-mix line's price unreliable.
   *
   * Served per node by `GET /v1/formulas/{id}/premix-tree` and carried as-is by
   * `api/formula-premix.ts#toPremixNode` — never derived from `percentInPremix`.
   */
  percentageTyped: boolean
  /**
   * Whether this node IS its own pre-mix's QSP line (MP-691 AC15).
   *
   * True for at most one node per sibling set. The warning rule
   * (`lib/premix-rules.ts#premixLineWarningCause`) reads it twice: to leave the
   * QSP line out of the "no percentage" test — a QSP line has no typed share by
   * design — and to require one before reporting an over-filled pre-mix.
   *
   * Served per node, like `percentageTyped`, and carried as-is.
   */
  qspLine: boolean
  /**
   * The RAW MATERIAL's own code at the EDITING formula's site, null when it has
   * none there — and null on a nested pre-mix node, which is not a raw material
   * and has no site row at all.
   *
   * NOT the site's own code: the name is `RawMaterialSiteData.rawMaterialSiteCode`'s,
   * whose value it carries, for the reason that field documents at length
   * (repo-wide `siteCode` means the SITE's code, which is never null).
   *
   * IT IS WHAT SEPARATES AC4'S TWO SILENCES. "No `rawmaterial_site` row at this
   * site" and "a row whose price has not been filled in yet" are different facts
   * with different fixes, and the price triple alone cannot tell them apart —
   * both read as three nulls, because a material with no association still
   * answers one row with every site field null. `lib/composition-math.ts#priceOfNode`
   * therefore branches on THIS field, not on "all three prices null", so a (+)
   * detail row cannot contradict the raw-material row above it, which decides
   * the same question from the same value under the same name.
   */
  rawMaterialSiteCode: string | null
  pricePerKg: number | null
  currencyCode: string | null
  unitCode: string | null
  /**
   * The ingredient is marked "Not included" IN ITS OWN PRE-MIX (AC-E2).
   *
   * A DIFFERENT FACT FROM THE LINE'S OWN FLAG, which is why it lives on the node:
   * `FormulaLine.notIncluded` says the pre-mix line is excluded from THIS
   * formula's regulatory documents, while this says one ingredient inside that
   * pre-mix was excluded where the pre-mix itself is formulated. The read-only
   * (+) detail is the only place the second one can be read.
   */
  notIncluded: boolean
  /**
   * Where that exclusion applies, or null — the level recorded on the pre-mix's
   * own line, which is meaningful precisely because a pre-mix is a formula that
   * is itself a pre-mix (§5.3, AC11).
   */
  notIncludedLevel: NotIncludedLevel | null
  children: PremixIngredientNode[]
}

/**
 * A pre-mix's ingredients, priced for ONE industrial site — the site of the
 * formula being edited, NOT the pre-mix's own, because that is where the product
 * is made.
 *
 * `totalPercent` is carried AS ENTERED and is never normalised to 100: a pre-mix
 * does not have to total 100 %, its proportions are used as they are, and the
 * line shows a warning when it does not (AC5).
 */
export interface PremixTree {
  premixFormulaId: string
  code: string
  name: string
  industrialSiteId: string
  totalPercent: number
  /** How many levels of nesting this tree carries. At most 5 is allowed (AC6/AC8). */
  depth: number
  nodes: PremixIngredientNode[]
}

/**
 * The verdict on a pre-mix line's price per kg.
 *
 * A refusal is a VALUE, not an absence, so the row's Price cell and the cost
 * footer's excluded list read the same reason and cannot disagree about why a
 * line has no price (AC4).
 */
export type PremixLinePrice =
  | { priced: true; pricePerKg: number; currencyCode: string }
  | { priced: false; reason: string }

/**
 * The identity of a RAW MATERIAL the side panel was asked to show (MP-690).
 *
 * It is everything the panel's header needs, which is why opening the panel
 * issues no "get raw material by id" request: the grid row already holds the
 * commercial name and the code resolved for this formula's site, and the three
 * sections the panel composes fetch their own data from the id.
 *
 * DECLARED HERE RATHER THAN BESIDE `RawMaterialPanel`, since MP-691: this file
 * is the feature's lowest layer and imported by every other one, so a type it
 * reads from a `"use client"` component would point the bottom of the feature
 * at the top. `CompositionSidePanelSelection` below carries this shape
 * UNCHANGED — MP-690's panel behaviour is untouched by the move.
 */
export interface SelectedRawMaterial {
  id: string
  name: string
  /**
   * The code resolved for THIS formula's industrial site, or `""` for a material
   * with no code there — the state the grid's RM code cell reports as "No code
   * for this site", in which case the panel header shows no code chip.
   */
  code: string
}

/**
 * The identity of a FORMULA the side panel was asked to show (MP-691 AC14).
 *
 * It is what the panel's HEADER can render IMMEDIATELY, before its own reads
 * resolve — and the three AC14 triggers hold different amounts of it, which is
 * why three of the five fields may be `""`:
 *
 *   * the §4.5 alert's daughter rows hold all five (they are whole `Formula`s);
 *   * a composition LINE holds the id, the name and the code (`premixCode` /
 *     `premixName`) and no status and no site — `FormulaLine` carries neither;
 *   * a node of the (+) detail holds the id and the name only —
 *     `PremixIngredientNode` has no code, status or site either.
 *
 * So `code`, `status` and `industrialSiteName` mean "this trigger does not know",
 * and `FormulaSidePanel` fills them from the formula-by-id read it issues anyway.
 * NOTHING IS MOCKED for them and no backend field was added to carry them: the
 * panel reads the formula it is showing, which is the authority on all three.
 */
export interface SelectedFormula {
  id: string
  /** "" when the formula has no name; the panel then leads with its code. */
  name: string
  /** "" when the trigger does not hold it. */
  code: string
  /** The status CODE, resolved for display against the loaded statuses. "" when unknown. */
  status: FormulaStatus
  /** "" when the trigger does not hold it. */
  industrialSiteName: string
}

/**
 * What the Composition tab's ONE side-panel slot is showing (MP-691 AC14).
 *
 * ONE SLOT, ONE DRAWER, ONE RESERVED PAGE WIDTH: a raw material and a formula
 * can never be open at the same time, so this is a discriminated union rather
 * than two independent selections sitting beside each other. Opening either
 * replaces the other, which is what keeps `FormulaDescriptionPage`'s single
 * `xl:pr-[…]` reservation correct — two selections would need two reservations
 * and could reserve twice the width for one drawer.
 *
 * The raw-material variant carries MP-690's identity type UNCHANGED, so the
 * accepted raw-material panel behaviour is untouched by the widening.
 */
export type CompositionSidePanelSelection =
  | { kind: "raw-material"; material: SelectedRawMaterial }
  | { kind: "formula"; formula: SelectedFormula }
  | null

/** A formula's composition: its lines plus the reference weight they are weighed against. */
export interface FormulaComposition {
  formulaId: string
  /** Trial size in grams. Drives every "Qty to weigh" cell. */
  referenceWeightG: number
  lines: FormulaLine[]
}

/**
 * A partial edit of one composition row. The endpoint is a FULL replacement
 * (`PUT /v1/formulas/{id}/lines/{lineId}`), so `updateFormulaLine` merges
 * this into the row as last loaded; a field left out keeps its stored value.
 *
 * `lot` AND `batchId` ARE ONE PAIR. A patch naming either one replaces both: a
 * non-null `batchId` links the line to that batch and clears the typed lot
 * (AC21); otherwise `lot` is the typed text and the link is cleared (AC22). A
 * patch that changes `rawMaterialId` to a different material and names neither
 * clears both, since a lot belongs to one raw material.
 */
/**
 * MP-723 — the three free-text operating procedures of one formula.
 *
 * `""` MEANS NOT SET, so absence and emptiness are one state: a phase with no
 * procedure and a phase whose procedure was cleared render identically, and no
 * reader needs an `undefined` check. Text is UNBOUNDED (AC13), like
 * `Formula.notes` — there is no 255-character bound here.
 *
 * KEYED BY PHASE ID AND LINE ID, NEVER BY THE PHASE LABEL: the label is exactly
 * what AC6's rename changes, and a procedure must survive it.
 */
export interface FormulaProcedures {
  formulaId: string
  /** The whole formula's procedure (AC1). */
  general: string
  /** Phase id -> that phase's procedure (AC2). */
  byPhaseId: Record<string, string>
  /** Line id -> that line's instruction (AC3). */
  byLineId: Record<string, string>
}

/**
 * Outcome of AC6's phase rename. A refusal is a first-class result rather than a
 * thrown error, so the header row can show the rule's own message in place and
 * keep its input open — the same shape `UpdateFormulaLineResult` below uses.
 *
 * A RENAME CARRIES THE WHOLE COMPOSITION, exactly as `UpdateFormulaLineResult`
 * does, and for a reason the mock could not see: the label lives on the line
 * rows (`FormulaLine.phase`), the line endpoint is a full replacement that
 * resends that label, and the server moves a line whose submitted label does not
 * match its phase's. So a rename whose answer is discarded leaves every line of
 * the phase holding the PRE-rename label, and the next percentage edit recreates
 * the old phase and deletes the renamed one — with its operating procedure on it.
 * The caller must adopt this composition; there is no display-only overlay.
 */
export type PhaseRenameResult =
  | { outcome: "renamed"; composition: FormulaComposition }
  | { outcome: "refused"; message: string }

export interface UpdateFormulaLinePatch {
  rawMaterialId?: string | null
  phase?: string
  percentage?: number | null
  isQsp?: boolean
  /** The typed lot; "" for none. */
  lot?: string
  /** The batch to link, or null to unlink. */
  batchId?: string | null
  /**
   * The pre-mix to reference, or null to clear the reference (MP-691).
   *
   * Naming this REPLACES WHAT THE LINE POINTS AT: a non-null value makes it a
   * pre-mix line and clears its raw material; null gives it back to the raw
   * material. A patch naming both this and `rawMaterialId` is the AC7 swap —
   * exactly one reference survives it.
   */
  premixFormulaId?: string | null
  notIncluded?: boolean
  /** Required by AC11 when `notIncluded` is set true on a pre-mix formula's line. */
  notIncludedLevel?: NotIncludedLevel | null
}

/**
 * Outcome of a row edit. A refusal is a first-class result rather than a thrown
 * error, so the grid can surface the rule's message and revert the cell instead
 * of showing a generic failure.
 */
export type UpdateFormulaLineResult =
  | { outcome: "updated"; composition: FormulaComposition }
  | { outcome: "refused"; message: string }

/**
 * Outcome of a reference-weight write. The SAME shape as
 * `UpdateFormulaLineResult` and for the same reason: an out-of-range weight and
 * the composition lock are server rules with a message the footer has to
 * show and a draft it has to put back — not generic failures. Named separately
 * rather than reused so the two can diverge with their endpoints.
 */
export type UpdateReferenceWeightResult =
  | { outcome: "updated"; composition: FormulaComposition }
  | { outcome: "refused"; message: string }
