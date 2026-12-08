// src/domains/formulation/features/projects/description/pages/page.tsx
import type { Metadata } from "next"
import { ProjectDescriptionPage } from "./project-description-page"

export const metadata: Metadata = {
  title: "Project · regulatory-platform",
}

export default function Page() {
  return <ProjectDescriptionPage />
}
