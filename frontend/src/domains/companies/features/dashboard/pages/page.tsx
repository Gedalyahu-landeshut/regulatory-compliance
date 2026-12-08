import { Metadata } from "next"
import CompaniesDashboardPage from "./companies-dashboard-page"

export const metadata: Metadata = {
  title: "Companies | Regplatform",
  description: "Manage companies entries with search, filtering, and CRUD operations.",
}

export default function CompaniesPage() {
  return <CompaniesDashboardPage />
}
