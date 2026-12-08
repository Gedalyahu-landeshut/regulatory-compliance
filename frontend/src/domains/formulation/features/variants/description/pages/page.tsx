// src/domains/formulation/features/variants/description/pages/page.tsx
import type { Metadata } from "next"
import { VariantDescriptionPage } from "./variant-description-page"

export const metadata: Metadata = {
  title: "Variant | Regplatform",
  description: "Variant detail",
}

export default function Page() {
  return <VariantDescriptionPage />
}
