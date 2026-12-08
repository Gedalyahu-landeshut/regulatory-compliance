"use client"

import * as React from "react"
import { Plus, Edit, Trash2 } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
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
import type { SubstanceRule, SubstanceRuleSubmitData } from "@/domains/blacklists/types"
import { AddSubstanceRuleDialog } from "../modals/add-substance-rule-modal"
import { DeleteConfirmationDialog } from "@/shared/components/dialogs"
import { mockSearchableSubstances } from "@/domains/blacklists/lib/mock-data"

interface SubstancesTabProps {
  blacklistId: string
  rules: SubstanceRule[]
}

/**
 * Substances Tab
 *
 * Displays substance rules in a table with:
 * - Substance name (resolved from substanceId)
 * - Concentration limits (Min/Max %)
 * - Comments
 * - Edit/Delete actions
 */
export function SubstancesTab({ blacklistId, rules }: SubstancesTabProps) {
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = React.useState(false)
  const [selectedRule, setSelectedRule] = React.useState<SubstanceRule | null>(null)

  // Build substance lookup map for name resolution
  const substanceMap = React.useMemo(
    () => new Map(mockSearchableSubstances.map((s) => [s.id, s])),
    []
  )

  const handleAddRule = async (rulesData: SubstanceRuleSubmitData[]) => {
    // Mock API call - in real app, this would create multiple rules
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success(`${rulesData.length} substance rule(s) added`)
    setIsAddDialogOpen(false)
  }

  const handleEdit = (rule: SubstanceRule) => {
    // TODO: Implement edit functionality
    toast.info("Edit functionality coming soon")
  }

  const handleDelete = (rule: SubstanceRule) => {
    setSelectedRule(rule)
    setIsDeleteDialogOpen(true)
  }

  const handleConfirmDelete = async () => {
    if (!selectedRule) return
    // Mock API call
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success("Substance rule deleted")
    setSelectedRule(null)
  }

  // Helper to get substance name from ID
  const getSubstanceName = (substanceId: string): string => {
    const substance = substanceMap.get(substanceId)
    return substance?.name || substanceId
  }

  // Helper to get substance CAS number
  const getSubstanceCas = (substanceId: string): string | undefined => {
    return substanceMap.get(substanceId)?.casNumber
  }

  return (
    <Card className="h-full flex flex-col border-slate-200 bg-white shadow-sm">
      <CardHeader className="shrink-0 flex flex-row items-center justify-between pb-4">
        <CardTitle className="text-lg font-semibold">Substance Rules</CardTitle>
        <Button size="sm" onClick={() => setIsAddDialogOpen(true)}>
          <Plus className="h-4 w-4 mr-1" />
          Add Rule
        </Button>
      </CardHeader>

      <CardContent className="flex-1 min-h-0 overflow-auto p-0">
        {rules.length === 0 ? (
          <div className="flex items-center justify-center h-full text-slate-500">
            <div className="text-center p-6">
              <p className="text-sm">No substance rules defined yet.</p>
              <p className="text-xs mt-1">
                Click &quot;Add Rule&quot; to create your first substance restriction.
              </p>
            </div>
          </div>
        ) : (
          <Table>
            <TableHeader className="sticky top-0 bg-slate-50">
              <TableRow>
                <TableHead className="w-[40%]">Substance</TableHead>
                <TableHead className="w-[10%] text-right">Min %</TableHead>
                <TableHead className="w-[10%] text-right">Max %</TableHead>
                <TableHead className="w-[30%]">Comment</TableHead>
                <TableHead className="w-[10%] text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {rules.map((rule) => {
                const substanceName = getSubstanceName(rule.substanceId)
                const casNumber = getSubstanceCas(rule.substanceId)
                return (
                  <TableRow key={rule.id}>
                    <TableCell className="font-medium text-sm">
                      <div className="flex flex-col">
                        <span>{substanceName}</span>
                        {casNumber && (
                          <span className="text-xs text-slate-500">
                            CAS: {casNumber}
                          </span>
                        )}
                      </div>
                    </TableCell>
                    <TableCell className="text-right text-sm">
                      {rule.minPercentage !== undefined ? `${rule.minPercentage}%` : "—"}
                    </TableCell>
                    <TableCell className="text-right text-sm font-medium">
                      {rule.maxPercentage}%
                    </TableCell>
                    <TableCell className="text-sm text-slate-600">
                      <TooltipProvider>
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <span className="truncate block max-w-[250px]">
                              {rule.comment || "—"}
                            </span>
                          </TooltipTrigger>
                          {rule.comment && (
                            <TooltipContent side="top" className="max-w-xs">
                              <p className="text-xs">{rule.comment}</p>
                            </TooltipContent>
                          )}
                        </Tooltip>
                      </TooltipProvider>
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
                )
              })}
            </TableBody>
          </Table>
        )}
      </CardContent>

      {/* Dialogs */}
      <AddSubstanceRuleDialog
        open={isAddDialogOpen}
        onOpenChange={setIsAddDialogOpen}
        onSubmit={handleAddRule}
      />

      <DeleteConfirmationDialog
        open={isDeleteDialogOpen}
        onOpenChange={setIsDeleteDialogOpen}
        entry={selectedRule}
        onConfirm={handleConfirmDelete}
        title="Delete Substance Rule"
        getEntityName={(rule) => getSubstanceName(rule.substanceId)}
        getEntityType={() => "substance rule"}
        warningMessage="This action cannot be undone. This will permanently remove this substance restriction from the blacklist."
      />
    </Card>
  )
}
