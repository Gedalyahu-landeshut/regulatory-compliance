"use client"

import * as React from "react"
import { DocumentsList } from "./documents-list"

interface DocumentsTabProps {
  rawMaterialId: string
}

/**
 * Main documents tab component for raw material detail page
 * Provides document management functionality with backend integration
 */
export function DocumentsTab({ rawMaterialId }: DocumentsTabProps) {
  return (
    <div className="space-y-6">
      {/* Documents List with Upload, Download, and Management */}
      <DocumentsList rawMaterialId={rawMaterialId} />

      {/* Additional features can be added here in the future:
          - Advanced search filters
          - Bulk operations
          - Document versioning UI
      */}
    </div>
  )
}

// Re-export for convenience
export { DocumentDialog } from "./document-dialog"
export { DocumentsList } from "./documents-list"