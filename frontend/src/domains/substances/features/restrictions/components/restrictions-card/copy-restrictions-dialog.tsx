import type { RestrictionData } from "@/domains/substances/api/restrictions"
import type { Substance } from "@/domains/substances/types"
import { SubstanceSelectionDataTable } from "../substance-selection-datatable"
import { Badge } from "@/shared/ui/badge"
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

interface CopyRestrictionsDialogProps {
  open: boolean
  onOpenChange: (open: boolean) => void
  selectedRestrictions: RestrictionData[]
  substancesForCopy: Substance[]
  selectedSubstances: string[]
  onSelectionChange: (ids: string[]) => void
  isLoadingSubstances: boolean
  searchTerm: string
  onSearchChange: (term: string) => void
  onCopy: () => void
  onClose: () => void
}

export function CopyRestrictionsDialog({
  open,
  onOpenChange,
  selectedRestrictions,
  substancesForCopy,
  selectedSubstances,
  onSelectionChange,
  isLoadingSubstances,
  searchTerm,
  onSearchChange,
  onCopy,
  onClose,
}: CopyRestrictionsDialogProps) {
  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="!max-w-6xl max-h-[80vh] flex flex-col">
        <DialogHeader>
          <DialogTitle>Copy Restrictions to Other Substances</DialogTitle>
          <DialogDescription>
            Select the substances where you want to copy the {selectedRestrictions.length} selected
            restriction(s)
          </DialogDescription>
        </DialogHeader>

        <div className="flex flex-col gap-4 flex-1 min-h-0 overflow-auto">
          {/* Summary of what will be copied */}
          {selectedRestrictions.length > 0 && (
            <div className="space-y-2">
              <p className="text-sm font-medium">Summary of what will be copied:</p>
              <div className="space-y-1.5 max-h-[120px] overflow-auto">
                {selectedRestrictions.map((r, idx) => (
                  <div
                    key={idx}
                    className="rounded-md border bg-white px-3 py-2 flex items-center gap-4"
                  >
                    <div className="flex-1 min-w-0">
                      <p className="text-xs text-muted-foreground">Geographic Area</p>
                      <p className="text-sm font-medium truncate">
                        {r.country?.name} ({r.country?.code})
                      </p>
                    </div>
                    <div className="flex-1 min-w-0">
                      <p className="text-xs text-muted-foreground">Restriction Type</p>
                      <Badge>{r.substanceRestrictionType}</Badge>
                    </div>
                    {r.applications && r.applications.length > 0 && (
                      <div className="flex-1 min-w-0">
                        <p className="text-xs text-muted-foreground">Applications</p>
                        <p className="text-sm truncate">
                          {r.applications.map((a) => a.name).join(", ")}
                        </p>
                      </div>
                    )}
                    {r.maximumPercentage !== undefined && (
                      <div className="flex-1 min-w-0">
                        <p className="text-xs text-muted-foreground">Maximum Percentage</p>
                        <p className="text-sm font-medium">{r.maximumPercentage}%</p>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          <Separator />

          {/* Substance Selection Table - always mounted to preserve focus */}
          <div className="flex-1 min-h-0 overflow-auto">
            <SubstanceSelectionDataTable
              substances={substancesForCopy}
              selectedSubstances={selectedSubstances}
              onSelectionChange={onSelectionChange}
              isLoading={isLoadingSubstances}
              searchTerm={searchTerm}
              onSearchChange={onSearchChange}
            />
          </div>
        </div>

        <DialogFooter className="border-t pt-4">
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button
            disabled={selectedSubstances.length === 0}
            onClick={onCopy}
          >
            Copy to {selectedSubstances.length} Substance(s)
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
