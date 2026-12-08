import type { Metadata } from "next"
import { ProjectsDashboardPage } from "./projects-dashboard-page"

export const metadata: Metadata = {
  title: "Projects · regulatory-platform",
}

export default function Page() {
  return <ProjectsDashboardPage />
}
