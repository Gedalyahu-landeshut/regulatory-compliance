"use client"

import { useState, useEffect, useCallback } from "react"
import { getNotes, createNote, updateNote, deleteNote, type RegulatoryNoteResponse } from "../../../api/notes"
import { toast } from "sonner"

export function useNotes(substanceId: string, initialLimit: number = 10) {
  const [notes, setNotes] = useState<RegulatoryNoteResponse[]>([])
  const [loading, setLoading] = useState(true)
  const [loadingMore, setLoadingMore] = useState(false)
  const [error, setError] = useState<Error | null>(null)
  const [page, setPage] = useState(0) // Backend uses 0-indexed pages
  const [hasMore, setHasMore] = useState(false)
  const [total, setTotal] = useState(0)

  const isNewSubstance = substanceId === "new"

  const fetchNotes = useCallback(
    async (pageNum: number, append: boolean = false) => {
      // Skip fetching for new substances
      if (isNewSubstance) {
        setNotes([])
        setLoading(false)
        setLoadingMore(false)
        setError(null)
        setHasMore(false)
        setTotal(0)
        return
      }

      try {
        if (append) {
          setLoadingMore(true)
        } else {
          setLoading(true)
        }
        setError(null)

        const response = await getNotes(substanceId, pageNum, initialLimit)

        if (append) {
          setNotes((prev) => [...prev, ...response.content])
        } else {
          setNotes(response.content)
        }

        // hasMore is true if this is not the last page
        setHasMore(!response.last)
        setTotal(response.totalElements)
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to fetch notes"
        setError(new Error(message))
        if (!append) {
          setNotes([])
        }
      } finally {
        setLoading(false)
        setLoadingMore(false)
      }
    },
    [substanceId, initialLimit, isNewSubstance]
  )

  useEffect(() => {
    fetchNotes(0, false)
  }, [fetchNotes])

  const loadMore = useCallback(() => {
    if (!loadingMore && hasMore) {
      const nextPage = page + 1
      setPage(nextPage)
      fetchNotes(nextPage, true)
    }
  }, [page, loadingMore, hasMore, fetchNotes])

  const create = useCallback(
    async (content: string) => {
      try {
        const newNote = await createNote(substanceId, content)
        setNotes((prev) => [newNote, ...prev])
        setTotal((prev) => prev + 1)
        return newNote
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to create note"
        toast.error(message)
        throw err
      }
    },
    [substanceId]
  )

  const update = useCallback(
    async (noteId: string, content: string) => {
      try {
        const updatedNote = await updateNote(substanceId, noteId, content)
        setNotes((prev) => prev.map((n) => (n.id === noteId ? updatedNote : n)))
        return updatedNote
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to update note"
        toast.error(message)
        throw err
      }
    },
    [substanceId]
  )

  const remove = useCallback(
    async (noteId: string) => {
      try {
        await deleteNote(substanceId, noteId)
        setNotes((prev) => prev.filter((n) => n.id !== noteId))
        setTotal((prev) => prev - 1)
      } catch (err) {
        const message = err instanceof Error ? err.message : "Failed to delete note"
        toast.error(message)
        throw err
      }
    },
    [substanceId]
  )

  const refetch = useCallback(() => {
    setPage(0)
    fetchNotes(0, false)
  }, [fetchNotes])

  return {
    notes,
    loading,
    loadingMore,
    error,
    hasMore,
    total,
    loadMore,
    create,
    update,
    remove,
    refetch,
  }
}
