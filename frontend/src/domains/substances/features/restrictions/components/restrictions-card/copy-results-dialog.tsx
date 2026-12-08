import type { CopyResults } from "@/domains/substances/hooks/restrictions/use-restrictions-copy-dialog"
import { CheckCircle2, XCircle } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"

interface CopyResultsDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  copyResults: CopyResults | null
  onClose: () => void
}

export function CopyResultsDialog({
  open,
  onOpenChange,
  copyResults,
  onClose,
}: CopyResultsDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="!max-w-2xl max-h-[80vh] flex flex-col">
        <DialogHeader>
          <DialogTitle>Copy Restrictions Results</DialogTitle>
          {copyResults && (
            <DialogDescription>
              Successfully copied to {copyResults.successCount} of {copyResults.totalSubstances}{" "}
              substances
            </DialogDescription>
          )}
        </DialogHeader>

        {copyResults && (
          <div className="flex-1 overflow-auto space-y-4">
            {/* Summary Stats */}
            <div className="grid grid-cols-2 gap-4">
              <div className="p-3 rounded-md bg-green-50 border border-green-200">
                <p className="text-xs text-green-600 font-medium">Successfully Copied</p>
                <p className="text-2xl font-bold text-green-700">{copyResults.successCount}</p>
              </div>
              <div className="p-3 rounded-md bg-red-50 border border-red-200">
                <p className="text-xs text-red-600 font-medium">Failed</p>
                <p className="text-2xl font-bold text-red-700">{copyResults.errorCount}</p>
              </div>
            </div>

            <Separator />

            {/* Details */}
            <div className="space-y-2">
              <p className="text-sm font-medium">Details:</p>
              <div className="space-y-2 max-h-[300px] overflow-auto">
                {copyResults.details.map((detail, idx) => (
                  <div
                    key={idx}
                    className={`p-3 rounded-md border ${detail.status === "success"
                        ? "bg-green-50 border-green-200"
                        : "bg-red-50 border-red-200"
                      }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="flex-1">
                        <p className="font-medium text-sm">{detail.substanceName}</p>
                        {detail.status === "success" && (
                          <p className="text-xs text-muted-foreground mt-1">
                            Copied: {detail.copiedCount} | Skipped:{" "}
                            {detail.skippedCount} | Overwritten:{" "}
                            {detail.overwrittenCount}
                          </p>
                        )}
                        {detail.status === "error" && (
                          <p className="text-xs text-red-600 mt-1">{detail.error}</p>
                        )}
                      </div>
                      {detail.status === "success" ? (
                        <CheckCircle2 className="h-4 w-4 text-green-600 flex-shrink-0 mt-0.5" />
                      ) : (
                        <XCircle className="h-4 w-4 text-red-600 flex-shrink-0 mt-0.5" />
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        )}

        <DialogFooter>
          <Button onClick={onClose}>Close</Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
