"use client"

import { useMemo, useEffect, useState } from "react"
import { useForm, useWatch } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { AlertTriangle } from "lucide-react"
import apiClient from "@/shared/lib/api-client"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Checkbox } from "@/shared/ui/checkbox"
import { Label } from "@/shared/ui/label"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import { TagInput } from "@/shared/ui/tag-input"
import { DialogFormWrapper, AuditInfo } from "@/shared/components/dialog-form/dialog-form-wrapper"
import { EntityConfig, FieldDef, ReferenceDataItem, RelationSource } from "../../../types"

interface RelationOption {
  value: string
  label: string
  /** False when the referenced row is deactivated: it may be kept, never newly chosen. */
  active: boolean
}

/**
 * Fetches a "relation" field's options from its declared reference-data endpoint.
 * Requests a large page size since these are always dropdown-sized reference lists.
 * Inactive rows are returned flagged (not dropped) so the Edit form can still show the
 * one an existing record already points to; the dropdown offers only the active ones.
 */
async function fetchRelationOptions(source: RelationSource): Promise<RelationOption[]> {
  const response = await apiClient.get<{ content: Array<Record<string, unknown>> }>(
    source.apiPath,
    { params: { size: 1000, sort: "name,asc" }, suppressToast: true }
  )
  return response.data.content.map((item) => ({
    value: String(item[source.valueField]),
    label: String(item[source.labelField]),
    active: item.active !== false,
  }))
}

interface AddEditReferenceDataDialogProps {
  config: EntityConfig
  open: boolean
  onOpenChange: (open: boolean) => void
  editingItem: ReferenceDataItem | null
  isSubmitting: boolean
  onSubmit: (data: Partial<ReferenceDataItem>) => Promise<void>
}

/**
 * Dynamic Zod schema builder based on field definitions
 */
function buildZodSchema(fields: FieldDef[]): z.ZodObject<any> {
  const shape: Record<string, z.ZodType> = {}

  for (const field of fields) {
    if (field.type === "boolean") {
      shape[field.key] = z.boolean().default(false)
    } else if (field.type === "number" || field.type === "display-order") {
      if (field.required) {
        shape[field.key] = z.number().min(field.min ?? 0)
      } else {
        shape[field.key] = z.number().optional()
      }
    } else if (field.type === "tags") {
      // Tags fields store string arrays; never required at schema level
      // (conditional requirement handled in the form UI)
      shape[field.key] = z.array(z.string()).optional()
    } else {
      // text, textarea, color, select, relation
      let stringSchema: z.ZodType = z.string()
      if (field.required) {
        stringSchema = z.string().min(1, `${field.label} is required`)
        if (field.maxLength) {
          stringSchema = (stringSchema as z.ZodString).max(
            field.maxLength,
            `Must be ${field.maxLength} characters or less`
          )
        }
      } else {
        stringSchema = z.string().optional()
      }
      shape[field.key] = stringSchema
    }
  }

  return z.object(shape)
}

/**
 * Generic Add/Edit dialog for all reference data entities
 */
