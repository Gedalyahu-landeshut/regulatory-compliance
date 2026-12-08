"use client"

/**
 * ClassificationCard Component - Refactored for Immediate Save
 *
 * Manages substance classification, family, and allergen group assignments.
 * Features immediate save on change (no Save button), Edit/Cancel pattern.
 *
 * Field Layout (2-column grid):
 * - Left: Classification (1-to-1, combobox)
 * - Right: Allergen Group (1-to-1, combobox) - **MOVED from bottom**
 * - Below grid (full-width): Families (many-to-many, MultiCombobox) - **MOVED from right, CHANGED to multi-select**
 *
 * Backend Endpoints:
 * - /v1/substances/{substanceId}/classification (1-to-1: POST/PUT/DELETE)
 * - /v1/substances/{substanceId}/allergen-group-assignments (1-to-1 via assign/remove)
 * - /v1/substances/{substanceId}/family (many-to-many: PUT with bulk replace)
 */

import React, { useState, useMemo } from "react"
import { Edit, Check, ChevronsUpDown, Lock } from "lucide-react"

import { useSubstanceClass } from "@/domains/substances/hooks/description/classification-card/use-classification"
import { useFamily } from "@/domains/substances/hooks/description/family-card/use-family"
import { useAllergenGroups } from "@/domains/substances/hooks/description/allergen-groups-card/use-allergen-groups"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Separator } from "@/shared/ui/separator"
import { Label } from "@/shared/ui/label"
import { Badge } from "@/shared/ui/badge"
import { LockedCardOverlay } from "../locked-card-overlay"
import {
  Popover,
  PopoverTrigger,
  PopoverContent,
} from "@/shared/ui/popover"
import {
  Command,
  CommandInput,
  CommandEmpty,
  CommandList,
  CommandGroup,
  CommandItem,
} from "@/shared/ui/command"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { cn } from "@/shared/lib/utils"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

interface ClassificationCardProps {
  substanceId: string
}

