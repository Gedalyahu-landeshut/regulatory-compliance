import { redirect } from "next/navigation"

interface PageProps {
  params: Promise<{
    id: string
  }>
}

export default async function SubstanceDetailPage({ params }: PageProps) {
  const { id } = await params

  // Redirect to description tab by default
  redirect(`/substances/${id}/description`)
}
