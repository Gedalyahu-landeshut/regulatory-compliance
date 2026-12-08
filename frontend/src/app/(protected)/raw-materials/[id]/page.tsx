import { redirect } from "next/navigation"

export default async function RawMaterialDetailPage({
  params,
}: {
  params: Promise<{ id: string }>
}) {
  const { id } = await params
  // Redirect to description tab by default
  redirect(`/raw-materials/${id}/description`)
}