export function AddEditReferenceDataDialog({
  config,
  open,
  onOpenChange,
  editingItem,
  isSubmitting,
  onSubmit,
}: AddEditReferenceDataDialogProps) {
  const isEdit = editingItem != null

  // Build Zod schema based on fields
  const schema = useMemo(() => buildZodSchema(config.fields), [config.fields])

  // Fetch options for any "relation" fields when the dialog opens
  const relationFields = useMemo(
    () => config.fields.filter((f) => f.type === "relation" && f.optionsFrom),
    [config.fields]
  )
  const [relationOptions, setRelationOptions] = useState<Record<string, RelationOption[]>>({})

  useEffect(() => {
    if (!open || relationFields.length === 0) return

    let cancelled = false
    Promise.all(
      relationFields.map((field) =>
        fetchRelationOptions(field.optionsFrom as RelationSource).then((options) => [field.key, options] as const)
      )
    ).then((results) => {
      if (cancelled) return
      setRelationOptions(Object.fromEntries(results))
    })

    return () => {
      cancelled = true
    }
  }, [open, relationFields])

  const getFieldDefault = (field: FieldDef, item: ReferenceDataItem | null) => {
    if (item) {
      const value = item[field.key as keyof ReferenceDataItem]
      if (field.type === "boolean") return value ?? false
      if (field.type === "tags") return Array.isArray(value) ? value : []
      return value ?? ""
    }
    // Create mode: honour a per-field default when provided.
    if (field.type === "boolean") return field.defaultValue ?? false
    if (field.type === "tags") return []
    return field.defaultValue ?? ""
  }

  const form = useForm<z.infer<typeof schema>>({
    resolver: zodResolver(schema),
    defaultValues: useMemo(() => {
      const defaults: Record<string, unknown> = {}
      for (const field of config.fields) {
        defaults[field.key] = getFieldDefault(field, editingItem)
      }
      return defaults
    }, [editingItem, config.fields]),
  })

  // Watch all form values for conditional field visibility
  const watchedValues = useWatch({ control: form.control })

  // Clear a field's value back to its default when its `showWhen` condition stops being met
  // (e.g. resultType switches away from NUMERIC while hasUnit=true), so a stale hidden value
  // can't be submitted.
  useEffect(() => {
    for (const field of config.fields) {
      if (!field.showWhen) continue
      const conditionMet = watchedValues[field.showWhen.field] === field.showWhen.value
      if (!conditionMet && watchedValues[field.key] !== getFieldDefault(field, null)) {
        form.setValue(field.key, getFieldDefault(field, null))
      }
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [watchedValues, config.fields])

  // Reset form when editingItem changes to populate it with current data
  useEffect(() => {
    const defaults: Record<string, unknown> = {}
    for (const field of config.fields) {
      defaults[field.key] = getFieldDefault(field, editingItem)
    }
    form.reset(defaults)
  }, [editingItem, config.fields, form])

  const handleSubmit = async (data: z.infer<typeof schema>) => {
    await onSubmit(data)
    form.reset()
    onOpenChange(false)
  }

  const handleCancel = () => {
    form.reset()
    onOpenChange(false)
  }

  // Build audit info if in edit mode and dates are available
  const auditInfo: AuditInfo | undefined =
    isEdit &&
    editingItem &&
    editingItem.createdDate &&
    editingItem.modifiedDate
      ? {
          createdDate: editingItem.createdDate,
          createdBy: editingItem.createdBy || "",
          modifiedDate: editingItem.modifiedDate,
          modifiedBy: editingItem.modifiedBy || "",
        }
      : undefined

  return (
    <DialogFormWrapper
      open={open}
      onOpenChange={onOpenChange}
      title={isEdit ? `Edit ${config.label}` : `Add ${config.label}`}
      description={
        isEdit ? `Update details for this ${config.label.toLowerCase()}` : `Create a new ${config.label.toLowerCase()}`
      }
      isSubmitting={isSubmitting}
      onSubmit={form.handleSubmit(handleSubmit)}
      onCancel={handleCancel}
      submitText={isEdit ? "Update" : "Create"}
      auditInfo={auditInfo}
      scrollable
    >
      <Form {...form}>
        <div className="space-y-4">
          {!isEdit && config.createWarning ? (
            <div className="flex items-start gap-2 rounded-md border border-amber-200 bg-amber-50 p-2.5 text-[12px] text-amber-800">
              <AlertTriangle className="mt-0.5 h-3.5 w-3.5 shrink-0" aria-hidden />
              <span>{config.createWarning}</span>
            </div>
          ) : null}
          {config.fields.map((field) => {
            // The create endpoint ignores an edit-only field, so the Add dialog does not offer it
            if (field.editOnly && !isEdit) return null

            // Conditional visibility: hide field unless the watch condition is met
            if (field.showWhen) {
              const watchedValue = watchedValues[field.showWhen.field]
              if (watchedValue !== field.showWhen.value) return null
            }

            if (field.type === "text") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <FormControl>
                        <Input
                          placeholder={field.placeholder}
                          maxLength={field.maxLength}
                          {...fieldProps}
                          value={(fieldProps.value as string) ?? ""}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "textarea") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <FormControl>
                        <Textarea
                          placeholder={field.placeholder}
                          className="min-h-[80px]"
                          {...fieldProps}
                          value={(fieldProps.value as string) ?? ""}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "number" || field.type === "display-order") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <FormControl>
                        <Input
                          type="number"
                          min={field.min}
                          max={field.max}
                          placeholder={field.placeholder}
                          onChange={(e) => {
                            const value = e.target.value
                            fieldProps.onChange(value ? Number(value) : undefined)
                          }}
                          value={(fieldProps.value as number | undefined) ?? ""}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "color") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <div className="flex gap-2">
                        <FormControl>
                          <Input
                            type="color"
                            placeholder={field.placeholder}
                            className="h-10 w-20 cursor-pointer"
                            value={(fieldProps.value as string) ?? "#000000"}
                            onChange={fieldProps.onChange}
                          />
                        </FormControl>
                        <FormControl>
                          <Input
                            type="text"
                            placeholder={field.placeholder}
                            value={(fieldProps.value as string) ?? ""}
                            onChange={fieldProps.onChange}
                          />
                        </FormControl>
                      </div>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "select") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <Select
                        value={(fieldProps.value as string) ?? ""}
                        onValueChange={fieldProps.onChange}
                      >
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder={field.placeholder} />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {field.options?.map((option) => (
                            <SelectItem key={option.value} value={option.value}>
                              {option.label}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "relation") {
              const allOptions = relationOptions[field.key] ?? []
              // The value the record already stores stays selectable even if that row has since
              // been deactivated (so the required field doesn't render empty); any other
              // inactive row is hidden and cannot be newly chosen.
              const storedValue = isEdit ? editingItem?.[field.key] : undefined
              const options = allOptions.filter(
                (option) => option.active || option.value === storedValue
              )
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <Select
                        value={(fieldProps.value as string) ?? ""}
                        onValueChange={fieldProps.onChange}
                      >
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue
                              placeholder={
                                options.length === 0 ? "Loading…" : field.placeholder
                              }
                            />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {options.map((option) => (
                            <SelectItem key={option.value} value={option.value}>
                              {option.active ? option.label : `${option.label} (inactive)`}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "boolean") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem className="flex items-center gap-3 space-y-0">
                      <FormControl>
                        <Checkbox
                          checked={(fieldProps.value as boolean) ?? false}
                          onCheckedChange={fieldProps.onChange}
                        />
                      </FormControl>
                      <FormLabel className="!mt-0">{field.label}</FormLabel>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            } else if (field.type === "tags") {
              return (
                <FormField
                  key={field.key}
                  control={form.control}
                  name={field.key}
                  render={({ field: fieldProps }) => (
                    <FormItem>
                      <FormLabel>{field.label}</FormLabel>
                      <FormControl>
                        <TagInput
                          value={(fieldProps.value as string[]) ?? []}
                          onChange={fieldProps.onChange}
                          placeholder={field.placeholder ?? "Type a value and press Enter to add…"}
                        />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              )
            }

            return null
          })}
        </div>
      </Form>
    </DialogFormWrapper>
  )
}
