"use client"

import { FormulationTableView } from "../components/formulation-table-view"

/**
 * Formulation Dashboard Page
 *
 * Displays the Formulation repository with full CRUD capabilities.
 * All business logic is handled by the FormulationTableView component.
 */
export default function FormulationDashboardPage() {
  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Header */}
      <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">Formulation</h1>

      {/* Content that fills remaining viewport */}
      <div className="flex-1 min-h-0">
        <div className="flex h-full flex-col gap-2">
          <FormulationTableView mode="dashboard" />
        </div>
      </div>
    </div>
  )
}
