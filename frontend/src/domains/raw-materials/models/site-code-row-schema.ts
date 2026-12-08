import * as z from "zod"

/**
 * Validation for one editable Sites & Suppliers row.
 *
 * MP-656: Currency and Price Unit are mandatory as soon as a Standard Price is entered, and
 * optional when it is not. Mirrors the server-side rule in RawmaterialSiteService — the server
 * is authoritative; this exists so the user sees which field is at fault before the request goes out.
 *
 * The price is bounded here on all three axes the server bounds it on — it must be `>= 0`,
 * `<= 999999.9999`, and carry at most 4 decimal places — so each is reported on the
 * `pricePerUnit` field instead of coming back as a toast from a rejected request.
 *
 * Those three mirror `@DecimalMin(value = "0.0000")` + `@Digits(integer = 6, fraction = 4)` on
 * `pricePerUnit` in the backend's `CreateRawmaterialSiteRequest` and
 * `UpdateRawmaterialSiteRequest`, which in turn mirror the `numeric(10,4)` column. **The
 * fraction bound and the backend's `@Digits` must move together**: the server rounds nothing, so
 * loosening this check re-opens the 400, and tightening the annotation without touching this file
 * puts the user back to learning about a rejected value only after submitting.
 *
 * A fourth check has no server counterpart: the text must look like a plain decimal number.
 * `Number()` also reads the other JavaScript numeric literals, so a pasted `0x10` would be sent as
 * the number 16 — a price the server has every reason to accept, because by then nothing about it
 * says "typo". That one is the client's alone; see `PLAIN_DECIMAL_PATTERN`.
 *
 * The RM Code is bounded on length for the same reason the price is bounded on magnitude — the
 * column is `varchar(100)` and over-running it is a rejection the field can report first. See
 * `MAX_CODE_LENGTH`, and note its server counterpart sits on the entity, not on the request DTO.
 *
 * Every field is a string because the row is edited through <Input> and <Select>. pricePerUnit is
 * converted to a number on the write path by `handleSave` in
 * `hooks/code-pricing/use-site-codes-table.ts`. (The read path converts separately for display —
 * `Number(association.pricePerUnit).toFixed(2)` in `site-code-table-row.tsx`.)
 *
 * Lives in `models/` rather than beside the table so the hooks layer can consume it without
 * importing from `features/` (which would invert Page → Hook → API).
 */
/**
 * Largest value `rawmaterial_site.price_per_unit` can hold.
 *
 * The column is `numeric(10,4)` — declared in
 * `backend/applications/regplatform-core/src/main/resources/db/migration/V002__Create_Application_Tables.sql:761`
 * and never altered since (V010 only adds `supplier_company_id` and `currency_code` to the table).
 * Precision 10 with scale 4 leaves 6 integer digits, so the storable range is
 * -999999.9999 … 999999.9999; anything outside it is a Postgres `numeric field overflow`,
 * which surfaces as an unhandled 500 rather than a field error.
 *
 * This is also the server's integer-digit rule restated as a magnitude. `@Digits(integer = 6)`
 * caps the integer part at 6 digits, i.e. at 999999 — so for a non-negative value with at most 4
 * decimals, "more than 6 integer digits" and "greater than 999999.9999" reject exactly the same
 * numbers. Worked case: `1234567.5` has 7 integer digits, so the annotation rejects it, and it is
 * also `> 999999.9999`, so this check rejects it. The two agree.
 */
const MAX_PRICE_PER_UNIT = 999999.9999

/**
 * Most decimal places the server accepts for `price_per_unit` — the `fraction = 4` half of
 * `@Digits(integer = 6, fraction = 4)`, which matches the scale of the `numeric(10,4)` column.
 *
 * Postgres would round a longer fraction rather than error, but the server never gets that far:
 * Bean Validation rejects `1.00001` with a 400 before it reaches the database. So this bound is
 * the annotation's, not the column's, and it must be kept in step with the annotation.
 */
const MAX_PRICE_FRACTION_DIGITS = 4

