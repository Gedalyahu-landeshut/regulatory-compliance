"use client"

import { useState, useRef, useEffect, useCallback } from "react"
import { toast } from "sonner"
import type { RegulatoryNoteResponse } from "../../../api/notes"

interface UseNotesFormProps {
  hasMore: boolean
  loadingMore: boolean
  loadMore: () => void
  update: (noteId: string, content: string) => Promise<RegulatoryNoteResponse>
  remove: (noteId: string) => Promise<void>
  create: (content: string) => Promise<RegulatoryNoteResponse>
}

export function useNotesForm({
  hasMore,
  loadingMore,
  loadMore,
  update,
  remove,
  create,
}: UseNotesFormProps) {
  // New note state
  const [newNote, setNewNote] = useState("")
  const scrollRef = useRef<HTMLDivElement>(null)

  // Edit state
  const [editingNoteId, setEditingNoteId] = useState<string | null>(null)
  const [editingContent, setEditingContent] = useState("")
  const [isSubmittingEdit, setIsSubmittingEdit] = useState(false)

  // Delete state
  const [deletingNoteId, setDeletingNoteId] = useState<string | null>(null)
  const [isSubmittingDelete, setIsSubmittingDelete] = useState(false)

  // Infinite scroll observer
  useEffect(() => {
    const scrollElement = scrollRef.current
    if (!scrollElement) return

    const handleScroll = () => {
      const { scrollTop, scrollHeight, clientHeight } = scrollElement
      // Load more when 80% scrolled
      if (scrollHeight - scrollTop <= clientHeight * 1.2 && !loadingMore && hasMore) {
        loadMore()
      }
    }

    scrollElement.addEventListener("scroll", handleScroll)
    return () => scrollElement.removeEventListener("scroll", handleScroll)
  }, [loadingMore, hasMore, loadMore])

  const handleAddNote = useCallback(
    async () => {
      if (!newNote.trim()) {
        toast.error("Please write a note")
        return
      }

      try {
        await create(newNote)
        toast.success("Note added")
        setNewNote("")
      } catch (error) {
        // Error is already handled by the hook's toast
        console.error(error)
      }
    },
    [newNote, create]
  )

  const handleEditStart = useCallback((noteId: string, content: string) => {
    setEditingNoteId(noteId)
    setEditingContent(content)
  }, [])

  const handleEditCancel = useCallback(() => {
    setEditingNoteId(null)
    setEditingContent("")
  }, [])

  const handleEditSave = useCallback(
    async (noteId: string) => {
      if (!editingContent.trim()) {
        toast.error("Note content cannot be empty")
        return
      }

      try {
        setIsSubmittingEdit(true)
        await update(noteId, editingContent)
        toast.success("Note updated")
        setEditingNoteId(null)
        setEditingContent("")
      } catch {
        // Error is already handled by the hook's toast
      } finally {
        setIsSubmittingEdit(false)
      }
    },
    [editingContent, update]
  )

  const handleDeleteConfirm = useCallback(async () => {
    if (!deletingNoteId) return

    try {
      setIsSubmittingDelete(true)
      await remove(deletingNoteId)
      toast.success("Note deleted")
    } catch {
      // Error is already handled by the hook's toast
    } finally {
      setIsSubmittingDelete(false)
      setDeletingNoteId(null)
    }
  }, [deletingNoteId, remove])

  return {
    // New note
    newNote,
    setNewNote,
    handleAddNote,

    // Edit
    editingNoteId,
    editingContent,
    setEditingContent,
    isSubmittingEdit,
    handleEditStart,
    handleEditCancel,
    handleEditSave,

    // Delete
    deletingNoteId,
    setDeletingNoteId,
    isSubmittingDelete,
    handleDeleteConfirm,

    // Scroll
    scrollRef,
  }
}
