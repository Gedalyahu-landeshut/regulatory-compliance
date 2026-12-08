"use client"

/**
 * FunctionsCard Component - Redesigned with Inline Editing
 *
 * Follows ClassificationCard pattern with:
 * - Inline view/edit mode toggle (no dialog)
 * - Immediate save on selection change
 * - 2-column grid: Primary Function (1-to-1) + Regulatory Inventories (many-to-many)
 * - Popover + Command for primary function selection
 * - MultiCombobox for inventory multi-select
 * - Cancel button to revert changes and exit edit mode
 */

import React, { useState } from "react"
import { Edit, X, Loader2, Lock } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Label } from "@/shared/ui/label"
import { Separator } from "@/shared/ui/separator"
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
  CommandGroup,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import { MultiCombobox } from "@/shared/ui/multi-combobox"
import { Check, ChevronsUpDown } from "lucide-react"
import { cn } from "@/shared/lib/utils"
import { useSubstanceFunction } from "@/domains/substances/hooks/use-substance-function"
import { useFunctionInventories } from "@/domains/substances/hooks/use-function-inventories"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

interface FunctionsCardProps {
  substanceId: string
}

export function FunctionsCard({ substanceId }: FunctionsCardProps) {
  const isNewSubstance = substanceId === "new"

  // Primary function management (1-to-1)
  const {
    availableFunctions,
    functionsLoading,
    assignment,
    assignFunction,
    removeFunction,
  } = useSubstanceFunction(substanceId)

  // Inventory management (many-to-many)
  const {
    availableInventories,
    inventoriesLoading,
    assignments: inventoryAssignments,
    assignedInventoryIds,
    updateInventories,
  } = useFunctionInventories(substanceId)

  // UI State
  const [isEditing, setIsEditing] = useState(false)
  const [primaryFunctionPopoverOpen, setPrimaryFunctionPopoverOpen] = useState(false)

  // Form state (local, temporary until saved)
  const [selectedPrimaryFunctionForForm, setSelectedPrimaryFunctionForForm] = useState("")
  const [selectedInventoriesForForm, setSelectedInventoriesForForm] = useState<string[]>([])

  // Handle entering edit mode - sync form state from hook data (Pattern: Event handler sync)
  const handleStartEditing = () => {
    setSelectedPrimaryFunctionForForm(assignment?.functionId || "")
    setSelectedInventoriesForForm(inventoryAssignments.map((a) => a.inventoryId))
    setIsEditing(true)
  }

  // Handle primary function change (immediate save)
  const handlePrimaryFunctionChange = async (functionId: string) => {
    try {
      setSelectedPrimaryFunctionForForm(functionId) // Optimistic update

      if (functionId) {
        await assignFunction(functionId)
      } else {
        await removeFunction()
      }

      setPrimaryFunctionPopoverOpen(false)
    } catch (error) {
      // Revert on error (toast shown by hook)
      setSelectedPrimaryFunctionForForm(assignment?.functionId || "")
    }
  }

  // Handle inventory selection change (immediate save)
  const handleInventoriesChange = async (inventoryIds: string[]) => {
    try {
      setSelectedInventoriesForForm(inventoryIds) // Optimistic update
      await updateInventories(inventoryIds)
    } catch (error) {
      // Revert on error (toast shown by hook)
      setSelectedInventoriesForForm(inventoryAssignments.map((a) => a.inventoryId))
    }
  }

  // Handle cancel - revert all changes and exit edit mode
  const handleCancel = () => {
    setSelectedPrimaryFunctionForForm(assignment?.functionId || "")
    setSelectedInventoriesForForm(inventoryAssignments.map((a) => a.inventoryId))
    setPrimaryFunctionPopoverOpen(false)
    setIsEditing(false)
  }

  // Loading state
  if ((functionsLoading || inventoriesLoading) && !isNewSubstance) {
    return (
      <Card>
        <CardHeader>
          <CardTitle className="text-base">Functions</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex items-center justify-center py-8">
            <Loader2 className="h-5 w-5 animate-spin text-slate-400" />
          </div>
        </CardContent>
      </Card>
    )
  }

  return (
    <LockedCardOverlay isLocked={isNewSubstance}>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
              <CardTitle className="text-base">Functions</CardTitle>
            </div>
            {isEditing ? (
              <Button
                variant="default"
                size="sm"
                onClick={() => setIsEditing(false)}
                className="gap-2"
                disabled={isNewSubstance}
              >
                <Check className="h-4 w-4" />
                Done
              </Button>
            ) : (
              <Button
                variant="outline"
                size="sm"
                onClick={handleStartEditing}
                className="gap-2"
                disabled={isNewSubstance}
              >
                <Edit className="h-4 w-4" />
                Edit
              </Button>
            )}
          </div>
        </CardHeader>

      <CardContent className="space-y-4">
        {/* FUNCTION - Full Width, Constrained Input */}
        <div className="space-y-2">
          <Label className="text-sm font-medium">Function</Label>

          {isEditing ? (
            <div className="max-w-md">
              <Popover open={primaryFunctionPopoverOpen} onOpenChange={setPrimaryFunctionPopoverOpen}>
                <PopoverTrigger asChild>
                  <Button
                    variant="outline"
                    role="combobox"
                    className="w-full justify-between"
                  >
                    {selectedPrimaryFunctionForForm
                      ? availableFunctions.find((f) => f.id === selectedPrimaryFunctionForForm)?.name
                      : "Select a function..."}
                    <ChevronsUpDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                  </Button>
                </PopoverTrigger>
                <PopoverContent className="w-[200px] p-0">
                  <Command>
                    <CommandInput placeholder="Search function..." />
                    <CommandEmpty>No function found.</CommandEmpty>
                    <CommandList>
                      <CommandGroup>
                        {/* Clear selection option */}
                        <CommandItem
                          value="clear"
                          onSelect={() => handlePrimaryFunctionChange("")}
                        >
                          <X className="mr-2 h-4 w-4 opacity-70" />
                          None (clear selection)
                        </CommandItem>

                        {/* Function options */}
                        {availableFunctions.map((func) => (
                          <CommandItem
                            key={func.id}
                            value={func.name}
                            onSelect={() => handlePrimaryFunctionChange(func.id)}
                          >
                            <Check
                              className={cn(
                                "mr-2 h-4 w-4",
                                selectedPrimaryFunctionForForm === func.id
                                  ? "opacity-100"
                                  : "opacity-0"
                              )}
                            />
                            {func.name}
                          </CommandItem>
                        ))}
                      </CommandGroup>
                    </CommandList>
                  </Command>
                </PopoverContent>
              </Popover>
            </div>
          ) : (
            <p className="text-sm">
              {assignment?.substanceFunction?.name ? (
                <Badge variant="secondary">{assignment.substanceFunction.name}</Badge>
              ) : (
                <span className="text-muted-foreground italic">—</span>
              )}
            </p>
          )}
        </div>

        {/* Separator between sections */}
        <Separator />

        {/* FUNCTIONS INVENTORY - Full Width */}
        <div className="space-y-2">
          <Label className="text-sm font-medium">
            Functions Inventory {inventoryAssignments.length > 0 && `(${inventoryAssignments.length})`}
          </Label>

          {isEditing ? (
            <MultiCombobox
              options={availableInventories.map((inv) => ({
                label: inv.name,
                value: inv.id,
                active: inv.active,
              }))}
              value={selectedInventoriesForForm}
              onValueChange={handleInventoriesChange}
              placeholder="Select inventories..."
              searchPlaceholder="Search inventories..."
            />
          ) : (
            <div className="text-sm">
              {inventoryAssignments.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {inventoryAssignments.map((assignment) => (
                    <Badge key={assignment.id} variant="outline">
                      {assignment.substanceFunctionInventory.name}
                    </Badge>
                  ))}
                </div>
              ) : (
                <span className="text-muted-foreground italic">—</span>
              )}
            </div>
          )}
        </div>


        {/* Audit Trail (view mode only) */}
        {!isEditing && (assignment || inventoryAssignments.length > 0) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={assignment?.createdDate || inventoryAssignments[0]?.createdDate}
                createdBy={assignment?.createdBy || inventoryAssignments[0]?.createdBy}
                modifiedAt={assignment?.modifiedDate || inventoryAssignments[0]?.modifiedDate}
                modifiedBy={assignment?.modifiedBy || inventoryAssignments[0]?.modifiedBy}
                align="end"
              />
            </div>
          </>
        )}
      </CardContent>
    </Card>
    </LockedCardOverlay>
  )
}
