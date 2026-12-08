"use client"

import * as React from "react"
import { Check, X, Pencil, Trash2, Plus } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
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
import { cn } from "@/shared/lib/utils"
import type { Bracket, CreateBracketInput, UpdateBracketInput } from "@/domains/raw-materials/api/price-brackets"

// ============================================================================
// Types
// ============================================================================

interface BracketTableProps {
  brackets: Bracket[]
  packSize: number
  /** Unit code for qty columns (e.g. "kg", "L") */
  qtyUnitCode?: string | null
  onAdd: (input: CreateBracketInput) => Promise<void>
  onUpdate: (bracketId: string, input: UpdateBracketInput) => Promise<void>
  onDelete: (bracketId: string) => Promise<void>
}

interface InlineEditState {
  qtyTo: string
  price: string
}

// ============================================================================
// Helpers
// ============================================================================

function formatQty(value: number | null | undefined): string {
  if (value === null || value === undefined) return "∞"
  return value.toLocaleString()
}

// ============================================================================
// Component
// ============================================================================

export function BracketTable({ brackets, packSize, qtyUnitCode, onAdd, onUpdate, onDelete }: BracketTableProps) {
  const [editingId, setEditingId] = React.useState<string | null>(null)
  const [editState, setEditState] = React.useState<InlineEditState>({ qtyTo: "", price: "" })
  const [saving, setSaving] = React.useState(false)

  // Inline add-row state
  const [addingRow, setAddingRow] = React.useState(false)
  const [addState, setAddState] = React.useState<InlineEditState>({ qtyTo: "", price: "" })

  const lastBracket = brackets.length > 0 ? brackets[brackets.length - 1] : null

  // --------------------------------------------------------------------------
  // Edit handlers
  // --------------------------------------------------------------------------

  const startEdit = (bracket: Bracket) => {
    setEditingId(bracket.id)
    setEditState({
      qtyTo: bracket.qtyTo !== null && bracket.qtyTo !== undefined ? String(bracket.qtyTo) : "",
      price: String(bracket.price),
    })
    setAddingRow(false)
  }

  const cancelEdit = () => {
    setEditingId(null)
    setEditState({ qtyTo: "", price: "" })
  }

  const saveEdit = async (bracket: Bracket) => {
    setSaving(true)
    try {
      await onUpdate(bracket.id, {
        qtyTo: editState.qtyTo === "" ? null : Number(editState.qtyTo),
        price: Number(editState.price),
      })
      setEditingId(null)
    } finally {
      setSaving(false)
    }
  }

  // --------------------------------------------------------------------------
  // Add-row handlers
  // --------------------------------------------------------------------------

  const startAdd = () => {
    setAddingRow(true)
    setAddState({ qtyTo: "", price: "" })
    setEditingId(null)
  }

  const cancelAdd = () => {
    setAddingRow(false)
    setAddState({ qtyTo: "", price: "" })
  }

  const saveAdd = async () => {
    setSaving(true)
    try {
      await onAdd({
        qtyTo: addState.qtyTo === "" ? null : Number(addState.qtyTo),
        price: Number(addState.price),
      })
      setAddingRow(false)
      setAddState({ qtyTo: "", price: "" })
    } finally {
      setSaving(false)
    }
  }

  // --------------------------------------------------------------------------
  // Delete handler
  // --------------------------------------------------------------------------

  const handleDelete = async (bracketId: string) => {
    setSaving(true)
    try {
      await onDelete(bracketId)
    } finally {
      setSaving(false)
    }
  }

  // Derived: the auto-filled qtyFrom for the new bracket
  const nextQtyFrom = lastBracket
    ? (lastBracket.qtyTo !== null && lastBracket.qtyTo !== undefined ? lastBracket.qtyTo : null)
    : packSize

  const canAdd = lastBracket === null || lastBracket.qtyTo !== null

  return (
    <div className="space-y-2">
      <div className="rounded-md border max-h-[300px] overflow-auto">
        <Table containerClassName="">
          <TableHeader className="sticky top-0 z-10 bg-slate-50 border-b">
            <TableRow>
              <TableHead className="w-[120px]">Qty From</TableHead>
              <TableHead className="w-[120px]">Qty To</TableHead>
              <TableHead className="w-[100px]">Price</TableHead>
              <TableHead className="w-[80px] text-right">Actions</TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {brackets.length === 0 && !addingRow ? (
              <TableRow>
                <TableCell
                  colSpan={4}
                  className="h-12 text-center text-slate-400 italic text-sm"
                >
                  No brackets — click &quot;+ Add&quot; to create one.
                </TableCell>
              </TableRow>
            ) : (
              brackets.map((bracket, idx) => {
                const isLast = idx === brackets.length - 1
                const isEditing = editingId === bracket.id

                return (
                  <TableRow
                    key={bracket.id}
                    className={cn(isEditing && "bg-slate-50", saving && "opacity-60")}
                  >
                    {/* Qty From — always read-only */}
                    <TableCell className="text-sm text-slate-600">
                      {formatQty(bracket.qtyFrom)}
                      {qtyUnitCode && bracket.qtyFrom !== null && bracket.qtyFrom !== undefined ? (
                        <span className="ml-1 text-xs text-slate-400">{qtyUnitCode}</span>
                      ) : null}
                    </TableCell>

                    {/* Qty To */}
                    <TableCell>
                      {isEditing ? (
                        <Input
                          type="number"
                          step="0.0001"
                          className="h-7 w-24"
                          placeholder="∞"
                          value={editState.qtyTo}
                          onChange={(e) =>
                            setEditState((s) => ({ ...s, qtyTo: e.target.value }))
                          }
                          disabled={saving}
                        />
                      ) : (
                        <span className="text-sm">
                          {formatQty(bracket.qtyTo)}
                          {qtyUnitCode && bracket.qtyTo !== null && bracket.qtyTo !== undefined ? (
                            <span className="ml-1 text-xs text-slate-400">{qtyUnitCode}</span>
                          ) : null}
                        </span>
                      )}
                    </TableCell>

                    {/* Price */}
                    <TableCell>
                      {isEditing ? (
                        <Input
                          type="number"
                          step="0.000001"
                          className="h-7 w-24"
                          value={editState.price}
                          onChange={(e) =>
                            setEditState((s) => ({ ...s, price: e.target.value }))
                          }
                          disabled={saving}
                        />
                      ) : (
                        <span className="text-sm">{Number(bracket.price).toFixed(4)}</span>
                      )}
                    </TableCell>

                    {/* Actions */}
                    <TableCell className="text-right">
                      <div className="flex items-center justify-end gap-1">
                        {isEditing ? (
                          <>
                            <Button
                              variant="ghost"
                              size="icon"
                              className="h-7 w-7 text-green-600 hover:text-green-700 hover:bg-green-50"
                              onClick={() => saveEdit(bracket)}
                              disabled={saving}
                            >
                              <Check className="h-3.5 w-3.5" />
                              <span className="sr-only">Save</span>
                            </Button>
                            <Button
                              variant="ghost"
                              size="icon"
                              className="h-7 w-7"
                              onClick={cancelEdit}
                              disabled={saving}
                            >
                              <X className="h-3.5 w-3.5" />
                              <span className="sr-only">Cancel</span>
                            </Button>
                          </>
                        ) : (
                          <>
                            <Button
                              variant="ghost"
                              size="icon"
                              className="h-7 w-7"
                              onClick={() => startEdit(bracket)}
                              disabled={saving}
                            >
                              <Pencil className="h-3.5 w-3.5" />
                              <span className="sr-only">Edit</span>
                            </Button>
                            <TooltipProvider delayDuration={200}>
                              <Tooltip>
                                <TooltipTrigger asChild>
                                  <span>
                                    <Button
                                      variant="ghost"
                                      size="icon"
                                      className={cn(
                                        "h-7 w-7",
                                        isLast
                                          ? "text-red-500 hover:text-red-700 hover:bg-red-50"
                                          : "text-slate-300 cursor-not-allowed"
                                      )}
                                      onClick={isLast ? () => handleDelete(bracket.id) : undefined}
                                      disabled={!isLast || saving}
                                    >
                                      <Trash2 className="h-3.5 w-3.5" />
                                      <span className="sr-only">Delete</span>
                                    </Button>
                                  </span>
                                </TooltipTrigger>
                                {!isLast && (
                                  <TooltipContent side="left">
                                    Delete subsequent brackets first
                                  </TooltipContent>
                                )}
                              </Tooltip>
                            </TooltipProvider>
                          </>
                        )}
                      </div>
                    </TableCell>
                  </TableRow>
                )
              })
            )}

            {/* Inline add row */}
            {addingRow && (
              <TableRow className="bg-slate-50">
                <TableCell className="text-sm text-slate-500 italic">
                  {nextQtyFrom !== null ? formatQty(nextQtyFrom) : "—"}
                  {qtyUnitCode && nextQtyFrom !== null ? (
                    <span className="ml-1 text-xs text-slate-400 not-italic">{qtyUnitCode}</span>
                  ) : null}
                </TableCell>
                <TableCell>
                  <Input
                    type="number"
                    step="0.0001"
                    className="h-7 w-24"
                    placeholder="∞"
                    value={addState.qtyTo}
                    onChange={(e) => setAddState((s) => ({ ...s, qtyTo: e.target.value }))}
                    disabled={saving}
                    autoFocus
                  />
                </TableCell>
                <TableCell>
                  <Input
                    type="number"
                    step="0.000001"
                    className="h-7 w-24"
                    placeholder="0.00"
                    value={addState.price}
                    onChange={(e) => setAddState((s) => ({ ...s, price: e.target.value }))}
                    disabled={saving}
                  />
                </TableCell>
                <TableCell className="text-right">
                  <div className="flex items-center justify-end gap-1">
                    <Button
                      variant="ghost"
                      size="icon"
                      className="h-7 w-7 text-green-600 hover:text-green-700 hover:bg-green-50"
                      onClick={saveAdd}
                      disabled={saving || !addState.price}
                    >
                      <Check className="h-3.5 w-3.5" />
                      <span className="sr-only">Save</span>
                    </Button>
                    <Button
                      variant="ghost"
                      size="icon"
                      className="h-7 w-7"
                      onClick={cancelAdd}
                      disabled={saving}
                    >
                      <X className="h-3.5 w-3.5" />
                      <span className="sr-only">Cancel</span>
                    </Button>
                  </div>
                </TableCell>
              </TableRow>
            )}
          </TableBody>
        </Table>
      </div>

      {!addingRow && canAdd && (
        <Button
          variant="outline"
          size="sm"
          className="gap-1 text-xs"
          onClick={startAdd}
          disabled={saving}
        >
          <Plus className="h-3.5 w-3.5" />
          Add bracket
        </Button>
      )}
    </div>
  )
}
