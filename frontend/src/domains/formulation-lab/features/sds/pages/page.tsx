"use client"

import { useState } from "react"
import {
  FileWarning,
  Upload,
  Search,
  Filter,
  Plus,
  Brain,
  Sparkles,
  CheckCircle2,
  AlertTriangle,
  Clock,
  Eye,
  Download,
  RefreshCw,
  ChevronRight,
  ChevronDown,
  Shield,
  Thermometer,
  Droplets,
  Skull,
  Flame,
  AlertCircle
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Progress } from "@/shared/ui/progress"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockSDS, mockRawMaterials } from "../../../lib/mock-data"
import type { SDS, Hazard } from "../../../types"

// ============================================================================
// SMART PARSER STATUS
// ============================================================================

function SmartParserStatus({ sds }: { sds: SDS }) {
  const statusStyles = {
    pending: { icon: Clock, color: 'bg-zinc-100 text-zinc-600', label: 'Pending' },
    completed: { icon: CheckCircle2, color: 'bg-green-100 text-green-600', label: 'Parsed' },
    failed: { icon: AlertTriangle, color: 'bg-red-100 text-red-600', label: 'Failed' },
  }

  const config = statusStyles[sds.parsingStatus]
  const Icon = config.icon

  return (
    <TooltipProvider>
      <Tooltip>
        <TooltipTrigger asChild>
          <div className={cn(
            "flex items-center gap-1.5 rounded-full px-2.5 py-1",
            config.color
          )}>
            <Icon className="h-3.5 w-3.5" />
            <span className="text-xs font-medium">{config.label}</span>
            {sds.parsingStatus === 'completed' && (
              <span className="text-xs opacity-75">
                ({Math.round(sds.parsingConfidence * 100)}%)
              </span>
            )}
          </div>
        </TooltipTrigger>
        <TooltipContent>
          <p>AI Parsing Confidence: {Math.round(sds.parsingConfidence * 100)}%</p>
        </TooltipContent>
      </Tooltip>
    </TooltipProvider>
  )
}

// ============================================================================
// HAZARD PICTOGRAMS
// ============================================================================

function HazardPictograms({ hazards }: { hazards: Hazard[] }) {
  const pictogramMap: Record<string, { icon: typeof Flame; color: string; label: string }> = {
    GHS02: { icon: Flame, color: 'text-red-500', label: 'Flammable' },
    GHS05: { icon: Droplets, color: 'text-amber-500', label: 'Corrosive' },
    GHS06: { icon: Skull, color: 'text-red-600', label: 'Toxic' },
    GHS07: { icon: AlertCircle, color: 'text-amber-600', label: 'Warning' },
    GHS08: { icon: Shield, color: 'text-violet-600', label: 'Health Hazard' },
  }

  const uniquePictograms = [...new Set(hazards.map(h => h.pictogram).filter(Boolean))]

  if (uniquePictograms.length === 0) return null

  return (
    <div className="flex gap-2">
      {uniquePictograms.map(pic => {
        const config = pictogramMap[pic!] || { icon: AlertCircle, color: 'text-zinc-500', label: 'Unknown' }
        const Icon = config.icon
        return (
          <TooltipProvider key={pic}>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-zinc-200 bg-white">
                  <Icon className={cn("h-5 w-5", config.color)} />
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <p>{config.label}</p>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>
        )
      })}
    </div>
  )
}

// ============================================================================
// HAZARD MATRIX
// ============================================================================

