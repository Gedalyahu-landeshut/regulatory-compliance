// src/domains/formulation/features/projects/description/components/project-description-tabs.tsx
"use client"

import * as React from "react"
import { useSearchParams } from "next/navigation"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import type { Project } from "../../types"
import type { UseProjectDescriptionReturn } from "../hooks/use-project-description"
import { OverviewTab } from "./overview/overview-tab"
import { BriefRegulatoryTab } from "./brief-regulatory/brief-regulatory-tab"
import { TeamPricingTab } from "./team-pricing/team-pricing-tab"

const VALID_TABS = ["overview", "brief", "team"] as const
type TabValue = (typeof VALID_TABS)[number]

interface ProjectDescriptionTabsProps {
  project: Project
  /** Single shared `useProjectDescription` instance from the page — mutators write to
   *  this one `project` state, so every tab sees the same data after a mutation. */
  description: UseProjectDescriptionReturn
}

export function ProjectDescriptionTabs({ project, description }: ProjectDescriptionTabsProps) {
  const searchParams = useSearchParams()
  const initial = (searchParams.get("tab") ?? "overview") as TabValue
  const [value, setValue] = React.useState<TabValue>(
    VALID_TABS.includes(initial) ? initial : "overview",
  )

  const onChange = (next: string) => {
    const v = (VALID_TABS.includes(next as TabValue) ? next : "overview") as TabValue
    setValue(v)
    const url = new URL(window.location.href)
    url.searchParams.set("tab", v)
    window.history.replaceState({}, "", url.toString())
  }

  return (
    <Tabs value={value} onValueChange={onChange} className="w-full">
      <TabsList>
        <TabsTrigger value="overview">Overview</TabsTrigger>
        <TabsTrigger value="brief">Brief & Regulatory</TabsTrigger>
        <TabsTrigger value="team">Team & Pricing</TabsTrigger>
      </TabsList>

      <TabsContent value="overview" className="pt-4">
        <OverviewTab project={project} description={description} />
      </TabsContent>

      <TabsContent value="brief" className="pt-4">
        <BriefRegulatoryTab project={project} description={description} />
      </TabsContent>

      <TabsContent value="team" className="pt-4">
        <TeamPricingTab project={project} description={description} />
      </TabsContent>
    </Tabs>
  )
}
