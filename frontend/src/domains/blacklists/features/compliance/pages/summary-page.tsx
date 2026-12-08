import type { Metadata } from "next"
import { ComplianceSummaryView } from "../components/compliance-summary-view"

export const metadata: Metadata = {
  title: "Compliance Check | Regplatform",
  description: "View compliance status of a formula against blacklist rules",
}

interface ComplianceSummaryPageProps {
  params: Promise<{
    id: string
  }>
  searchParams: Promise<{
    formula?: string
  }>
}

/**
 * Compliance Summary Page (Mockup 5)
 *
 * Dashboard showing overall compliance status of a formula against a blacklist.
 * Displays category cards with pass/fail rates and progress bars.
 */
export default async function ComplianceSummaryPage({
  params,
  searchParams,
}: ComplianceSummaryPageProps) {
  const { id: blacklistId } = await params
  const { formula: formulaId } = await searchParams

  return (
    <ComplianceSummaryView
      blacklistId={blacklistId}
      formulaId={formulaId || "formula-001"}
    />
  )
}
