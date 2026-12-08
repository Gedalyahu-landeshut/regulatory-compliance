"use client"

import { InciTableView } from "../components/inci-table-view"

/**
 * INCI Dashboard Page
 *
 * Displays the INCI repository with full CRUD capabilities.
 * All business logic is handled by the InciTableView component.
 */
export default function InciDashboardPage() {
  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Header */}
      <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">INCI</h1>

      {/* Content that fills remaining viewport */}
      <div className="flex-1 min-h-0">
        <div className="flex h-full flex-col gap-2">
          <InciTableView mode="dashboard" />
        </div>
      </div>
    </div>
  )
}
