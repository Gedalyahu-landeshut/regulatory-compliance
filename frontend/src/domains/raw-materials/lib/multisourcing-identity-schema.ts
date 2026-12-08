/**
 * A Multisourcing group's editable identity — the zod bounds, in one place (MP-701, AC-E2 / AC-E3)
 *
 * Group **Code**, **Name** and **Comment** are accepted on two surfaces: the create dialog (at
 * creation) and the group identity card (afterwards). The criteria require the two to accept exactly
 * the same values, so the bounds live here and both import them. Copying `max(150, …)` into the
 * second surface is how the two would silently drift apart — and the layer that disagreed would be
 * the one the user happened to be standing on.
 *
 * **Group Code is here since the PO decision of 2026-10-10** (AC-E2 as replaced), which makes it
 * editable from the identity card. It had previously been declared in the create dialog alone,
 * because it was the only place a code could be entered. The bounds themselves did not change:
 * mandatory, **no imposed format** — no regex, any text — and at most 50 characters.
 *
 * What this module does **not** own is **uniqueness**: a code already held by another group, active
 * or inactive, in any letter case, is a data-layer refusal (`DUPLICATE_GROUP_CODE`), not a zod rule,
 * because zod cannot see the other groups. Both surfaces render that refusal on the Group Code
 * field.
 *
 * `.trim()` comes **first** in each chain: in zod 4 the chaining order is the execution order, so
 * `.trim().max(n)` measures the trimmed value while `.max(n).trim()` would measure the raw one —
 * and `.trim().min(1)` rejects a whitespace-only code while `.min(1).trim()` would accept it.
 *
 * Blank is a legal value for Name and Comment — neither has a `.min(1)`. Both are optional, and
 * clearing one is the documented way to unset it; the api layer maps a trimmed empty string to
 * `null`. Group Code is the exception: a group always has one, so it is `.min(1)` and never `null`.
 *
 * The numbers are the backend's Jakarta Validation bounds too (`@NotBlank @Size(max = 50)` /
 * `@Size(max = 150)` / `@Size(max = 500)`), named in the `updateGroupIdentity` and `createGroup`
 * swap markers so the two layers cannot disagree about what is acceptable.
 */

import * as z from "zod"

/**
 * Module-local on purpose. The three numbers are read by the zod chains below them and by nothing
 * else in `frontend/src`; exporting them would make them wiring placeholders, which root
 * `CLAUDE.md` forbids. The *schemas* are what the two surfaces import, and they carry the bounds.
 */
const GROUP_CODE_MAX_LENGTH = 50
const GROUP_NAME_MAX_LENGTH = 150
const GROUP_COMMENT_MAX_LENGTH = 500

/**
 * Mandatory, no imposed format, at most 50 characters (AC-E2 as replaced).
 *
 * The two messages are the ones the create dialog has always shown; they are shared rather than
 * re-typed so that creating and editing a code refuse identically.
 */
export const groupCodeFieldSchema = z
  .string()
  .trim()
  .min(1, "Group Code is required")
  .max(GROUP_CODE_MAX_LENGTH, "Group Code must be 50 characters or fewer")

export const groupNameFieldSchema = z
  .string()
  .trim()
  .max(GROUP_NAME_MAX_LENGTH, "Group Name must be 150 characters or fewer")

export const groupCommentFieldSchema = z
  .string()
  .trim()
  .max(GROUP_COMMENT_MAX_LENGTH, "Comment must be 500 characters or fewer")

/**
 * The identity form's schema: the three editable fields and nothing else.
 *
 * Name and Comment stay **strings** in the form even though `UpdateGroupIdentityRequest` types them
 * nullable — a `null` value would make the `Input` / `Textarea` uncontrolled. The empty string is
 * the form's representation of "cleared", and the mapping to `null` happens once, in the api layer
 * (`updateGroupIdentity` / `createGroup`); the identity card passes the strings through unchanged.
 *
 * `code` is required here, not optional: the field is mandatory and a group always has one, so
 * there is no "cleared" state to represent.
 */
export const groupIdentitySchema = z.object({
  code: groupCodeFieldSchema,
  name: groupNameFieldSchema.optional(),
  comment: groupCommentFieldSchema.optional(),
})

export type GroupIdentityFormValues = z.infer<typeof groupIdentitySchema>
