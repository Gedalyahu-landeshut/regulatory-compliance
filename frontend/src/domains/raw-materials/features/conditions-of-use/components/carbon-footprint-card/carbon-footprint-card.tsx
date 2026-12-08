"use client"

import * as React from "react"
import { Edit, Save, X, Loader2, ChevronDown, Check } from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { toast } from "sonner"

import type { ConditionsOfUseResponse } from "@/domains/raw-materials/api/conditions-of-use"
import { useCarbonFootprintUnits } from "@/domains/raw-materials/hooks/conditions-of-use/use-carbon-footprint-units"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Skeleton } from "@/shared/ui/skeleton"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/shared/ui/popover"
import {
  Command,
  CommandEmpty,
  CommandGroup,
  CommandInput,
  CommandItem,
  CommandList,
} from "@/shared/ui/command"
import { cn } from "@/shared/lib/utils"
import { Separator } from "@/shared/ui/separator"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

const schema = z.object({
  carbonFootprint: z.union([z.number().min(0), z.null()]).optional(),
  carbonFootprintUnitId: z.string().nullable().optional(),
})

type FormData = z.infer<typeof schema>

interface CarbonFootprintCardProps {
  conditions: ConditionsOfUseResponse | null
  loading: boolean
  onSave: (data: Partial<FormData>) => Promise<void>
}

export function CarbonFootprintCard({
  conditions,
  loading,
  onSave,
}: CarbonFootprintCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)
  const [unitOpen, setUnitOpen] = React.useState(false)

  const { units: carbonFootprintUnits, loading: unitsLoading } = useCarbonFootprintUnits({
    enabled: true,
  })

  const form = useForm<FormData>({
    resolver: zodResolver(schema),
    defaultValues: {
      carbonFootprint: null,
      carbonFootprintUnitId: null,
    },
    values: {
      carbonFootprint: conditions?.carbonFootprint ?? null,
      carbonFootprintUnitId: conditions?.carbonFootprintUnitId ?? null,
    },
  })

  const handleSave = async (data: FormData) => {
    try {
      setIsSubmitting(true)
      await onSave(data)
      toast.success("Carbon Footprint updated")
      setIsEditing(false)
    } catch {
      // Error handled by parent
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    form.reset({
      carbonFootprint: conditions?.carbonFootprint ?? null,
      carbonFootprintUnitId: conditions?.carbonFootprintUnitId ?? null,
    })
    setIsEditing(false)
  }

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-48" />
        </CardHeader>
        <CardContent>
          <Skeleton className="h-32 w-full" />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <CardTitle>Carbon Footprint</CardTitle>
          <div className="flex items-center gap-2">
            {isEditing ? (
              <>
                <Button variant="outline" size="sm" onClick={handleCancel}>
                  <X className="h-4 w-4 mr-2" />
                  Cancel
                </Button>
                <Button
                  size="sm"
                  disabled={isSubmitting}
                  onClick={form.handleSubmit(handleSave)}
                >
                  {isSubmitting && <Loader2 className="mr-2 h-4 w-4 animate-spin" />}
                  <Save className="h-4 w-4 mr-2" />
                  Save
                </Button>
              </>
            ) : (
              <Button size="sm" onClick={() => setIsEditing(true)}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </Button>
            )}
          </div>
        </div>
      </CardHeader>
      <CardContent>
        {isEditing ? (
          <Form {...form}>
            <form className="grid gap-4 md:grid-cols-2">
              <FormField
                control={form.control}
                name="carbonFootprint"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Carbon Footprint Value
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Input
                            type="number"
                            step="0.01"
                            placeholder="e.g., 2.5"
                            value={field.value ?? ""}
                            onChange={(e) => {
                              const value = e.target.value
                              field.onChange(value === "" ? null : parseFloat(value))
                            }}
                          />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </div>
                  </FormItem>
                )}
              />
              <FormField
                control={form.control}
                name="carbonFootprintUnitId"
                render={({ field }) => (
                  <FormItem>
                    <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3 hover:bg-slate-100/50 transition-colors">
                      <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                        Unit
                      </FormLabel>
                      <FormControl>
                        <div className="mt-2">
                          <Popover open={unitOpen} onOpenChange={setUnitOpen}>
                            <PopoverTrigger asChild>
                              <Button
                                variant="outline"
                                role="combobox"
                                aria-expanded={unitOpen}
                                className="w-full justify-between"
                              >
                                {field.value
                                  ? (carbonFootprintUnits.find((u) => u.id === field.value)?.name ?? field.value)
                                  : "Select unit..."}
                                <ChevronDown className="ml-2 h-4 w-4 shrink-0 opacity-50" />
                              </Button>
                            </PopoverTrigger>
                            <PopoverContent className="w-[200px] p-0">
                              <Command>
                                <CommandInput placeholder="Search unit..." />
                                <CommandList>
                                  <CommandEmpty>
                                    {unitsLoading ? "Loading units..." : "No unit found."}
                                  </CommandEmpty>
                                  <CommandGroup>
                                    {carbonFootprintUnits.map((unit) => (
                                      <CommandItem
                                        key={unit.id}
                                        value={unit.name}
                                        disabled={unit.active === false}
                                        className={cn(unit.active === false && "opacity-50 cursor-not-allowed")}
                                        onSelect={() => {
                                          field.onChange(unit.id)
                                          setUnitOpen(false)
                                        }}
                                      >
                                        <Check
                                          className={cn(
                                            "mr-2 h-4 w-4",
                                            field.value === unit.id
                                              ? "opacity-100"
                                              : "opacity-0"
                                          )}
                                        />
                                        {unit.name}
                                      </CommandItem>
                                    ))}
                                  </CommandGroup>
                                </CommandList>
                              </Command>
                            </PopoverContent>
                          </Popover>
                        </div>
                      </FormControl>
                      <FormMessage />
                    </div>
                  </FormItem>
                )}
              />
            </form>
          </Form>
        ) : (
          <>
            <div className="grid gap-4 md:grid-cols-2">
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Carbon Footprint Value
                </span>
                <p className="mt-2 text-sm font-semibold text-slate-900">
                  {conditions?.carbonFootprint !== null && conditions?.carbonFootprint !== undefined
                    ? conditions.carbonFootprint
                    : "Not specified"}
                </p>
              </div>
              <div className="rounded-md border border-slate-200/60 bg-slate-50/50 p-3">
                <span className="text-xs font-medium uppercase tracking-wide text-slate-600">
                  Unit
                </span>
                <p className="mt-2 text-sm font-semibold text-slate-900">
                  {conditions?.carbonFootprintUnitName || "Not specified"}
                </p>
              </div>
            </div>

            {/* Audit Trail */}
            {(conditions?.createdDate || conditions?.createdBy || conditions?.modifiedDate || conditions?.modifiedBy) && (
              <>
                <Separator className="my-4" />
                <div className="flex justify-end">
                  <AuditInfoPopover
                    createdAt={conditions?.createdDate}
                    createdBy={conditions?.createdBy}
                    modifiedAt={conditions?.modifiedDate}
                    modifiedBy={conditions?.modifiedBy}
                    align="end"
                  />
                </div>
              </>
            )}
          </>
        )}
      </CardContent>
    </Card>
  )
}
