"use client"

/**
 * Properties Form (Dumb Component)
 *
 * Pure presentation component that renders the properties dropdown/select UI.
 * All business logic and state management is handled by the parent component.
 *
 * @see CLAUDE.md: Card Components with Forms pattern
 */

import * as React from "react"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Loader2, X } from "lucide-react"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import type { PropertyDefinition } from "@/domains/raw-materials/api/property-definitions"

interface PropertiesFormProps {
  /**
   * Available property definitions to select from
   */
  propertyDefinitions: PropertyDefinition[]

  /**
   * Currently selected property definition IDs
   */
  selectedPropertyIds: string[]

  /**
   * Whether the form is in edit mode
   */
  isEditing: boolean

  /**
   * Whether the form is currently submitting
   */
  isSubmitting: boolean

  /**
   * Handler when entering edit mode
   */
  onEdit: () => void

  /**
   * Handler when saving selected properties
   */
  onSave: (selectedIds: string[]) => Promise<void>

  /**
   * Handler when canceling edit mode
   */
  onCancel: () => void
}

/**
 * PropertiesForm Component (Dumb)
 *
 * Renders a dropdown list of property definitions with edit/save functionality.
 * Allows users to select multiple properties using a dropdown and badges display.
 */
export function PropertiesForm({
  propertyDefinitions,
  selectedPropertyIds,
  isEditing,
  isSubmitting,
  onEdit,
  onSave,
  onCancel,
}: PropertiesFormProps) {
  // Local state for edit mode (to handle cancel without saving)
  const [localSelectedIds, setLocalSelectedIds] = React.useState<string[]>(selectedPropertyIds)

  // Sync local state when external selectedPropertyIds change
  React.useEffect(() => {
    setLocalSelectedIds(selectedPropertyIds)
  }, [selectedPropertyIds])

  // Handle adding a property
  const handleAddProperty = (propertyId: string) => {
    if (!localSelectedIds.includes(propertyId)) {
      setLocalSelectedIds((prev) => [...prev, propertyId])
    }
  }

  // Handle removing a property
  const handleRemoveProperty = (propertyId: string) => {
    setLocalSelectedIds((prev) => prev.filter((id) => id !== propertyId))
  }

  // Handle save
  const handleSave = async () => {
    await onSave(localSelectedIds)
  }

  // Handle cancel
  const handleCancel = () => {
    setLocalSelectedIds(selectedPropertyIds) // Reset to previous values
    onCancel()
  }

  // Get selected property definitions
  const selectedProperties = propertyDefinitions.filter((prop) =>
    localSelectedIds.includes(prop.id)
  )

  // Get available properties (not yet selected)
  const availableProperties = propertyDefinitions.filter(
    (prop) => !localSelectedIds.includes(prop.id)
  )

  // View mode - show selected properties as badges
  if (!isEditing) {
    return (
      <div className="space-y-4">
        {selectedPropertyIds.length === 0 ? (
          <p className="text-sm text-muted-foreground">No properties selected</p>
        ) : (
          <div className="flex flex-wrap gap-2">
            {propertyDefinitions
              .filter((prop) => selectedPropertyIds.includes(prop.id))
              .map((prop) => (
                <Badge key={prop.id} variant="secondary" className="text-sm">
                  {prop.name}
                </Badge>
              ))}
          </div>
        )}
        <Button onClick={onEdit} variant="outline" size="sm">
          Edit Properties
        </Button>
      </div>
    )
  }

  // Edit mode - show dropdown and selected properties
  return (
    <div className="space-y-4">
      {/* Dropdown to add properties */}
      <div className="space-y-2">
        <label className="text-sm font-medium text-slate-700">Select Properties</label>
        <Select onValueChange={handleAddProperty} disabled={isSubmitting || availableProperties.length === 0}>
          <SelectTrigger className="w-full">
            <SelectValue placeholder={availableProperties.length === 0 ? "All properties selected" : "Choose a property..."} />
          </SelectTrigger>
          <SelectContent>
            {availableProperties.map((property) => (
              <SelectItem key={property.id} value={property.id}>
                {property.name}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>
      </div>

      {/* Selected properties as removable badges */}
      <div className="space-y-2">
        <label className="text-sm font-medium text-slate-700">
          Selected Properties ({localSelectedIds.length})
        </label>
        {localSelectedIds.length === 0 ? (
          <p className="text-sm text-muted-foreground">No properties selected yet</p>
        ) : (
          <div className="flex flex-wrap gap-2">
            {selectedProperties.map((prop) => (
              <Badge
                key={prop.id}
                variant="default"
                className="text-sm cursor-pointer hover:opacity-80 transition-opacity gap-2 py-1.5"
              >
                <span>{prop.name}</span>
                <button
                  onClick={() => handleRemoveProperty(prop.id)}
                  disabled={isSubmitting}
                  className="ml-1 hover:opacity-70"
                  aria-label={`Remove ${prop.name}`}
                >
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            ))}
          </div>
        )}
      </div>

      {/* Action Buttons */}
      <div className="flex gap-2 pt-4">
        <Button
          onClick={handleSave}
          disabled={isSubmitting}
          size="sm"
          className="gap-2"
        >
          {isSubmitting && <Loader2 className="h-4 w-4 animate-spin" />}
          Save Properties
        </Button>
        <Button onClick={handleCancel} disabled={isSubmitting} variant="outline" size="sm">
          Cancel
        </Button>
      </div>
    </div>
  )
}