/**
 * The text shapes a price may be written in: an optional `+`/`-`, then digits with an optional
 * decimal point and fraction, or a bare fraction. `7`, `+1.5`, `-1`, `2.` and `.5` all pass — the
 * forms a person actually types, including the half-finished ones. `.` alone does not, and neither
 * does anything with a separator, a letter or a base prefix in it.
 *
 * `Number()` is far more permissive than this, because it reads every JavaScript numeric literal:
 * `Number("0x10")` is 16, `Number("1e3")` is 1000, `Number("0b11")` is 3, `Number("0o17")` is 15
 * and `Number("Infinity")` is `Infinity`. The first four are finite, non-negative and inside the
 * bounds below, so without this pattern a pasted `0x10` saves as a standard price of **16** without
 * a word of complaint — the same defect class as the comma decimal, a value the user did not intend
 * written silently. The bound control is `<Input type="text" inputMode="decimal">` on purpose (see
 * the NaN arm below), so nothing upstream filters these out and this pattern is the only guard.
 *
 * This one is client-side only: there is no matching server rule, because by the time `0x10` has
 * become the number `16` the request is indistinguishable from a genuine price of 16.
 */
const PLAIN_DECIMAL_PATTERN = /^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/

/**
 * Longest RM Code `rawmaterial_site.rawmaterial_code` can hold.
 *
 * The column is `character varying(100)` — declared in
 * `backend/applications/regplatform-core/src/main/resources/db/migration/V002__Create_Application_Tables.sql:762`
 * — and the entity restates it as `@Column(name = "rawmaterial_code", length = 100)` +
 * `@Size(max = 100, …)` on `RawmaterialSite.rawmaterialCode`.
 *
 * **The server-side counterpart is the entity, not the request DTO.** Neither
 * `CreateRawmaterialSiteRequest` nor `UpdateRawmaterialSiteRequest` carries `@Size` on
 * `rawmaterialCode`, so a 101-character code is not rejected at the controller boundary: it is
 * caught on flush by the entity's `@Size`, whose message is a hardcoded English string
 * ("Rawmaterial code must not exceed 100 characters") rather than an i18n key. That is why this
 * check exists — so the length lands on the field like every other MP-656 rule instead of
 * arriving as a toast from a rejected request.
 *
 * Measured against the TRIMMED code, because `handleSave` in
 * `hooks/code-pricing/use-site-codes-table.ts` sends `values.code.trim()` — the trimmed string is
 * what the column has to hold.
 */
const MAX_CODE_LENGTH = 100

/**
 * Decimal places the value carries once it is on the wire.
 *
 * `handleSave` sends `Number(pricePerUnit)`, so what the server parses into a `BigDecimal` is the
 * number's own string form — not the raw text typed. Counting from `toString()` therefore measures
 * the request rather than the input: a typed `"1.5000"` becomes the number `1.5`, whose string form
 * is `"1.5"`, so it counts as 1 decimal; and a value small enough that JavaScript renders it in
 * exponent form (`0.0000001` → `"1e-7"`) counts as 7, not 0.
 *
 * **The server does not count the same way.** Hibernate Validator's `DigitsValidatorForNumber`
 * calls `stripTrailingZeros()` only on the branch that has to build a `BigDecimal` from some other
 * `Number`; `pricePerUnit` is declared `BigDecimal` in both `CreateRawmaterialSiteRequest` and
 * `UpdateRawmaterialSiteRequest`, so the value is taken as-is and the fraction length is plain
 * `scale()`. Server-side, `1.5000` is FOUR decimals — it passes because four is the limit, not
 * because anything stripped it.
 *
 * The two counts agree **for this UI** only because `Number()` drops the trailing zeros before the
 * request is serialised, so the server never receives them. They do not agree for a direct API
 * consumer: `{"pricePerUnit": 1.50000}` deserialises to `scale = 5` and earns a 400 that the
 * browser client cannot produce. This function does not predict that case and is not meant to.
 */
function fractionDigitCount(value: number): number {
  const text = value.toString()
  const exponentIndex = text.indexOf("e")
  const mantissa = exponentIndex === -1 ? text : text.slice(0, exponentIndex)
  const exponent = exponentIndex === -1 ? 0 : Number(text.slice(exponentIndex + 1))

  const pointIndex = mantissa.indexOf(".")
  const decimals = pointIndex === -1 ? 0 : mantissa.length - pointIndex - 1

  // A negative exponent shifts the point right (1e-7 → 7 decimals); a positive one absorbs
  // decimals (1.5e21 → none). Clamped, because it can absorb more than there are.
  return Math.max(0, decimals - exponent)
}

