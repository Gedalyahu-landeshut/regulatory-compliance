import type { Metadata } from "next"
import { BlacklistDetailView } from "../components/blacklist-detail-view"

export const metadata: Metadata = {
  title: "Blacklist Details | Regplatform",
  description: "View and edit blacklist rules for substances, impurities, and compliance",
}

interface BlacklistDetailPageProps {
  params: Promise<{
    id: string
  }>
}

/**
 * Blacklist Detail Page
 *
 * Shows detailed view of a single blacklist with:
 * - Header with name, brands, comments
 * - Tabbed interface for 5 rule types:
 *   - Substances
 *   - Impurities
 *   - RM Warnings
 *   - Origins
 *   - Regulatory Scope
 */
export default async function BlacklistDetailPage({ params }: BlacklistDetailPageProps) {
  const { id } = await params

  return <BlacklistDetailView blacklistId={id} />
}
