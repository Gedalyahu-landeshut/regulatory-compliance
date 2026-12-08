// src/domains/formulation/features/projects/hooks/use-project-reference-data.ts
"use client"

import * as React from "react"
import {
  listBrands,
  listLabs,
  listMilestoneStatuses,
  listMilestoneTemplates,
  listProductTypes,
  listRinseStatuses,
  listStatuses,
  listSubcontractors,
  listTeamMembers,
} from "../api/projects"
import type {
  Brand,
  Lab,
  MilestoneStatus,
  MilestoneTemplate,
  ProductType,
  ProjectStatus,
  RinseStatus,
  Subcontractor,
  TeamMember,
} from "../types"

export interface UseProjectReferenceDataReturn {
  brands: Brand[]
  labs: Lab[]
  subcontractors: Subcontractor[]
  productTypes: ProductType[]
  teamMembers: TeamMember[]
  statuses: ProjectStatus[]
  rinseStatuses: RinseStatus[]
  milestoneStatuses: MilestoneStatus[]
  milestoneTemplates: MilestoneTemplate[]
  loading: boolean
  error: Error | null
}

/**
 * Loads only the project *reference* lists (brands / labs / subcontractors /
 * product types / team members / statuses / active milestone templates) — NOT the
 * project catalog and NOT the client-side filtering.
 *
 * Leaf components that just need a dropdown (e.g. the Lab & team card) consume this
 * directly instead of the heavier `useProjectsList`, which also loads + filters the
 * whole catalog and owns create/update mutations. `useProjectsList` composes this so
 * the All Projects grid keeps identical behaviour.
 */
export function useProjectReferenceData(): UseProjectReferenceDataReturn {
  const [brands, setBrands] = React.useState<Brand[]>([])
  const [labs, setLabs] = React.useState<Lab[]>([])
  const [subcontractors, setSubcontractors] = React.useState<Subcontractor[]>([])
  const [productTypes, setProductTypes] = React.useState<ProductType[]>([])
  const [teamMembers, setTeamMembers] = React.useState<TeamMember[]>([])
  const [statuses, setStatuses] = React.useState<ProjectStatus[]>([])
  const [rinseStatuses, setRinseStatuses] = React.useState<RinseStatus[]>([])
  const [milestoneStatuses, setMilestoneStatuses] = React.useState<MilestoneStatus[]>([])
  const [milestoneTemplates, setMilestoneTemplates] = React.useState<
    MilestoneTemplate[]
  >([])
  const [loading, setLoading] = React.useState(true)
  const [error, setError] = React.useState<Error | null>(null)

  React.useEffect(() => {
    let cancelled = false
    ;(async () => {
      try {
        const [b, l, sc, pt, tm, st, rs, ms, mt] = await Promise.all([
          listBrands(),
          listLabs(),
          listSubcontractors(),
          listProductTypes(),
          listTeamMembers(),
          listStatuses(),
          listRinseStatuses(),
          listMilestoneStatuses(),
          listMilestoneTemplates({ activeOnly: true }),
        ])
        if (cancelled) return
        setBrands(b)
        setLabs(l)
        setSubcontractors(sc)
        setProductTypes(pt)
        setTeamMembers(tm)
        setStatuses(st)
        setRinseStatuses(rs)
        setMilestoneStatuses(ms)
        setMilestoneTemplates(mt)
      } catch (err) {
        if (cancelled) return
        setError(
          err instanceof Error ? err : new Error("Failed to load reference data"),
        )
      } finally {
        if (!cancelled) setLoading(false)
      }
    })()
    return () => {
      cancelled = true
    }
  }, [])

  return {
    brands,
    labs,
    subcontractors,
    productTypes,
    teamMembers,
    statuses,
    rinseStatuses,
    milestoneStatuses,
    milestoneTemplates,
    loading,
    error,
  }
}
