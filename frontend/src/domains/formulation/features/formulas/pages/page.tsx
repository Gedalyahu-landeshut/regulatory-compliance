// src/domains/formulation/features/formulas/pages/page.tsx
import type { Metadata } from "next"
import { FormulasDashboardPage } from "./formulas-dashboard-page"

export const metadata: Metadata = {
  title: "Formulas | Regplatform",
  description: "Formulation formulas",
}

export default function Page() {
  return <FormulasDashboardPage />
}
