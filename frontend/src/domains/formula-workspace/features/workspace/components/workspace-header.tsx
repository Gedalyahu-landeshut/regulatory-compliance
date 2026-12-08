"use client"

import { ArrowLeft, GitCompare, Plus, Save, Undo2, Redo2, PanelRightClose, PanelRight } from "lucide-react"
import Link from "next/link"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import type { Trial, TrialStatus } from "../../../types"
import { useWorkspace } from "../../../contexts/workspace-context"

interface WorkspaceHeaderProps {
  trial: Trial
  isDirty: boolean
}

const statusConfig: Record<
  TrialStatus,
  { label: string; variant: "default" | "secondary" | "destructive" | "outline" }
> = {
  draft: { label: "Draft", variant: "secondary" },
  in_development: { label: "In Development", variant: "default" },
  locked: { label: "Locked", variant: "destructive" },
  active_manufacture: { label: "Active Manufacture", variant: "outline" },
}

export function WorkspaceHeader({ trial, isDirty }: WorkspaceHeaderProps) {
  const { undo, redo, canUndo, canRedo, togglePanel, state } = useWorkspace()

  const statusInfo = statusConfig[trial.status]

  const handleSave = () => {
    // TODO: Implement save functionality
    console.log("Saving trial...", trial)
  }

  const handleNewTrial = () => {
    // TODO: Implement new trial functionality
    console.log("Creating new trial...")
  }

  return (
    <header className="flex h-14 items-center justify-between border-b bg-background px-4">
      {/* Left Section: Back + Breadcrumb + Status */}
      <div className="flex items-center gap-4">
        <TooltipProvider>
          <Tooltip>
            <TooltipTrigger asChild>
              <Button variant="ghost" size="icon" asChild>
                <Link href="/raw-materials">
                  <ArrowLeft className="h-4 w-4" />
                </Link>
              </Button>
            </TooltipTrigger>
            <TooltipContent>Back to Raw Materials</TooltipContent>
          </Tooltip>
        </TooltipProvider>

        <div className="flex items-center gap-3">
          <div className="flex flex-col">
            <div className="flex items-center gap-2">
              <h1 className="text-sm font-semibold">{trial.name}</h1>
              <Badge variant={statusInfo.variant} className="text-xs">
                {statusInfo.label}
              </Badge>
              {isDirty && (
                <span className="h-2 w-2 rounded-full bg-orange-500" title="Unsaved changes" />
              )}
            </div>
            <div className="flex items-center gap-2 text-xs text-muted-foreground">
              <span className="font-mono">{trial.code}</span>
              <span>•</span>
              <span>{trial.siteName}</span>
              <span>•</span>
              <span>
                {trial.batchSize}
                {trial.batchSizeUnit}
              </span>
            </div>
          </div>
        </div>
      </div>

      {/* Right Section: Actions */}
      <div className="flex items-center gap-2">
        <TooltipProvider>
          {/* Undo/Redo */}
          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                variant="ghost"
                size="icon"
                onClick={undo}
                disabled={!canUndo}
              >
                <Undo2 className="h-4 w-4" />
              </Button>
            </TooltipTrigger>
            <TooltipContent>Undo (Ctrl+Z)</TooltipContent>
          </Tooltip>

          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                variant="ghost"
                size="icon"
                onClick={redo}
                disabled={!canRedo}
              >
                <Redo2 className="h-4 w-4" />
              </Button>
            </TooltipTrigger>
            <TooltipContent>Redo (Ctrl+Shift+Z)</TooltipContent>
          </Tooltip>

          <div className="mx-2 h-6 w-px bg-border" />

          {/* Toggle Panel */}
          <Tooltip>
            <TooltipTrigger asChild>
              <Button variant="ghost" size="icon" onClick={togglePanel}>
                {state.isPanelOpen ? (
                  <PanelRightClose className="h-4 w-4" />
                ) : (
                  <PanelRight className="h-4 w-4" />
                )}
              </Button>
            </TooltipTrigger>
            <TooltipContent>
              {state.isPanelOpen ? "Hide Panel" : "Show Panel"}
            </TooltipContent>
          </Tooltip>

          <div className="mx-2 h-6 w-px bg-border" />

          {/* Compare */}
          <Tooltip>
            <TooltipTrigger asChild>
              <Button variant="outline" size="sm" className="gap-2">
                <GitCompare className="h-4 w-4" />
                <span className="hidden md:inline">Compare</span>
              </Button>
            </TooltipTrigger>
            <TooltipContent>Compare with another trial</TooltipContent>
          </Tooltip>

          {/* New Trial */}
          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                variant="outline"
                size="sm"
                className="gap-2"
                onClick={handleNewTrial}
              >
                <Plus className="h-4 w-4" />
                <span className="hidden md:inline">New Trial</span>
              </Button>
            </TooltipTrigger>
            <TooltipContent>Create new trial from this formula</TooltipContent>
          </Tooltip>

          {/* Save */}
          <Tooltip>
            <TooltipTrigger asChild>
              <Button
                size="sm"
                className="gap-2"
                onClick={handleSave}
                disabled={!isDirty}
              >
                <Save className="h-4 w-4" />
                <span className="hidden md:inline">Save</span>
              </Button>
            </TooltipTrigger>
            <TooltipContent>Save changes (Ctrl+S)</TooltipContent>
          </Tooltip>
        </TooltipProvider>
      </div>
    </header>
  )
}
