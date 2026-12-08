// src/domains/formulation/features/formulas/description/pages/page.tsx
import type { Metadata } from "next"
import { FormulaDescriptionPage } from "./formula-description-page"

export const metadata: Metadata = {
  title: "Formula | Regplatform",
  description: "Formula detail",
}

export default function Page() {
  return <FormulaDescriptionPage />
}
