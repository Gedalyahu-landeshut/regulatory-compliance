import { use } from "react"
import ProjectDetailPage from "@/domains/formulation-lab/features/projects/pages/project-detail-page"

export default function Page({ params }: { params: Promise<{ id: string }> }) {
  const { id } = use(params)
  return <ProjectDetailPage projectId={id} />
}
