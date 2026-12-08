"use client"

import { useParams } from "next/navigation"
import { RestrictionsCard } from "@/domains/substances/features/restrictions/components/restrictions-card"

export default function SubstanceRestrictionsPage() {
  const params = useParams()
  const substanceId = params.id as string;

  return <RestrictionsCard substanceId={substanceId} />
}
