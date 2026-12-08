"use client"

import * as React from "react"

import { WarningsCard } from "./warnings-card"
import { NoteCard } from "./note-card"
import { FtoCard } from "./fto-card"

// ============================================================================
// Types
// ============================================================================

interface AlertsSectionProps {
  rawMaterialId: string
}

// ============================================================================
// Component
// ============================================================================

/**
 * Alerts Section Container
 *
 * Contains three cards:
 * 1. WarningsCard - Manage quality and compliance alerts
 * 2. NoteCard - Contextual notes
 * 3. FtoCard - Freedom to Operate information
 */
export function AlertsSection({ rawMaterialId }: AlertsSectionProps) {
  return (
    <div className="space-y-6">
      {/* Warnings/Alerts Card */}
      <WarningsCard rawMaterialId={rawMaterialId} />

      {/* Note and FTO Cards in a grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <NoteCard rawMaterialId={rawMaterialId} />
        <FtoCard rawMaterialId={rawMaterialId} />
      </div>
    </div>
  )
}
