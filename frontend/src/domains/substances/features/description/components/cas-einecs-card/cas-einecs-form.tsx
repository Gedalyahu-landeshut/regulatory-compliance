"use client"

import React, { useState } from "react"
import { UseFormReturn, FieldArrayWithId } from "react-hook-form"
import { Edit, Save, X, Plus, Trash2, Info, Loader2 } from "lucide-react"

import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import { Separator } from "@/shared/ui/separator"
import { ScrollArea } from "@/shared/ui/scroll-area"
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/shared/ui/table"
import {
    Form,
    FormControl,
    FormField,
    FormItem,
    FormMessage,
} from "@/shared/ui/form"
import {
    Tooltip,
    TooltipContent,
    TooltipProvider,
    TooltipTrigger,
} from "@/shared/ui/tooltip"
import type { AuditInfo } from "@/domains/substances/api/substances"
import { validateCasNumber, validateEinecsNumber } from "@/domains/substances/lib/cas-einecs-validation"
import { cn } from "@/shared/lib/utils"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

interface CasEinecsPair {
    id: string
    cas: string[]
    einecs?: string[]
    source?: string
}

interface CasEinecsFormValues {
    casEinecsPairs: CasEinecsPair[]
}

interface CasEinecsFormProps {
    form: UseFormReturn<CasEinecsFormValues>
    fields: FieldArrayWithId<CasEinecsFormValues, "casEinecsPairs">[]
    isEditing: boolean
    isSubmitting: boolean
    mounted: boolean
    audit: AuditInfo | null
    onEdit: () => void
    onSave: (data: CasEinecsFormValues) => Promise<void>
    onCancel: () => void
    onAddPair: () => void
    onRemovePair: (index: number) => void
}

/**
 * CasEinecsForm Component (Dumb Component)
 *
 * Pure presentation component that renders the CAS/EINECS form UI.
 * All business logic and state management is handled by the parent component.
 */
