"use client"

import { useState } from "react"
import {
  FileCheck,
  Sparkles,
  Brain,
  CheckCircle2,
  AlertTriangle,
  Clock,
  Search,
  Filter,
  Plus,
  Download,
  Upload,
  Edit3,
  Copy,
  MoreHorizontal,
  ChevronRight,
  ChevronDown,
  Target,
  Activity,
  Shield,
  Award,
  FileText,
  RefreshCw
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockSpecifications, mockFormulas } from "../../../lib/mock-data"
import type { Specification, SpecParameter, ComplianceStandard } from "../../../types"

// ============================================================================
// DYNAMIC SPEC GENERATOR
// ============================================================================

import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/shared/ui/dialog"
import { Progress } from "@/shared/ui/progress"

// ============================================================================
// MOCK GENERATED SPEC
// ============================================================================

const mockGeneratedSpec = {
  code: "SPEC-ECN-2025-001",
  name: "Hydrating Day Cream - AI Optimized",
  version: "1.0",
  status: "draft",
  complianceStandards: [
    { id: "cs1", name: "Clean at Sephora", status: "compliant", details: " optimized for 2025 guidelines" },
    { id: "cs2", name: "EU Cosmetics Regulation", status: "compliant" },
    { id: "cs3", name: "Credo Clean Standard", status: "compliant" },
  ],
  parameters: [
    { id: "p1", category: "Physical", parameter: "Appearance", method: "Visual", target: "White viscous cream" },
    { id: "p2", category: "Physical", parameter: "pH", method: "pH Meter", min: 5.5, max: 6.0, target: 5.8 },
    { id: "p3", category: "Physical", parameter: "Viscosity", method: "Brookfield", min: 45000, max: 55000, target: 50000 },
    { id: "p4", category: "Microbiological", parameter: "Total Count", method: "ISO 21149", max: 100 },
  ]
}

// ============================================================================
// SPECIFICATION GENERATOR MODAL
// ============================================================================

