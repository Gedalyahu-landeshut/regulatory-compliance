"use client"

import React from "react"
import { UseFormReturn } from "react-hook-form"
import { Save, X } from "lucide-react"

import type { AuditInfo } from "@/domains/substances/api/substances"
import { Button } from "@/shared/ui/button"
import { InciSelector } from "@/domains/inci/components"
import { Label } from "@/shared/ui/label"
import { Separator } from "@/shared/ui/separator"
import {
    Form,
    FormControl,
    FormField,
    FormItem,
    FormLabel,
    FormMessage,
    FormDescription,
} from "@/shared/ui/form"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"

interface IdentificationFormValues {
    euName: string
    usName: string
}

interface IdentificationFormProps {
    form: UseFormReturn<IdentificationFormValues>
    isEditing: boolean
    isSubmitting: boolean
    mounted: boolean
    audit: AuditInfo | null
    onSave: (data: IdentificationFormValues) => Promise<void>
    onCancel: () => void
    preloadedIncis: Array<{ id: string; name: string }>
}

/**
 * IdentificationForm Component (Dumb Component)
 *
 * Pure presentation component that renders the identification form UI.
 * All business logic and state management is handled by the parent component.
 */
export function IdentificationForm({
    form,
    isEditing,
    isSubmitting,
    mounted,
    audit,
    onSave,
    onCancel,
    preloadedIncis,
}: IdentificationFormProps) {
    if (!mounted) {
        return <div className="text-sm text-muted-foreground">Loading...</div>
    }

    return (
        <Form {...form}>
            <form onSubmit={form.handleSubmit(onSave)} className="space-y-6">
                {/* Basic INCI Names */}
                <div className="grid gap-3 md:grid-cols-2">
                    {/* INCI Europe */}
                    <FormField
                        control={form.control}
                        name="euName"
                        render={({ field }) => (
                            <FormItem className="flex flex-col">
                                <div className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${isEditing ? 'hover:bg-slate-100/50 transition-colors' : ''}`}>
                                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                                        EU INCI *
                                    </FormLabel>
                                    {isEditing ? (
                                        <FormControl>
                                            <div className="mt-2">
                                                <InciSelector
                                                    value={field.value}
                                                    onValueChange={field.onChange}
                                                    valueType="name"
                                                    placeholder="Select EU INCI..."
                                                    disabled={isSubmitting}
                                                    preloadedOptions={preloadedIncis}
                                                />
                                            </div>
                                        </FormControl>
                                    ) : (
                                        <p className="mt-2 text-sm font-semibold text-slate-900">
                                            {field.value}
                                        </p>
                                    )}
                                </div>
                                <FormMessage />
                            </FormItem>
                        )}
                    />

                    {/* INCI USA */}
                    <FormField
                        control={form.control}
                        name="usName"
                        render={({ field }) => (
                            <FormItem className="flex flex-col">
                                <div className={`rounded-md border border-slate-200/60 bg-slate-50/50 p-3 ${isEditing ? 'hover:bg-slate-100/50 transition-colors' : ''}`}>
                                    <FormLabel className="text-xs font-medium uppercase tracking-wide text-slate-600">
                                        US INCI *
                                    </FormLabel>
                                    {isEditing ? (
                                        <FormControl>
                                            <div className="mt-2">
                                                <InciSelector
                                                    value={field.value}
                                                    onValueChange={field.onChange}
                                                    valueType="name"
                                                    placeholder="Select US INCI..."
                                                    disabled={isSubmitting}
                                                    preloadedOptions={preloadedIncis}
                                                />
                                            </div>
                                        </FormControl>
                                    ) : (
                                        <p className="mt-2 text-sm font-semibold text-slate-900">
                                            {field.value}
                                        </p>
                                    )}
                                </div>
                                <FormMessage />
                            </FormItem>
                        )}
                    />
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

