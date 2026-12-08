"use client"

import { BrandTableView } from "../components/brand-table-view"

/**
 * Brand Dashboard Page
 *
 * Displays the Brand repository with full CRUD capabilities.
 * All business logic is handled by the BrandTableView component.
 */
export default function BrandDashboardPage() {
  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Header */}
      <h1 className="text-2xl md:text-3xl font-bold text-slate-900 shrink-0">Brands</h1>

      {/* Content that fills remaining viewport */}
      <div className="flex-1 min-h-0">
        <div className="flex h-full flex-col gap-2">
          <BrandTableView mode="dashboard" />
        </div>
      </div>
    </div>
  )
}
