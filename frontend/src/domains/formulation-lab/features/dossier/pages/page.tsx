"use client"

import { useState } from "react"
import {
  FileStack,
  FileText,
  FileCheck,
  FileWarning,
  FileClock,
  FolderOpen,
  Download,
  Upload,
  Search,
  Filter,
  Plus,
  ChevronRight,
  ChevronDown,
  CheckCircle2,
  AlertTriangle,
  Clock,
  Sparkles,
  RefreshCw,
  ExternalLink,
  Eye,
  MoreHorizontal,
  Calendar,
  Building
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Progress } from "@/shared/ui/progress"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"
import { mockDossiers } from "../../../lib/mock-data"
import type { Dossier, DossierSection, Document } from "../../../types"

// ============================================================================
// COMPLETION DONUT
// ============================================================================

function CompletionDonut({ completion }: { completion: number }) {
  const radius = 40
  const circumference = 2 * Math.PI * radius
  const strokeDashoffset = circumference - (completion / 100) * circumference

  const getColor = (value: number) => {
    if (value >= 80) return { stroke: 'stroke-green-500', text: 'text-green-600' }
    if (value >= 50) return { stroke: 'stroke-amber-500', text: 'text-amber-600' }
    return { stroke: 'stroke-red-500', text: 'text-red-600' }
  }

  const colors = getColor(completion)

  return (
    <div className="relative flex h-32 w-32 items-center justify-center">
      <svg className="h-full w-full -rotate-90" viewBox="0 0 100 100">
        {/* Background circle */}
        <circle
          cx="50"
          cy="50"
          r={radius}
          fill="none"
          stroke="currentColor"
          strokeWidth="8"
          className="text-slate-100"
        />
        {/* Progress circle */}
        <circle
          cx="50"
          cy="50"
          r={radius}
          fill="none"
          strokeWidth="8"
          strokeLinecap="round"
          strokeDasharray={circumference}
          strokeDashoffset={strokeDashoffset}
          className={cn("transition-all duration-500", colors.stroke)}
        />
      </svg>
      <div className="absolute flex flex-col items-center">
        <span className={cn("text-2xl font-bold", colors.text)}>{completion}%</span>
        <span className="text-xs text-zinc-500">Complete</span>
      </div>
    </div>
  )
}

// ============================================================================
// GAP ANALYSIS
// ============================================================================

