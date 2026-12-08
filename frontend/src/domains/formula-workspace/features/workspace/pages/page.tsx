"use client"

import { WorkspaceProvider } from "../../../contexts/workspace-context"
import { WorkspaceLayout } from "../components/workspace-layout"

export default function FormulaWorkspacePage() {
  return (
    <WorkspaceProvider>
      <WorkspaceLayout />
    </WorkspaceProvider>
  )
}
