"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Table, TableBody, TableHead, TableHeader, TableRow } from "@/shared/ui/table"
import { CreateVariantDialog } from "@/domains/formulation/features/variants/components/create-variant-dialog"
import type { Variant } from "@/domains/formulation/features/variants/types"
import { CreateFormulaForVariantDialog } from "@/domains/formulation/features/formulas/components/create-formula-for-variant-dialog"
import { useVariantsByProject } from "../../../hooks/use-variants-by-project"
import type { Project, ProjectSummary } from "../../../../types"
import { VariantRow } from "./variant-row"

interface VariantsCardProps {
  project: Project
}

const HEAD_CLASS = "px-3 py-2 text-[11px] font-semibold uppercase tracking-wide text-slate-500"

/**
 * The project's variants as a plain table (MP-693 §A), replacing the seven-lane
 * formula-status Kanban: six of those lanes were permanently empty and every
 * variant piled into the seventh, off-screen right.
 *
 * Attribute columns are adaptive — Shade / Texture / Fragrance each render only
 * if at least one variant of THIS project carries a value, because they
 * genuinely do not apply to every client.
 */
export function VariantsCard({ project }: VariantsCardProps) {
  const { variants, statuses, loading, error, create } = useVariantsByProject(project.id)
  const [createVariantOpen, setCreateVariantOpen] = React.useState(false)
  const [creatingFormulaFor, setCreatingFormulaFor] = React.useState<Variant | null>(null)

  const showShade = React.useMemo(() => variants.some((v) => v.shade.trim() !== ""), [variants])
  const showTexture = React.useMemo(() => variants.some((v) => v.texture.trim() !== ""), [variants])
  const showFragrance = React.useMemo(
    () => variants.some((v) => v.fragrance.trim() !== ""),
    [variants],
  )

  // Locked, read-only project entry for the create-variant dialog's (disabled)
  // project combobox — it needs a matching `ProjectSummary` to render the
  // project's code/name instead of the placeholder. The milestone counts aren't
  // shown while the combobox is disabled, so they aren't fetched separately.
  const lockedProjectSummary: ProjectSummary = {
    id: project.id,
    name: project.name,
    code: project.code,
    brandId: project.brandId,
    brandName: project.brandName,
    projectStatusId: project.projectStatusId,
    projectStatusName: project.projectStatusName,
    variantsCount: variants.length,
    firstTeamMemberName: project.team[0]?.displayName ?? null,
    additionalTeamMemberCount: Math.max(0, project.team.length - 1),
    targetLaunchDate: project.targetLaunchDate,
    isLate: project.isLate,
    doneMilestonesCount: 0,
    totalMilestonesCount: 0,
    currentMilestoneLabel: null,
  }

  return (
    <Card className="border-slate-200 bg-white shadow-sm">
      <CardHeader className="flex flex-row items-center justify-between gap-2">
        <CardTitle className="text-base">Variants</CardTitle>
        <Button size="sm" onClick={() => setCreateVariantOpen(true)}>
          <Plus className="mr-1.5 h-3.5 w-3.5" /> New Variant
        </Button>
      </CardHeader>
      <CardContent>
        {error ? (
          <div className="text-sm text-red-600">Couldn&apos;t load variants: {error.message}</div>
        ) : loading ? (
          <div className="text-sm text-slate-500">Loading variants…</div>
        ) : variants.length === 0 ? (
          <div className="rounded-md border border-dashed border-slate-200 bg-slate-50/60 p-6 text-center text-sm text-slate-500">
            No variants yet.
          </div>
        ) : (
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className={HEAD_CLASS}>Variant</TableHead>
                {showShade ? <TableHead className={HEAD_CLASS}>Shade</TableHead> : null}
                {showTexture ? <TableHead className={HEAD_CLASS}>Texture</TableHead> : null}
                {showFragrance ? <TableHead className={HEAD_CLASS}>Fragrance</TableHead> : null}
                <TableHead className={HEAD_CLASS}>Formulas</TableHead>
                <TableHead className={HEAD_CLASS}>Latest formula</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {variants.map((v) => (
                <VariantRow
                  key={v.id}
                  variant={v}
                  statuses={statuses}
                  showShade={showShade}
                  showTexture={showTexture}
                  showFragrance={showFragrance}
                  onCreateFormula={setCreatingFormulaFor}
                />
              ))}
            </TableBody>
          </Table>
        )}
      </CardContent>
      <CreateVariantDialog
        open={createVariantOpen}
        onOpenChange={setCreateVariantOpen}
        projects={[lockedProjectSummary]}
        existing={variants}
        lockedProjectId={project.id}
        onCreate={create}
        navigateOnSuccess
      />
      {creatingFormulaFor ? (
        <CreateFormulaForVariantDialog
          open
          onOpenChange={(o) => { if (!o) setCreatingFormulaFor(null) }}
          variant={creatingFormulaFor}
        />
      ) : null}
    </Card>
  )
}
