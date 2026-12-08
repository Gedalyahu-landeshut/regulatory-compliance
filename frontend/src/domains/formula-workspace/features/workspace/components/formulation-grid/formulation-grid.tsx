"use client"

import { useMemo, useState, useCallback, useRef, useEffect } from "react"
import { Plus, Keyboard } from "lucide-react"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { useFormulaWorkspaceShortcuts } from "../../../../hooks/use-keyboard-shortcuts"
import { FormulaRow } from "./formula-row"
import { QuickAddDialog } from "../ingredient-search/quick-add-dialog"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { cn } from "@/shared/lib/utils"

export function FormulationGrid() {
  const { state, openSearch, undo, redo, canUndo, canRedo, deleteItem } = useWorkspace()
  const [isQuickAddOpen, setIsQuickAddOpen] = useState(false)
  const [focusedRowIndex, setFocusedRowIndex] = useState<number | null>(null)
  const gridRef = useRef<HTMLDivElement>(null)

  const sortedItems = useMemo(() => {
    if (!state.trial) return []
    return [...state.trial.items].sort((a, b) => a.displayOrder - b.displayOrder)
  }, [state.trial])

  // Handle row deletion
  const handleDeleteFocused = useCallback(() => {
    if (focusedRowIndex !== null && sortedItems[focusedRowIndex]) {
      deleteItem(sortedItems[focusedRowIndex].id)
      // Move focus to previous row or stay at current if deleted first
      if (focusedRowIndex > 0) {
        setFocusedRowIndex(focusedRowIndex - 1)
      }
    }
  }, [focusedRowIndex, sortedItems, deleteItem])

  // Setup keyboard shortcuts
  useFormulaWorkspaceShortcuts({
    onQuickAdd: () => setIsQuickAddOpen(true),
    onSearch: () => openSearch(),
    onUndo: undo,
    onRedo: redo,
    onDelete: handleDeleteFocused,
    canUndo,
    canRedo,
  })

  // Grid keyboard navigation
  const handleGridKeyDown = useCallback((e: React.KeyboardEvent) => {
    if (focusedRowIndex === null) return

    switch (e.key) {
      case "ArrowDown":
        e.preventDefault()
        if (focusedRowIndex < sortedItems.length - 1) {
          setFocusedRowIndex(focusedRowIndex + 1)
        }
        break
      case "ArrowUp":
        e.preventDefault()
        if (focusedRowIndex > 0) {
          setFocusedRowIndex(focusedRowIndex - 1)
        }
        break
      case "Home":
        if (e.ctrlKey || e.metaKey) {
          e.preventDefault()
          setFocusedRowIndex(0)
        }
        break
      case "End":
        if (e.ctrlKey || e.metaKey) {
          e.preventDefault()
          setFocusedRowIndex(sortedItems.length - 1)
        }
        break
    }
  }, [focusedRowIndex, sortedItems.length])

  if (!state.trial) return null

  return (
    <>
      <ScrollArea className="flex-1">
        <div
          ref={gridRef}
          className="min-w-[1200px]"
          onKeyDown={handleGridKeyDown}
          role="grid"
          aria-label="Formula ingredients"
        >
          {/* Table Header */}
          <div className="grid grid-cols-[40px_60px_50px_120px_60px_1fr_80px_40px_80px_150px_80px_80px_100px] gap-0 border-b bg-muted/50 text-[10px] font-semibold text-muted-foreground sticky top-0 z-10">
            <div className="flex items-center justify-center border-r px-1 py-1">Order</div>
            <div className="flex items-center justify-center border-r px-1 py-1">Warnings</div>
            <div className="flex items-center justify-center border-r px-1 py-1">Phase</div>
            <div className="flex items-center justify-start border-r px-1 py-1">RM Code</div>
            <div className="flex items-center justify-center border-r px-1 py-1">Intermedi</div>
            <div className="flex items-center justify-start border-r px-1 py-1">Raw Material</div>
            <div className="flex items-center justify-end border-r px-1 py-1">Quantity</div>
            <div className="flex items-center justify-center border-r px-1 py-1">Unit</div>
            <div className="flex items-center justify-end border-r px-1 py-1">Percentage</div>
            <div className="flex items-center justify-start border-r px-1 py-1">Substance Identification</div>
            <div className="flex items-center justify-end border-r px-1 py-1">Cost / kg of formula</div>
            <div className="flex items-center justify-end border-r px-1 py-1">Trial cost</div>
            <div className="flex items-center justify-start px-1 py-1">Lot Number</div>
          </div>

          {/* All Items (flat list) */}
          {sortedItems.map((item, index) => (
            <FormulaRow
              key={item.id}
              item={item}
              isLastAdded={state.lastAddedItemId === item.id}
              isFocused={focusedRowIndex === index}
              rowIndex={index}
              onFocus={() => setFocusedRowIndex(index)}
              onNavigateNext={() => {
                if (index < sortedItems.length - 1) {
                  setFocusedRowIndex(index + 1)
                }
              }}
              onNavigatePrev={() => {
                if (index > 0) {
                  setFocusedRowIndex(index - 1)
                }
              }}
            />
          ))}

          {/* Add Button Row with Shortcut Hint */}
          <div className="border-b p-1">
            <button
              className="flex items-center gap-2 w-full px-4 py-3 text-sm text-muted-foreground hover:text-foreground hover:bg-violet-50 rounded-md transition-colors group"
              onClick={() => setIsQuickAddOpen(true)}
            >
              <div className="h-5 w-5 rounded-full border-2 border-dashed border-current flex items-center justify-center group-hover:border-violet-500 group-hover:bg-violet-100 transition-colors">
                <Plus className="h-3 w-3" />
              </div>
              <span className="font-medium">Add Ingredient</span>
              <kbd className="ml-auto px-2 py-0.5 bg-muted rounded text-[10px] font-mono group-hover:bg-violet-200 transition-colors">
                ⌘I
              </kbd>
            </button>
          </div>

          {/* Empty State */}
          {sortedItems.length === 0 && (
            <div className="flex flex-col items-center justify-center py-16 text-muted-foreground">
              <div className="w-16 h-16 rounded-full bg-muted/50 flex items-center justify-center mb-4">
                <Plus className="h-8 w-8 text-muted-foreground/50" />
              </div>
              <p className="text-lg font-medium mb-2">No ingredients in formula</p>
              <p className="text-sm mb-6">Start by adding your first ingredient</p>
              <button
                className="flex items-center gap-2 px-4 py-2 bg-violet-600 text-white rounded-md hover:bg-violet-700 transition-colors"
                onClick={() => setIsQuickAddOpen(true)}
              >
                <Plus className="h-4 w-4" />
                Add Ingredient
                <kbd className="ml-2 px-1.5 py-0.5 bg-violet-500 rounded text-[10px] font-mono">⌘I</kbd>
              </button>
            </div>
          )}

          {/* Keyboard Hints Footer */}
          {sortedItems.length > 0 && (
            <div className="flex items-center justify-center gap-6 py-3 text-[10px] text-muted-foreground border-t bg-muted/20">
              <span className="flex items-center gap-1">
                <Keyboard className="h-3 w-3" />
                Keyboard shortcuts:
              </span>
              <span className="flex items-center gap-1">
                <kbd className="px-1.5 py-0.5 bg-muted rounded font-mono">⌘I</kbd>
                Add ingredient
              </span>
              <span className="flex items-center gap-1">
                <kbd className="px-1.5 py-0.5 bg-muted rounded font-mono">Tab</kbd>
                Navigate fields
              </span>
              <span className="flex items-center gap-1">
                <kbd className="px-1.5 py-0.5 bg-muted rounded font-mono">↑↓</kbd>
                Navigate rows
              </span>
              <span className="flex items-center gap-1">
                <kbd className="px-1.5 py-0.5 bg-muted rounded font-mono">⌘Z</kbd>
                Undo
              </span>
            </div>
          )}
        </div>
      </ScrollArea>

      {/* Quick Add Dialog */}
      <QuickAddDialog open={isQuickAddOpen} onOpenChange={setIsQuickAddOpen} />
    </>
  )
}