export const siteCodeRowSchema = z
  .object({
    code: z.string(),
    pricePerUnit: z.string(),
    currencyCode: z.string(),
    unitId: z.string(),
    supplierCompanyId: z.string(),
  })
  .superRefine((values, ctx) => {
    const code = values.code.trim()
    const price = values.pricePerUnit.trim()

    // A wholly empty row is still allowed through: `handleSave` cancels the edit silently,
    // which is the pre-MP-656 behaviour for a blank RM Code (Decision 4). But a row that
    // carries a price, currency, unit or supplier and NO code would be discarded just as
    // silently, so the code is required as soon as anything else is filled in.
    const hasAnyOtherValue =
      price !== "" ||
      values.currencyCode !== "" ||
      values.unitId !== "" ||
      values.supplierCompanyId !== ""

    if (code === "" && hasAnyOtherValue) {
      ctx.addIssue({
        code: "custom",
        path: ["code"],
        message: "RM Code is required when any other field is filled",
      })
    }

    // Bound the code the way the column bounds it. Independent of the emptiness check above —
    // the two can never fire together — and independent of the price arms below, so an
    // over-long code is reported even on a row that carries no price at all.
    if (code.length > MAX_CODE_LENGTH) {
      ctx.addIssue({
        code: "custom",
        path: ["code"],
        message: `RM Code must not exceed ${MAX_CODE_LENGTH} characters`,
      })
    }

    if (price === "") return

    // The bound control is <Input type="text" inputMode="decimal">, not type="number": a
    // number input sanitises its value to "" or a valid float, which would make this guard
    // unreachable AND turn a pasted comma decimal ("1,5") into an empty — silently priceless — row.
    const priceValue = Number(price)

    if (Number.isNaN(priceValue)) {
      ctx.addIssue({
        code: "custom",
        path: ["pricePerUnit"],
        message: "Enter a valid number",
      })
      return
    }

    // Bound the value the way the server bounds it — `>= 0`, `<= MAX_PRICE_PER_UNIT`, at most
    // MAX_PRICE_FRACTION_DIGITS decimals — plus the client-only shape check. Zero is allowed on
    // purpose — a free sample is a real price — so only a value BELOW zero is rejected. The arms
    // are exclusive so exactly one message lands on the field; a value only reaches the precision
    // arm once it is already a plain decimal and in range (999999.99999 breaks both rules and
    // reports the range one).
    //
    // The negative arm comes FIRST, ahead of the shape check, so a negative value always reports
    // "cannot be negative": `-1e3` breaks both rules, and the sign is the one the user has to act
    // on. A plain `-5` matches PLAIN_DECIMAL_PATTERN anyway (the sign is allowed), so it would
    // reach this message under either order — the ordering only settles the values that break both.
    //
    // Unlike the NaN arm above none of these returns: the price is still a number, so the currency
    // and unit remain required and are reported in the same pass.
    if (priceValue < 0) {
      ctx.addIssue({
        code: "custom",
        path: ["pricePerUnit"],
        message: "Price cannot be negative",
      })
    } else if (!PLAIN_DECIMAL_PATTERN.test(price)) {
      ctx.addIssue({
        code: "custom",
        path: ["pricePerUnit"],
        message: "Price must be a plain decimal number",
      })
    } else if (priceValue > MAX_PRICE_PER_UNIT) {
      ctx.addIssue({
        code: "custom",
        path: ["pricePerUnit"],
        message: `Price must not exceed ${MAX_PRICE_PER_UNIT}`,
      })
    } else if (fractionDigitCount(priceValue) > MAX_PRICE_FRACTION_DIGITS) {
      ctx.addIssue({
        code: "custom",
        path: ["pricePerUnit"],
        message: `Price must have at most ${MAX_PRICE_FRACTION_DIGITS} decimal places`,
      })
    }

    if (values.currencyCode === "") {
      ctx.addIssue({
        code: "custom",
        path: ["currencyCode"],
        message: "Required when a standard price is set",
      })
    }

    if (values.unitId === "") {
      ctx.addIssue({
        code: "custom",
        path: ["unitId"],
        message: "Required when a standard price is set",
      })
    }
  })

export type SiteCodeRowValues = z.infer<typeof siteCodeRowSchema>

export const EMPTY_SITE_CODE_ROW: SiteCodeRowValues = {
  code: "",
  pricePerUnit: "",
  currencyCode: "",
  unitId: "",
  supplierCompanyId: "",
}
