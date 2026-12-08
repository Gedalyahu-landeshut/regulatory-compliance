// src/domains/formulation/features/projects/lib/project-detail-fields.ts
//
// Constants and formatters for the project detail cards saved by MP-729
// (Brief, Regulatory, Pricing, Samples, Attachments).

/** Largest file the server accepts (`spring.servlet.multipart.max-file-size: 25MB`). */
export const MAX_ATTACHMENT_BYTES = 25 * 1024 * 1024

/** Unit type of the sample quantity unit, matched on the code (never the name). */
export const SAMPLE_QUANTITY_UNIT_TYPE_CODE = "COUNT"

/** Unit type of the bulk weight unit, matched on the code (never the name). */
export const BULK_WEIGHT_UNIT_TYPE_CODE = "WEIGHT"

/** Longest brief text the server accepts (`UpdateProjectRequest.BRIEF_TEXT_MAX_LENGTH`). */
export const BRIEF_TEXT_MAX_LENGTH = 10_000

/**
 * Shown in an edit form when its option list failed to load. Cancel then Edit re-runs the
 * load (`use-project-field-options.ts` loads each time the card enters edit mode).
 */
export const OPTIONS_LOAD_ERROR = "Could not load the list. Cancel and edit again to retry."

/** "1.2 MB", "340 KB", "12 B". */
export function formatFileSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${Math.round(bytes / 1024)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

/**
 * Formats an amount in the given currency with `Intl.NumberFormat`. Without a currency,
 * or with a code `Intl` does not know, it falls back to the number followed by the code.
 */
export function formatMoney(value: number, currencyCode: string | null): string {
  if (currencyCode) {
    try {
      return new Intl.NumberFormat(undefined, {
        style: "currency",
        currency: currencyCode,
        maximumFractionDigits: 2,
      }).format(value)
    } catch {
      return `${value.toFixed(2)} ${currencyCode}`
    }
  }
  return value.toFixed(2)
}
