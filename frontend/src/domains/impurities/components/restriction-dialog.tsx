"use client"

import { useEffect, useState } from "react"
import { useForm, Controller } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"
import { Plus } from "lucide-react"

import type { ImpurityRestriction, RestrictionList, SubstanceApplicationAndUse } from "../types"
import { getRestrictionLists, createRestrictionList } from "../api/restriction-lists"
import { getApplicationsAndUse } from "../api/applications-and-use"
import {
  restrictionSchema,
  type RestrictionFormSchema,
} from "../lib/validation"
import { extractValidationErrors } from "@/shared/lib/form-utils"
import { FormFieldError, DialogFormWrapper } from "@/shared/components/dialog-form"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
  FormDescription,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Button } from "@/shared/ui/button"
import { MultiSelect } from "@/shared/ui/multi-select"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

import { ConcentrationInput } from "./concentration-input"

interface RestrictionDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  restriction?: ImpurityRestriction | null
  existingRestrictions: ImpurityRestriction[]
  onSave: (data: Omit<RestrictionFormSchema, "impurityId">, id?: string) => Promise<void>
}

export function RestrictionDialog({
  open,
  onOpenChange,
  restriction,
  existingRestrictions,
  onSave,
}: RestrictionDialogProps) {
  const isEdit = !!restriction
  const [availableRestrictionLists, setAvailableRestrictionLists] = useState<RestrictionList[]>([])
  const [availableApplicationsAndUse, setAvailableApplicationsAndUse] = useState<SubstanceApplicationAndUse[]>([])
  const [loading, setLoading] = useState(true)
  const [showNewRestrictionInput, setShowNewRestrictionInput] = useState(false)
  const [newRestrictionList, setNewRestrictionList] = useState("")
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [apiErrors, setApiErrors] = useState<Record<string, string>>({})

  // Fetch restriction lists and applications from backend on mount
  useEffect(() => {
    const fetchReferenceData = async () => {
      try {
        setLoading(true)
        const [restrictionListsResponse, applicationsAndUses] = await Promise.all([
          getRestrictionLists(),
          getApplicationsAndUse()
        ])
        setAvailableRestrictionLists(restrictionListsResponse.content)
        setAvailableApplicationsAndUse(applicationsAndUses)
      } catch (error) {
        console.error("Failed to fetch reference data:", error)
        toast.error("Failed to load reference data")
      } finally {
        setLoading(false)
      }
    }
    fetchReferenceData()
  }, [])

  const form = useForm<Omit<RestrictionFormSchema, "impurityId">>({
    resolver: zodResolver(
      restrictionSchema.omit({ impurityId: true })
    ),
    defaultValues: {
      restrictionList: "",
      applicationsAndUses: [],
      maxConcentration: null,
      comment: "",
    },
  })

  // Reset form when dialog opens/closes or restriction changes
  useEffect(() => {
    if (open) {
      if (restriction) {
        form.reset({
          restrictionList: restriction.restrictionList.id,
          applicationsAndUses: restriction.applicationsAndUses?.map((app) => app.id) || [],
          maxConcentration: restriction.maxConcentration
            ? {
                value: restriction.maxConcentration.value,
                unit: restriction.maxConcentration.unit,
              }
            : null,
          comment: restriction.comment || "",
        })
      } else {
        form.reset({
          restrictionList: "",
          applicationsAndUses: [],
          maxConcentration: null,
          comment: "",
        })
      }
      setApiErrors({})
      setShowNewRestrictionInput(false)
      setNewRestrictionList("")
    }
  }, [open, restriction, form])

  const handleAddNewRestrictionList = async () => {
    if (newRestrictionList.trim()) {
      const trimmed = newRestrictionList.trim()

      // Check if name already exists
      const existingList = availableRestrictionLists.find(
        (list) => list.name.toLowerCase() === trimmed.toLowerCase()
      )

      if (existingList) {
        toast.error(`Restriction list "${trimmed}" already exists`)
        return
      }

      try {
        // Create in backend first
        const createdList = await createRestrictionList({
          name: trimmed,
          description: null,
        })

        // Add to available lists
        setAvailableRestrictionLists((prev) => [...prev, createdList])

        // Set form field to new id
        form.setValue("restrictionList", createdList.id)

        toast.success(`Created "${createdList.name}" restriction list`)
        setNewRestrictionList("")
        setShowNewRestrictionInput(false)
      } catch (error) {
        console.error("Failed to create restriction list:", error)
        toast.error("Failed to create restriction list")
      }
    }
  }

  const onSubmit = async (data: Omit<RestrictionFormSchema, "impurityId">) => {
    // Check for duplicates (by restrictionListId)
    const duplicate = existingRestrictions.find(
      (r) =>
        r.restrictionList.id === data.restrictionList &&
        (!restriction || r.id !== restriction.id)
    )

    if (duplicate) {
      const restrictionListName =
        availableRestrictionLists.find((list) => list.id === data.restrictionList)?.name ||
        data.restrictionList
      toast.error(
        `A restriction for ${restrictionListName} already exists for this impurity`
      )
      return
    }

    setIsSubmitting(true)
    setApiErrors({})

    try {
      // Await the async operation to catch validation errors
      await onSave(data, restriction?.id)

      // Only close dialog if submission succeeds
      onOpenChange(false)
    } catch (error) {
      // Parse backend validation errors from RFC 9457 ProblemDetail
      const fieldErrors = extractValidationErrors(error)
      setApiErrors(fieldErrors)

      // Note: Success/error toast is handled by the hook (createEntry/updateEntry)
      // and api-client interceptor
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    onOpenChange(false)
  }

  return (
    <DialogFormWrapper
      open={open}
      onOpenChange={onOpenChange}
      title={isEdit ? "Edit Restriction" : "Add New Restriction"}
      description={
        isEdit
          ? "Update the restriction details below."
          : "Add a new regulatory restriction for this impurity."
      }
      isSubmitting={isSubmitting}
      onSubmit={form.handleSubmit(onSubmit)}
      onCancel={handleCancel}
      submitText={isEdit ? "Update Restriction" : "Add Restriction"}
      maxWidth="max-w-3xl"
      maxHeight="max-h-[90vh]"
      scrollable={true}
    >
      <Form {...form}>
        {/* Restriction List */}
        <FormField
          control={form.control}
          name="restrictionList"
          render={({ field }) => (
            <FormItem>
              <FormLabel>
                Restriction List <span className="text-red-600">*</span>
              </FormLabel>
              {!showNewRestrictionInput ? (
                <div className="flex gap-2">
                  <FormControl>
                    <Select
                      value={field.value}
                      onValueChange={field.onChange}
                      disabled={loading || isEdit}
                    >
                      <SelectTrigger className="flex-1">
                        <SelectValue placeholder={loading ? "Loading..." : "Select restriction list..."} />
                      </SelectTrigger>
                      <SelectContent>
                        {/* Backend restriction lists (show name, use id as value) */}
                        {availableRestrictionLists.map((list) => (
                          <SelectItem key={list.id} value={list.id} title={list.description || undefined}>
                            {list.name}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </FormControl>
                  {!isEdit && (
                    <Button
                      type="button"
                      variant="outline"
                      onClick={() => setShowNewRestrictionInput(true)}
                    >
                      <Plus className="h-4 w-4 mr-2" />
                      Add New
                    </Button>
                  )}
                </div>
              ) : (
                !isEdit && (
                  <div className="flex gap-2">
                    <Input
                      placeholder="Enter new restriction list name..."
                      value={newRestrictionList}
                      onChange={(e) => setNewRestrictionList(e.target.value)}
                      onKeyDown={(e) => {
                        if (e.key === "Enter") {
                          e.preventDefault()
                          handleAddNewRestrictionList()
                        }
                      }}
                    />
                    <Button
                      type="button"
                      onClick={handleAddNewRestrictionList}
                    >
                      Add
                    </Button>
                    <Button
                      type="button"
                      variant="outline"
                      onClick={() => {
                        setShowNewRestrictionInput(false)
                        setNewRestrictionList("")
                      }}
                    >
                      Cancel
                    </Button>
                  </div>
                )
              )}
              {isEdit && (
                <FormDescription>
                  Restriction list cannot be changed when editing an existing restriction
                </FormDescription>
              )}
              <FormMessage />
              <FormFieldError error={apiErrors.restrictionList} />
            </FormItem>
          )}
        />

        {/* Application and Use */}
        <FormField
          control={form.control}
          name="applicationsAndUses"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Application and Use</FormLabel>
              <FormControl>
                <MultiSelect
                  options={availableApplicationsAndUse.map((app) => ({
                    label: app.name,
                    value: app.id,
                  }))}
                  selected={field.value || []}
                  onChange={field.onChange}
                  placeholder="Select applications..."
                  disabled={loading}
                />
              </FormControl>
              <FormDescription>
                Select one or more application types (optional)
              </FormDescription>
              <FormMessage />
              <FormFieldError error={apiErrors.applicationsAndUses} />
            </FormItem>
          )}
        />

        {/* Maximum Concentration */}
        <Controller
          control={form.control}
          name="maxConcentration"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Maximum Allowed Concentration</FormLabel>
              <FormControl>
                <ConcentrationInput
                  value={field.value}
                  onChange={field.onChange}
                />
              </FormControl>
              <FormDescription>
                Enter numeric value and select unit, or leave empty if not
                applicable
              </FormDescription>
              <FormMessage />
              <FormFieldError error={apiErrors.maxConcentration} />
            </FormItem>
          )}
        />

        {/* Comment */}
        <FormField
          control={form.control}
          name="comment"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Comment</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Additional notes or comments..."
                  maxLength={1000}
                  rows={4}
                  className="resize-none"
                />
              </FormControl>
              <FormDescription className="flex justify-between">
                <span>Optional, max 1000 characters</span>
                <span className="text-slate-400">
                  {field.value?.length || 0} / 1000
                </span>
              </FormDescription>
              <FormMessage />
              <FormFieldError error={apiErrors.comment} />
            </FormItem>
          )}
        />
      </Form>
    </DialogFormWrapper>
  )
}