function GapAnalysis({ dossier }: { dossier: Dossier }) {
  return (
    <Card className="border-amber-200 bg-gradient-to-br from-amber-50/50 to-orange-50/50">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <AlertTriangle className="h-5 w-5 text-amber-600" />
          <CardTitle className="text-base">Gap Analysis</CardTitle>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Missing Documents */}
        {dossier.completion.missingDocuments.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-amber-800">
              <FileWarning className="h-4 w-4" />
              Missing Documents ({dossier.completion.missingDocuments.length})
            </h4>
            <div className="space-y-1">
              {dossier.completion.missingDocuments.map((doc, i) => (
                <div key={i} className="flex items-center justify-between rounded-lg bg-white p-2">
                  <span className="text-sm text-zinc-700">{doc}</span>
                  <Button size="sm" variant="outline" className="h-7 text-xs gap-1">
                    <Upload className="h-3 w-3" />
                    Upload
                  </Button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Expired Documents */}
        {dossier.completion.expiredDocuments.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-red-800">
              <FileClock className="h-4 w-4" />
              Expired Documents ({dossier.completion.expiredDocuments.length})
            </h4>
            <div className="space-y-1">
              {dossier.completion.expiredDocuments.map((doc, i) => (
                <div key={i} className="flex items-center justify-between rounded-lg bg-red-50 p-2">
                  <span className="text-sm text-red-700">{doc}</span>
                  <Button size="sm" variant="outline" className="h-7 text-xs gap-1 border-red-200 text-red-600">
                    <RefreshCw className="h-3 w-3" />
                    Update
                  </Button>
                </div>
              ))}
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// AUTO-COMPILE
// ============================================================================

function AutoCompileWidget({ dossier }: { dossier: Dossier }) {
  const [isCompiling, setIsCompiling] = useState(false)

  const handleCompile = () => {
    setIsCompiling(true)
    setTimeout(() => setIsCompiling(false), 2000)
  }

  return (
    <Card className="border-violet-200 bg-gradient-to-br from-violet-50/50 to-violet-50/50">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Sparkles className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">Auto-Compile</CardTitle>
        </div>
        <CardDescription>
          One-click compilation of all PIF documents
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="rounded-lg bg-white p-3 space-y-2">
          <div className="flex justify-between text-sm">
            <span className="text-zinc-600">Documents ready</span>
            <span className="font-bold text-violet-700">
              {dossier.sections.reduce((acc, s) => acc + s.documents.filter(d => d.status === 'valid').length, 0)}
            </span>
          </div>
          <div className="flex justify-between text-sm">
            <span className="text-zinc-600">Last compiled</span>
            <span className="text-zinc-700">
              {dossier.lastCompiled.toLocaleDateString()}
            </span>
          </div>
        </div>

        <Button
          className="w-full gap-2"
          onClick={handleCompile}
          disabled={isCompiling}
        >
          {isCompiling ? (
            <>
              <RefreshCw className="h-4 w-4 animate-spin" />
              Compiling...
            </>
          ) : (
            <>
              <Download className="h-4 w-4" />
              Compile PIF Package
            </>
          )}
        </Button>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// SECTION CARD
// ============================================================================

function SectionCard({ section, isExpanded, onToggle }: {
  section: DossierSection
  isExpanded: boolean
  onToggle: () => void
}) {
  const statusStyles = {
    complete: { icon: CheckCircle2, color: 'text-green-600 bg-green-100' },
    incomplete: { icon: Clock, color: 'text-amber-600 bg-amber-100' },
    expired: { icon: AlertTriangle, color: 'text-red-600 bg-red-100' },
  }

  const config = statusStyles[section.status]
  const Icon = config.icon

  return (
    <Card>
      <div
        className="flex cursor-pointer items-center justify-between p-4 hover:bg-zinc-50"
        onClick={onToggle}
      >
        <div className="flex items-center gap-4">
          <div className={cn("flex h-10 w-10 items-center justify-center rounded-lg", config.color)}>
            <Icon className="h-5 w-5" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-medium">{section.name}</span>
              {section.required && (
                <Badge variant="outline" className="text-xs">Required</Badge>
              )}
            </div>
            <p className="text-sm text-zinc-500">
              {section.documents.length} document{section.documents.length !== 1 ? 's' : ''}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-4">
          <Badge className={cn(
            section.status === 'complete' ? 'bg-green-100 text-green-700' :
            section.status === 'incomplete' ? 'bg-amber-100 text-amber-700' :
            'bg-red-100 text-red-700'
          )}>
            {section.status}
          </Badge>
          {isExpanded ? (
            <ChevronDown className="h-5 w-5 text-zinc-400" />
          ) : (
            <ChevronRight className="h-5 w-5 text-zinc-400" />
          )}
        </div>
      </div>

      {isExpanded && section.documents.length > 0 && (
        <div className="border-t border-zinc-100 p-4">
          <div className="space-y-2">
            {section.documents.map(doc => (
              <div
                key={doc.id}
                className="flex items-center justify-between rounded-lg border border-zinc-200 bg-white p-3 hover:border-zinc-300"
              >
                <div className="flex items-center gap-3">
                  <FileText className={cn(
                    "h-5 w-5",
                    doc.status === 'valid' ? 'text-green-500' :
                    doc.status === 'expired' ? 'text-red-500' : 'text-zinc-400'
                  )} />
                  <div>
                    <p className="text-sm font-medium">{doc.name}</p>
                    <p className="text-xs text-zinc-500">
                      v{doc.version} · Uploaded {doc.uploadedAt.toLocaleDateString()}
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  {doc.expiryDate && (
                    <span className={cn(
                      "text-xs",
                      doc.status === 'expired' ? 'text-red-600' : 'text-zinc-500'
                    )}>
                      Expires: {doc.expiryDate.toLocaleDateString()}
                    </span>
                  )}
                  <Button variant="ghost" size="icon" className="h-8 w-8">
                    <Eye className="h-4 w-4" />
                  </Button>
                  <Button variant="ghost" size="icon" className="h-8 w-8">
                    <Download className="h-4 w-4" />
                  </Button>
                </div>
              </div>
            ))}
          </div>
          <Button variant="outline" size="sm" className="mt-3 w-full gap-2">
            <Upload className="h-4 w-4" />
            Add Document
          </Button>
        </div>
      )}

      {isExpanded && section.documents.length === 0 && (
        <div className="border-t border-zinc-100 p-4">
          <div className="flex flex-col items-center justify-center py-6 text-center">
            <FolderOpen className="mb-2 h-8 w-8 text-zinc-300" />
            <p className="text-sm text-zinc-500">No documents in this section</p>
            <Button variant="outline" size="sm" className="mt-3 gap-2">
              <Upload className="h-4 w-4" />
              Add Document
            </Button>
          </div>
        </div>
      )}
    </Card>
  )
}

// ============================================================================
// DOSSIER CARD
// ============================================================================

function DossierCard({ dossier }: { dossier: Dossier }) {
  const [expandedSections, setExpandedSections] = useState<Set<string>>(new Set(['s1']))

  const toggleSection = (id: string) => {
    setExpandedSections(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const statusStyles = {
    draft: 'bg-zinc-100 text-zinc-700',
    'under-review': 'bg-violet-100 text-violet-700',
    approved: 'bg-green-100 text-green-700',
    submitted: 'bg-purple-100 text-purple-700',
  }

  return (
    <div className="space-y-6">
      {/* Header Card */}
      <Card>
        <CardContent className="p-6">
          <div className="flex items-start gap-6">
            <CompletionDonut completion={dossier.completion.overall} />

            <div className="flex-1">
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold">{dossier.code}</h2>
                <Badge className={statusStyles[dossier.status]}>
                  {dossier.status.replace('-', ' ')}
                </Badge>
              </div>
              <p className="mt-1 text-zinc-600">{dossier.product.name}</p>
              <div className="mt-2 flex items-center gap-4 text-sm text-zinc-500">
                <span className="flex items-center gap-1">
                  <Building className="h-4 w-4" />
                  {dossier.product.brand.name}
                </span>
                <span className="flex items-center gap-1">
                  <Calendar className="h-4 w-4" />
                  v{dossier.version}
                </span>
              </div>

              {/* Section Progress */}
              <div className="mt-4 space-y-2">
                {dossier.completion.bySection.map((section) => (
                  <div key={section.section} className="flex items-center gap-3">
                    <span className="w-40 text-sm text-zinc-600 truncate">{section.section}</span>
                    <Progress value={section.completion} className="h-2 flex-1" />
                    <span className="w-12 text-right text-xs text-zinc-500">{section.completion}%</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="flex flex-col gap-3">
              <AutoCompileWidget dossier={dossier} />
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Gap Analysis */}
      {(dossier.completion.missingDocuments.length > 0 || dossier.completion.expiredDocuments.length > 0) && (
        <GapAnalysis dossier={dossier} />
      )}

      {/* Sections */}
      <div className="space-y-3">
        <h3 className="text-lg font-semibold">Dossier Sections</h3>
        {dossier.sections.map(section => (
          <SectionCard
            key={section.id}
            section={section}
            isExpanded={expandedSections.has(section.id)}
            onToggle={() => toggleSection(section.id)}
          />
        ))}
      </div>
    </div>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function DossierPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [selectedDossier, setSelectedDossier] = useState(mockDossiers[0])

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Product Information File (PIF)</h1>
            <p className="text-zinc-500">Regulatory dossier management and compilation</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Dossier
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <FileStack className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockDossiers.length}</p>
                <p className="text-sm text-zinc-500">Total Dossiers</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <FileCheck className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockDossiers.filter(d => d.status === 'approved').length}
                </p>
                <p className="text-sm text-zinc-500">Approved</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <FileWarning className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockDossiers.reduce((acc, d) => acc + d.completion.missingDocuments.length, 0)}
                </p>
                <p className="text-sm text-zinc-500">Missing Docs</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-red-100">
                <FileClock className="h-6 w-6 text-red-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockDossiers.reduce((acc, d) => acc + d.completion.expiredDocuments.length, 0)}
                </p>
                <p className="text-sm text-zinc-500">Expired</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Dossier Detail */}
        <DossierCard dossier={selectedDossier} />
      </div>
    </div>
  )
}
