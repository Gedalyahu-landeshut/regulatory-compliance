import type { Metadata } from "next"
import { BlacklistTableView } from "../components/blacklist-table-view"

export const metadata: Metadata = {
  title: "Blacklist | Regplatform",
  description:
    "Manage custom blacklists with substance restrictions, impurity limits, and regulatory compliance rules",
}

/**
 * Blacklist List Page
 *
 * Main entry point for the blacklist management module.
 * Displays all blacklists in a searchable, filterable table.
 *
 * Features:
 * - Search by blacklist name
 * - Filter by associated brands
 * - View rule counts and types
 * - Create new blacklists
 * - Duplicate existing blacklists
 * - Delete blacklists
 * - Navigate to detail view for editing
 */
export default function BlacklistListPage() {
  return <BlacklistTableView />
}
