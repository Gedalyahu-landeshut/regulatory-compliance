// src/domains/formulation/features/projects/pages/projects-dashboard-page.tsx
"use client"

import * as React from "react"
import { Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { useProjectsList } from "../hooks/use-projects-list"
import { ProjectsPageTabs } from "../components/projects-page-tabs"
import { CreateProjectDialog } from "../components/create-project-dialog"

export function ProjectsDashboardPage() {
  // One shared list instance for the grid AND the create dialog, so the optimistic
  // prepend keeps working. The Create button lives in the page header so it's
  // available from both the My Work and All Projects tabs (MP-607).
  const projectsList = useProjectsList()
  const [createOpen, setCreateOpen] = React.useState(false)

  return (
    <div className="mx-auto w-full max-w-[1400px] space-y-4 p-6">
      {/* Top header */}
      <div className="flex items-center justify-between">
        <h1 className="text-xl font-bold tracking-tight text-slate-900">
          Projects
        </h1>
        <div className="flex items-center gap-2">
          {/* Search/filter affordances live inside each tab (MP-642) — the header
              had a non-functional Search button, removed here. */}
          <Button size="sm" className="gap-1.5" onClick={() => setCreateOpen(true)}>
            <Plus className="h-4 w-4" aria-hidden />
            Create
          </Button>
        </div>
      </div>

      <ProjectsPageTabs projectsList={projectsList} />

      <CreateProjectDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        projectsList={projectsList}
        navigateOnSuccess
      />
    </div>
  )
}
