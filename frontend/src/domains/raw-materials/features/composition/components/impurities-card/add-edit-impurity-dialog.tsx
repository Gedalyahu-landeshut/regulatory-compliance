"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { z } from "zod"
import { Search, Loader2 } from "lucide-react"

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Button } from "@/shared/ui/button"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Textarea } from "@/shared/ui/textarea"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import { Badge } from "@/shared/ui/badge"
import { cn } from "@/shared/lib/utils"

import { useImpurityReference } from "@/domains/raw-materials/hooks/composition/impurities-card"
import type {
  ImpurityCompositionResponse,
  CreateImpurityCompositionRequest,
  UpdateImpurityCompositionRequest,
  ConcentrationUnit,
} from "@/domains/raw-materials/api/impurity-composition"

// ============================================================================
// Schema
// ============================================================================

const impurityFormSchema = z.object({
  impurityId: z.string().min(1, "Impurity is required"),
  minConcentration: z.string().optional(),
  maxConcentration: z.string().optional(),
  concentrationUnit: z.enum(["PPM", "PPB", "PERCENT"]),
  comment: z.string().max(1000, "Comment must be at most 1000 characters").optional(),
})

type ImpurityFormData = z.infer<typeof impurityFormSchema>

// ============================================================================
// Types
// ============================================================================

interface AddEditImpurityDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  impurity: ImpurityCompositionResponse | null
  onSubmit: (data: CreateImpurityCompositionRequest | UpdateImpurityCompositionRequest) => Promise<boolean>
  isSubmitting: boolean
}

// ============================================================================
// Component
// ============================================================================

