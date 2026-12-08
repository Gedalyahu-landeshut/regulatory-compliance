"use client"

import { useState, useEffect } from "react"
import { toast } from "sonner"

import type { ImpurityRestriction, RestrictionList } from "../types"
import { getRestrictionLists, createRestrictionList } from "../api/restriction-lists"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Label } from "@/shared/ui/label"
import { RestrictionsMultiSelect } from "./restrictions-multi-select"

interface SimplifiedRestrictionsViewProps {
  restrictions: ImpurityRestriction[]
  onAdd: (restrictionList: string) => void
  onRemove: (restrictionId: string) => void
}

export function SimplifiedRestrictionsView({
  restrictions,
  onAdd,
  onRemove,
}: SimplifiedRestrictionsViewProps) {
  const [availableRestrictionLists, setAvailableRestrictionLists] = useState<RestrictionList[]>([])
  const [loading, setLoading] = useState(true)

  // Fetch restriction lists from backend on mount
  useEffect(() => {
    const fetchRestrictionLists = async () => {
      try {
        setLoading(true)
        const response = await getRestrictionLists()
        setAvailableRestrictionLists(response.content)
      } catch (error) {
        console.error("Failed to fetch restriction lists:", error)
        toast.error("Failed to load restriction lists")
      } finally {
        setLoading(false)
      }
    }
    fetchRestrictionLists()
  }, [])

  // Get assigned restriction list IDs (UUIDs)
  const assignedRestrictionIds = restrictions.map((r) => r.restrictionList.id)

  const handleMultiSelectChange = (selectedValues: string[]) => {
    const currentValues = new Set(assignedRestrictionIds)
    const newValues = new Set(selectedValues)

    // Find added restrictions (by ID)
    for (const value of newValues) {
      if (!currentValues.has(value)) {
        onAdd(value) // value is restrictionListId (UUID)
      }
    }

    // Find removed restrictions
    for (const value of currentValues) {
      if (!newValues.has(value)) {
        const restrictionToRemove = restrictions.find(
          (r) => r.restrictionList.id === value
        )
        if (restrictionToRemove) {
          onRemove(restrictionToRemove.id)
        }
      }
    }
  }

  const handleCreateCustom = async (value: string) => {
    if (value.trim()) {
      const trimmed = value.trim()

      // Check if name already exists
      const existingList = availableRestrictionLists.find(
        (list) => list.name.toLowerCase() === trimmed.toLowerCase()
      )

      if (existingList) {
        toast.error(`Restriction list "${trimmed}" already exists`)
        return
      }

      try {
        // 1. Create restriction list in backend first
        const createdList = await createRestrictionList({
          name: trimmed,
          description: null,
        })

        // 2. Add to available lists for future selections
        setAvailableRestrictionLists((prev) => [...prev, createdList])

        // 3. Assign it to the impurity
        onAdd(createdList.id) // Pass the UUID id

        toast.success(`Created and assigned "${createdList.name}" restriction list`)
      } catch (error) {
        console.error("Failed to create restriction list:", error)
        toast.error("Failed to create restriction list")
      }
    }
  }

  return (
    <div className="space-y-4">
      <Card>
        <CardHeader>
          <CardTitle>Regulatory Restrictions</CardTitle>
          <CardDescription>
            Select restriction lists that apply to this impurity. For detailed
            configuration (concentration, applications), use Advanced mode.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-6">
          {/* MultiSelect for Restrictions */}
          <div>
            {loading ? (
              <div className="text-sm text-muted-foreground">Loading restriction lists...</div>
            ) : (
              <RestrictionsMultiSelect
                options={availableRestrictionLists.map((restrictionList) => ({
                  value: restrictionList.id,
                  label: restrictionList.name,
                  description: restrictionList.description,
                }))}
                selected={assignedRestrictionIds}
                onChange={handleMultiSelectChange}
                onCreateCustom={handleCreateCustom}
                placeholder="Select restriction lists or type to create..."
                searchPlaceholder="Search or type to create new..."
                emptyText="No restrictions found"
              />
            )}
          </div>
        </CardContent>
      </Card>
    </div>
  )
}
