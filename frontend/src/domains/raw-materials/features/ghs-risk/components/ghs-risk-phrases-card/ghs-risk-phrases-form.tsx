"use client"

import * as React from "react"
import { UseFormReturn } from "react-hook-form"
import * as z from "zod"

import { Badge } from "@/shared/ui/badge"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from "@/shared/ui/form"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Separator } from "@/shared/ui/separator"
import { Textarea } from "@/shared/ui/textarea"
import { MultiSelect } from "@/shared/ui/multi-select"
import { AuditInfoPopover } from "@/shared/components/audit-info-popover"
import { GhsPictogram } from "@/domains/raw-materials/features/ghs-risk/components/ghs-pictogram"
import type { GHSRiskDataResponse } from "@/domains/raw-materials/api/ghs-risk"
import type {
  GhsClassificationResponse,
  GhsRiskCodeResponse,
  GhsSignalWordResponse,
  GhsEuhCodeResponse,
  GhsPCodeResponse,
} from "@/domains/raw-materials/api/ghs-reference-data"

export const riskPhrasesFormSchema = z.object({
  comment: z.string().max(2000, "Comment must not exceed 2000 characters").nullable().optional(),
  classificationIds: z.array(z.string()),
  riskCodeIds: z.array(z.string()),
  signalWordId: z.string().nullable().optional(),
  euhCodeIds: z.array(z.string()),
  pCodeIds: z.array(z.string()),
})

export type RiskPhrasesFormData = z.infer<typeof riskPhrasesFormSchema>

interface GHSRiskPhrasesFormProps {
  isEditing: boolean
  riskData: GHSRiskDataResponse | null
  form: UseFormReturn<RiskPhrasesFormData>
  classifications: GhsClassificationResponse[]
  riskCodes: GhsRiskCodeResponse[]
  signalWords: GhsSignalWordResponse[]
  euhCodes: GhsEuhCodeResponse[]
  pCodes: GhsPCodeResponse[]
}

