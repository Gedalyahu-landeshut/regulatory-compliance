"use client"

import * as React from "react"
import { Edit, Trash2, AlertTriangle, Filter, ArrowRightLeft } from "lucide-react"

import type {
  IngredientCompositionResponse,
  AllergenCompositionResponse,
} from "@/domains/raw-materials/api/composition"

import type { CompositionFilterType } from "@/domains/raw-materials/models"
import {
  formatPercentage,
  mergeCompositionRows,
  filterCompositionRows,
  countExcludedAllergens,
  isAllergenInIngredients,
  isAllergenInAllergenTable,
  shouldShowAllergenToggle,
  getAllergenToggleTooltip,
  getSelectedCasDisplay,
  getSelectedEinecsDisplay,
} from "@/domains/raw-materials/models"

import { useCompositionTableState, useCompositionTableActions } from "@/domains/raw-materials/hooks/composition/composition-card"
import { DeleteCompositionDialog } from "./modals/delete-composition-dialog"

import { Button } from "@/shared/ui/button"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
  TableFooter,
} from "@/shared/ui/table"
import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuRadioGroup,
  DropdownMenuRadioItem,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"
import { cn } from "@/shared/lib/utils"

interface CompositionTableProps {
  ingredients: IngredientCompositionResponse[]
  allergens: AllergenCompositionResponse[]
  ingredientTotalPercentage: number
  allergenTotalPercentage: number
  isEditable: boolean
  onEditIngredient: (ingredient: IngredientCompositionResponse) => void
  onEditAllergen: (allergen: AllergenCompositionResponse) => void
  onDeleteIngredient: (ingredientId: string) => Promise<boolean>
  onDeleteAllergen: (allergenId: string) => Promise<boolean>
  onToggleAllergenInMain: (allergenId: string, includeInMain: boolean) => Promise<boolean>
  onUpdateIngredient: (ingredientId: string, data: { includeInAllergens: boolean }) => Promise<boolean>
}

