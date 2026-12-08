"use client"

import { format } from "date-fns"
import { History } from "lucide-react"

import type { BatchAuditEntry } from "@/domains/raw-materials/types/batches"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"

interface BatchHistoryDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  auditTrail: BatchAuditEntry[]
}

/**
 * Batch audit trail (§7), shown in a dialog rather than inline in the detail panel — matches the
 * composition feature's "Version History" pattern. Read-only, newest first. The full trail is
 * already loaded with the batch (no separate paginated fetch, unlike composition history).
 */
export function BatchHistoryDialog({ open, onOpenChange, auditTrail }: BatchHistoryDialogProps) {
  const rows = [...auditTrail].sort((a, b) => b.eventDate.localeCompare(a.eventDate))

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="w-[50vw]! max-w-none! max-h-[80vh]">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <History className="h-5 w-5" />
            Batch History
          </DialogTitle>
          <DialogDescription>
            Every change recorded against this batch, most recent first.
          </DialogDescription>
        </DialogHeader>

        <div className="overflow-auto rounded-md border">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-[150px]">Date</TableHead>
                <TableHead>Event</TableHead>
                <TableHead className="w-[130px]">User</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {rows.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={3} className="h-16 text-center text-slate-400">
                    No history yet.
                  </TableCell>
                </TableRow>
              ) : (
                rows.map((entry) => (
                  <TableRow key={entry.id}>
                    <TableCell className="text-xs text-slate-500">
                      {format(new Date(entry.eventDate), "dd MMM yyyy HH:mm")}
                    </TableCell>
                    <TableCell className="text-sm">
                      <span className="font-medium text-slate-700">{entry.eventTypeLabel}</span>
                      {entry.description && (
                        <span className="block text-xs text-slate-500">{entry.description}</span>
                      )}
                    </TableCell>
                    <TableCell className="text-xs text-slate-500">
                      {entry.userId ?? "System"}
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </div>
      </DialogContent>
    </Dialog>
  )
}
