"use client"

import React from "react"
import { Save, X } from "lucide-react"
import { UseFormReturn } from "react-hook-form"
import {
  Form,
  FormField,
  FormItem,
  FormLabel,
  FormControl,
  FormMessage,
} from "@/shared/ui/form"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import { InciSelector } from "@/domains/inci/components"
import type {
  SubstanceAliasTypeWithValues,
  AliasesFormValues,
} from "@/domains/substances/types"

interface AliasesFormProps {
  /**
   * Whether the form is in editing mode
   */
  isEditing: boolean

  /**
   * Grouped alias data (alias types with their assigned values)
   */
  aliasesData: SubstanceAliasTypeWithValues[]

  /**
   * React Hook Form instance
   */
  form: UseFormReturn<AliasesFormValues>

  /**
   * Whether data is currently loading
   */
  isLoading: boolean

  /**
   * Whether the component has mounted (client-side only)
   */
  mounted: boolean

  /**
   * Whether form is currently submitting
   */
  isSubmitting: boolean

  /**
   * Callback when save is clicked
   */
  onSave: (data: AliasesFormValues) => Promise<void>

  /**
   * Callback when cancel is clicked
   */
  onCancel: () => void

  /**
   * Pre-loaded INCI entries for immediate display
   * Contains all INCI entries referenced by the aliases
   */
  preloadedIncis: Array<{ id: string; name: string }>
}

/**
 * AliasesForm - Presentation Component
 *
 * Displays substance aliases in a 2-column grid layout, matching the identification card pattern.
 * Each alias type is displayed as a labeled field with InciSelector for editing.
 *
 * Features:
 * - Matches identification card styling exactly
 * - 2-column grid layout (desktop responsive)
 * - View mode: Label with plain text INCI name or "-" if empty
 * - Edit mode: InciSelector for each alias type (allows changing/clearing INCI)
 * - Save/Cancel buttons in edit mode
 * - FormField pattern with proper form binding
 *
 * @example
 * ```tsx
 * <AliasesForm
 *   isEditing={isEditing}
 *   aliasesData={aliasesData}
 *   form={form}
 *   isLoading={loading}
 *   mounted={mounted}
 *   isSubmitting={isSaving}
 *   onSave={handleSave}
 *   onCancel={handleCancel}
 * />
 * ```
 */
export function AliasesForm({
  isEditing,
  aliasesData,
  form,
  isLoading,
  mounted,
  isSubmitting,
  onSave,
  onCancel,
  preloadedIncis,
}: AliasesFormProps) {
  // Prevent hydration mismatch
  if (!mounted) {
    return null
  }

  // Loading state
  if (isLoading) {
    return <p className="text-sm text-muted-foreground">Loading aliases...</p>
  }

  // Empty state
  if (aliasesData.length === 0) {
    return (
      <p className="text-sm text-muted-foreground italic">
        No other INCI names to display.
      </p>
    )
  }

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSave)} className="space-y-6">
        {/* Aliases Grid */}
        <div className="grid gap-3 md:grid-cols-2">
          {aliasesData.map((item) => {
            const hasValue = item.values.length > 0 && item.values[0]
            const displayValue = hasValue ? item.values[0].inci.name : "—"

            return (
              <FormField
                key={item.aliasType.id}
                control={form.control}
                name={item.aliasType.id}
                render={({ field }) => (
                  <FormItem className="flex flex-col">
                    <div className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${isEditing ? 'hover:bg-slate-100/50 transition-colors' : ''}`}>
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        {item.aliasType.name}
                      </FormLabel>
                      {isEditing ? (
                        <FormControl>
                          <div className="mt-2">
                            <InciSelector
                              value={field.value}
                              onValueChange={field.onChange}
                              valueType="id"
                              placeholder="Select INCI..."
                              disabled={isSubmitting}
                              preloadedOptions={preloadedIncis}
                            />
                          </div>
                        </FormControl>
                      ) : (
                        <p className={`mt-2 text-sm ${hasValue ? 'font-semibold text-slate-900' : 'text-slate-400 italic'}`}>
                          {displayValue}
                        </p>
                      )}
                    </div>
                    <FormMessage />
                  </FormItem>
                )}
              />
            )
          })}
        </div>

        {/* Action Buttons (only show in edit mode) */}
        {isEditing && (
          <>
            <Separator />
            <div className="flex items-center justify-end gap-2">
              <Button
                type="button"
                variant="outline"
                onClick={onCancel}
                disabled={isSubmitting}
              >
                <X className="mr-2 h-4 w-4" />
                Cancel
              </Button>
              <Button type="submit" disabled={isSubmitting}>
                <Save className="mr-2 h-4 w-4" />
                {isSubmitting ? "Saving..." : "Save Changes"}
              </Button>
            </div>
          </>
        )}
      </form>
    </Form>
  )
}
