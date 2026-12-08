"use client"

import * as React from "react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { toast } from "sonner"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Skeleton } from "@/shared/ui/skeleton"
import { FormActions } from "@/shared/components/forms"
import { ErrorState } from "@/shared/components/states"
import { useGHSRiskData } from "@/domains/raw-materials/hooks/use-ghs-risk-data"
import { useGhsClassifications } from "@/domains/raw-materials/hooks/use-ghs-classifications"
import { useGhsRiskCodes } from "@/domains/raw-materials/hooks/use-ghs-risk-codes"
import { useGhsSignalWords } from "@/domains/raw-materials/hooks/use-ghs-signal-words"
import { useGhsEuhCodes } from "@/domains/raw-materials/hooks/use-ghs-euh-codes"
import { useGhsPCodes } from "@/domains/raw-materials/hooks/use-ghs-p-codes"
import {
  GHSRiskPhrasesForm,
  riskPhrasesFormSchema,
  type RiskPhrasesFormData,
} from "./ghs-risk-phrases-form"

interface GHSRiskPhrasesCardProps {
  rawMaterialId: string
}

export function GHSRiskPhrasesCard({ rawMaterialId }: GHSRiskPhrasesCardProps) {
  const [isEditing, setIsEditing] = React.useState(false)
  const [isSubmitting, setIsSubmitting] = React.useState(false)

  const { riskData, loading, error, exists, createOrUpdateRiskData, refetch } =
    useGHSRiskData(rawMaterialId)
  const { classifications } = useGhsClassifications()
  const { riskCodes } = useGhsRiskCodes()
  const { signalWords } = useGhsSignalWords()
  const { euhCodes } = useGhsEuhCodes()
  const { pCodes } = useGhsPCodes()

  const form = useForm<RiskPhrasesFormData>({
    resolver: zodResolver(riskPhrasesFormSchema),
    defaultValues: {
      comment: "",
      classificationIds: [],
      riskCodeIds: [],
      signalWordId: null,
      euhCodeIds: [],
      pCodeIds: [],
    },
  })

  React.useEffect(() => {
    if (riskData) {
      form.reset({
        comment: riskData.comment || "",
        classificationIds: riskData.classifications.map((c) => c.id),
        riskCodeIds: riskData.riskCodes.map((rc) => rc.id),
        signalWordId: riskData.signalWord?.id ?? null,
        euhCodeIds: riskData.euhCodes.map((ec) => ec.id),
        pCodeIds: riskData.pCodes.map((pc) => pc.id),
      })
    }
  }, [riskData, form])

  const onSubmit = async (data: RiskPhrasesFormData) => {
    try {
      setIsSubmitting(true)
      await createOrUpdateRiskData({
        comment: data.comment || null,
        signalWordId: data.signalWordId || null,
        classificationIds: data.classificationIds,
        riskCodeIds: data.riskCodeIds,
        euhCodeIds: data.euhCodeIds,
        pCodeIds: data.pCodeIds,
      })
      toast.success("GHS risk data saved successfully")
      setIsEditing(false)
    } catch {
      toast.error("Failed to save GHS risk data")
    } finally {
      setIsSubmitting(false)
    }
  }

  const handleCancel = () => {
    if (riskData) {
      form.reset({
        comment: riskData.comment || "",
        classificationIds: riskData.classifications.map((c) => c.id),
        riskCodeIds: riskData.riskCodes.map((rc) => rc.id),
        signalWordId: riskData.signalWord?.id ?? null,
        euhCodeIds: riskData.euhCodes.map((ec) => ec.id),
        pCodeIds: riskData.pCodes.map((pc) => pc.id),
      })
    } else {
      form.reset({
        comment: "",
        classificationIds: [],
        riskCodeIds: [],
        signalWordId: null,
        euhCodeIds: [],
        pCodeIds: [],
      })
    }
    setIsEditing(false)
  }

  if (loading) {
    return (
      <Card>
        <CardHeader>
          <Skeleton className="h-6 w-1/3" />
          <Skeleton className="h-4 w-2/3 mt-2" />
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-10 w-full" />
            <Skeleton className="h-10 w-full" />
          </div>
        </CardContent>
      </Card>
    )
  }

  if (error && !riskData) {
    return (
      <Card>
        <CardHeader>
          <CardTitle>GHS Risk Phrases</CardTitle>
        </CardHeader>
        <CardContent>
          <ErrorState
            error={error}
            title="Failed to Load GHS Risk Data"
            message="We couldn't load the GHS risk data. Please try again."
            onRetry={refetch}
            isRetrying={loading}
          />
        </CardContent>
      </Card>
    )
  }

  return (
    <Card>
      <CardHeader>
        <div className="flex items-start justify-between">
          <div>
            <CardTitle>GHS Risk Phrases</CardTitle>
          </div>
          <FormActions
            isEditing={isEditing}
            isSubmitting={isSubmitting}
            exists={exists}
            onEdit={() => setIsEditing(true)}
            onCancel={handleCancel}
            onSubmit={form.handleSubmit(onSubmit)}
          />
        </div>
      </CardHeader>
      <CardContent>
        <GHSRiskPhrasesForm
          isEditing={isEditing}
          riskData={riskData}
          form={form}
          classifications={classifications}
          riskCodes={riskCodes}
          signalWords={signalWords}
          euhCodes={euhCodes}
          pCodes={pCodes}
        />
      </CardContent>
    </Card>
  )
}
