// src/domains/formulation/features/projects/labels/pages/page.tsx
import type { Metadata } from "next"
import { MilestoneLabelsAdminPage } from "./milestone-labels-admin-page"

export const metadata: Metadata = {
  title: "Milestone labels · Admin",
}

export default function Page() {
  return <MilestoneLabelsAdminPage />
}
