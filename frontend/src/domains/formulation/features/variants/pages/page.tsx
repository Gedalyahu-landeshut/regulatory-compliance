// src/domains/formulation/features/variants/pages/page.tsx
import type { Metadata } from "next"
import { VariantsDashboardPage } from "./variants-dashboard-page"

export const metadata: Metadata = {
  title: "Variants | Regplatform",
  description: "All variants across all projects",
}

export default function Page() {
  return <VariantsDashboardPage />
}
