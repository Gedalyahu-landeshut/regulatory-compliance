"use client"

import { Label } from "@/shared/ui/label"
import { Switch } from "@/shared/ui/switch"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"
import { useState } from "react"

interface ModeToggleProps {
  isAdvancedMode: boolean
  onModeChange: (advanced: boolean) => void
  hasAdvancedData: boolean
  shouldForceAdvanced: boolean
}

export function ModeToggle({
  isAdvancedMode,
  onModeChange,
  hasAdvancedData,
  shouldForceAdvanced,
}: ModeToggleProps) {
  const [showWarning, setShowWarning] = useState(false)

  const handleToggle = (checked: boolean) => {
    // If switching from Advanced to Simplified and there's advanced data, show warning
    if (isAdvancedMode && !checked && hasAdvancedData) {
      setShowWarning(true)
      return
    }

    onModeChange(checked)
  }

  const handleConfirmSwitch = () => {
    setShowWarning(false)
    onModeChange(false)
  }

  return (
    <>
      <div className="flex items-center gap-3 bg-slate-50 p-3 rounded-lg border border-slate-200">
        <Label htmlFor="mode-toggle" className="text-sm font-medium">
          Simplified
        </Label>
        <Switch
          id="mode-toggle"
          checked={isAdvancedMode}
          onCheckedChange={handleToggle}
          disabled={shouldForceAdvanced}
        />
        <Label htmlFor="mode-toggle" className="text-sm font-medium">
          Advanced
        </Label>

        {shouldForceAdvanced && (
          <span className="text-xs text-slate-500 ml-2">
            (Advanced mode active - restrictions have detailed data)
          </span>
        )}
      </div>

      {/* Warning Dialog */}
      <Dialog open={showWarning} onOpenChange={setShowWarning}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Switch to Simplified Mode?</DialogTitle>
            <DialogDescription>
              Some restrictions have additional details (concentration or applications)
              that won&apos;t be visible in Simplified mode. These details will be
              preserved and will reappear if you switch back to Advanced mode.
            </DialogDescription>
          </DialogHeader>
          <DialogFooter>
            <Button
              variant="outline"
              onClick={() => setShowWarning(false)}
            >
              Cancel
            </Button>
            <Button onClick={handleConfirmSwitch}>
              Switch to Simplified
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  )
}
