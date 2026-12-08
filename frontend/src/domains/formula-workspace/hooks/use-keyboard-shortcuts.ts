"use client"

import { useEffect, useCallback } from "react"

export interface KeyboardShortcut {
  key: string
  ctrl?: boolean
  meta?: boolean
  shift?: boolean
  alt?: boolean
  action: () => void
  description: string
  /** If true, prevents shortcut when user is typing in an input */
  preventInInput?: boolean
}

interface UseKeyboardShortcutsOptions {
  shortcuts: KeyboardShortcut[]
  enabled?: boolean
}

/**
 * Hook for managing global keyboard shortcuts
 *
 * Shortcuts:
 * - Cmd/Ctrl+I: Open Quick Add Dialog
 * - Cmd/Ctrl+K: Open Search Dialog (legacy)
 * - Cmd/Ctrl+Z: Undo
 * - Cmd/Ctrl+Shift+Z: Redo
 * - Delete/Backspace: Delete selected item (when focused)
 */
export function useKeyboardShortcuts({ shortcuts, enabled = true }: UseKeyboardShortcutsOptions) {
  const handleKeyDown = useCallback((event: KeyboardEvent) => {
    if (!enabled) return

    // Check if user is typing in an input, textarea, or contenteditable
    const target = event.target as HTMLElement
    const isTyping =
      target.tagName === "INPUT" ||
      target.tagName === "TEXTAREA" ||
      target.isContentEditable

    for (const shortcut of shortcuts) {
      // Skip if typing in input and shortcut should be prevented
      if (isTyping && shortcut.preventInInput) continue

      const keyMatch = event.key.toLowerCase() === shortcut.key.toLowerCase()
      const ctrlMatch = shortcut.ctrl ? (event.ctrlKey || event.metaKey) : (!event.ctrlKey && !event.metaKey)
      const metaMatch = shortcut.meta ? event.metaKey : true
      const shiftMatch = shortcut.shift ? event.shiftKey : !event.shiftKey
      const altMatch = shortcut.alt ? event.altKey : !event.altKey

      // For Cmd/Ctrl shortcuts, accept either
      const modifierMatch = shortcut.ctrl
        ? (event.ctrlKey || event.metaKey)
        : shortcut.meta
          ? event.metaKey
          : (!event.ctrlKey && !event.metaKey)

      if (keyMatch && modifierMatch && shiftMatch && altMatch) {
        event.preventDefault()
        event.stopPropagation()
        shortcut.action()
        return
      }
    }
  }, [shortcuts, enabled])

  useEffect(() => {
    document.addEventListener("keydown", handleKeyDown)
    return () => document.removeEventListener("keydown", handleKeyDown)
  }, [handleKeyDown])
}

/**
 * Pre-defined shortcuts for formula workspace
 */
export function useFormulaWorkspaceShortcuts({
  onQuickAdd,
  onSearch,
  onUndo,
  onRedo,
  onDelete,
  onSave,
  canUndo,
  canRedo,
}: {
  onQuickAdd: () => void
  onSearch: () => void
  onUndo: () => void
  onRedo: () => void
  onDelete?: () => void
  onSave?: () => void
  canUndo: boolean
  canRedo: boolean
}) {
  const shortcuts: KeyboardShortcut[] = [
    {
      key: "i",
      ctrl: true,
      action: onQuickAdd,
      description: "Open Quick Add Dialog",
    },
    {
      key: "k",
      ctrl: true,
      action: onSearch,
      description: "Open Search Dialog",
    },
    {
      key: "z",
      ctrl: true,
      action: onUndo,
      description: "Undo",
    },
    {
      key: "z",
      ctrl: true,
      shift: true,
      action: onRedo,
      description: "Redo",
    },
    {
      key: "y",
      ctrl: true,
      action: onRedo,
      description: "Redo (alternative)",
    },
  ]

  if (onDelete) {
    shortcuts.push({
      key: "Delete",
      action: onDelete,
      description: "Delete selected item",
      preventInInput: true,
    })
    shortcuts.push({
      key: "Backspace",
      action: onDelete,
      description: "Delete selected item",
      preventInInput: true,
    })
  }

  if (onSave) {
    shortcuts.push({
      key: "s",
      ctrl: true,
      action: onSave,
      description: "Save",
    })
  }

  useKeyboardShortcuts({ shortcuts })
}