export function CompositionTable({
  ingredients,
  allergens,
  ingredientTotalPercentage,
  allergenTotalPercentage,
  isEditable,
  onEditIngredient,
  onEditAllergen,
  onDeleteIngredient,
  onDeleteAllergen,
  onToggleAllergenInMain,
  onUpdateIngredient,
}: CompositionTableProps) {
  // State management
  const tableState = useCompositionTableState()

  // Action handlers
  const { handleDelete, handleEdit, handleToggle } = useCompositionTableActions({
    ingredients,
    allergens,
    onDeleteIngredient,
    onDeleteAllergen,
    onEditIngredient,
    onEditAllergen,
    onToggleAllergenInMain,
    onUpdateIngredient,
    onSetTogglingId: tableState.setTogglingId,
    onSetIsDeleting: tableState.setIsDeleting,
  })

  // Merge and filter rows
  const allRows = React.useMemo(
    () => mergeCompositionRows(ingredients, allergens),
    [ingredients, allergens]
  )

  const filteredRows = React.useMemo(() => {
    return filterCompositionRows(allRows, tableState.filter)
  }, [allRows, tableState.filter])

  // Count for filter badges
  const ingredientCount = ingredients.length
  const allergenCount = countExcludedAllergens(allergens)

  // Delete confirmation handler
  const handleConfirmDelete = React.useCallback(async () => {
    if (!tableState.rowToDelete) return
    await handleDelete(tableState.rowToDelete)
    tableState.closeDeleteDialog()
  }, [tableState, handleDelete])

  // Total percentage status
  const getTotalStatus = () => {
    const total = ingredientTotalPercentage

    if (total < 99.999999) {
      return {
        color: "text-orange-600",
        pulse: true,
      }
    } else if (total > 100.000001) {
      return {
        color: "text-red-600",
        pulse: false,
      }
    }
    return {
      color: "text-green-600",
      pulse: false,
    }
  }

  const totalStatus = getTotalStatus()

  return (
    <>
      <div className="space-y-3">
        {/* Header with Filter */}
        <div className="flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-700">Substances</h3>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline" size="sm" className="gap-2">
                <Filter className="h-4 w-4" />
                {tableState.filter === "all" && "All"}
                {tableState.filter === "ingredients" && `Ingredients (${ingredientCount})`}
                {tableState.filter === "allergens" && `Allergens (${allergenCount})`}
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuRadioGroup value={tableState.filter} onValueChange={(v) => tableState.setFilter(v as CompositionFilterType)}>
                <DropdownMenuRadioItem value="all">
                  All ({allRows.length})
                </DropdownMenuRadioItem>
                <DropdownMenuRadioItem value="ingredients">
                  Ingredients ({ingredientCount})
                </DropdownMenuRadioItem>
                <DropdownMenuRadioItem value="allergens">
                  Allergens ({allergenCount})
                </DropdownMenuRadioItem>
              </DropdownMenuRadioGroup>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>

        {/* Table */}
        <div className="rounded-md border">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-[50px]">Type</TableHead>
                <TableHead className="w-[180px]">INCI Name (EU)</TableHead>
                <TableHead className="w-[180px]">INCI Name (US)</TableHead>
                <TableHead className="w-[120px]">CAS Number</TableHead>
                <TableHead className="w-[120px]">EINECS Number</TableHead>
                <TableHead className="text-right w-[100px]">% Used</TableHead>
                <TableHead className="text-right w-[80px]">% Min</TableHead>
                <TableHead className="text-right w-[80px]">% Max</TableHead>
                <TableHead className="w-[120px]">Origins</TableHead>
                <TableHead className="w-[180px]">REACH Reg. No.</TableHead>
                {isEditable && <TableHead className="text-right w-[100px]">Actions</TableHead>}
              </TableRow>
            </TableHeader>
            <TableBody>
              {filteredRows.length === 0 ? (
                <TableRow>
                  <TableCell
                    colSpan={isEditable ? 11 : 10}
                    className="text-center text-muted-foreground py-8"
                  >
                    {tableState.filter === "all"
                      ? 'No substances yet. Click "Add Substance" to begin.'
                      : `No ${tableState.filter} found.`}
                  </TableCell>
                </TableRow>
              ) : (
                filteredRows.map((row) => {
                  const isAllergenRow = isAllergenInAllergenTable(row)
                  const isAllergenInIngredientsTable = isAllergenInIngredients(row)
                  const isExcluded = isAllergenRow && !row.includeInMainIngredients

                  return (
                    <TableRow
                      key={`${row.type}-${row.substanceId}`}
                      className={cn(
                        isExcluded && "bg-orange-50/50",
                        isAllergenInIngredientsTable && "bg-amber-50/30"
                      )}
                    >
                      {/* Type Badge */}
                      <TableCell>
                        {shouldShowAllergenToggle(row) ? (
                          <TooltipProvider>
                            <Tooltip>
                              <TooltipTrigger>
                                <Badge
                                  variant="outline"
                                  className={cn(
                                    "text-xs",
                                    isExcluded
                                      ? "bg-orange-100 text-orange-700 border-orange-300"
                                      : "bg-amber-100 text-amber-700 border-amber-300"
                                  )}
                                >
                                  <AlertTriangle className="h-3 w-3 mr-1" />
                                  A
                                </Badge>
                              </TooltipTrigger>
                              <TooltipContent>
                                {isExcluded
                                  ? "Allergen (excluded from 100% total)"
                                  : "Allergen substance (included in 100% total)"}
                              </TooltipContent>
                            </Tooltip>
                          </TooltipProvider>
                        ) : (
                          <Badge variant="outline" className="text-xs bg-slate-50 text-slate-600 border-slate-200">
                            I
                          </Badge>
                        )}
                      </TableCell>

                      {/* INCI EU */}
                      <TableCell className="font-medium">
                        <div className="flex flex-col gap-1">
                          {row.inciNameEu}
                          {isAllergenRow && row.allergenGroupNames && row.allergenGroupNames.length > 0 && (
                            <div className="flex flex-wrap gap-1">
                              {row.allergenGroupNames.slice(0, 2).map((group, idx) => (
                                <Badge
                                  key={idx}
                                  variant="outline"
                                  className="text-[10px] bg-orange-50 text-orange-600 border-orange-200"
                                >
                                  {group}
                                </Badge>
                              ))}
                              {row.allergenGroupNames.length > 2 && (
                                <Badge variant="outline" className="text-[10px]">
                                  +{row.allergenGroupNames.length - 2}
                                </Badge>
                              )}
                            </div>
                          )}
                        </div>
                      </TableCell>

                      {/* INCI US */}
                      <TableCell>{row.inciNameUs}</TableCell>

                      {/* CAS */}
                      <TableCell className="font-mono text-sm">
                        {getSelectedCasDisplay(row.identifiers, row.selectedIdentifierId)}
                      </TableCell>

                      {/* EINECS */}
                      <TableCell className="font-mono text-sm">
                        {getSelectedEinecsDisplay(row.identifiers, row.selectedIdentifierId)}
                      </TableCell>

                      {/* % Used */}
                      <TableCell className="text-right font-medium">
                        {formatPercentage(row.percentageUsed)}
                      </TableCell>

                      {/* % Min */}
                      <TableCell className="text-right text-muted-foreground">
                        {formatPercentage(row.percentageMin)}
                      </TableCell>

                      {/* % Max */}
                      <TableCell className="text-right text-muted-foreground">
                        {formatPercentage(row.percentageMax)}
                      </TableCell>

                      {/* Origins */}
                      <TableCell className="text-sm text-muted-foreground">
                        {row.origins || "—"}
                      </TableCell>

                      {/* REACH Registration Number */}
                      <TableCell className="font-mono text-xs text-muted-foreground">
                        {row.reachRegistrationNumber || "—"}
                      </TableCell>

                      {/* Actions */}
                      {isEditable && (
                        <TableCell className="text-right">
                          <div className="flex justify-end gap-1">
                            {/* Toggle include/exclude for allergens or allergen substances */}
                            {shouldShowAllergenToggle(row) && (
                              <TooltipProvider>
                                <Tooltip>
                                  <TooltipTrigger asChild>
                                    <Button
                                      variant="ghost"
                                      size="icon"
                                      onClick={() => handleToggle(row)}
                                      disabled={tableState.togglingId === row.id}
                                      className={cn(
                                        isAllergenInIngredientsTable || row.includeInMainIngredients
                                          ? "text-green-600 hover:text-green-700 hover:bg-green-50"
                                          : "text-orange-600 hover:text-orange-700 hover:bg-orange-50"
                                      )}
                                    >
                                      <ArrowRightLeft className="h-4 w-4" />
                                    </Button>
                                  </TooltipTrigger>
                                  <TooltipContent>
                                    {getAllergenToggleTooltip(row)}
                                  </TooltipContent>
                                </Tooltip>
                              </TooltipProvider>
                            )}
                            <TooltipProvider>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <Button variant="ghost" size="icon" onClick={() => handleEdit(row)}>
                                    <Edit className="h-4 w-4" />
                                  </Button>
                                </TooltipTrigger>
                                <TooltipContent>Edit</TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                            <TooltipProvider>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <Button
                                    variant="ghost"
                                    size="icon"
                                    onClick={() => tableState.openDeleteDialog(row)}
                                  >
                                    <Trash2 className="h-4 w-4" />
                                  </Button>
                                </TooltipTrigger>
                                <TooltipContent>Delete</TooltipContent>
                              </Tooltip>
                            </TooltipProvider>
                          </div>
                        </TableCell>
                      )}
                    </TableRow>
                  )
                })
              )}
            </TableBody>

            {/* Footer with Totals */}
            {allRows.length > 0 && (
              <TableFooter>
                <TableRow>
                  <TableCell colSpan={5} className="text-right font-semibold">
                    Totals:
                  </TableCell>
                  <TableCell className="text-right">
                    <div className="flex flex-col gap-1">
                      <span className={cn("font-bold", totalStatus.color, totalStatus.pulse && "animate-pulse")}>
                        {formatPercentage(ingredientTotalPercentage)}
                      </span>
                      {allergenTotalPercentage > 0 && (
                        <span className="text-xs text-orange-600">
                          +{formatPercentage(allergenTotalPercentage)} allergens
                        </span>
                      )}
                    </div>
                  </TableCell>
                  <TableCell colSpan={isEditable ? 6 : 5} className="text-left text-xs text-muted-foreground">
                    <div className="flex items-center gap-4">
                      <span className={cn(totalStatus.color)}>
                        {ingredientTotalPercentage < 99.999999 && "⚠️ Incomplete"}
                        {ingredientTotalPercentage > 100.000001 && "❌ Over 100%"}
                        {ingredientTotalPercentage >= 99.999999 && ingredientTotalPercentage <= 100.000001 && "✓ Valid"}
                      </span>
                    </div>
                  </TableCell>
                </TableRow>
              </TableFooter>
            )}
          </Table>
        </div>

        {/* Legend */}
        <div className="flex items-center gap-4 text-xs text-muted-foreground">
          <div className="flex items-center gap-1">
            <Badge variant="outline" className="text-[10px] bg-slate-50 text-slate-600 border-slate-200">I</Badge>
            <span>Ingredient</span>
          </div>
          <div className="flex items-center gap-1">
            <Badge variant="outline" className="text-[10px] bg-amber-100 text-amber-700 border-amber-300">
              <AlertTriangle className="h-2 w-2 mr-0.5" />A
            </Badge>
            <span>Allergen (in 100%)</span>
          </div>
          <div className="flex items-center gap-1">
            <Badge variant="outline" className="text-[10px] bg-orange-100 text-orange-700 border-orange-300">
              <AlertTriangle className="h-2 w-2 mr-0.5" />A
            </Badge>
            <span>Allergen (excluded)</span>
          </div>
        </div>
      </div>

      <DeleteCompositionDialog
        isOpen={tableState.deleteDialogOpen}
        rowToDelete={tableState.rowToDelete}
        isDeleting={tableState.isDeleting}
        onConfirm={handleConfirmDelete}
        onCancel={tableState.closeDeleteDialog}
      />
    </>
  )
}