export function GHSRiskPhrasesForm({
  isEditing,
  riskData,
  form,
  classifications,
  riskCodes,
  signalWords,
  euhCodes,
  pCodes,
}: GHSRiskPhrasesFormProps) {
  if (!isEditing) {
    return (
      <div className="space-y-6">
        <div className="space-y-4">
          {/* Comment */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Comment</div>
            <div className="text-sm text-slate-600 whitespace-pre-wrap">
              {riskData?.comment || (
                <span className="text-slate-400 italic">No comment provided</span>
              )}
            </div>
          </div>

          {/* Classifications */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Classifications</div>
            {riskData?.classifications && riskData.classifications.length > 0 ? (
              <div className="flex flex-wrap gap-1.5">
                {riskData.classifications.map((c) => (
                  <Badge key={c.id} variant="secondary">{c.name}</Badge>
                ))}
              </div>
            ) : (
              <span className="text-sm text-slate-400 italic">No classifications selected</span>
            )}
          </div>

          {/* GHS Risk Codes */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">GHS Risk Codes</div>
            {riskData?.riskCodes && riskData.riskCodes.length > 0 ? (
              <>
                {/* Pictogram strip */}
                <div className="flex flex-wrap gap-2 mb-3">
                  {riskData.riskCodes.filter((rc) => rc.pictogramUrl).map((rc) => (
                    <div key={rc.id} className="flex flex-col items-center gap-1">
                      <GhsPictogram
                        pictogramUrl={rc.pictogramUrl!}
                        alt={`${rc.code} – ${rc.name}`}
                        size={56}
                      />
                      <span className="text-[10px] font-mono text-slate-500">{rc.code}</span>
                    </div>
                  ))}
                </div>
                <div className="space-y-1">
                  {riskData.riskCodes.map((rc) => (
                    <div key={rc.id} className="flex items-start gap-2">
                      <Badge variant="outline" className="shrink-0 font-mono">{rc.code}</Badge>
                      <span className="text-sm text-slate-600">{rc.name}</span>
                    </div>
                  ))}
                </div>
              </>
            ) : (
              <span className="text-sm text-slate-400 italic">No risk codes selected</span>
            )}
          </div>

          {/* Signal Word */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Signal Word</div>
            <div className="text-sm text-slate-600">
              {riskData?.signalWord ? (
                riskData.signalWord.name
              ) : (
                <span className="text-slate-400 italic">Not specified</span>
              )}
            </div>
          </div>

          {/* EUH Codes */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">EUH Codes</div>
            {riskData?.euhCodes && riskData.euhCodes.length > 0 ? (
              <div className="space-y-2">
                {riskData.euhCodes.map((ec) => (
                  <div key={ec.id} className="flex items-start gap-2">
                    <Badge variant="outline" className="shrink-0 font-mono">{ec.code}</Badge>
                    <span className="text-sm text-slate-600">{ec.legalText}</span>
                  </div>
                ))}
              </div>
            ) : (
              <span className="text-sm text-slate-400 italic">No EUH codes selected</span>
            )}
          </div>

          {/* P-Codes */}
          <div>
            <div className="text-sm font-medium text-slate-700 mb-2">Precautionary Statements (P-Codes)</div>
            {riskData?.pCodes && riskData.pCodes.length > 0 ? (
              <div className="space-y-2">
                {riskData.pCodes.map((pc) => (
                  <div key={pc.id} className="flex items-start gap-2">
                    <Badge variant="outline" className="shrink-0 font-mono">{pc.code}</Badge>
                    <span className="text-sm text-slate-600">{pc.safetyPhrase}</span>
                  </div>
                ))}
              </div>
            ) : (
              <span className="text-sm text-slate-400 italic">No P-codes selected</span>
            )}
          </div>
        </div>

        {/* Audit Trail */}
        {(riskData?.createdDate || riskData?.createdBy || riskData?.modifiedDate || riskData?.modifiedBy) && (
          <>
            <Separator />
            <div className="flex justify-end">
              <AuditInfoPopover
                createdAt={riskData?.createdDate}
                createdBy={riskData?.createdBy}
                modifiedAt={riskData?.modifiedDate}
                modifiedBy={riskData?.modifiedBy}
                align="end"
              />
            </div>
          </>
        )}
      </div>
    )
  }

  return (
    <Form {...form}>
      <div className="space-y-6">
        {/* Comment */}
        <FormField
          control={form.control}
          name="comment"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Comment</FormLabel>
              <FormControl>
                <Textarea
                  {...field}
                  value={field.value || ""}
                  placeholder="Provide additional details about GHS risk classification..."
                  rows={4}
                  className="resize-y"
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* Classifications */}
        <FormField
          control={form.control}
          name="classificationIds"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Classifications</FormLabel>
              <FormControl>
                <MultiSelect
                  options={classifications.map((c) => ({ value: c.id, label: c.name }))}
                  selected={field.value}
                  onChange={field.onChange}
                  placeholder="Select classifications..."
                  searchPlaceholder="Search classifications..."
                  emptyText="No classifications found."
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* GHS Risk Codes */}
        <FormField
          control={form.control}
          name="riskCodeIds"
          render={({ field }) => {
            const selectedCodes = riskCodes.filter(
              (rc) => field.value.includes(rc.id) && rc.pictogramUrl
            )
            return (
              <FormItem>
                <FormLabel>GHS Risk Codes</FormLabel>
                <FormControl>
                  <MultiSelect
                    options={riskCodes.map((rc) => ({ value: rc.id, label: `${rc.code} – ${rc.name}`, renderIcon: rc.pictogramUrl ? () => <GhsPictogram pictogramUrl={rc.pictogramUrl!} alt={rc.code} size={32} /> : undefined }))}
                    selected={field.value}
                    onChange={field.onChange}
                    placeholder="Select GHS codes..."
                    searchPlaceholder="Search GHS codes..."
                    emptyText="No GHS codes found."
                  />
                </FormControl>
                {selectedCodes.length > 0 && (
                  <div className="flex flex-wrap gap-2 pt-1">
                    {selectedCodes.map((rc) => (
                      <div key={rc.id} className="flex flex-col items-center gap-1">
                        <GhsPictogram
                          pictogramUrl={rc.pictogramUrl!}
                          alt={`${rc.code} – ${rc.name}`}
                          size={48}
                        />
                        <span className="text-[10px] font-mono text-slate-500">{rc.code}</span>
                      </div>
                    ))}
                  </div>
                )}
                <FormMessage />
              </FormItem>
            )
          }}
        />

        {/* Signal Word */}
        <FormField
          control={form.control}
          name="signalWordId"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Signal Word</FormLabel>
              <Select onValueChange={field.onChange} value={field.value ?? undefined}>
                <FormControl>
                  <SelectTrigger>
                    <SelectValue placeholder="Select signal word..." />
                  </SelectTrigger>
                </FormControl>
                <SelectContent>
                  {signalWords.map((sw) => (
                    <SelectItem key={sw.id} value={sw.id}>
                      {sw.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* EUH Codes */}
        <FormField
          control={form.control}
          name="euhCodeIds"
          render={({ field }) => (
            <FormItem>
              <FormLabel>EUH Codes</FormLabel>
              <FormControl>
                <MultiSelect
                  options={euhCodes.map((ec) => ({ value: ec.id, label: `${ec.code} – ${ec.legalText}` }))}
                  selected={field.value}
                  onChange={field.onChange}
                  placeholder="Select EUH codes..."
                  searchPlaceholder="Search EUH codes..."
                  emptyText="No EUH codes found."
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />

        {/* P-Codes */}
        <FormField
          control={form.control}
          name="pCodeIds"
          render={({ field }) => (
            <FormItem>
              <FormLabel>Precautionary Statements (P-Codes)</FormLabel>
              <FormControl>
                <MultiSelect
                  options={pCodes.map((pc) => ({ value: pc.id, label: `${pc.code} – ${pc.safetyPhrase}` }))}
                  selected={field.value}
                  onChange={field.onChange}
                  placeholder="Select P-codes..."
                  searchPlaceholder="Search P-codes..."
                  emptyText="No P-codes found."
                />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
      </div>
    </Form>
  )
}
