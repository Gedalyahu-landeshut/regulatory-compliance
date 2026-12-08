// src/domains/formulation/features/projects/templates/pages/page.tsx
import type { Metadata } from "next"
import { MilestoneTemplatesAdminPage } from "./milestone-templates-admin-page"

export const metadata: Metadata = {
  title: "Milestone templates · Admin",
}

export default function Page() {
  return <MilestoneTemplatesAdminPage />
}
