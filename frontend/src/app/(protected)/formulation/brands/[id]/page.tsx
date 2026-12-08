import type { Metadata } from "next"
import BrandDetailPage from "@/domains/formulation/features/brand/detail/pages/brand-detail-page"

export const metadata: Metadata = {
  title: "Brand Detail | Regulatory Compliance Platform",
}

interface Props {
  params: Promise<{ id: string }>
}

export default async function BrandDetailRoute({ params }: Props) {
  const { id } = await params
  return <BrandDetailPage brandId={id} />
}
