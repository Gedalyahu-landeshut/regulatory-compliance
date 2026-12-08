"use client"

import * as React from "react"
import { Pencil } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { MOCK_BLACKLISTS_REF } from "../../../../lib/mock-data"
import { BlackListsCardForm } from "./black-lists-card-form"

interface BlackListsCardProps {
  disabled?: boolean
  onEditingChange?: (editing: boolean) => void
}

/**
 * Black lists applied to the project. Still a mock (MP-729 AC5): the choice lives in this
 * card's state only — it is not sent to the server and is lost when the page reloads.
 */
// TODO(MP-15): replace with the Blacklist Module lists
export function BlackListsCard({ disabled, onEditingChange }: BlackListsCardProps) {
  const [editing, setEditing] = React.useState(false)
  const [blacklistIds, setBlacklistIds] = React.useState<string[]>([])
  React.useEffect(() => { onEditingChange?.(editing) }, [editing, onEditingChange])

  const selected = MOCK_BLACKLISTS_REF.filter((b) => blacklistIds.includes(b.id))

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Black lists</CardTitle>
        {!editing ? (
          <Button variant="outline" size="sm" disabled={disabled} onClick={() => setEditing(true)}>
            <Pencil className="mr-1.5 h-3.5 w-3.5" /> Edit
          </Button>
        ) : null}
      </CardHeader>
      <CardContent>
        {editing ? (
          <BlackListsCardForm
            initial={blacklistIds}
            onSubmit={(ids) => {
              setBlacklistIds(ids)
              setEditing(false)
            }}
            onCancel={() => setEditing(false)}
          />
        ) : selected.length === 0 ? (
          <span className="text-sm text-slate-400">Not applied</span>
        ) : (
          <div className="flex flex-wrap gap-1.5">
            {selected.map((b) => (
              <span key={b.id} className="inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[11px] font-medium text-slate-700">
                {b.name}
              </span>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  )
}
