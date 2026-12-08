// src/domains/formulation/features/variants/types/index.ts

/**
 * The Variant's most recently created Formula (MP-693), or `null` when it has
 * none. "Latest" is the greatest `createdAt`, WHATEVER the status: a validated
 * formula never outranks a newer draft. Which formula is in production is
 * answered on the Formulas tab (MP-687) and deliberately nowhere else.
 *
 * `status` is the FORMULAS module's status CODE (e.g. "VALIDATED_ACTIVE"), not
 * a label — presentation resolves against the fetched status reference list via
 * `features/formulas/lib/formula-status.ts#formulaStatusMeta`. The Variants
 * module no longer defines a formula-status vocabulary of its own: MP-693
 * deleted it, because real Formula statuses were not among its seven keys and
 * the lookup would have returned `undefined` the moment real data arrived.
 */
export interface VariantLatestFormula {
  /** Needed to link to `/formulation/formulas/{id}` from every surface. */
  id: string
  /** FULL code, e.g. "PRJ5234MA-1.06" — never the bare "-1.06" suffix. */
  code: string
  /** Optional free-text formula name. "" when unset. */
  name: string
  /** The formula's status CODE. */
  status: string
  /**
   * The FORMULA's creation date (ISO date-time) — not the Variant's. `""` when
   * the served `createdDate` is null, which the backend allows for a row
   * written by a system operation (its audit columns are nullable by design);
   * the surface that renders it omits the field rather than formatting `""`.
   */
  createdAt: string
}

export interface Variant {
  // Real fields (MP-610, MP-693) — served by VariantResponse (id, projectId,
  // name, code, shade, description, texture, fragrance, color, latestFormula,
  // totalFormulas, createdDate, modifiedDate, createdBy, modifiedBy).
  // `api/variants.ts` maps the DTO onto this shape.
  id: string
  projectId: string
  code: string                          // globally unique; suggested as `${projectCode}-${N}`
  name: string                          // unique within parent project

  // Own attributes (editable on detail page) — real
  description: string                   // free text, may be ""
  shade: string                         // free text, may be ""
  colourHex: string                     // real (MP-631) — "" = no colour (backend `color: null`);
                                         // else 6-digit hex like "#1a1a1a" (renders the swatch)
  texture: string                       // free text, may be ""
  fragrance: string                     // free text, may be ""

  // Formula-derived (MP-693), served by `VariantResponse` and computed there at
  // read time from the formula table — backed by no column. `totalFormulas` is
  // always exact: it is counted per variant, so unlike the client-side join it
  // replaced there is no page that can truncate it, and no "unknown" state to
  // represent. `totalFormulas: 0` with `latestFormula: null` means the variant
  // has no formula, full stop — which is why `DeleteVariantDialog` and
  // `EditVariantForm` can gate on the count alone.
  totalFormulas: number
  latestFormula: VariantLatestFormula | null

  // Estimated cost per kg of `latestFormula` (MP-729), computed by the server at
  // read time from the formula's lines and its site's raw-material prices, in the
  // currency most of those lines are priced in (no conversion). Both are null, or
  // both set: null when the variant has no formula or none of its lines can be
  // priced.
  estCostPerKg: number | null
  estCostCurrencyCode: string | null

  // STILL STUBBED: `batchCount` awaits the lab-batch level; `regAlertMarket` has
  // no owner yet.
  //
  // Two fields were DELETED from here rather than left stubbed, because both
  // were permanently dead and their UI read as real data:
  //   - `rejectedFormulas` (hard-stubbed 0) — the two "N rejected" pills could
  //     never render, and rejected formulas are listed individually on the
  //     Formulas tab (MP-687). No aggregate count is wanted.
  //   - `formulatorId` (hard-stubbed "") — it powered a filter that matched
  //     nothing and a header caption that never appeared. "Formulator" is a
  //     Project-team concept; it can return as a real Variant field once a
  //     variant -> project-team relation exists.
  batchCount: number
  regAlertMarket: string | null         // ISO-ish code ("CN", "EU", ...) or null

  // Audit — real, mapped from VariantResponse's createdDate/modifiedDate/
  // createdBy/modifiedBy (ZonedDateTime → ISO string on the wire).
  createdAt: string                     // ISO date-time
  createdBy: string                     // user id
  updatedAt: string                     // ISO date-time
  updatedBy: string                     // user id
}

/**
 * Variants-list filter model. Two criteria were deliberately removed by MP-693
 * and must not come back as a filter or a sort until they have a real source:
 *  - formula status — the Formulas list answers that question better, and the
 *    one here matched nothing at all.
 *  - formulator — `Variant.formulatorId` was hard-stubbed to "", so every
 *    selection returned zero rows. It may return once a real variant ->
 *    project-team relation exists.
 */
export interface VariantFilters {
  search: string                        // matches code + name
  projectId: string | null
  brandId: string | null
  // Advanced
  productTypeId: string | null
  lastModifiedFrom: string | null       // ISO yyyy-mm-dd
  lastModifiedTo: string | null         // ISO yyyy-mm-dd
}

export const EMPTY_VARIANT_FILTERS: VariantFilters = {
  search: "",
  projectId: null,
  brandId: null,
  productTypeId: null,
  lastModifiedFrom: null,
  lastModifiedTo: null,
}

export interface CreateVariantInput {
  projectId: string
  name: string
  code: string
  shade: string                         // "" allowed
  description: string                   // "" allowed
}

export interface UpdateVariantInput {
  name: string
  code: string
  description: string
  shade: string
  colourHex: string                     // "" = no colour; else 6-digit hex. `""` DOES clear a
                                         // previously-set colour: `api/variants.ts#updateVariant`
                                         // always sends `color` explicitly, and the backend's
                                         // `Optional<String>` treats an explicit `""` as the
                                         // "clear" sentinel (an omitted key means "don't change").
  texture: string
  fragrance: string
}
