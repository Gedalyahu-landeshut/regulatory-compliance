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
import { toast } from "sonner"
import type { ImpurityRule } from "@/domains/blacklists/types"
import { AddImpurityRuleDialog } from "../modals/add-impurity-rule-modal"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"

interface ImpuritiesTabProps {
  blacklistId: string
  rules: ImpurityRule[]
}

/**
 * Impurities Tab
 *
 * Displays impurity rules in a table with:
 * - Impurity name and CAS number
 * - Rule type (Formula Total / Per Raw Material)
 * - Maximum value and unit
 * - Edit/Delete actions
 */
export function ImpuritiesTab({ blacklistId, rules }: ImpuritiesTabProps) {
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [selectedRule, setSelectedRule] = React.useState<ImpurityRule | null>(null)

  const handleAddRule = async (data: any) => {
    // Mock API call
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success("Impurity rule added")
    setIsAddDialogOpen(false)
  }

  const handleEdit = (rule: ImpurityRule) => {
    // TODO: Implement edit functionality
    toast.info("Edit functionality coming soon")
  }

  const handleDelete = (rule: ImpurityRule) => {
    setSelectedRule(rule)
    setIsDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (!selectedRule) return
    // Mock API call
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success("Impurity rule deleted")
    setSelectedRule(null)
  }

  // Helper to get rule type badge
  const getRuleTypeBadge = (ruleType: ImpurityRule["ruleType"]) => {
    const styles = {
      formula_total: "bg-blue-50 text-blue-700",
      per_raw_material: "bg-amber-50 text-amber-700",
    }
    const labels = {
      formula_total: "Formula Total",
      per_raw_material: "Per RM",
    }
    return (
      <Badge variant="secondary" className={`text-xs ${styles[ruleType]}`}>
        {labels[ruleType]}
      </Badge>
    )
  }

  // Helper to format unit
  const formatUnit = (unit: string) => {
    return unit.toUpperCase()
  }

  return (
    <Card className="h-full flex flex-col border-slate-200 bg-white shadow-sm">
      <CardHeader className="shrink-0 flex flex-row items-center justify-between pb-4">
        <CardTitle className="text-lg font-semibold">Impurity Rules</CardTitle>
        <Button size="sm" onClick={() => setIsAddDialogOpen(true)}>
          <Plus className="h-4 w-4 mr-1" />
          Add Rule
        </Button>
      </CardHeader>

      <CardContent className="flex-1 min-h-0 overflow-auto p-0">
        {rules.length === 0 ? (
          <div className="flex items-center justify-center h-full text-slate-500">
            <div className="text-center p-6">
              <p className="text-sm">No impurity rules defined yet.</p>
              <p className="text-xs mt-1">
                Click &quot;Add Rule&quot; to set impurity concentration limits.
              </p>
            </div>
          </div>
        ) : (
          <Table>
            <TableHeader className="sticky top-0 bg-slate-50">
              <TableRow>
                <TableHead className="w-[30%]">Impurity</TableHead>
                <TableHead className="w-[15%]">CAS</TableHead>
                <TableHead className="w-[20%]">Rule Type</TableHead>
                <TableHead className="w-[15%] text-right">Max Value</TableHead>
                <TableHead className="w-[10%]">Unit</TableHead>
                <TableHead className="w-[10%] text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {rules.map((rule) => (
                <TableRow key={rule.id}>
                  <TableCell className="font-medium text-sm">
                    {rule.impurityName}
                  </TableCell>
                  <TableCell className="text-sm text-slate-600">
                    {rule.casNumber}
                  </TableCell>
                  <TableCell>{getRuleTypeBadge(rule.ruleType)}</TableCell>
                  <TableCell className="text-right text-sm font-medium">
                    {rule.maxValue}
                  </TableCell>
                  <TableCell className="text-sm text-slate-600">
                    {formatUnit(rule.unit)}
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

      {/* Dialogs */}
      <AddImpurityRuleDialog
        open={isAddDialogOpen}
        onOpenChange={setIsAddDialogOpen}
        onSubmit={handleAddRule}
      />

      <DeleteConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        entry={selectedRule}
        onConfirm={handleConfirmDelete}
        title="Delete Impurity Rule"
        getEntityName={(rule) => `${rule.impurityName} (${rule.casNumber})`}
        getEntityType={() => "impurity rule"}
        warningMessage="This action cannot be undone. This will permanently remove this impurity limit from the blacklist."
      />
    </Card>
  )
}
