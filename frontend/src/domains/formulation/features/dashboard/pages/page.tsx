import { Metadata } from "next"
import FormulationDashboardPage from "./formulation-dashboard-page"

export const metadata: Metadata = {
  title: "Formulation | Regplatform",
  description: "Manage formulation entries with search, filtering, and CRUD operations.",
}

export default function FormulationPage() {
  return <FormulationDashboardPage />
}
