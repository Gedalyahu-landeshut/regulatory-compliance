"use client"

import React from "react"
import { Lock } from "lucide-react"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"

interface LockedCardOverlayProps {
  /**
   * Whether the card should be locked
   */
  isLocked: boolean

  /**
   * The card content to be wrapped
   */
  children: React.ReactNode
}

/**
 * LockedCardOverlay Component - Professional Disabled Style with Tooltip
 *
 * Applies a subtle disabled appearance to cards when locked.
 * Uses opacity, grayscale filter, cursor styling, and helpful tooltip.
 *
 * Features:
 * - 85% opacity (subtle, content still readable)
 * - Grayscale filter (saturate 50% - reduces color vibrancy)
 * - Not-allowed cursor on hover
 * - Tooltip: "Save INCI names first to unlock"
 * - Returns lock icon for parent to render in header
 *
 * Usage Pattern:
 * Parent component should:
 * 1. Wrap card in this component
 * 2. Add lock icon to card header when locked
 * 3. Disable interactive buttons
 *
 * @example
 * ```tsx
 * <LockedCardOverlay isLocked={isNewSubstance}>
 *   <Card className={isNewSubstance ? "..." : ""}>
 *     <CardHeader>
 *       {isNewSubstance && <Lock className="h-4 w-4 text-slate-400" />}
 *       <CardTitle>Title</CardTitle>
 *     </CardHeader>
 *   </Card>
 * </LockedCardOverlay>
 * ```
 */
export function LockedCardOverlay({
  isLocked,
  children,
}: LockedCardOverlayProps) {
  if (!isLocked) {
    return <>{children}</>
  }

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className="opacity-85 cursor-not-allowed" style={{ filter: "saturate(0.5)" }}>
            {children}
          </div>
        </TooltipTrigger>
        <TooltipContent side="top">
          <p>Save INCI names first to unlock</p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  )
}
