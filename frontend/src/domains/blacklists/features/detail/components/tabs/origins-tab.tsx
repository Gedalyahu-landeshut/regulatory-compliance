"use client"

import * as React from "react"
import { Plus, Edit, Trash2, X } from "lucide-react"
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
import type { OriginRule, OriginRuleMode } from "@/domains/blacklists/types"
import { ORIGIN_TYPES } from "@/domains/blacklists/types"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

interface OriginsTabProps {
  blacklistId: string
  rules: OriginRule[]
}

/**
 * Origins Tab
 *
 * Displays origin rules in a table with:
 * - Rule mode (Allow Only / Block)
 * - Selected origins
 * - Edit/Delete actions
 */
export function OriginsTab({ blacklistId, rules }: OriginsTabProps) {
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [selectedRule, setSelectedRule] = React.useState<OriginRule | null>(null)

  // Form state for add dialog
  const [ruleMode, setRuleMode] = React.useState<OriginRuleMode>("allow_only")
  const [selectedOrigins, setSelectedOrigins] = React.useState<string[]>([])
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const handleAddRule = async () => {
    if (selectedOrigins.length === 0) {
      toast.error("Select at least one origin")
      return
    }

    setIsSubmitting(true)
    try {
      // Mock API call
      await new Promise((resolve) => setTimeout(resolve, 500))
      toast.success("Origin rule added")
      setIsAddDialogOpen(false)
      setRuleMode("allow_only")
      setSelectedOrigins([])
    } catch (error) {
      toast.error("Failed to add origin rule")
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleEdit = (rule: OriginRule) => {
    toast.info("Edit functionality coming soon")
  }

  const handleDelete = (rule: OriginRule) => {
    setSelectedRule(rule)
    setIsDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (!selectedRule) return
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success("Origin rule deleted")
    setSelectedRule(null)
  }

  const handleAddOrigin = (origin: string) => {
    if (origin && !selectedOrigins.includes(origin)) {
      setSelectedOrigins((prev) => [...prev, origin])
    }
  }

  const handleRemoveOrigin = (origin: string) => {
    setSelectedOrigins((prev) => prev.filter((o) => o !== origin))
  }

  // Helper to get rule mode badge
  const getRuleModeBadge = (mode: OriginRuleMode) => {
    const styles = {
      allow_only: "bg-green-50 text-green-700",
      block: "bg-red-50 text-red-700",
    }
    const labels = {
      allow_only: "Allow Only",
      block: "Block",
    }
    return (
      <Badge variant="secondary" className={`text-xs ${styles[mode]}`}>
        {labels[mode]}
      </Badge>
    )
  }

  // Get available origins (exclude already selected)
  const availableOrigins = ORIGIN_TYPES.filter((o) => !selectedOrigins.includes(o))

  return (
    <Card className="h-full flex flex-col border-slate-200 bg-white shadow-sm">
      <CardHeader className="shrink-0 flex flex-row items-center justify-between pb-4">
        <CardTitle className="text-lg font-semibold">Origin Rules</CardTitle>
        <Button size="sm" onClick={() => setIsAddDialogOpen(true)}>
          <Plus className="h-4 w-4 mr-1" />
          Add Rule
        </Button>
      </CardHeader>

      <CardContent className="flex-1 min-h-0 overflow-auto p-0">
        {rules.length === 0 ? (
          <div className="flex items-center justify-center h-full text-slate-500">
            <div className="text-center p-6">
              <p className="text-sm">No origin rules defined yet.</p>
              <p className="text-xs mt-1">
                Click &quot;Add Rule&quot; to restrict ingredients by their origin.
              </p>
            </div>
          </div>
        ) : (
          <Table>
            <TableHeader className="sticky top-0 bg-slate-50">
              <TableRow>
                <TableHead className="w-[25%]">Rule Mode</TableHead>
                <TableHead className="w-[65%]">Selected Origins</TableHead>
                <TableHead className="w-[10%] text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {rules.map((rule) => (
                <TableRow key={rule.id}>
                  <TableCell>{getRuleModeBadge(rule.ruleMode)}</TableCell>
                  <TableCell>
                    <div className="flex flex-wrap gap-1">
                      {rule.origins.map((origin) => (
                        <Badge
                          key={origin}
                          variant="secondary"
                          className="text-xs bg-slate-100 text-slate-700"
                        >
                          {origin}
                        </Badge>
                      ))}
                    </div>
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

      {/* Add Origin Rule Dialog */}
      <Dialog open={isAddDialogOpen} onOpenChange={setIsAddDialogOpen}>
        <DialogContent className="sm:max-w-md">
          <DialogHeader>
            <DialogTitle>Add Origin Rule</DialogTitle>
            <DialogDescription>
              Restrict ingredients based on their origin type.
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-6 py-4">
            {/* Rule Mode */}
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Rule Mode <span className="text-destructive">*</span>
              </Label>
              <RadioGroup
                value={ruleMode}
                onValueChange={(v) => setRuleMode(v as OriginRuleMode)}
                className="space-y-2"
              >
                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="allow_only" id="allow_only" />
                  <Label htmlFor="allow_only" className="font-normal cursor-pointer">
                    Allow Only (whitelist)
                  </Label>
                </div>
                <div className="flex items-center space-x-2">
                  <RadioGroupItem value="block" id="block" />
                  <Label htmlFor="block" className="font-normal cursor-pointer">
                    Block (blacklist)
                  </Label>
                </div>
              </RadioGroup>
            </div>

            {/* Select Origins */}
            <div className="space-y-3">
              <Label className="text-sm font-medium">
                Select Origins <span className="text-destructive">*</span>
              </Label>
              <Select value="" onValueChange={handleAddOrigin}>
                <SelectTrigger>
                  <SelectValue placeholder="Add an origin..." />
                </SelectTrigger>
                <SelectContent>
                  {availableOrigins.length > 0 ? (
                    availableOrigins.map((origin) => (
                      <SelectItem key={origin} value={origin}>
                        {origin}
                      </SelectItem>
                    ))
                  ) : (
                    <div className="px-2 py-1.5 text-sm text-slate-500">
                      All origins selected
                    </div>
                  )}
                </SelectContent>
              </Select>

              {/* Selected origins */}
              {selectedOrigins.length > 0 && (
                <div className="flex flex-wrap gap-1 mt-2">
                  {selectedOrigins.map((origin) => (
                    <Badge
                      key={origin}
                      variant="secondary"
                      className="text-xs bg-blue-50 text-blue-700 gap-1"
                    >
                      {origin}
                      <button
                        type="button"
                        onClick={() => handleRemoveOrigin(origin)}
                        className="hover:bg-blue-100 rounded-full p-0.5"
                      >
                        <X className="h-3 w-3" />
                      </button>
                    </Badge>
                  ))}
                </div>
              )}
            </div>

            {/* Explanation */}
            <div className="bg-slate-50 rounded-md p-3">
              <p className="text-xs text-slate-600">
                {ruleMode === "allow_only"
                  ? "Only ingredients with the selected origins will be allowed in the formula."
                  : "Ingredients with the selected origins will be blocked from the formula."}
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
        title="Delete Origin Rule"
        getEntityName={(rule) =>
          `${rule.ruleMode === "allow_only" ? "Allow" : "Block"}: ${rule.origins.join(", ")}`
        }
        getEntityType={() => "origin rule"}
        warningMessage="This action cannot be undone. This will permanently remove this origin restriction from the blacklist."
      />
    </Card>
  )
}
