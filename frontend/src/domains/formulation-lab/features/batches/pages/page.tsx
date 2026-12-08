"use client"

import { useState } from "react"
import {
  Package,
  QrCode,
  GitBranch,
  Factory,
  Beaker,
  FlaskConical,
  CheckCircle2,
  Clock,
  AlertTriangle,
  Search,
  Filter,
  Plus,
  ChevronRight,
  ChevronDown,
  ArrowUpRight,
  Sparkles,
  Brain,
  TrendingUp,
  Scale,
  Calendar,
  Building,
  FileText,
  Download,
  MoreHorizontal
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Progress } from "@/shared/ui/progress"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockBatches, mockFormulas, mockRawMaterials } from "../../../lib/mock-data"
import type { Batch, RawMaterialLot } from "../../../types"

// ============================================================================
// TRACEABILITY TREE
// ============================================================================

function TraceabilityTree({ batch }: { batch: Batch }) {
  const [isExpanded, setIsExpanded] = useState(true)

  return (
    <div className="space-y-2">
      {/* Batch Node */}
      <div
        className="flex cursor-pointer items-center gap-2 rounded-lg border border-violet-200 bg-violet-50 p-3"
        onClick={() => setIsExpanded(!isExpanded)}
      >
        <Package className="h-5 w-5 text-violet-600" />
        <div className="flex-1">
          <p className="font-medium text-violet-900">{batch.code}</p>
          <p className="text-xs text-violet-600">Lot: {batch.lotNumber}</p>
        </div>
        <Badge className={cn(
          batch.type === 'lab' ? 'bg-zinc-100 text-zinc-700' :
          batch.type === 'pilot' ? 'bg-amber-100 text-amber-700' :
          'bg-green-100 text-green-700'
        )}>
          {batch.type}
        </Badge>
        {isExpanded ? (
          <ChevronDown className="h-4 w-4 text-violet-400" />
        ) : (
          <ChevronRight className="h-4 w-4 text-violet-400" />
        )}
      </div>

      {/* Raw Material Lots */}
      {isExpanded && batch.rawMaterialLots.length > 0 && (
        <div className="ml-6 border-l-2 border-zinc-200 pl-4 space-y-2">
          {batch.rawMaterialLots.map((lot) => (
            <div
              key={lot.id}
              className="flex items-center gap-2 rounded-lg border border-zinc-200 bg-white p-2 hover:border-zinc-300"
            >
              <div className="flex h-8 w-8 items-center justify-center rounded bg-zinc-100">
                <Beaker className="h-4 w-4 text-zinc-600" />
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium truncate">{lot.rawMaterial.inciName}</p>
                <p className="text-xs text-zinc-500">Lot: {lot.lotNumber}</p>
              </div>
              <div className="text-right text-xs">
                <p className="text-zinc-600">{lot.quantity}g</p>
                <p className="text-zinc-400">{lot.supplier.name}</p>
              </div>
              {lot.coaUrl && (
                <TooltipProvider>
                  <Tooltip>
                    <TooltipTrigger asChild>
                      <Button variant="ghost" size="icon" className="h-7 w-7">
                        <FileText className="h-3.5 w-3.5 text-violet-500" />
                      </Button>
                    </TooltipTrigger>
                    <TooltipContent>View CoA</TooltipContent>
                  </Tooltip>
                </TooltipProvider>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

// ============================================================================
// SCALE-UP SIMULATOR
// ============================================================================

function ScaleUpSimulator({ batch }: { batch: Batch }) {
  const [targetScale, setTargetScale] = useState(batch.quantity * 100)

  const scaleFactor = targetScale / batch.quantity
  const warnings = []

  if (scaleFactor > 50) {
    warnings.push({
      type: 'critical',
      message: 'Mixing time needs significant adjustment at this scale',
      detail: 'Consider staged addition of Phase B'
    })
  }
  if (scaleFactor > 20) {
    warnings.push({
      type: 'warning',
      message: 'Temperature control may be challenging',
      detail: 'Monitor exotherm during emulsification'
    })
  }
  if (scaleFactor > 10) {
    warnings.push({
      type: 'info',
      message: 'Homogenizer settings need recalculation',
      detail: `Suggested: ${Math.round(3000 + scaleFactor * 50)} RPM`
    })
  }

  return (
    <Card className="border-zinc-200 bg-zinc-100">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-purple-100">
            <Brain className="h-4 w-4 text-purple-600" />
          </div>
          <div>
            <CardTitle className="text-base">Scale-Up Simulator</CardTitle>
            <CardDescription>AI-powered scale-up analysis</CardDescription>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex items-center gap-4">
          <div className="flex-1">
            <label className="text-xs font-medium text-zinc-600">Current Scale</label>
            <p className="text-lg font-bold">{batch.quantity} {batch.unit}</p>
          </div>
          <TrendingUp className="h-5 w-5 text-purple-400" />
          <div className="flex-1">
            <label className="text-xs font-medium text-zinc-600">Target Scale</label>
            <Input
              type="number"
              value={targetScale}
              onChange={(e) => setTargetScale(Number(e.target.value))}
              className="mt-1"
            />
          </div>
        </div>

        <div className="rounded-lg bg-white p-3 space-y-1">
          <div className="flex justify-between text-sm">
            <span className="text-zinc-600">Scale Factor</span>
            <span className="font-bold text-purple-700">{scaleFactor.toFixed(1)}x</span>
          </div>
          <Progress value={Math.min(100, (scaleFactor / 100) * 100)} className="h-2" />
        </div>

        {warnings.length > 0 && (
          <div className="space-y-2">
            <p className="text-xs font-medium text-zinc-600">AI Warnings</p>
            {warnings.map((warning, i) => (
              <div key={i} className={cn(
                "rounded-lg p-2 flex items-start gap-2",
                warning.type === 'critical' ? 'bg-red-50' :
                warning.type === 'warning' ? 'bg-amber-50' : 'bg-violet-50'
              )}>
                <AlertTriangle className={cn(
                  "h-4 w-4 mt-0.5 flex-shrink-0",
                  warning.type === 'critical' ? 'text-red-500' :
                  warning.type === 'warning' ? 'text-amber-500' : 'text-violet-500'
                )} />
                <div>
                  <p className={cn(
                    "text-sm font-medium",
                    warning.type === 'critical' ? 'text-red-700' :
                    warning.type === 'warning' ? 'text-amber-700' : 'text-violet-700'
                  )}>{warning.message}</p>
                  <p className="text-xs text-zinc-500">{warning.detail}</p>
                </div>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// BATCH CARD
// ============================================================================

function BatchCard({ batch, isExpanded, onToggle }: {
  batch: Batch
  isExpanded: boolean
  onToggle: () => void
}) {
  const typeStyles = {
    lab: { icon: FlaskConical, color: 'bg-zinc-100 text-zinc-600' },
    pilot: { icon: Scale, color: 'bg-amber-100 text-amber-600' },
    production: { icon: Factory, color: 'bg-green-100 text-green-600' },
  }

  const config = typeStyles[batch.type]
  const Icon = config.icon

  const statusStyles = {
    planned: 'bg-zinc-100 text-zinc-700',
    'in-progress': 'bg-violet-100 text-violet-700',
    completed: 'bg-green-100 text-green-700',
    rejected: 'bg-red-100 text-red-700',
  }

  const qcStyles = {
    pending: 'text-zinc-400',
    passed: 'text-green-600',
    failed: 'text-red-600',
  }

  return (
    <Card className={cn(
      "transition-all",
      isExpanded && "ring-2 ring-violet-200"
    )}>
      <div
        className="flex cursor-pointer items-center justify-between p-4 hover:bg-zinc-50"
        onClick={onToggle}
      >
        <div className="flex items-center gap-4">
          <div className={cn("flex h-12 w-12 items-center justify-center rounded-xl", config.color)}>
            <Icon className="h-6 w-6" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-mono text-sm text-zinc-500">{batch.code}</span>
              <Badge variant="outline" className={statusStyles[batch.status]}>
                {batch.status}
              </Badge>
            </div>
            <p className="font-medium">{batch.formula.name}</p>
            <p className="text-xs text-zinc-500">
              {batch.quantity} {batch.unit} · {batch.site || 'Lab'}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-6">
          {/* Lot Number with QR */}
          <TooltipProvider>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className="flex items-center gap-2 rounded-lg bg-zinc-100 px-3 py-1.5">
                  <QrCode className="h-4 w-4 text-zinc-500" />
                  <span className="font-mono text-sm">{batch.lotNumber}</span>
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <p>Click to generate QR code</p>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>

          {/* QC Status */}
          <div className="flex items-center gap-2">
            <span className="text-xs text-zinc-500">QC:</span>
            <div className={cn("flex items-center gap-1", qcStyles[batch.qcStatus])}>
              {batch.qcStatus === 'passed' ? (
                <CheckCircle2 className="h-4 w-4" />
              ) : batch.qcStatus === 'failed' ? (
                <AlertTriangle className="h-4 w-4" />
              ) : (
                <Clock className="h-4 w-4" />
              )}
              <span className="text-sm font-medium capitalize">{batch.qcStatus}</span>
            </div>
          </div>

          {/* Dates */}
          <div className="text-right text-xs">
            <p className="text-zinc-600">
              Mfg: {new Date(batch.manufacturingDate).toLocaleDateString()}
            </p>
            <p className="text-zinc-400">
              Exp: {new Date(batch.expiryDate).toLocaleDateString()}
            </p>
          </div>

          {isExpanded ? (
            <ChevronDown className="h-5 w-5 text-zinc-400" />
          ) : (
            <ChevronRight className="h-5 w-5 text-zinc-400" />
          )}
        </div>
      </div>

      {isExpanded && (
        <div className="border-t border-zinc-100 p-4 space-y-4">
          <div className="grid gap-4 lg:grid-cols-2">
            <div>
              <h4 className="mb-3 flex items-center gap-2 text-sm font-medium text-zinc-700">
                <GitBranch className="h-4 w-4" />
                Traceability Tree
              </h4>
              <TraceabilityTree batch={batch} />
            </div>
            <ScaleUpSimulator batch={batch} />
          </div>
        </div>
      )}
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function BatchesPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('all')
  const [expandedBatches, setExpandedBatches] = useState<Set<string>>(new Set(['b1']))

  const toggleExpanded = (id: string) => {
    setExpandedBatches(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const filteredBatches = mockBatches.filter(batch => {
    const matchesSearch = batch.code.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         batch.lotNumber.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         batch.formula.name.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesTab = activeTab === 'all' ||
                      batch.type === activeTab ||
                      batch.status === activeTab
    return matchesSearch && matchesTab
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Batches</h1>
            <p className="text-zinc-500">Production batch management and traceability</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Batch
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-zinc-100">
                <FlaskConical className="h-6 w-6 text-zinc-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockBatches.filter(b => b.type === 'lab').length}
                </p>
                <p className="text-sm text-zinc-500">Lab Batches</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <Scale className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockBatches.filter(b => b.type === 'pilot').length}
                </p>
                <p className="text-sm text-zinc-500">Pilot Batches</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <Factory className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockBatches.filter(b => b.type === 'production').length}
                </p>
                <p className="text-sm text-zinc-500">Production</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <CheckCircle2 className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockBatches.filter(b => b.qcStatus === 'passed').length}
                </p>
                <p className="text-sm text-zinc-500">QC Passed</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Filters */}
        <div className="flex items-center justify-between gap-4">
          <Tabs value={activeTab} onValueChange={setActiveTab} className="w-auto">
            <TabsList>
              <TabsTrigger value="all">All</TabsTrigger>
              <TabsTrigger value="lab">Lab</TabsTrigger>
              <TabsTrigger value="pilot">Pilot</TabsTrigger>
              <TabsTrigger value="production">Production</TabsTrigger>
              <TabsTrigger value="in-progress">In Progress</TabsTrigger>
            </TabsList>
          </Tabs>

          <div className="flex items-center gap-2">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
              <Input
                placeholder="Search batches..."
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

        {/* Batches List */}
        <div className="space-y-4">
          {filteredBatches.map(batch => (
            <BatchCard
              key={batch.id}
              batch={batch}
              isExpanded={expandedBatches.has(batch.id)}
              onToggle={() => toggleExpanded(batch.id)}
            />
          ))}
        </div>

        {filteredBatches.length === 0 && (
          <div className="flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-zinc-200 py-12">
            <Package className="mb-4 h-12 w-12 text-zinc-300" />
            <h3 className="text-lg font-medium text-zinc-700">No batches found</h3>
            <p className="text-sm text-zinc-500">Try adjusting your search or filters</p>
          </div>
        )}
      </div>
    </div>
  )
}
