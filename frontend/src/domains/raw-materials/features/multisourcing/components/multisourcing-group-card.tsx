"use client"

/**
 * Multisourcing — the group identity card (MP-701)
 *
 * The **one** place a group's identity is rendered, on both surfaces that show one:
 *
 *  - **state B**, the group this raw material belongs to, with the way out (`onLeaveClick`);
 *  - the **All groups catalog's** dialog, where the group shown is not necessarily one this
 *    material belongs to — so there is no leave action there, and `onLeaveClick` is optional for
 *    exactly that reason.
 *
 * Pure UI: it fetches nothing and decides nothing. `onSaveIdentity` is the container's write.
 *
 * **Read mode is unchanged from the delivered card** (AC7): the code in bold, the Name block
 * *absent* rather than blank when unset, the Comment block likewise, the member count, and Leave
 * Group when a handler is given. Edit mode (AC-E1) is strictly additive and opt-in via `editable`.
 *
 * **Group Code is editable in edit mode** (AC-E2 as replaced by the PO decision of 2026-10-10;
 * earlier revisions rendered it read-only on every surface). It is mandatory, has **no imposed
 * format** and is bound to the same zod field the create dialog uses, so the two surfaces accept
 * exactly the same values. Uniqueness is not a zod rule — zod cannot see the other groups — so a
 * code already held by another group comes back from the data layer as a `DUPLICATE_GROUP_CODE`
 * refusal and is rendered **on the Group Code field**, exactly where the create dialog puts it, and
 * **not** repeated in the card's inline notice below the fields.
 *
 * Name and Comment may be cleared (AC-E3) — the empty string the form holds becomes `null` on the
 * way out. Group Code may not: a group always has one.
 *
 * Deliberately **not** here: the side-by-side comparison of the other members and the sourcing
 * priority a user could set between them. Both are MP-703, and this card shows a member *count*
 * rather than a member list so that nothing here implies an order.
 */

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Hash, Loader2, LogOut, Pencil } from "lucide-react"

import { Button } from "@/shared/ui/button"
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"

import {
  groupIdentitySchema,
  type GroupIdentityFormValues,
} from "@/domains/raw-materials/lib/multisourcing-identity-schema"
import { isMultisourcingRuleError } from "@/domains/raw-materials/lib/multisourcing-rule-error"
import type {
  MultisourcingGroupSummary,
  UpdateGroupIdentityRequest,
} from "@/domains/raw-materials/types/multisourcing"

interface MultisourcingGroupCardProps {
  /**
   * The *summary* shape, not `MultisourcingGroup`: code, name, comment and member count are
   * everything this card renders. `MultisourcingGroup` extends it, and a
   * `MultisourcingGroupCatalogEntry` is structurally one too, so state B and the catalog both feed
   * this card directly — no mapping step, and no field invented to satisfy a wider type.
   */
  group: MultisourcingGroupSummary
  /** Omitted by the catalog dialog: a group this material is not in has nothing to leave. */
  onLeaveClick?: () => void
  leaving?: boolean
  /**
   * Opt-in edit mode (AC-E1). The read-mode *fields* are unchanged; `editable` (with
   * `onSaveIdentity`) adds only the Edit action to the read-mode action row.
   */
  editable?: boolean
  /**
   * True only while *this* card's save is in flight. The container derives it from the identity
   * hook's `savingGroupId`, so the other identity surface's spinner cannot appear here.
   */
  saving?: boolean
  /**
   * **This group's** refused save, rendered with the form still open on the user's values. A
   * duplicate Group Code goes on the Group Code field instead (see the module comment), so it is
   * not repeated here.
   */
  saveError?: Error | null
  onSaveIdentity?: (request: UpdateGroupIdentityRequest) => Promise<void>
}

/**
 * The form holds strings; `null` would make the `Input`/`Textarea` uncontrolled. `code` is never
 * null to begin with — a group always has one.
 */
function toFormValues(group: MultisourcingGroupSummary): GroupIdentityFormValues {
  return { code: group.code, name: group.name ?? "", comment: group.comment ?? "" }
}

/**
 * The three fields this card writes, as one comparable value.
 *
 * A key rather than the `group` object: the container hands this card a fresh object on most of its
 * renders, so comparing references would fire on renders that changed nothing. Member count,
 * `active` and the id are deliberately out — none of them is a value the form holds, and a member
 * joining the group must not disturb someone editing its name.
 */
function identityKeyOf(group: MultisourcingGroupSummary): string {
  return JSON.stringify([group.code, group.name, group.comment])
}

