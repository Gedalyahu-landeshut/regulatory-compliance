"use client"

import { useParams } from "next/navigation"
import { SubstancePageProvider, useSubstancePageContext } from "@/domains/substances/contexts/substance-page-context"
import { IdentificationCard } from "@/domains/substances/features/description/components/identification-card/identification-card"
import { AliasesCard } from "@/domains/substances/features/description/components/aliases-card/aliases-card"
import { CasEinecsCard } from "@/domains/substances/features/description/components/cas-einecs-card/cas-einecs-card"
import { ClassificationCard } from "@/domains/substances/features/description/components/classification-card/classification-card"
import { FunctionsCard } from "@/domains/substances/features/description/components/functions-card/functions-card"
import { RawMaterialsTableCard } from "@/domains/substances/features/description/components/raw-materials-card/raw-materials-table-card"
import { NotesCard } from "@/domains/substances/features/description/components/notes-card/notes-card"

export default function SubstanceDescriptionPage() {
  const params = useParams()
  const initialId = params.id as string

  return (
    <SubstancePageProvider initialId={initialId}>
      <SubstanceDescriptionContent />
    </SubstancePageProvider>
  )
}

function SubstanceDescriptionContent() {
  const { substanceId } = useSubstancePageContext()

  return (
    <div className="grid gap-6 lg:grid-cols-[2fr_1fr]">
      {/* Left Column - Main Information */}
      <div className="space-y-6">
        <IdentificationCard substanceId={substanceId} />
        <AliasesCard substanceId={substanceId} />
        <CasEinecsCard substanceId={substanceId} />
        <ClassificationCard substanceId={substanceId} />
        <FunctionsCard substanceId={substanceId} />
      </div>

      {/* Right Column - Notes & Raw Materials */}
      <div className="space-y-6">
        <NotesCard substanceId={substanceId} />
        <RawMaterialsTableCard substanceId={substanceId} />
      </div>
    </div>
  )
}
