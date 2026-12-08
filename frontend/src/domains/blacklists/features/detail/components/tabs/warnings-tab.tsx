"use client"

import * as React from "react"
import { Plus, Edit, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Label } from "@/shared/ui/label"
import { RadioGroup, RadioGroupItem } from "@/shared/ui/radio-group"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { toast } from "sonner"
import type { WarningRule, WarningType, WarningStatus } from "@/domains/blacklists/types"
import { WARNING_TYPES, WARNING_STATUSES } from "@/domains/blacklists/types"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

interface WarningsTabProps {
  blacklistId: string
  rules: WarningRule[]
}

/**
 * RM Warnings Tab
 *
 * Displays warning rules in a table with:
 * - Warning type (GMO Alert, Animal Testing)
 * - Required status value
 * - Applies to (all or specific RMs)
 * - Edit/Delete actions
 */
export function WarningsTab({ blacklistId, rules }: WarningsTabProps) {
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [selectedRule, setSelectedRule] = React.useState<WarningRule | null>(null)

  // Form state for add dialog
  const [warningType, setWarningType] = React.useState<WarningType>("gmo_alert")
  const [requiredValue, setRequiredValue] = React.useState<WarningStatus>("green")
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const handleAddRule = async () => {
    setIsSubmitting(true)
    try {
      // Mock API call
      await new Promise((resolve) => setTimeout(resolve, 500))
      toast.success("Warning rule added")
      setIsAddDialogOpen(false)
      setWarningType("gmo_alert")
      setRequiredValue("green")
    } catch (error) {
      toast.error("Failed to add warning rule")
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleEdit = (rule: WarningRule) => {
    toast.info("Edit functionality coming soon")
  }

  const handleDelete = (rule: WarningRule) => {
    setSelectedRule(rule)
    setIsDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (!selectedRule) return
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success("Warning rule deleted")
    setSelectedRule(null)
  }

  // Helper to get status badge
  const getStatusBadge = (status: WarningStatus) => {
    const info = WARNING_STATUSES[status]
    return (
      <Badge variant="secondary" className={`text-xs ${info.color}`}>
        {status === "green" && "🟢 "}
        {status === "red" && "🔴 "}
        {status === "amber" && "🟠 "}
        {status === "unknown" && "❓ "}
        {info.label}
      </Badge>
    )
  }

  return (
    <Card className="h-full flex flex-col border-slate-200 bg-white shadow-sm">
      <CardHeader className="shrink-0 flex flex-row items-center justify-between pb-4">
        <CardTitle className="text-lg font-semibold">Raw Material Warning Rules</CardTitle>
        <Button size="sm" onClick={() => setIsAddDialogOpen(true)}>
          <Plus className="h-4 w-4 mr-1" />
          Add Rule
        </Button>
      </CardHeader>

      <CardContent className="flex-1 min-h-0 overflow-auto p-0">
        {rules.length === 0 ? (
          <div className="flex items-center justify-center h-full text-slate-500">
            <div className="text-center p-6">
              <p className="text-sm">No warning rules defined yet.</p>
              <p className="text-xs mt-1">
                Click &quot;Add Rule&quot; to require specific warning statuses for raw materials.
              </p>
            </div>
          </div>
        ) : (
          <Table>
            <TableHeader className="sticky top-0 bg-slate-50">
              <TableRow>
                <TableHead className="w-[30%]">Warning Type</TableHead>
                <TableHead className="w-[30%]">Required Value</TableHead>
                <TableHead className="w-[30%]">Applies To</TableHead>
                <TableHead className="w-[10%] text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {rules.map((rule) => (
                <TableRow key={rule.id}>
                  <TableCell className="font-medium text-sm">
                    {WARNING_TYPES[rule.warningType]}
                  </TableCell>
                  <TableCell>{getStatusBadge(rule.requiredValue)}</TableCell>
                  <TableCell className="text-sm text-slate-600">
                    {rule.appliesTo === "all"
                      ? "All raw materials"
                      : `${(rule.appliesTo as string[]).length} specific RMs`}
                  </TableCell>
                  <TableCell className="text-right">
                    <div className="flex items-center justify-end gap-1">
                      <TooltipProvider>
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="sm"
                              className="h-8 w-8 p-0"
                              onClick={() => handleEdit(rule)}
                            >
                              <Edit className="h-4 w-4 text-slate-600" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>Edit rule</TooltipContent>
                        </Tooltip>

                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="sm"
                              className="h-8 w-8 p-0 hover:bg-red-50"
                              onClick={() => handleDelete(rule)}
                            >
                              <Trash2 className="h-4 w-4 text-red-600" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>Delete rule</TooltipContent>
                        </Tooltip>
                      </TooltipProvider>
                    </div>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        )}
      </CardContent>

      {/* Add Warning Rule Dialog */}
      <Dialog open={isAddDialogOpen} onOpenChange={setIsAddDialogOpen}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle>Add Warning Rule</DialogTitle>
            <DialogDescription>
              Require specific warning status values for raw materials.
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-6 py-4">
            {/* Warning Type */}
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Warning Type <span className="text-destructive">*</span>
              </Label>
              <Select value={warningType} onValueChange={(v) => setWarningType(v as WarningType)}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Object.entries(WARNING_TYPES).map(([key, label]) => (
                    <SelectItem key={key} value={key}>
                      {label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            {/* Required Value */}
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Required Value <span className="text-destructive">*</span>
              </Label>
              <RadioGroup
                value={requiredValue}
                onValueChange={(v) => setRequiredValue(v as WarningStatus)}
                className="grid grid-cols-2 gap-2"
              >
                {Object.entries(WARNING_STATUSES).map(([key, info]) => (
                  <div key={key} className="flex items-center space-x-2">
                    <RadioGroupItem value={key} id={key} />
                    <Label htmlFor={key} className="font-normal cursor-pointer">
                      {key === "green" && "🟢 "}
                      {key === "red" && "🔴 "}
                      {key === "amber" && "🟠 "}
                      {key === "unknown" && "❓ "}
                      {info.label}
                    </Label>
                  </div>
                ))}
              </RadioGroup>
            </div>

            {/* Applies To (simplified - always "all" for now) */}
            <div className="space-y-2">
              <Label className="text-sm font-medium">Applies To</Label>
              <p className="text-sm text-slate-600 bg-slate-50 p-2 rounded">
                All raw materials
              </p>
              <p className="text-xs text-slate-500">
                In a future version, you&apos;ll be able to select specific raw materials.
              </p>
            </div>
          </div>

          <DialogFooter>
            <Button
              variant="outline"
              onClick={() => setIsAddDialogOpen(false)}
              disabled={isSubmitting}
            >
              Cancel
            </Button>
            <Button onClick={handleAddRule} disabled={isSubmitting}>
              {isSubmitting ? "Adding..." : "Add Rule"}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      <DeleteConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        entry={selectedRule}
        onConfirm={handleConfirmDelete}
        title="Delete Warning Rule"
        getEntityName={(rule) => WARNING_TYPES[rule.warningType]}
        getEntityType={() => "warning rule"}
        warningMessage="This action cannot be undone. This will permanently remove this warning requirement from the blacklist."
      />
    </Card>
  )
}
