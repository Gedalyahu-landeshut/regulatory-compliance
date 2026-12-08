// src/domains/formulation/features/projects/components/projects-page-tabs.tsx
"use client"

import * as React from "react"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { AllProjectsTab } from "./all-projects-tab"
import { MyWorkTab } from "../my-work/components/my-work-tab"
import type { useProjectsList } from "../hooks/use-projects-list"

interface ProjectsPageTabsProps {
  projectsList: ReturnType<typeof useProjectsList>
}

export function ProjectsPageTabs({ projectsList }: ProjectsPageTabsProps) {
  // My Work is the default landing tab per the spec (MP-605).
  return (
    <Tabs defaultValue="my-work" className="w-full">
      <TabsList>
        <TabsTrigger value="my-work">My Work</TabsTrigger>
        <TabsTrigger value="all">All Projects</TabsTrigger>
      </TabsList>

      <TabsContent value="my-work" className="pt-4">
        <MyWorkTab projectsList={projectsList} />
      </TabsContent>

      <TabsContent value="all" className="pt-4">
        <AllProjectsTab projectsList={projectsList} />
      </TabsContent>
    </Tabs>
  )
}