export function ClassificationCard({ substanceId }: ClassificationCardProps) {
  const isNewSubstance = substanceId === "new"

  // Data management hooks
  const {
    availableSubstanceClasses,
    selectedSubstanceClassId,
    substanceClassAssignment,
    loading: substanceClassLoading,
    update: updateSubstanceClass,
  } = useSubstanceClass(substanceId)

  const {
    availableFamilies,
    selectedFamilyIds,
    substanceFamilyAssignments,
    loading: familyLoading,
    updateAll: updateFamilyAssignments,
  } = useFamily(substanceId)

  const {
    availableGroups,
    selectedAllergenGroupId,
    substanceAllergenGroup,
    loading: allergenGroupLoading,
    update: updateAllergenGroup,
  } = useAllergenGroups(substanceId)

  // UI state
  const [isEditing, setIsEditing] = useState(false)

  // Form state (local selections for optimistic UI during edit)
  // Initialize directly from hook data (Pattern 1: Initialize state directly)
  const [selectedSubstanceClassForForm, setSelectedSubstanceClassForForm] = useState<string>("")
  const [selectedAllergenGroupForForm, setSelectedAllergenGroupForForm] = useState<string>("")
  const [selectedFamiliesForForm, setSelectedFamiliesForForm] = useState<string[]>([])

  // Popover states
  const [substanceClassPopoverOpen, setSubstanceClassPopoverOpen] = useState(false)
  const [allergenGroupPopoverOpen, setAllergenGroupPopoverOpen] = useState(false)

  // Derive display values based on editing state (Pattern 3: Derive state)
  const displaySubstanceClass = isEditing ? selectedSubstanceClassForForm : (selectedSubstanceClassId || "")
  const displayAllergenGroup = isEditing ? selectedAllergenGroupForForm : (selectedAllergenGroupId || "")
  const displayFamilies = isEditing ? selectedFamiliesForForm : selectedFamilyIds

  // Loading state
  const loading = substanceClassLoading || familyLoading || allergenGroupLoading

  // Audit trail data (from first available assignment)
  const audit = useMemo(() =>
    substanceClassAssignment || substanceAllergenGroup || (substanceFamilyAssignments.length > 0 ? substanceFamilyAssignments[0] : null),
    [substanceClassAssignment, substanceAllergenGroup, substanceFamilyAssignments]
  )

  if (loading) {
    return <CardSkeleton />
  }

  // Handle entering edit mode - sync form state from hook data
  const handleStartEditing = () => {
    setSelectedSubstanceClassForForm(selectedSubstanceClassId || "")
    setSelectedAllergenGroupForForm(selectedAllergenGroupId || "")
    setSelectedFamiliesForForm(selectedFamilyIds)
    setIsEditing(true)
  }

  // Handle immediate save for substance class
  const handleSubstanceClassChange = async (substanceClassId: string) => {
    try {
      setSelectedSubstanceClassForForm(substanceClassId)
      await updateSubstanceClass(substanceClassId)
      setSubstanceClassPopoverOpen(false)
    } catch (error) {
      // Revert on error (toast shown by hook)
      setSelectedSubstanceClassForForm(selectedSubstanceClassId || "")
    }
  }

  // Handle immediate save for allergen group
  const handleAllergenGroupChange = async (groupId: string) => {
    try {
      setSelectedAllergenGroupForForm(groupId)
      await updateAllergenGroup(groupId)
      setAllergenGroupPopoverOpen(false)
    } catch (error) {
      // Revert on error (toast shown by hook)
      setSelectedAllergenGroupForForm(selectedAllergenGroupId || "")
    }
  }

  // Handle immediate save for families (bulk replace)
  const handleFamiliesChange = async (familyIds: string[]) => {
    try {
      setSelectedFamiliesForForm(familyIds)
      await updateFamilyAssignments(familyIds)
    } catch (error) {
      // Revert on error (toast shown by hook)
      setSelectedFamiliesForForm(selectedFamilyIds)
    }
  }

  // Handle cancel - revert form state and exit edit mode
  const handleCancel = () => {
    setSelectedSubstanceClassForForm(selectedSubstanceClassId || "")
    setSelectedAllergenGroupForForm(selectedAllergenGroupId || "")
    setSelectedFamiliesForForm(selectedFamilyIds)
    setSubstanceClassPopoverOpen(false)
    setAllergenGroupPopoverOpen(false)
    setIsEditing(false)
  }

  return (
    <LockedCardOverlay isLocked={isNewSubstance}>
      <Card className="border-slate-200 bg-white shadow-sm">
        <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-3">
          <div className="flex items-center gap-2">
            {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
            <CardTitle className="text-base font-semibold">Classification</CardTitle>
          </div>
          {isEditing ? (
            <Button
              variant="default"
              size="sm"
              onClick={() => setIsEditing(false)}
              className="h-8"
              disabled={isNewSubstance}
            >
              <Check className="mr-1.5 h-3.5 w-3.5" />
              Done
            </Button>
          ) : (
            <Button
              variant="outline"
              size="sm"
              onClick={handleStartEditing}
              className="h-8"
              disabled={isNewSubstance}
            >
              <Edit className="mr-1.5 h-3.5 w-3.5" />
              Edit
            </Button>
          )}
        </CardHeader>

      <CardContent className="space-y-4">
        {/* 2-column grid for Classification and Allergen Group */}
        <div className="grid gap-4 md:grid-cols-2">
          {/* Left Column: Substance Class (1-to-1) */}
          <div className="space-y-2">
            <Label className="text-sm font-medium">Class</Label>
            {isEditing ? (
              <Popover open={substanceClassPopoverOpen} onOpenChange={setSubstanceClassPopoverOpen}>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    role="combobox"
                    className="w-full justify-between"
                  >
                    {displaySubstanceClass
                      ? availableSubstanceClasses.find((c) => c.id === displaySubstanceClass)?.name
                      : "Select class..."}
                    <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-[300px] p-0">
                  <Command>
                    <CommandInput placeholder="Search class..." />
                    <CommandEmpty>No class found.</CommandEmpty>
                    <CommandList>
                      <CommandGroup>
                        {availableSubstanceClasses.map((substanceClass) => (
                          <CommandItem
                            key={substanceClass.id}
                            value={substanceClass.name}
                            onSelect={() => handleSubstanceClassChange(substanceClass.id)}
                          >
                            <Check
                              className={cn(
                                "mr-2 h-4 w-4",
                                displaySubstanceClass === substanceClass.id ? "opacity-100" : "opacity-0"
                              )}
                            />
                            {substanceClass.name}
                          </CommandItem>
                        ))}
                      </CommandGroup>
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
            ) : selectedSubstanceClassId ? (
              <Badge variant="secondary">
                {availableSubstanceClasses.find((c) => c.id === selectedSubstanceClassId)?.name}
              </Badge>
            ) : (
              <span className="text-sm text-muted-foreground italic">—</span>
            )}
          </div>

          {/* Right Column: Allergen Group (1-to-1) - MOVED from bottom */}
          <div className="space-y-2">
            <Label className="text-sm font-medium">Allergen Group</Label>
            {isEditing ? (
              <Popover open={allergenGroupPopoverOpen} onOpenChange={setAllergenGroupPopoverOpen}>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    role="combobox"
                    className="w-full justify-between"
                  >
                    {displayAllergenGroup
                      ? availableGroups.find((g) => g.id === displayAllergenGroup)?.name
                      : "Select allergen group..."}
                    <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-[300px] p-0">
                  <Command>
                    <CommandInput placeholder="Search allergen group..." />
                    <CommandEmpty>No allergen group found.</CommandEmpty>
                    <CommandList>
                      <CommandGroup>
                        {availableGroups.map((group) => (
                          <CommandItem
                            key={group.id}
                            value={group.name}
                            onSelect={() => handleAllergenGroupChange(group.id)}
                          >
                            <Check
                              className={cn(
                                "mr-2 h-4 w-4",
                                displayAllergenGroup === group.id ? "opacity-100" : "opacity-0"
                              )}
                            />
                            {group.name}
                          </CommandItem>
                        ))}
                      </CommandGroup>
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
            ) : selectedAllergenGroupId ? (
              <Badge variant="secondary">
                {availableGroups.find((g) => g.id === selectedAllergenGroupId)?.name}
              </Badge>
            ) : (
              <span className="text-sm text-muted-foreground italic">—</span>
            )}
          </div>
        </div>

        {/* Below grid: Families (many-to-many) - MOVED from right column, CHANGED to multi-select */}
        <div className="space-y-2">
          <Label className="text-sm font-medium">
            Families {selectedFamilyIds.length > 0 && `(${selectedFamilyIds.length})`}
          </Label>
          {isEditing ? (
            <MultiCombobox
              options={availableFamilies.map((family) => ({
                label: family.name,
                value: family.id,
                active: family.active,
              }))}
              value={displayFamilies}
              onValueChange={handleFamiliesChange}
              placeholder="Select families..."
              searchPlaceholder="Search families..."
            />
          ) : (
            <div className="text-sm">
              {selectedFamilyIds.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {selectedFamilyIds.map((id) => {
                    const family = availableFamilies.find((f) => f.id === id)
                    return family ? (
                      <Badge key={id} variant="outline">
                        {family.name}
                      </Badge>
                    ) : null
                  })}
                </div>
              ) : (
                <span className="text-muted-foreground italic">—</span>
              )}
            </div>
          )}
        </div>


        {/* Audit Trail */}
        {!isEditing && audit && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={audit.createdDate}
                createdBy={audit.createdBy}
                modifiedAt={audit.modifiedDate}
                modifiedBy={audit.modifiedBy}
              />
            </div>
          </>
        )}
      </CardContent>
    </Card>
    </LockedCardOverlay>
  )
}