export function MultisourcingGroupCard({
  group,
  onLeaveClick,
  leaving = false,
  editable = false,
  saving = false,
  saveError = null,
  onSaveIdentity,
}: MultisourcingGroupCardProps) {
  const [editing, setEditing] = React.useState(false)

  /**
   * Whether *this* card has tried to save during the current edit session.
   *
   * `saveError` is now keyed to the group being written, so the *other* surface's failure can no
   * longer appear here. This flag covers what remains: a refusal kept from an **earlier edit
   * session on this same group** — fail, Cancel, Edit again — which would otherwise greet the
   * reopened form as a reason for a save it has not attempted yet.
   */
  const [attempted, setAttempted] = React.useState(false)

  const form = useForm<GroupIdentityFormValues>({
    resolver: zodResolver(groupIdentitySchema),
    defaultValues: toFormValues(group),
  })

  /**
   * The identity the open form was seeded from, so that a group changed **under** an open form can
   * never be resubmitted with values the write has already superseded.
   *
   * Both identity surfaces can be mounted at once — the catalog dialog opens over state B — and
   * `handleSaveSelectedIdentity` calls `applyGroup` when the group edited from the catalog *is* this
   * raw material's own. So this card's `group` prop can change while its form sits open on the
   * values it was seeded with at `handleEditClick`. Saving then would re-send the Code, Name and
   * Comment the dialog has just replaced, and the data layer would **accept** it: the duplicate
   * check excludes the group being edited, so the code the dialog vacated has no holder, the revert
   * succeeds, and the identity hook toasts it as a success.
   *
   * Leaving edit mode is the honest outcome rather than re-seeding the inputs: the card is now
   * showing a group whose values the user never typed, so there is nothing of theirs to preserve.
   * The state is adjusted **during render** — React's documented alternative to a synchronising
   * effect, and the same reason the form is seeded on the Edit click instead of being kept in step
   * by one. A refusal on *this* card does not trigger it: a refused save calls no `applyGroup`, so
   * the prop does not move and the form stays open on the user's text.
   */
  const renderedIdentity = identityKeyOf(group)
  const [seededIdentity, setSeededIdentity] = React.useState(renderedIdentity)

  if (editing && seededIdentity !== renderedIdentity) {
    setSeededIdentity(renderedIdentity)
    setAttempted(false)
    setEditing(false)
  }

  const hasName = Boolean(group.name && group.name.trim())
  const hasComment = Boolean(group.comment && group.comment.trim())
  const canEdit = editable && Boolean(onSaveIdentity)

  /**
   * A duplicate Group Code is already on the Group Code field (`form.setError` in `onSubmit`), so
   * the inline notice below the fields skips it rather than saying the same thing twice. Derived
   * during render from the error itself — a second piece of state tracking "where did the last
   * failure go" is how the two would get out of step.
   */
  const duplicateCodeRefusal =
    isMultisourcingRuleError(saveError) && saveError.code === "DUPLICATE_GROUP_CODE"

  // The form is seeded from the group when edit mode opens, not synchronised to it by an effect:
  // deriving state in an effect is how a stale value or a render loop gets in, and there is exactly
  // one moment at which these values matter.
  const handleEditClick = React.useCallback(() => {
    form.reset(toFormValues(group))
    // The baseline the guard above compares against: whatever is on screen at the moment the form
    // opens. Without it, a prop change that happened while the card sat in read mode would close
    // the form on its first render.
    setSeededIdentity(identityKeyOf(group))
    setAttempted(false)
    setEditing(true)
  }, [form, group])

  const handleCancel = React.useCallback(() => {
    form.reset(toFormValues(group))
    setAttempted(false)
    setEditing(false)
  }, [form, group])

  const onSubmit = React.useCallback(
    async (values: GroupIdentityFormValues) => {
      if (!onSaveIdentity) return
      setAttempted(true)
      try {
        // Blank clears the field (AC-E3). The trim is zod's, and the blank → `null` mapping is the
        // api layer's alone (`updateGroupIdentity`), so the card passes the strings through as
        // they are; only an absent field becomes `null` here, to fit the request type. `code` is
        // never absent — the schema makes it mandatory.
        await onSaveIdentity({
          code: values.code,
          name: values.name ?? null,
          comment: values.comment ?? null,
        })
        setEditing(false)
      } catch (err) {
        // Staying in edit mode keeps the user's text either way. A duplicate Group Code is placed
        // on its field, exactly as the create dialog places it; anything else is already on
        // `saveError` and renders in the notice below the fields.
        if (isMultisourcingRuleError(err) && err.code === "DUPLICATE_GROUP_CODE") {
          form.setError("code", { type: "manual", message: err.message })
        }
      }
    },
    [form, onSaveIdentity]
  )

  return (
    <div className="space-y-4">
      {/* A `<div>`, not a `<form>`: the house rule is that the submit affordance lives in the
          card's own action row (below), triggered through `form.handleSubmit`. */}
      <Form {...form}>
        <div className="space-y-4">
          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
            {/* AC-E2 (as replaced 2026-10-10): editable, and an input **only** in edit mode. Read
                mode is the delivered block, unchanged — the code in bold, which AC7 requires. */}
            {editing ? (
              <FormField
                control={form.control}
                name="code"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 transition-colors hover:bg-slate-100/50">
                      {/* `FormLabel`, not a `<p>`: it is the documented card-field template, and it
                          carries `data-error` — so a refused Group Code (the duplicate) turns its
                          own label destructive. The flex classes and the icon are the read-mode
                          block's, kept so the two modes stay visually identical. */}
                      <FormLabel className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-slate-600">
                        <Hash className="h-3.5 w-3.5" />
                        Group Code <span className="text-destructive">*</span>
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Input {...field} autoComplete="off" placeholder="e.g. MSG-0042" />
                        </div>
                      </FormControl>
                    </div>
                    {/* Where a duplicate lands — the same placement as the create dialog. */}
                    <FormMessage />
                  </FormItem>
                )}
              />
            ) : (
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <p className="flex items-center gap-1.5 text-xs font-medium uppercase tracking-wide text-slate-600">
                  <Hash className="h-3.5 w-3.5" />
                  Group Code
                </p>
                <p className="mt-2 text-base font-bold text-slate-900">{group.code}</p>
              </div>
            )}

            {/* AC7: in read mode the name block is absent — not blank — when the group has no
                name. In edit mode it is always present, or the name could never be set. */}
            {editing ? (
              <FormField
                control={form.control}
                name="name"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 transition-colors hover:bg-slate-100/50">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Group Name
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Input
                            {...field}
                            value={field.value ?? ""}
                            placeholder="e.g. Glycerin 99.5% equivalents"
                          />
                        </div>
                      </FormControl>
                    </div>
                    <FormMessage />
                  </FormItem>
                )}
              />
            ) : (
              hasName && (
                <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                  <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                    Group Name
                  </p>
                  <p className="mt-2 text-sm font-semibold text-slate-900">{group.name}</p>
                </div>
              )
            )}
          </div>

          {editing ? (
            <FormField
              control={form.control}
              name="comment"
              render={({ field }) => (
                <FormItem>
                  <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 transition-colors hover:bg-slate-100/50">
                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                      Comment
                    </FormLabel>
                    <FormControl>
                      <div className="mt-2">
                        <Textarea
                          {...field}
                          value={field.value ?? ""}
                          rows={3}
                          className="resize-none"
                        />
                      </div>
                    </FormControl>
                  </div>
                  <FormMessage />
                </FormItem>
              )}
            />
          ) : (
            hasComment && (
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <p className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Comment
                </p>
                <p className="mt-2 whitespace-pre-wrap text-sm text-slate-600">{group.comment}</p>
              </div>
            )
          )}

          {editing && attempted && saveError && !duplicateCodeRefusal && (
            <p className="text-sm text-destructive" role="alert">
              {saveError.message}
            </p>
          )}
        </div>
      </Form>

      <div className="flex flex-wrap items-center justify-between gap-3">
        <p className="text-sm text-slate-500">
          {group.memberCount === 1
            ? "1 raw material in this group"
            : `${group.memberCount} raw materials in this group`}
        </p>

        <div className="flex flex-wrap items-center gap-2">
          {editing ? (
            <>
              <Button variant="outline" onClick={handleCancel} disabled={saving}>
                Cancel
              </Button>
              <Button onClick={form.handleSubmit(onSubmit)} disabled={saving}>
                {saving && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                Save
              </Button>
            </>
          ) : (
            <>
              {canEdit && (
                <Button variant="outline" onClick={handleEditClick}>
                  <Pencil className="mr-2 h-4 w-4" />
                  Edit
                </Button>
              )}
              {onLeaveClick && (
                <Button variant="outline" onClick={onLeaveClick} disabled={leaving}>
                  <LogOut className="mr-2 h-4 w-4" />
                  Leave Group
                </Button>
              )}
            </>
          )}
        </div>
      </div>
    </div>
  )
}
