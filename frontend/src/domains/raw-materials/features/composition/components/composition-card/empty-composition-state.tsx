"use client"

import * as React from "react"
import { FlaskConical, Plus } from "lucide-react"

import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"

import { CreateVersionDialog } from "./create-version-dialog"

// ============================================================================
// Types
// ============================================================================

interface EmptyCompositionStateProps {
  onCreateVersion: () => void
  isOpen: boolean
  onOpenChange: (open: boolean) => void
  onSubmit: (comment: string) => Promise<boolean>
}

// ============================================================================
// Component
// ============================================================================

export function EmptyCompositionState({
  onCreateVersion,
  isOpen,
  onOpenChange,
  onSubmit,
}: EmptyCompositionStateProps) {
  return (
    <>
      <Card>
        <CardHeader>
          <CardTitle>Composition</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-col items-center justify-center py-12 text-center">
            <div className="rounded-full bg-slate-100 p-4 mb-4">
              <FlaskConical className="h-8 w-8 text-slate-400" />
            </div>
            <h3 className="text-lg font-semibold text-slate-900 mb-2">
              No Composition Defined
            </h3>
            <p className="text-sm text-muted-foreground max-w-sm mb-6">
              This raw material doesn&apos;t have a composition yet. Create the first version
              to start defining the substance breakdown.
            </p>
            <Button onClick={onCreateVersion} className="gap-2">
              <Plus className="h-4 w-4" />
              Create Composition
            </Button>
          </div>
        </CardContent>
      </Card>

      <CreateVersionDialog
        open={isOpen}
        onOpenChange={onOpenChange}
        onSubmit={onSubmit}
        isFirstVersion={true}
      />
    </>
  )
}
