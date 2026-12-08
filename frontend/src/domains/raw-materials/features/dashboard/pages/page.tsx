/**
 * Raw Materials Dashboard Page
 *
 * Entry point for the raw materials management dashboard.
 * Uses the refactored DashboardContainer with new architecture.
 */

import type { Metadata } from "next"
import { DashboardContainer } from "@/domains/raw-materials/features/dashboard/components/dashboard-container"

export const metadata: Metadata = {
  title: "Raw Materials | Regplatform",
  description: "Manage raw materials by production site",
}

export default function RawMaterialsPage() {
  return <DashboardContainer />
}