export function AddEditImpurityDialog({
  open,
  onOpenChange,
  impurity,
  onSubmit,
  isSubmitting,
}: AddEditImpurityDialogProps) {
  const isEditing = !!impurity
  const [impuritySearchOpen, setImpuritySearchOpen] = React.useState(false)

  // Get impurity reference data
  const {
    impurities: impurityOptions,
    loading: loadingImpurities,
    searchText,
    setSearchText,
  } = useImpurityReference()

  const form = useForm<ImpurityFormData>({
    resolver: zodResolver(impurityFormSchema),
    defaultValues: {
      impurityId: "",
      minConcentration: "",
      maxConcentration: "",
      concentrationUnit: "PPM",
      comment: "",
    },
  })

  // Get selected impurity details for display
  const selectedImpurityId = form.watch("impurityId")
  const selectedImpurity = React.useMemo(() => {
    if (isEditing && impurity) {
      return {
        id: impurity.impurityId,
        name: impurity.impurityName,
        casNumbers: impurity.casNumbers,
      }
    }
    return impurityOptions.find((imp) => imp.id === selectedImpurityId)
  }, [isEditing, impurity, impurityOptions, selectedImpurityId])

  // Reset form when dialog opens/closes or impurity changes
  React.useEffect(() => {
    if (open) {
      if (impurity) {
        form.reset({
          impurityId: impurity.impurityId,
          minConcentration: impurity.minConcentration || "",
          maxConcentration: impurity.maxConcentration || "",
          concentrationUnit: impurity.concentrationUnit,
          comment: impurity.comment || "",
        })
      } else {
        form.reset({
          impurityId: "",
          minConcentration: "",
          maxConcentration: "",
          concentrationUnit: "PPM",
          comment: "",
        })
        setSearchText("")
      }
    }
  }, [open, impurity, form, setSearchText])

  const handleFormSubmit = async (data: ImpurityFormData) => {
    if (isEditing) {
      // Update - don't include impurityId
      const updateData: UpdateImpurityCompositionRequest = {
        minConcentration: data.minConcentration || null,
        maxConcentration: data.maxConcentration || null,
        concentrationUnit: data.concentrationUnit as ConcentrationUnit,
        comment: data.comment || null,
      }
      const success = await onSubmit(updateData)
      if (success) {
        onOpenChange(false)
      }
    } else {
      // Create
      const createData: CreateImpurityCompositionRequest = {
        impurityId: data.impurityId,
        minConcentration: data.minConcentration || undefined,
        maxConcentration: data.maxConcentration || undefined,
        concentrationUnit: data.concentrationUnit as ConcentrationUnit,
        comment: data.comment || undefined,
      }
      const success = await onSubmit(createData)
      if (success) {
        onOpenChange(false)
      }
    }
  }

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[550px]">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? "Edit Impurity" : "Add Impurity"}
          </DialogTitle>
          <DialogDescription>
            {isEditing
              ? "Update the impurity concentration and details"
              : "Add an impurity to this composition version"}
          </DialogDescription>
        </DialogHeader>

        <Form {...form}>
          <form onSubmit={form.handleSubmit(handleFormSubmit)} className="space-y-4">
            {/* Impurity Selection */}
            <FormField
              control={form.control}
              name="impurityId"
              render={({ field }) => (
                <FormItem className="flex flex-col">
                  <FormLabel>
                    Impurity <span className="text-destructive">*</span>
                  </FormLabel>
                  {isEditing ? (
                    // Show read-only display when editing
                    <div className="rounded-md border bg-muted/50 p-3">
                      <div className="font-medium">{selectedImpurity?.name}</div>
                      {selectedImpurity?.casNumbers && selectedImpurity.casNumbers.length > 0 && (
                        <div className="text-sm text-muted-foreground mt-1">
                          CAS: {selectedImpurity.casNumbers.join(", ")}
                        </div>
                      )}
                    </div>
                  ) : (
                    // Show searchable dropdown when creating
                    <Popover open={impuritySearchOpen} onOpenChange={setImpuritySearchOpen}>
                      <PopoverTrigger asChild>
                        <FormControl>
                          <Button
                            variant="outline"
                            role="combobox"
                            className={cn(
                              "justify-between",
                              !field.value && "text-muted-foreground"
                            )}
                          >
                            {selectedImpurity ? (
                              <span className="truncate">{selectedImpurity.name}</span>
                            ) : (
                              "Select impurity..."
                            )}
                            <Search className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                          </Button>
                        </FormControl>
                      </PopoverTrigger>
                      <PopoverContent className="w-[400px] p-0" align="start">
                        <Command>
                          <CommandInput
                            placeholder="Search by name or CAS..."
                            value={searchText}
                            onValueChange={setSearchText}
                          />
                          <CommandList>
                            {loadingImpurities ? (
                              <div className="py-6 text-center">
                                <Loader2 className="mx-auto h-4 w-4 animate-spin" />
                              </div>
                            ) : (
                              <>
                                <CommandEmpty>No impurity found.</CommandEmpty>
                                <CommandGroup>
                                  {impurityOptions.map((imp) => (
                                    <CommandItem
                                      key={imp.id}
                                      value={`${imp.name} ${imp.casNumbers.join(" ")}`}
                                      onSelect={() => {
                                        field.onChange(imp.id)
                                        setImpuritySearchOpen(false)
                                      }}
                                    >
                                      <div className="flex flex-col">
                                        <span className="font-medium">{imp.name}</span>
                                        {imp.casNumbers.length > 0 && (
                                          <span className="text-xs text-muted-foreground">
                                            CAS: {imp.casNumbers.join(", ")}
                                          </span>
                                        )}
                                      </div>
                                    </CommandItem>
                                  ))}
                                </CommandGroup>
                              </>
                            )}
                          </CommandList>
                        </Command>
                      </PopoverContent>
                    </Popover>
                  )}
                  <FormMessage />
                </FormItem>
              )}
            />

            {/* Show restriction tags for selected impurity */}
            {isEditing && impurity?.restrictionTags && impurity.restrictionTags.length > 0 && (
              <div className="flex flex-wrap gap-1">
                {impurity.restrictionTags.map((tag) => (
                  <Badge key={tag} variant="secondary" className="text-xs">
                    {tag}
                  </Badge>
                ))}
              </div>
            )}

            {/* Concentration Fields */}
            <div className="grid grid-cols-3 gap-4">
              <FormField
                control={form.control}
                name="minConcentration"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Min Concentration</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.000001"
                        placeholder="0.0"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="maxConcentration"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Max Concentration</FormLabel>
                    <FormControl>
                      <Input
                        type="number"
                        step="0.000001"
                        placeholder="0.0"
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="concentrationUnit"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Unit</FormLabel>
                    <Select onValueChange={field.onChange} value={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select unit" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        <SelectItem value="PPM">PPM</SelectItem>
                        <SelectItem value="PPB">PPB</SelectItem>
                        <SelectItem value="PERCENT">%</SelectItem>
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />
            </div>

            {/* Comment */}
            <FormField
              control={form.control}
              name="comment"
              render={({ field }) => (
                <FormItem>
                  <FormLabel>Comment</FormLabel>
                  <FormControl>
                    <Textarea
                      placeholder="Optional notes about this impurity..."
                      className="resize-none"
                      rows={3}
                      {...field}
                    />
                  </FormControl>
                  <FormMessage />
                </FormItem>
              )}
            />

            <DialogFooter>
              <Button
                type="button"
                variant="outline"
                onClick={() => onOpenChange(false)}
                disabled={isSubmitting}
              >
                Cancel
              </Button>
              <Button type="submit" disabled={isSubmitting}>
                {isSubmitting ? "Saving..." : isEditing ? "Update" : "Add"}
              </Button>
            </DialogFooter>
          </form>
        </Form>
      </DialogContent>
    </Dialog>
  )
}