export function CasEinecsForm({
    form,
    fields,
    isEditing,
    isSubmitting,
    mounted,
    audit,
    onEdit,
    onSave,
    onCancel,
    onAddPair,
    onRemovePair,
}: CasEinecsFormProps) {
    // Track validation errors for inline display
    const [casErrors, setCasErrors] = useState<{ [key: number]: string | null }>({})
    const [einecsErrors, setEinecsErrors] = useState<{ [key: number]: string | null }>({})

    // Track loading states for validation API calls
    const [casLoading, setCasLoading] = useState<{ [key: number]: boolean }>({})
    const [einecsLoading, setEinecsLoading] = useState<{ [key: number]: boolean }>({})

    if (!mounted) {
        return <div className="text-sm text-muted-foreground">Loading...</div>
    }

    return (
        <Form {...form}>
            <form onSubmit={form.handleSubmit(onSave)} className="space-y-4">
                {/* Table with ScrollArea */}
                <ScrollArea className="h-[200px] rounded-md border">
                    <TooltipProvider>
                        <Table>
                            <TableHeader>
                                <TableRow>
                                    <TableHead className="w-[50px]"></TableHead>
                                    <TableHead className="w-[200px]">
                                        <div className="flex items-center gap-2">
                                            <span>CAS No. *</span>
                                            <Tooltip>
                                                <TooltipTrigger asChild>
                                                    <Info className="h-4 w-4 text-muted-foreground cursor-help" />
                                                </TooltipTrigger>
                                                <TooltipContent side="right" className="w-64">
                                                    <div className="space-y-2">
                                                        <p className="font-semibold">CAS Number Format</p>
                                                        <p className="text-xs">Pattern: XX-XX-X to XXXXXXX-XX-X</p>
                                                        <p className="text-xs text-muted-foreground">2-7 digits, hyphen, 2 digits, hyphen, 1 digit</p>
                                                        <div className="mt-2 space-y-1">
                                                            <p className="text-xs font-medium">Valid Examples:</p>
                                                            <ul className="text-xs list-disc list-inside text-muted-foreground">
                                                                <li>50-50-0</li>
                                                                <li>108-88-3</li>
                                                                <li>2550-86-5</li>
                                                                <li>1333097-34-7</li>
                                                            </ul>
                                                        </div>
                                                    </div>
                                                </TooltipContent>
                                            </Tooltip>
                                        </div>
                                    </TableHead>
                                    <TableHead className="w-[200px]">
                                        <div className="flex items-center gap-2">
                                            <span>EINECS No.</span>
                                            <Tooltip>
                                                <TooltipTrigger asChild>
                                                    <Info className="h-4 w-4 text-muted-foreground cursor-help" />
                                                </TooltipTrigger>
                                                <TooltipContent side="right" className="w-64">
                                                    <div className="space-y-2">
                                                        <p className="font-semibold">EINECS Number Format</p>
                                                        <p className="text-xs">Pattern: 2XX-XXX-X to 5XX-XXX-X</p>
                                                        <p className="text-xs text-muted-foreground">Must start with 2-5, then 2 digits, hyphen, 3 digits, hyphen, 1 digit</p>
                                                        <div className="mt-2 space-y-1">
                                                            <p className="text-xs font-medium">Valid Examples:</p>
                                                            <ul className="text-xs list-disc list-inside text-muted-foreground">
                                                                <li>200-001-8</li>
                                                                <li>220-050-0</li>
                                                                <li>350-100-5</li>
                                                                <li>500-005-3</li>
                                                            </ul>
                                                        </div>
                                                        <p className="text-xs mt-2 text-destructive">❌ Invalid: 100-002-7 (starts with 1)</p>
                                                    </div>
                                                </TooltipContent>
                                            </Tooltip>
                                        </div>
                                    </TableHead>
                                    <TableHead className="w-[120px]">Source</TableHead>
                                    {isEditing && <TableHead className="w-[50px]"></TableHead>}
                                </TableRow>
                            </TableHeader>
                        <TableBody>
                            {fields.length === 0 ? (
                                <TableRow>
                                    <TableCell
                                        colSpan={isEditing ? 5 : 4}
                                        className="text-center text-sm text-muted-foreground py-8"
                                    >
                                        No identifiers
                                    </TableCell>
                                </TableRow>
                            ) : (
                                fields.map((field, index) => (
                                    <TableRow key={field.id}>
                                        {/* Primary Badge */}
                                        <TableCell>
                                            {index === 0 && (
                                                <Badge variant="secondary" className="text-xs">
                                                    Primary
                                                </Badge>
                                            )}
                                        </TableCell>

                                        {/* CAS Number */}
                                        <TableCell>
                                            <FormField
                                                control={form.control}
                                                name={`casEinecsPairs.${index}.cas`}
                                                render={({ field: formField }) => (
                                                    <FormItem>
                                                        <FormControl>
                                                            {isEditing ? (
                                                                <div className="space-y-1">
                                                                    <div className="relative">
                                                                        <Input
                                                                            placeholder="e.g., 50-00-0"
                                                                            className={cn(
                                                                                "font-mono text-sm h-8",
                                                                                casErrors[index] && "border-destructive focus-visible:ring-destructive",
                                                                                casLoading[index] && "pr-8"
                                                                            )}
                                                                            disabled={casLoading[index]}
                                                                            onKeyDown={async (e) => {
                                                                                if (e.key === "Enter") {
                                                                                    e.preventDefault()
                                                                                    const input = e.currentTarget
                                                                                    const value = input.value.trim()
                                                                                    const currentValue = formField.value || []

                                                                                    // Clear previous error
                                                                                    setCasErrors(prev => ({ ...prev, [index]: null }))

                                                                                    // Validate CAS format
                                                                                    if (value) {
                                                                                        // Set loading state
                                                                                        setCasLoading(prev => ({ ...prev, [index]: true }))

                                                                                        try {
                                                                                            const validation = await validateCasNumber(value)
                                                                                            if (!validation.isValid) {
                                                                                                setCasErrors(prev => ({ ...prev, [index]: validation.error || null }))
                                                                                                return
                                                                                            }

                                                                                            // Check if already exists
                                                                                            if (currentValue.includes(value)) {
                                                                                                setCasErrors(prev => ({ ...prev, [index]: "This CAS number is already added" }))
                                                                                                return
                                                                                            }

                                                                                            // Add valid CAS to array
                                                                                            formField.onChange([...currentValue, value])
                                                                                            input.value = ""
                                                                                        } finally {
                                                                                            // Clear loading state
                                                                                            setCasLoading(prev => ({ ...prev, [index]: false }))
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }}
                                                                            onChange={() => {
                                                                                // Clear error on input change
                                                                                setCasErrors(prev => ({ ...prev, [index]: null }))
                                                                            }}
                                                                        />
                                                                        {casLoading[index] && (
                                                                            <div className="absolute right-2 top-1/2 -translate-y-1/2">
                                                                                <Loader2 className="h-4 w-4 animate-spin text-muted-foreground" />
                                                                            </div>
                                                                        )}
                                                                    </div>
                                                                    {casErrors[index] && (
                                                                        <p className="text-xs text-destructive mt-1">{casErrors[index]}</p>
                                                                    )}
                                                                    {formField.value && formField.value.length > 0 && (
                                                                        <div className="flex flex-wrap gap-1">
                                                                            {formField.value.map((cas: string, casIndex: number) => (
                                                                                <Badge
                                                                                    key={casIndex}
                                                                                    variant="secondary"
                                                                                    className="text-xs font-mono"
                                                                                >
                                                                                    {cas}
                                                                                    <button
                                                                                        type="button"
                                                                                        onClick={() => {
                                                                                            const currentValue = formField.value || []
                                                                                            const newValues = currentValue.filter(
                                                                                                (_: string, idx: number) => idx !== casIndex
                                                                                            )
                                                                                            formField.onChange(newValues)
                                                                                        }}
                                                                                        className="ml-1 hover:text-destructive"
                                                                                    >
                                                                                        <X className="h-3 w-3" />
                                                                                    </button>
                                                                                </Badge>
                                                                            ))}
                                                                        </div>
                                                                    )}
                                                                </div>
                                                            ) : formField.value && formField.value.length > 0 ? (
                                                                <div className="flex flex-wrap gap-1">
                                                                    {formField.value.map((cas: string, casIndex: number) => (
                                                                        <Badge
                                                                            key={casIndex}
                                                                            variant="secondary"
                                                                            className="text-xs font-mono"
                                                                        >
                                                                            {cas}
                                                                        </Badge>
                                                                    ))}
                                                                </div>
                                                            ) : (
                                                                <span className="text-sm text-muted-foreground italic">
                                                                    —
                                                                </span>
                                                            )}
                                                        </FormControl>
                                                        <FormMessage />
                                                    </FormItem>
                                                )}
                                            />
                                        </TableCell>

                                        {/* EINECS Number */}
                                        <TableCell>
                                            <FormField
                                                control={form.control}
                                                name={`casEinecsPairs.${index}.einecs`}
                                                render={({ field: formField }) => (
                                                    <FormItem>
                                                        <FormControl>
                                                            {isEditing ? (
                                                                <div className="space-y-1">
                                                                    <div className="relative">
                                                                        <Input
                                                                            placeholder="e.g., 200-001-8"
                                                                            className={cn(
                                                                                "font-mono text-sm h-8",
                                                                                einecsErrors[index] && "border-destructive focus-visible:ring-destructive",
                                                                                einecsLoading[index] && "pr-8"
                                                                            )}
                                                                            disabled={einecsLoading[index]}
                                                                            onKeyDown={async (e) => {
                                                                                if (e.key === "Enter") {
                                                                                    e.preventDefault()
                                                                                    const input = e.currentTarget
                                                                                    const value = input.value.trim()
                                                                                    const currentValue = formField.value || []

                                                                                    // Clear previous error
                                                                                    setEinecsErrors(prev => ({ ...prev, [index]: null }))

                                                                                    // Validate EINECS format
                                                                                    if (value) {
                                                                                        // Set loading state
                                                                                        setEinecsLoading(prev => ({ ...prev, [index]: true }))

                                                                                        try {
                                                                                            const validation = await validateEinecsNumber(value)
                                                                                            if (!validation.isValid) {
                                                                                                setEinecsErrors(prev => ({ ...prev, [index]: validation.error || null }))
                                                                                                return
                                                                                            }

                                                                                            // Check if already exists
                                                                                            if (currentValue.includes(value)) {
                                                                                                setEinecsErrors(prev => ({ ...prev, [index]: "This EINECS number is already added" }))
                                                                                                return
                                                                                            }

                                                                                            // Add valid EINECS to array
                                                                                            formField.onChange([...currentValue, value])
                                                                                            input.value = ""
                                                                                        } finally {
                                                                                            // Clear loading state
                                                                                            setEinecsLoading(prev => ({ ...prev, [index]: false }))
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }}
                                                                            onChange={() => {
                                                                                // Clear error on input change
                                                                                setEinecsErrors(prev => ({ ...prev, [index]: null }))
                                                                            }}
                                                                        />
                                                                        {einecsLoading[index] && (
                                                                            <div className="absolute right-2 top-1/2 -translate-y-1/2">
                                                                                <Loader2 className="h-4 w-4 animate-spin text-muted-foreground" />
                                                                            </div>
                                                                        )}
                                                                    </div>
                                                                    {einecsErrors[index] && (
                                                                        <p className="text-xs text-destructive mt-1">{einecsErrors[index]}</p>
                                                                    )}
                                                                    {formField.value && formField.value.length > 0 && (
                                                                        <div className="flex flex-wrap gap-1">
                                                                            {formField.value.map(
                                                                                (einecs: string, einecsIndex: number) => (
                                                                                    <Badge
                                                                                        key={einecsIndex}
                                                                                        variant="secondary"
                                                                                        className="text-xs font-mono"
                                                                                    >
                                                                                        {einecs}
                                                                                        <button
                                                                                            type="button"
                                                                                            onClick={() => {
                                                                                                const currentValue = formField.value || []
                                                                                                const newValues = currentValue.filter(
                                                                                                    (_: string, idx: number) => idx !== einecsIndex
                                                                                                )
                                                                                                formField.onChange(newValues)
                                                                                            }}
                                                                                            className="ml-1 hover:text-destructive"
                                                                                        >
                                                                                            <X className="h-3 w-3" />
                                                                                        </button>
                                                                                    </Badge>
                                                                                )
                                                                            )}
                                                                        </div>
                                                                    )}
                                                                </div>
                                                            ) : formField.value && formField.value.length > 0 ? (
                                                                <div className="flex flex-wrap gap-1">
                                                                    {formField.value.map((einecs: string, einecsIndex: number) => (
                                                                        <Badge
                                                                            key={einecsIndex}
                                                                            variant="secondary"
                                                                            className="text-xs font-mono"
                                                                        >
                                                                            {einecs}
                                                                        </Badge>
                                                                    ))}
                                                                </div>
                                                            ) : (
                                                                <span className="text-sm text-muted-foreground italic">
                                                                    —
                                                                </span>
                                                            )}
                                                        </FormControl>
                                                        <FormMessage />
                                                    </FormItem>
                                                )}
                                            />
                                        </TableCell>

                                        {/* Source */}
                                        <TableCell>
                                            <FormField
                                                control={form.control}
                                                name={`casEinecsPairs.${index}.source`}
                                                render={({ field: formField }) => (
                                                    <FormItem>
                                                        <FormControl>
                                                            {isEditing ? (
                                                                <Input
                                                                    {...formField}
                                                                    placeholder="e.g., Supplier documentation"
                                                                    className="text-sm h-8"
                                                                />
                                                            ) : formField.value ? (
                                                                <span className="text-sm">{formField.value}</span>
                                                            ) : (
                                                                <span className="text-sm text-muted-foreground italic">
                                                                    —
                                                                </span>
                                                            )}
                                                        </FormControl>
                                                        <FormMessage />
                                                    </FormItem>
                                                )}
                                            />
                                        </TableCell>

                                        {/* Delete Button */}
                                        {isEditing && (
                                            <TableCell>
                                                {fields.length > 1 && (
                                                    <Button
                                                        type="button"
                                                        variant="ghost"
                                                        size="sm"
                                                        onClick={() => onRemovePair(index)}
                                                        className="h-8 w-8 p-0 text-destructive hover:text-destructive"
                                                    >
                                                        <Trash2 className="h-4 w-4" />
                                                    </Button>
                                                )}
                                            </TableCell>
                                        )}
                                    </TableRow>
                                ))
                            )}
                        </TableBody>
                    </Table>
                    </TooltipProvider>
                </ScrollArea>

                {/* Add New Pair Button */}
                {isEditing && (
                    <Button
                        type="button"
                        variant="outline"
                        size="sm"
                        onClick={onAddPair}
                        className="w-full gap-2"
                    >
                        <Plus className="h-4 w-4" />
                        Add CAS/EINECS Pair
                    </Button>
                )}

                {/* Action Buttons */}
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

                {/* Audit Trail */}
                {!isEditing && audit && (
                    <>
                        <Separator />
                        <div className="flex justify-end">
                            <AuditInfoPopover
                                createdAt={audit.createdAt}
                                createdBy={audit.createdBy}
                                modifiedAt={audit.updatedAt}
                                modifiedBy={audit.updatedBy}
                                align="end"
                            />
                        </div>
                    </>
                )}
            </form>
        </Form>
    )
}

