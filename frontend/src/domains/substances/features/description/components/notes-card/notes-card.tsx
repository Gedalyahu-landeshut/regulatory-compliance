"use client"

import { FileText, Lock, Pencil, Trash2, X, Check, Loader2 } from "lucide-react"

import { useNotes } from "@/domains/substances/hooks/description/notes-card/use-notes"
import { useNotesForm } from "@/domains/substances/hooks/description/notes-card/use-notes-form"
import { CardSkeleton } from "@/domains/substances/components/card-skeleton"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Separator } from "@/shared/ui/separator"
import { ScrollArea } from "@/shared/ui/scroll-area"
import { Button } from "@/shared/ui/button"
import { RichTextEditor } from "@/shared/ui/rich-text-editor"
import { formatRelativeDate } from "@/shared/lib/utils"
import { LockedCardOverlay } from "../locked-card-overlay"
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/shared/ui/alert-dialog"

interface NotesCardProps {
  substanceId: string
}

export function NotesCard({ substanceId }: NotesCardProps) {
  const isNewSubstance = substanceId === "new"
  const { notes, loading, loadingMore, hasMore, loadMore, create, update, remove, error } =
    useNotes(substanceId)

  const {
    newNote,
    setNewNote,
    handleAddNote,
    editingNoteId,
    editingContent,
    setEditingContent,
    isSubmittingEdit,
    handleEditStart,
    handleEditCancel,
    handleEditSave,
    deletingNoteId,
    setDeletingNoteId,
    isSubmittingDelete,
    handleDeleteConfirm,
    scrollRef,
  } = useNotesForm({
    hasMore,
    loadingMore,
    loadMore,
    update,
    remove,
    create,
  })

  if (loading) return <CardSkeleton />
  if (error) {
    return (
      <Card>
        <CardContent className="pt-6">
          <div className="text-sm text-destructive">Error: {error.message}</div>
        </CardContent>
      </Card>
    )
  }

  return (
    <>
      <LockedCardOverlay isLocked={isNewSubstance}>
        <Card>
          <CardHeader>
            <div className="flex items-center gap-2">
              {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
              <CardTitle className="flex items-center gap-2 text-base">
                <FileText className="h-5 w-5" />
                Regulatory Notes
              </CardTitle>
            </div>
          </CardHeader>
          <CardContent className="space-y-4">
            {/* Add Note */}
            <RichTextEditor
              value={newNote}
              onChange={setNewNote}
              placeholder="Add a regulatory note..."
              className="min-h-[120px]"
              onSubmit={handleAddNote}
              submitDisabled={!newNote.trim() || isNewSubstance}
              submitLabel="Add Note"
            />

            {/* Only show separator and notes list if there are notes */}
            {notes.length > 0 && (
              <>
                <Separator />

                {/* Notes List with Infinite Scroll - height limited to 280px */}
                <ScrollArea className="h-[280px]" ref={scrollRef}>
                  <div className="space-y-3 pr-4">
                    {notes.map((note) => (
                      <div
                        key={note.id}
                        className="rounded-lg border border-slate-200 bg-white p-3"
                        style={{ borderLeft: "3px solid oklch(0.205 0 0)" }}
                      >
                        <div className="mb-2 flex items-center justify-between gap-2">
                          <div className="flex items-center gap-2">
                            <div className="flex h-6 w-6 items-center justify-center rounded-full bg-primary text-xs font-semibold text-white">
                              {note.createdBy ? note.createdBy.charAt(0).toUpperCase() : "S"}
                            </div>
                            <div>
                              <p className="text-xs font-medium text-slate-900">
                                {note.createdBy || "System"}
                              </p>
                              <p className="text-xs text-slate-500">
                                {formatRelativeDate(note.createdDate)}
                                {note.modifiedDate !== note.createdDate && (
                                  <span className="ml-1 italic">(edited)</span>
                                )}
                              </p>
                            </div>
                          </div>

                          {/* Action buttons — hidden while this note is in edit mode */}
                          {editingNoteId !== note.id && (
                            <div className="flex items-center gap-1">
                              <Button
                                type="button"
                                variant="ghost"
                                size="sm"
                                className="h-7 w-7 p-0 text-slate-400 hover:text-slate-700"
                                onClick={() => handleEditStart(note.id, note.content)}
                                title="Edit note"
                              >
                                <Pencil className="h-3.5 w-3.5" />
                              </Button>
                              <Button
                                type="button"
                                variant="ghost"
                                size="sm"
                                className="h-7 w-7 p-0 text-slate-400 hover:text-destructive"
                                onClick={() => setDeletingNoteId(note.id)}
                                title="Delete note"
                              >
                                <Trash2 className="h-3.5 w-3.5" />
                              </Button>
                            </div>
                          )}
                        </div>

                        {/* Inline edit mode */}
                        {editingNoteId === note.id ? (
                          <div className="space-y-2">
                            <RichTextEditor
                              value={editingContent}
                              onChange={setEditingContent}
                              placeholder="Edit note..."
                              className="min-h-[80px]"
                            />
                            <div className="flex justify-end gap-2">
                              <Button
                                type="button"
                                variant="ghost"
                                size="sm"
                                onClick={handleEditCancel}
                                disabled={isSubmittingEdit}
                              >
                                <X className="mr-1 h-3.5 w-3.5" />
                                Cancel
                              </Button>
                              <Button
                                type="button"
                                size="sm"
                                onClick={() => handleEditSave(note.id)}
                                disabled={isSubmittingEdit || !editingContent.trim()}
                              >
                                {isSubmittingEdit ? (
                                  <Loader2 className="mr-1 h-3.5 w-3.5 animate-spin" />
                                ) : (
                                  <Check className="mr-1 h-3.5 w-3.5" />
                                )}
                                Save
                              </Button>
                            </div>
                          </div>
                        ) : (
                          /* Note Content - Render HTML from rich text editor */
                          <div
                            className="prose prose-sm max-w-none text-sm text-slate-700"
                            dangerouslySetInnerHTML={{ __html: note.content }}
                          />
                        )}
                      </div>
                    ))}

                    {/* Loading more indicator */}
                    {loadingMore && (
                      <div className="py-4 text-center text-sm text-muted-foreground">
                        Loading more notes...
                      </div>
                    )}

                    {/* No more notes */}
                    {!hasMore && notes.length > 0 && (
                      <div className="py-4 text-center text-sm text-muted-foreground">
                        No more notes
                      </div>
                    )}
                  </div>
                </ScrollArea>
              </>
            )}
          </CardContent>
        </Card>
      </LockedCardOverlay>

      {/* Delete confirmation dialog */}
      <AlertDialog open={deletingNoteId !== null} onOpenChange={(open) => !open && setDeletingNoteId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete regulatory note?</AlertDialogTitle>
            <AlertDialogDescription>
              This action cannot be undone. The note will be permanently removed.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel disabled={isSubmittingDelete}>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeleteConfirm}
              disabled={isSubmittingDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              {isSubmittingDelete ? (
                <Loader2 className="mr-1 h-3.5 w-3.5 animate-spin" />
              ) : null}
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  )
}
