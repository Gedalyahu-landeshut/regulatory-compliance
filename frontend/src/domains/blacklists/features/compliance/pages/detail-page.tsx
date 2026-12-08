import type { Metadata } from "next"
import { ComplianceDetailView } from "../components/compliance-detail-view"

export const metadata: Metadata = {
  title: "Compliance Details | Regplatform",
  description: "Detailed compliance check results with rule-by-rule breakdown",
}

interface ComplianceDetailPageProps {
  params: Promise<{
    id: string
  }>
  searchParams: Promise<{
    formula?: string
  }>
}

/**
 * Compliance Detail Page (Mockup 6)
 *
 * Expert view showing detailed results for each rule.
 * Uses accordion sections for each category with expandable failure details.
 */
export default async function ComplianceDetailPage({
  params,
  searchParams,
}: ComplianceDetailPageProps) {
  const { id: blacklistId } = await params
  const { formula: formulaId } = await searchParams

  return (
    <ComplianceDetailView
      blacklistId={blacklistId}
      formulaId={formulaId || "formula-001"}
    />
  )
}
