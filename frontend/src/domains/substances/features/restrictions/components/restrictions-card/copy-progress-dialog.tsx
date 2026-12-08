import type { Substance } from "@/domains/substances/types"
import { CheckCircle2, XCircle, Loader2 } from "lucide-react"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Progress } from "@/shared/ui/progress"

interface CopyProgressEntry {
  status: "pending" | "copying" | "success" | "error"
  message?: string
}

interface CopyProgressDialogProps {
  open: boolean
  selectedSubstances: string[]
  substancesForCopy: Substance[]
  copyProgress: Record<string, CopyProgressEntry>
}

export function CopyProgressDialog({
  open,
  selectedSubstances,
  substancesForCopy,
  copyProgress,
}: CopyProgressDialogProps) {
  return (
    <Dialog open={open} onOpenChange={() => {}}>
      <DialogContent className="!max-w-3xl max-h-[80vh] flex flex-col" showCloseButton={false}>
        <DialogHeader>
          <DialogTitle>Copying Restrictions</DialogTitle>
          <DialogDescription>
            Processing {selectedSubstances.length} substance(s)...
          </DialogDescription>
        </DialogHeader>

        <div className="flex-1 overflow-auto space-y-3">
          {selectedSubstances.map((substanceId) => {
            const progress = copyProgress[substanceId]
            const substance = substancesForCopy.find((s) => s.id === substanceId)
            const substanceName = substance?.euName || substanceId

            return (
              <div key={substanceId} className="p-4 rounded-md border space-y-2">
                <div className="flex items-center justify-between">
                  <span className="font-medium text-sm">{substanceName}</span>
                  <div className="flex items-center gap-2">
                    {progress?.status === "pending" && (
                      <span className="text-xs text-muted-foreground">Pending</span>
                    )}
                    {progress?.status === "copying" && (
                      <>
                        <Loader2 className="h-4 w-4 animate-spin text-blue-500" />
                        <span className="text-xs text-blue-600">Copying...</span>
                      </>
                    )}
                    {progress?.status === "success" && (
                      <>
                        <CheckCircle2 className="h-4 w-4 text-green-600" />
                        <span className="text-xs text-green-600">Success</span>
                      </>
                    )}
                    {progress?.status === "error" && (
                      <>
                        <XCircle className="h-4 w-4 text-red-600" />
                        <span className="text-xs text-red-600">Error</span>
                      </>
                    )}
                  </div>
                </div>
                {progress?.message && (
                  <p className="text-xs text-muted-foreground">{progress.message}</p>
                )}
                <Progress
                  value={
                    progress?.status === "copying"
                      ? 50
                      : progress?.status === "success" || progress?.status === "error"
                        ? 100
                        : 0
                  }
                  className="h-2"
                />
              </div>
            )
          })}
        </div>
      </DialogContent>
    </Dialog>
  )
}
