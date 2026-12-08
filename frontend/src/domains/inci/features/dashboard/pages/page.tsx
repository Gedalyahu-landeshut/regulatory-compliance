import { Metadata } from "next"
import InciDashboardPage from "./inci-dashboard-page"

export const metadata: Metadata = {
  title: "INCI | Regplatform",
  description:
    "Centralized management of INCI denominations, regulatory annexes and inventory sources with advanced sorting capabilities.",
}

export default function InciPage() {
  return <InciDashboardPage />
}
