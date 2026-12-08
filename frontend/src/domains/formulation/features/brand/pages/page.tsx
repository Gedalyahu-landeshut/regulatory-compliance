import { Metadata } from "next"
import BrandDashboardPage from "./brand-dashboard-page"

export const metadata: Metadata = {
  title: "Brand | Regplatform",
  description: "Manage brand entries with search, filtering, and CRUD operations.",
}

export default function BrandPage() {
  return <BrandDashboardPage />
}
