// src/domains/formulation/features/variants/description/pages/variant-description-page.tsx
"use client"

import * as React from "react"
import { useParams } from "next/navigation"
import { FlaskConical } from "lucide-react"
import { EmptyState } from "@/shared/components/states"
import { useVariantDescription } from "../hooks/use-variant-description"
import { VariantDescriptionHeader } from "../components/variant-description-header"
import { VariantDescriptionTabs } from "../components/variant-description-tabs"
import { EditVariantDialog } from "../../components/edit-variant-dialog"
import { DeleteVariantDialog } from "../../components/delete-variant-dialog"

export function VariantDescriptionPage() {
  const params = useParams<{ id: string; variantId: string }>()
  const variantId = params.variantId
  const desc = useVariantDescription(variantId)
  const [editing, setEditing] = React.useState(false)
  const [deleting, setDeleting] = React.useState(false)

  if (desc.notFound) {
    return (
      <div className="p-10">
        <EmptyState
          icon={FlaskConical}
          title="Variant not found"
          description="This variant may have been deleted or moved. Go back to the project to see the current variants."
        />
      </div>
    )
  }
  if (desc.error) return <div className="p-8 text-sm text-red-600">Couldn&apos;t load variant: {desc.error.message}</div>
  if (desc.loading || !desc.variant || !desc.project) return <div className="p-8 text-sm text-slate-500">Loading variant…</div>

  return (
    <div className="flex flex-1 flex-col bg-slate-50">
      <VariantDescriptionHeader
        variant={desc.variant}
        project={desc.project}
        statuses={desc.statuses}
        indexInProject={desc.indexInProject}
        total={desc.siblings.length}
        prevHref={desc.prevHref}
        nextHref={desc.nextHref}
        onEdit={() => setEditing(true)}
        onDelete={() => setDeleting(true)}
      />
      <VariantDescriptionTabs
        variant={desc.variant}
        statuses={desc.statuses}
        onEdit={() => setEditing(true)}
      />
      <EditVariantDialog
        open={editing}
        onOpenChange={setEditing}
        variant={desc.variant}
        existing={desc.siblings}
        onSubmit={desc.save}
      />
      <DeleteVariantDialog
        open={deleting}
        onOpenChange={setDeleting}
        variant={desc.variant}
        onConfirm={async (_v) => { await desc.remove() }}
      />
    </div>
  )
}