function HazardMatrix() {
  // Mock formula hazard profile
  const categories = [
    { name: 'Flammability', level: 1, max: 4, color: 'bg-amber-500' },
    { name: 'Toxicity', level: 2, max: 4, color: 'bg-red-500' },
    { name: 'Irritation', level: 2, max: 4, color: 'bg-orange-500' },
    { name: 'Sensitization', level: 1, max: 4, color: 'bg-purple-500' },
    { name: 'Environmental', level: 0, max: 4, color: 'bg-green-500' },
  ]

  return (
    <Card className="border-amber-200 bg-gradient-to-br from-amber-50/50 to-orange-50/50">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Shield className="h-5 w-5 text-amber-600" />
          <CardTitle className="text-base">Hazard Matrix</CardTitle>
        </div>
        <CardDescription>Combined hazard profile from all ingredients</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        {categories.map(cat => (
          <div key={cat.name} className="space-y-1">
            <div className="flex justify-between text-xs">
              <span className="text-zinc-600">{cat.name}</span>
              <span className="font-medium">Level {cat.level}</span>
            </div>
            <div className="flex gap-1">
              {Array.from({ length: cat.max }).map((_, i) => (
                <div
                  key={i}
                  className={cn(
                    "h-2 flex-1 rounded-full",
                    i < cat.level ? cat.color : 'bg-zinc-200'
                  )}
                />
              ))}
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// UPLOAD WIDGET
// ============================================================================

function UploadWidget() {
  const [isDragging, setIsDragging] = useState(false)
  const [isUploading, setIsUploading] = useState(false)

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Brain className="h-5 w-5 text-purple-600" />
          <CardTitle className="text-base">Smart Parser</CardTitle>
        </div>
        <CardDescription>AI extracts data from uploaded SDS PDFs</CardDescription>
      </CardHeader>
      <CardContent>
        <div
          className={cn(
            "flex flex-col items-center justify-center rounded-lg border-2 border-dashed p-6 transition-colors",
            isDragging ? "border-purple-400 bg-purple-50" : "border-zinc-200 hover:border-zinc-300"
          )}
          onDragOver={(e) => { e.preventDefault(); setIsDragging(true) }}
          onDragLeave={() => setIsDragging(false)}
          onDrop={(e) => { e.preventDefault(); setIsDragging(false) }}
        >
          <Upload className={cn(
            "mb-2 h-8 w-8",
            isDragging ? "text-purple-500" : "text-zinc-400"
          )} />
          <p className="text-sm font-medium text-zinc-700">
            Drop SDS files here
          </p>
          <p className="text-xs text-zinc-500">or click to browse</p>
          <Button className="mt-3 gap-2" disabled={isUploading}>
            {isUploading ? (
              <>
                <RefreshCw className="h-4 w-4 animate-spin" />
                Processing...
              </>
            ) : (
              <>
                <Sparkles className="h-4 w-4" />
                Upload & Parse
              </>
            )}
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// SDS CARD
// ============================================================================

function SDSCard({ sds, isExpanded, onToggle }: {
  sds: SDS
  isExpanded: boolean
  onToggle: () => void
}) {
  const data = sds.extractedData

  return (
    <Card className={cn(isExpanded && "ring-2 ring-violet-200")}>
      <div
        className="flex cursor-pointer items-center justify-between p-4 hover:bg-zinc-50"
        onClick={onToggle}
      >
        <div className="flex items-center gap-4">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
            <FileWarning className="h-6 w-6 text-amber-600" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-medium">{data.productName}</span>
              <SmartParserStatus sds={sds} />
            </div>
            <p className="text-sm text-zinc-500">
              {sds.supplier.name} · v{sds.version} · {sds.language.toUpperCase()}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-4">
          <HazardPictograms hazards={data.hazards} />
          {isExpanded ? (
            <ChevronDown className="h-5 w-5 text-zinc-400" />
          ) : (
            <ChevronRight className="h-5 w-5 text-zinc-400" />
          )}
        </div>
      </div>

      {isExpanded && (
        <div className="border-t border-zinc-100 p-4 space-y-4">
          {/* Quick Data */}
          <div className="grid gap-4 sm:grid-cols-4">
            <div className="rounded-lg bg-zinc-50 p-3">
              <p className="text-xs text-zinc-500">CAS Number</p>
              <p className="font-mono text-sm font-medium">{data.casNumber || '-'}</p>
            </div>
            <div className="rounded-lg bg-zinc-50 p-3">
              <div className="flex items-center gap-1">
                <Flame className="h-3.5 w-3.5 text-amber-500" />
                <p className="text-xs text-zinc-500">Flash Point</p>
              </div>
              <p className="font-mono text-sm font-medium">
                {data.flashPoint ? `${data.flashPoint}°C` : '-'}
              </p>
            </div>
            <div className="rounded-lg bg-zinc-50 p-3">
              <div className="flex items-center gap-1">
                <Thermometer className="h-3.5 w-3.5 text-red-500" />
                <p className="text-xs text-zinc-500">Boiling Point</p>
              </div>
              <p className="font-mono text-sm font-medium">
                {data.boilingPoint ? `${data.boilingPoint}°C` : '-'}
              </p>
            </div>
            <div className="rounded-lg bg-zinc-50 p-3">
              <div className="flex items-center gap-1">
                <Droplets className="h-3.5 w-3.5 text-violet-500" />
                <p className="text-xs text-zinc-500">Density</p>
              </div>
              <p className="font-mono text-sm font-medium">
                {data.density ? `${data.density}` : '-'}
              </p>
            </div>
          </div>

          {/* Hazards */}
          {data.hazards.length > 0 && (
            <div>
              <h4 className="mb-2 text-sm font-medium text-zinc-700">Hazard Statements</h4>
              <div className="space-y-1">
                {data.hazards.map((hazard, i) => (
                  <div key={i} className="flex items-start gap-2 rounded-lg bg-red-50 p-2">
                    <Badge variant="outline" className="bg-white font-mono text-xs">
                      {hazard.code}
                    </Badge>
                    <span className="text-sm text-red-800">{hazard.statement}</span>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* PPE */}
          {data.ppeRequired && data.ppeRequired.length > 0 && (
            <div>
              <h4 className="mb-2 text-sm font-medium text-zinc-700">Required PPE</h4>
              <div className="flex flex-wrap gap-2">
                {data.ppeRequired.map((ppe, i) => (
                  <Badge key={i} variant="outline" className="bg-violet-50 text-violet-700">
                    {ppe}
                  </Badge>
                ))}
              </div>
            </div>
          )}

          {/* Actions */}
          <div className="flex gap-2 pt-2">
            <Button variant="outline" className="gap-2">
              <Eye className="h-4 w-4" />
              View PDF
            </Button>
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Download
            </Button>
            <Button variant="outline" className="gap-2">
              <RefreshCw className="h-4 w-4" />
              Re-Parse
            </Button>
          </div>
        </div>
      )}
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function SDSPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('all')
  const [expandedSDS, setExpandedSDS] = useState<Set<string>>(new Set(['sds1']))

  const toggleExpanded = (id: string) => {
    setExpandedSDS(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const filteredSDS = mockSDS.filter(sds => {
    const matchesSearch = sds.extractedData.productName.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         sds.extractedData.casNumber?.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesTab = activeTab === 'all' || sds.parsingStatus === activeTab
    return matchesSearch && matchesTab
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Safety Data Sheets</h1>
            <p className="text-zinc-500">AI-powered SDS management and hazard analysis</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            Upload SDS
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <FileWarning className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockSDS.length}</p>
                <p className="text-sm text-zinc-500">Total SDS</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <CheckCircle2 className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockSDS.filter(s => s.parsingStatus === 'completed').length}
                </p>
                <p className="text-sm text-zinc-500">Parsed</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <AlertTriangle className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockSDS.reduce((acc, s) => acc + s.extractedData.hazards.length, 0)}
                </p>
                <p className="text-sm text-zinc-500">Hazards Identified</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-purple-100">
                <Brain className="h-6 w-6 text-purple-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {Math.round(mockSDS.reduce((acc, s) => acc + s.parsingConfidence, 0) / mockSDS.length * 100)}%
                </p>
                <p className="text-sm text-zinc-500">Avg Confidence</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="lg:col-span-2 space-y-4">
            {/* Filters */}
            <div className="flex items-center justify-between gap-4">
              <Tabs value={activeTab} onValueChange={setActiveTab} className="w-auto">
                <TabsList>
                  <TabsTrigger value="all">All</TabsTrigger>
                  <TabsTrigger value="completed">Parsed</TabsTrigger>
                  <TabsTrigger value="pending">Pending</TabsTrigger>
                  <TabsTrigger value="failed">Failed</TabsTrigger>
                </TabsList>
              </Tabs>

              <div className="flex items-center gap-2">
                <div className="relative">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
                  <Input
                    placeholder="Search SDS..."
                    className="w-64 pl-9"
                    value={searchTerm}
                    onChange={(e) => setSearchTerm(e.target.value)}
                  />
                </div>
                <Button variant="outline" size="icon">
                  <Filter className="h-4 w-4" />
                </Button>
              </div>
            </div>

            {/* SDS List */}
            <div className="space-y-4">
              {filteredSDS.map(sds => (
                <SDSCard
                  key={sds.id}
                  sds={sds}
                  isExpanded={expandedSDS.has(sds.id)}
                  onToggle={() => toggleExpanded(sds.id)}
                />
              ))}
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            <UploadWidget />
            <HazardMatrix />
          </div>
        </div>
      </div>
    </div>
  )
}