function SpecificationGeneratorModal({
  isOpen,
  onOpenChange
}: {
  isOpen: boolean
  onOpenChange: (open: boolean) => void
}) {
  const [step, setStep] = useState(0)
  const [progress, setProgress] = useState(0)

  // Reset state when opening
  if (isOpen && step === 0 && progress === 0) {
    setStep(1)
    setProgress(0)

    // Animation sequence
    const runSimulation = async () => {
      // Step 1: Scanning (0-30%)
      for (let i = 0; i <= 30; i += 2) {
        setProgress(i)
        await new Promise(r => setTimeout(r, 50))
      }
      setStep(2)

      // Step 2: Analyzing (30-70%)
      for (let i = 30; i <= 70; i += 2) {
        setProgress(i)
        await new Promise(r => setTimeout(r, 50))
      }
      setStep(3)

      // Step 3: Drafting (70-100%)
      for (let i = 70; i <= 100; i += 2) {
        setProgress(i)
        await new Promise(r => setTimeout(r, 50))
      }
      setStep(4)
    }

    runSimulation()
  }

  const handleClose = () => {
    onOpenChange(false)
    setTimeout(() => {
      setStep(0)
      setProgress(0)
    }, 300)
  }

  return (
    <Dialog open={isOpen} onOpenChange={handleClose}>
      <DialogContent className="max-w-3xl sm:max-w-4xl">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-purple-600" />
            AI Specification Generator
          </DialogTitle>
          <DialogDescription>
            Generating comprehensive quality specifications based on formula DNA and regulatory requirements.
          </DialogDescription>
        </DialogHeader>

        <div className="py-6">
          {step < 4 ? (
            <div className="space-y-8 py-12">
              <div className="flex flex-col items-center justify-center gap-4 text-center">
                <div className="relative h-24 w-24">
                  <div className="absolute inset-0 animate-ping rounded-full bg-purple-100 opacity-75"></div>
                  <div className="relative flex h-full w-full items-center justify-center rounded-full bg-purple-50">
                    {step === 1 && <Search className="h-10 w-10 animate-pulse text-purple-600" />}
                    {step === 2 && <Brain className="h-10 w-10 animate-pulse text-purple-600" />}
                    {step === 3 && <FileText className="h-10 w-10 animate-pulse text-purple-600" />}
                  </div>
                </div>
                <div className="space-y-1">
                  <h3 className="text-lg font-medium text-zinc-900">
                    {step === 1 && "Scanning Formula Structure..."}
                    {step === 2 && "Analyzing Regulatory Constraints..."}
                    {step === 3 && "Drafting Specification Document..."}
                  </h3>
                  <p className="text-sm text-zinc-500">
                    {step === 1 && "Identifying key physicochemical properties"}
                    {step === 2 && "Checking EU, FDA, and China compliance requirements"}
                    {step === 3 && "Optimizing acceptance criteria and tolerances"}
                  </p>
                </div>
              </div>
              <div className="space-y-2 px-12">
                <Progress value={progress} className="h-2" />
                <div className="flex justify-between text-xs text-zinc-400">
                  <span>0%</span>
                  <span>{progress}%</span>
                  <span>100%</span>
                </div>
              </div>
            </div>
          ) : (
            <div className="animate-in fade-in slide-in-from-bottom-4 duration-500">
              <div className="mb-6 flex items-center gap-2 rounded-lg bg-green-50 p-4 text-green-700">
                <CheckCircle2 className="h-5 w-5" />
                <span className="font-medium">Specification Generated Successfully</span>
              </div>

              <div className="rounded-xl border border-zinc-200 bg-white shadow-sm overflow-hidden">
                {/* Document Header */}
                <div className="border-b border-zinc-100 bg-zinc-50/50 p-6">
                  <div className="flex items-start justify-between">
                    <div>
                      <Badge className="mb-2 bg-purple-100 text-purple-700 hover:bg-purple-100">
                        <Sparkles className="mr-1 h-3 w-3" /> AI Optimized
                      </Badge>
                      <h2 className="text-xl font-bold text-zinc-900">{mockGeneratedSpec.name}</h2>
                      <p className="text-sm text-zinc-500">{mockGeneratedSpec.code} · v{mockGeneratedSpec.version}</p>
                    </div>
                    <Badge variant="outline" className="bg-white">Draft</Badge>
                  </div>
                </div>

                {/* Document Content */}
                <div className="p-6 space-y-6">
                  {/* Compliance Section */}
                  <div>
                    <h4 className="mb-3 text-sm font-medium text-zinc-900 uppercase tracking-wider">Compliance Analysis</h4>
                    <div className="flex flex-wrap gap-2">
                      {mockGeneratedSpec.complianceStandards.map(std => (
                        <div key={std.id} className="flex items-center gap-1.5 rounded-full border border-green-200 bg-green-50 px-3 py-1 text-green-700">
                          <CheckCircle2 className="h-3.5 w-3.5" />
                          <span className="text-xs font-medium">{std.name}</span>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Parameters Section */}
                  <div>
                    <h4 className="mb-3 text-sm font-medium text-zinc-900 uppercase tracking-wider">Key Parameters</h4>
                    <div className="rounded-lg border border-zinc-200">
                      <table className="w-full text-sm">
                        <thead className="bg-zinc-50 text-xs font-medium text-zinc-500">
                          <tr>
                            <th className="px-4 py-2 text-left">Parameter</th>
                            <th className="px-4 py-2 text-center">Target</th>
                            <th className="px-4 py-2 text-center">Range</th>
                            <th className="px-4 py-2 text-left">Method</th>
                          </tr>
                        </thead>
                        <tbody className="divide-y divide-zinc-100">
                          {mockGeneratedSpec.parameters.map(p => (
                            <tr key={p.id}>
                              <td className="px-4 py-2 font-medium">{p.parameter}</td>
                              <td className="px-4 py-2 text-center">{p.target || '-'}</td>
                              <td className="px-4 py-2 text-center text-zinc-500">
                                {p.min && p.max ? `${p.min} - ${p.max}` : (p.max ? `< ${p.max}` : '-')}
                              </td>
                              <td className="px-4 py-2 text-zinc-500">{p.method}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          )}
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={handleClose}>Cancel</Button>
          <Button disabled={step < 4} className="gap-2 bg-purple-600 hover:bg-purple-700">
            <CheckCircle2 className="h-4 w-4" />
            Approve & Save Specification
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}

function DynamicSpecGenerator() {
  const [isModalOpen, setIsModalOpen] = useState(false)

  return (
    <>
      <Card className="border-zinc-200 bg-zinc-100">
        <CardHeader className="pb-2">
          <div className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-purple-100">
              <Brain className="h-4 w-4 text-purple-600" />
            </div>
            <div>
              <CardTitle className="text-base">Dynamic Spec Generator</CardTitle>
              <CardDescription>Auto-generate specs based on similar products</CardDescription>
            </div>
          </div>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="rounded-lg bg-white/50 p-3 space-y-2">
            <p className="text-sm font-medium text-purple-800">Similar Products Found:</p>
            <div className="space-y-1 text-xs text-zinc-600">
              <p>• Competitor A Day Cream (95% match)</p>
              <p>• Competitor B Hydrating Moisturizer (88% match)</p>
              <p>• In-house SKU: ECN-2023-005 (85% match)</p>
            </div>
          </div>

          <Button
            className="w-full gap-2"
            onClick={() => setIsModalOpen(true)}
          >
            <Sparkles className="h-4 w-4" />
            Generate Specifications
          </Button>
        </CardContent>
      </Card>

      <SpecificationGeneratorModal
        isOpen={isModalOpen}
        onOpenChange={setIsModalOpen}
      />
    </>
  )
}

// ============================================================================
// COMPLIANCE BADGES
// ============================================================================

function ComplianceBadges({ standards }: { standards: ComplianceStandard[] }) {
  const standardStyles = {
    compliant: { icon: CheckCircle2, bg: 'bg-green-100 border-green-200', text: 'text-green-700' },
    warning: { icon: AlertTriangle, bg: 'bg-amber-100 border-amber-200', text: 'text-amber-700' },
    'non-compliant': { icon: Shield, bg: 'bg-red-100 border-red-200', text: 'text-red-700' },
    pending: { icon: Clock, bg: 'bg-zinc-100 border-zinc-200', text: 'text-zinc-700' },
  }

  return (
    <div className="flex flex-wrap gap-2">
      {standards.map(standard => {
        const config = standardStyles[standard.status]
        const Icon = config.icon

        return (
          <TooltipProvider key={standard.id}>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className={cn(
                  "flex items-center gap-1.5 rounded-full border px-3 py-1 cursor-pointer",
                  config.bg
                )}>
                  <Icon className={cn("h-3.5 w-3.5", config.text)} />
                  <span className={cn("text-xs font-medium", config.text)}>
                    {standard.name}
                  </span>
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <div className="space-y-1">
                  <p className="font-medium">{standard.name}</p>
                  <p className="text-xs capitalize">{standard.status}</p>
                  {standard.details && (
                    <p className="text-xs text-zinc-500">{standard.details}</p>
                  )}
                </div>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>
        )
      })}
    </div>
  )
}

// ============================================================================
// CUSTOMER FORMAT EXPORT
// ============================================================================

function CustomerFormatExport() {
  const formats = [
    { name: "L'Oréal", icon: "🇫🇷", popular: true },
    { name: "Estée Lauder", icon: "🇺🇸", popular: true },
    { name: "Sephora", icon: "🛍️", popular: true },
    { name: "Ulta Beauty", icon: "💄", popular: false },
    { name: "Credo Beauty", icon: "🌿", popular: false },
  ]

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Download className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">Customer Format Export</CardTitle>
        </div>
        <CardDescription>One-click export to client templates</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {formats.map(format => (
          <Button
            key={format.name}
            variant="outline"
            className="w-full justify-start gap-2"
          >
            <span className="text-lg">{format.icon}</span>
            <span className="flex-1 text-left">{format.name}</span>
            {format.popular && (
              <Badge variant="secondary" className="text-xs">Popular</Badge>
            )}
          </Button>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// PARAMETERS TABLE
// ============================================================================

function ParametersTable({ parameters }: { parameters: SpecParameter[] }) {
  const categories = [...new Set(parameters.map(p => p.category))]

  return (
    <div className="space-y-4">
      {categories.map(category => (
        <div key={category}>
          <h4 className="mb-2 text-sm font-medium text-zinc-700">{category}</h4>
          <div className="rounded-lg border border-zinc-200 overflow-hidden">
            <table className="w-full">
              <thead>
                <tr className="bg-zinc-50">
                  <th className="px-4 py-2 text-left text-xs font-medium text-zinc-500">Parameter</th>
                  <th className="px-4 py-2 text-center text-xs font-medium text-zinc-500">Target</th>
                  <th className="px-4 py-2 text-center text-xs font-medium text-zinc-500">Min</th>
                  <th className="px-4 py-2 text-center text-xs font-medium text-zinc-500">Max</th>
                  <th className="px-4 py-2 text-left text-xs font-medium text-zinc-500">Method</th>
                </tr>
              </thead>
              <tbody className="bg-white divide-y divide-zinc-100">
                {parameters.filter(p => p.category === category).map(param => (
                  <tr key={param.id} className="hover:bg-zinc-50">
                    <td className="px-4 py-2">
                      <span className="text-sm font-medium">{param.parameter}</span>
                      {param.unit && (
                        <span className="ml-1 text-xs text-zinc-400">({param.unit})</span>
                      )}
                    </td>
                    <td className="px-4 py-2 text-center">
                      <span className="font-mono text-sm">
                        {param.target !== undefined ? param.target : '-'}
                      </span>
                    </td>
                    <td className="px-4 py-2 text-center">
                      <span className="font-mono text-sm text-zinc-500">
                        {param.min !== undefined ? param.min : '-'}
                      </span>
                    </td>
                    <td className="px-4 py-2 text-center">
                      <span className="font-mono text-sm text-zinc-500">
                        {param.max !== undefined ? param.max : '-'}
                      </span>
                    </td>
                    <td className="px-4 py-2">
                      <span className="text-xs text-zinc-500">{param.method || '-'}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      ))}
    </div>
  )
}

// ============================================================================
// SPECIFICATION CARD
// ============================================================================

function SpecificationCard({ spec, isExpanded, onToggle }: {
  spec: Specification
  isExpanded: boolean
  onToggle: () => void
}) {
  const statusStyles = {
    draft: 'bg-zinc-100 text-zinc-700',
    approved: 'bg-green-100 text-green-700',
    obsolete: 'bg-red-100 text-red-700',
  }

  return (
    <Card className={cn(isExpanded && "ring-2 ring-violet-200")}>
      <div
        className="flex cursor-pointer items-center justify-between p-4 hover:bg-zinc-50"
        onClick={onToggle}
      >
        <div className="flex items-center gap-4">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
            <FileCheck className="h-6 w-6 text-violet-600" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <span className="font-mono text-sm text-zinc-500">{spec.code}</span>
              <Badge className={statusStyles[spec.status]}>
                {spec.status}
              </Badge>
              {spec.aiGenerated && (
                <Badge className="bg-purple-100 text-purple-700 gap-1">
                  <Sparkles className="h-3 w-3" />
                  AI Generated
                </Badge>
              )}
            </div>
            <p className="font-medium">{spec.name}</p>
            <p className="text-xs text-zinc-500">
              v{spec.version} · {spec.formula.name}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-4">
          <div className="text-right">
            <p className="text-sm text-zinc-600">{spec.parameters.length} parameters</p>
            <p className="text-xs text-zinc-400">
              {spec.complianceStandards.length} compliance standards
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
        <div className="border-t border-zinc-100 p-4 space-y-6">
          {/* Compliance Standards */}
          <div>
            <h4 className="mb-3 flex items-center gap-2 text-sm font-medium text-zinc-700">
              <Award className="h-4 w-4" />
              Compliance Standards
            </h4>
            <ComplianceBadges standards={spec.complianceStandards} />
          </div>

          {/* Parameters Table */}
          <div>
            <h4 className="mb-3 flex items-center gap-2 text-sm font-medium text-zinc-700">
              <Target className="h-4 w-4" />
              Specification Parameters
            </h4>
            <ParametersTable parameters={spec.parameters} />
          </div>

          {/* Actions */}
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2">
              <Edit3 className="h-4 w-4" />
              Edit
            </Button>
            <Button variant="outline" className="gap-2">
              <Copy className="h-4 w-4" />
              Duplicate
            </Button>
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Export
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

export default function SpecificationsPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('all')
  const [expandedSpecs, setExpandedSpecs] = useState<Set<string>>(new Set(['sp1']))

  const toggleExpanded = (id: string) => {
    setExpandedSpecs(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const filteredSpecs = mockSpecifications.filter(spec => {
    const matchesSearch = spec.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
      spec.code.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesTab = activeTab === 'all' || spec.status === activeTab
    return matchesSearch && matchesTab
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Specifications</h1>
            <p className="text-zinc-500">Define product quality standards and compliance requirements</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Specification
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <FileCheck className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockSpecifications.length}</p>
                <p className="text-sm text-zinc-500">Total Specs</p>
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
                  {mockSpecifications.filter(s => s.status === 'approved').length}
                </p>
                <p className="text-sm text-zinc-500">Approved</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <Award className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockSpecifications.reduce((acc, s) =>
                    acc + s.complianceStandards.filter(c => c.status === 'compliant').length, 0
                  )}
                </p>
                <p className="text-sm text-zinc-500">Compliant Standards</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-purple-100">
                <Sparkles className="h-6 w-6 text-purple-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockSpecifications.filter(s => s.aiGenerated).length}
                </p>
                <p className="text-sm text-zinc-500">AI Generated</p>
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
                  <TabsTrigger value="approved">Approved</TabsTrigger>
                  <TabsTrigger value="draft">Draft</TabsTrigger>
                </TabsList>
              </Tabs>

              <div className="flex items-center gap-2">
                <div className="relative">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
                  <Input
                    placeholder="Search specifications..."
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

            {/* Specs List */}
            <div className="space-y-4">
              {filteredSpecs.map(spec => (
                <SpecificationCard
                  key={spec.id}
                  spec={spec}
                  isExpanded={expandedSpecs.has(spec.id)}
                  onToggle={() => toggleExpanded(spec.id)}
                />
              ))}
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            <DynamicSpecGenerator />
            <CustomerFormatExport />
          </div>
        </div>
      </div>
    </div>
  )
}
