"use client"

import { useState, useRef, useEffect, useId } from "react"
import { Input } from "@/shared/ui/input"
import { cn } from "@/shared/lib/utils"
import type { FormulaItem } from "../../../../types"
import { useWorkspace } from "../../../../contexts/workspace-context"

interface InlinePercentageProps {
  item: FormulaItem
}

export function InlinePercentage({ item }: InlinePercentageProps) {
  const { state, setEditingItem, updateItem } = useWorkspace()
  // Use item.percentage in key to reset local state when external value changes
  const [value, setValue] = useState(item.percentage.toString())
  const [lastSyncedPercentage, setLastSyncedPercentage] = useState(item.percentage)
  const inputRef = useRef<HTMLInputElement>(null)

  const isEditing = state.editingItemId === item.id

  // Sync local state when item.percentage changes from external source
  // This check happens at render time but only updates if the external value changed
  if (lastSyncedPercentage !== item.percentage) {
    setLastSyncedPercentage(item.percentage)
    setValue(item.percentage.toString())
  }

  useEffect(() => {
    if (isEditing && inputRef.current) {
      inputRef.current.focus()
      inputRef.current.select()
    }
  }, [isEditing])

  const handleDoubleClick = () => {
    setEditingItem(item.id)
  }

  const handleBlur = () => {
    commitChange()
  }

  const handleKeyDown = (e: React.KeyboardEvent) => {
    if (e.key === "Enter") {
      commitChange()
    } else if (e.key === "Escape") {
      setValue(item.percentage.toString())
      setEditingItem(null)
    }
  }

  const commitChange = () => {
    const numValue = parseFloat(value)

    if (!isNaN(numValue) && numValue !== item.percentage) {
      updateItem({
        itemId: item.id,
        updates: { percentage: Math.max(0, Math.min(100, numValue)) },
      })
    } else {
      setValue(item.percentage.toString())
    }

    setEditingItem(null)
  }

  if (isEditing) {
    return (
      <Input
        ref={inputRef}
        type="number"
        step="0.01"
        min="0"
        max="100"
        value={value}
        onChange={(e) => setValue(e.target.value)}
        onBlur={handleBlur}
        onKeyDown={handleKeyDown}
        className="h-7 w-20 text-right text-sm tabular-nums"
      />
    )
  }

  return (
    <button
      onDoubleClick={handleDoubleClick}
      className={cn(
        "px-2 py-1 rounded text-sm font-medium tabular-nums text-right min-w-[60px]",
        "hover:bg-muted/50 transition-colors cursor-text",
        item.percentage > 100 && "text-red-600"
      )}
      title="Double-click to edit"
    >
      {item.percentage.toFixed(2)}%
    </button>
  )
}
