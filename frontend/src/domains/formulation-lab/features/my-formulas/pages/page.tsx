"use client"

import { useState } from "react"
import {
  Beaker,
  Star,
  StarOff,
  Clock,
  AlertTriangle,
  CheckCircle2,
  TrendingUp,
  Sparkles,
  Brain,
  Bell,
  Calendar,
  ChevronRight,
  Filter,
  Grid3X3,
  List,
  Search,
  Plus,
  MoreHorizontal,
  Droplets,
  Leaf,
  DollarSign,
  Activity,
  Eye,
  Edit3,
  Copy,
  Trash2,
  ArrowUpRight,
  FileText,
  TestTube2,
  Package
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"
import { Progress } from "@/shared/ui/progress"
import { DropdownMenu, DropdownMenuContent, DropdownMenuItem, DropdownMenuSeparator, DropdownMenuTrigger } from "@/shared/ui/dropdown-menu"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockFormulas, mockMorningBriefing } from "../../../lib/mock-data"
import type { Formula, FormulaDNA, MorningBriefing } from "../../../types"

// ============================================================================
// MORNING BRIEFING WIDGET
// ============================================================================

function MorningBriefingWidget({ briefing }: { briefing: MorningBriefing }) {
  const [isExpanded, setIsExpanded] = useState(true)

  return (
    <Card className="relative overflow-hidden border-zinc-200 bg-zinc-50 border-zinc-200">
      {/* Decorative elements */}
      <div className="absolute -right-8 -top-8 h-32 w-32 rounded-full bg-violet-500/5" />
      <div className="absolute -right-4 top-12 h-16 w-16 rounded-full bg-violet-500/5" />

      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-violet-500 to-violet-600 shadow-lg shadow-violet-500/20">
              <Brain className="h-5 w-5 text-white" />
            </div>
            <div>
              <CardTitle className="flex items-center gap-2 text-lg">
                Morning Briefing
                <Sparkles className="h-4 w-4 text-amber-500" />
              </CardTitle>
              <CardDescription>AI-powered daily summary</CardDescription>
            </div>
          </div>
          <Button
            variant="ghost"
            size="sm"
            onClick={() => setIsExpanded(!isExpanded)}
          >
            {isExpanded ? "Collapse" : "Expand"}
          </Button>
        </div>
      </CardHeader>

      {isExpanded && (
        <CardContent className="space-y-4">
          {/* Summary */}
          <div className="rounded-lg bg-white/60 p-4 backdrop-blur-sm">
            <p className="text-sm leading-relaxed text-zinc-700">
              {briefing.summary}
            </p>
          </div>

          {/* Quick Stats */}
          <div className="grid grid-cols-4 gap-3">
            <StatCard
              icon={<Beaker className="h-4 w-4" />}
              label="In Development"
              value={briefing.stats.formulasInDevelopment}
              color="blue"
            />
            <StatCard
              icon={<Package className="h-4 w-4" />}
              label="Active Projects"
              value={briefing.stats.activeProjects}
              color="green"
            />
            <StatCard
              icon={<TestTube2 className="h-4 w-4" />}
              label="Pending Tests"
              value={briefing.stats.pendingTests}
              color="purple"
            />
            <StatCard
              icon={<AlertTriangle className="h-4 w-4" />}
              label="Compliance Issues"
              value={briefing.stats.complianceIssues}
              color="amber"
            />
          </div>

          {/* Three columns: Approvals, Deadlines, Insights */}
          <div className="grid gap-4 md:grid-cols-3">
            {/* Pending Approvals */}
            <div className="rounded-lg border border-zinc-200 bg-white p-3">
              <div className="mb-2 flex items-center gap-2">
                <Bell className="h-4 w-4 text-orange-500" />
                <span className="text-sm font-medium">Pending Approvals</span>
                <Badge variant="secondary" className="ml-auto text-xs">
                  {briefing.pendingApprovals.length}
                </Badge>
              </div>
              <div className="space-y-2">
                {briefing.pendingApprovals.slice(0, 3).map((approval) => (
                  <div key={approval.id} className="flex items-center gap-2 text-xs">
                    <div className={cn(
                      "h-1.5 w-1.5 rounded-full",
                      approval.urgency === 'high' ? "bg-red-500" :
                      approval.urgency === 'medium' ? "bg-amber-500" : "bg-green-500"
                    )} />
                    <span className="flex-1 truncate text-zinc-600">{approval.item}</span>
                    <ChevronRight className="h-3 w-3 text-zinc-400" />
                  </div>
                ))}
              </div>
            </div>

            {/* Upcoming Deadlines */}
            <div className="rounded-lg border border-zinc-200 bg-white p-3">
              <div className="mb-2 flex items-center gap-2">
                <Calendar className="h-4 w-4 text-violet-500" />
                <span className="text-sm font-medium">Upcoming Deadlines</span>
              </div>
              <div className="space-y-2">
                {briefing.upcomingDeadlines.slice(0, 3).map((deadline) => (
                  <div key={deadline.id} className="flex items-center gap-2 text-xs">
                    <span className={cn(
                      "rounded px-1.5 py-0.5 font-mono font-medium",
                      deadline.daysRemaining <= 7 ? "bg-red-100 text-red-700" :
                      deadline.daysRemaining <= 14 ? "bg-amber-100 text-amber-700" : "bg-zinc-100 text-zinc-600"
                    )}>
                      {deadline.daysRemaining}d
                    </span>
                    <span className="flex-1 truncate text-zinc-600">{deadline.item}</span>
                  </div>
                ))}
              </div>
            </div>

            {/* AI Insights */}
            <div className="rounded-lg border border-zinc-200 bg-white p-3">
              <div className="mb-2 flex items-center gap-2">
                <Sparkles className="h-4 w-4 text-purple-500" />
                <span className="text-sm font-medium">AI Insights</span>
              </div>
              <div className="space-y-2">
                {briefing.aiInsights.slice(0, 3).map((insight) => (
                  <div key={insight.id} className="flex items-start gap-2 text-xs">
                    <div className={cn(
                      "mt-0.5 h-4 w-4 flex-shrink-0 rounded",
                      insight.type === 'warning' ? "bg-amber-100 text-amber-600" :
                      insight.type === 'opportunity' ? "bg-green-100 text-green-600" : "bg-violet-100 text-violet-600"
                    )}>
                      {insight.type === 'warning' ? <AlertTriangle className="h-4 w-4 p-0.5" /> :
                       insight.type === 'opportunity' ? <TrendingUp className="h-4 w-4 p-0.5" /> :
                       <Sparkles className="h-4 w-4 p-0.5" />}
                    </div>
                    <span className="flex-1 text-zinc-600 line-clamp-2">{insight.message}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </CardContent>
      )}
    </Card>
  )
}

function StatCard({ icon, label, value, color }: {
  icon: React.ReactNode
  label: string
  value: number
  color: 'blue' | 'green' | 'purple' | 'amber'
}) {
  const colorClasses = {
    blue: "bg-violet-50 text-violet-600 border-violet-100",
    green: "bg-green-50 text-green-600 border-green-100",
    purple: "bg-purple-50 text-purple-600 border-purple-100",
    amber: "bg-amber-50 text-amber-600 border-amber-100",
  }

  return (
    <div className={cn("rounded-lg border p-3", colorClasses[color])}>
      <div className="flex items-center gap-2">
        {icon}
        <span className="text-xl font-bold">{value}</span>
      </div>
      <p className="mt-1 text-xs opacity-80">{label}</p>
    </div>
  )
}

// ============================================================================
// FORMULA DNA VISUALIZATION
// ============================================================================

function FormulaDNACard({ dna }: { dna: FormulaDNA }) {
  return (
    <div className="flex items-center gap-3">
      {/* Oil/Water Ratio Bar */}
      <TooltipProvider>
        <Tooltip>
          <TooltipTrigger asChild>
            <div className="flex items-center gap-1.5">
              <Droplets className="h-3.5 w-3.5 text-violet-500" />
              <div className="h-1.5 w-16 overflow-hidden rounded-full bg-violet-100">
                <div
                  className="h-full rounded-full bg-gradient-to-r from-violet-400 to-amber-400"
                  style={{ width: `${dna.oilWaterRatio}%` }}
                />
              </div>
            </div>
          </TooltipTrigger>
          <TooltipContent>
            <p className="text-xs">Oil/Water: {dna.oilWaterRatio}% oil</p>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>

      {/* Natural Index */}
      <TooltipProvider>
        <Tooltip>
          <TooltipTrigger asChild>
            <div className="flex items-center gap-1.5">
              <Leaf className="h-3.5 w-3.5 text-green-500" />
              <span className="text-xs font-medium text-green-700">{dna.naturalIndex}%</span>
            </div>
          </TooltipTrigger>
          <TooltipContent>
            <p className="text-xs">Natural Origin Index (ISO 16128)</p>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>

      {/* Cost Index */}
      <TooltipProvider>
        <Tooltip>
          <TooltipTrigger asChild>
            <div className="flex items-center gap-1.5">
              <DollarSign className="h-3.5 w-3.5 text-zinc-500" />
              <div className="flex gap-0.5">
                {[1, 2, 3, 4, 5].map((i) => (
                  <div
                    key={i}
                    className={cn(
                      "h-2 w-1 rounded-sm",
                      i <= Math.ceil(dna.costIndex / 20) ? "bg-slate-600" : "bg-zinc-200"
                    )}
                  />
                ))}
              </div>
            </div>
          </TooltipTrigger>
          <TooltipContent>
            <p className="text-xs">Cost Index: {dna.costIndex}/100</p>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>

      {/* Stability Score */}
      <TooltipProvider>
        <Tooltip>
          <TooltipTrigger asChild>
            <div className="flex items-center gap-1.5">
              <Activity className="h-3.5 w-3.5 text-purple-500" />
              <span className={cn(
                "text-xs font-medium",
                dna.stabilityScore >= 90 ? "text-green-600" :
                dna.stabilityScore >= 75 ? "text-violet-600" :
                dna.stabilityScore >= 60 ? "text-amber-600" : "text-red-600"
              )}>
                {dna.stabilityScore}
              </span>
            </div>
          </TooltipTrigger>
          <TooltipContent>
            <p className="text-xs">Stability Score: {dna.stabilityScore}/100</p>
          </TooltipContent>
        </Tooltip>
      </TooltipProvider>
    </div>
  )
}

// ============================================================================
// FORMULA CARD
// ============================================================================

function FormulaCard({ formula, isFavorite, onToggleFavorite }: {
  formula: Formula
  isFavorite: boolean
  onToggleFavorite: () => void
}) {
  const statusStyles = {
    'draft': 'bg-zinc-100 text-zinc-700 border-zinc-200',
    'in-development': 'bg-violet-100 text-violet-700 border-violet-200',
    'testing': 'bg-purple-100 text-purple-700 border-purple-200',
    'approved': 'bg-green-100 text-green-700 border-green-200',
    'production': 'bg-emerald-100 text-emerald-700 border-emerald-200',
    'discontinued': 'bg-red-100 text-red-700 border-red-200',
  }

  const complianceStyles = {
    'compliant': 'text-green-600',
    'warning': 'text-amber-600',
    'non-compliant': 'text-red-600',
    'pending': 'text-zinc-400',
  }

  return (
    <Card className="group relative overflow-hidden border-zinc-200 bg-white transition-all hover:border-violet-200 hover:shadow-md">
      {/* Header with code and actions */}
      <div className="flex items-start justify-between p-4 pb-2">
        <div>
          <div className="flex items-center gap-2">
            <span className="font-mono text-sm font-medium text-zinc-600">{formula.code}</span>
            <Badge variant="outline" className={cn("text-xs", statusStyles[formula.status])}>
              {formula.status.replace('-', ' ')}
            </Badge>
          </div>
          <h3 className="mt-1 font-semibold text-zinc-900">{formula.name}</h3>
          <p className="text-sm text-zinc-500">v{formula.version} · {formula.brand.name}</p>
        </div>
        <div className="flex items-center gap-1">
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={onToggleFavorite}
          >
            {isFavorite ? (
              <Star className="h-4 w-4 fill-amber-400 text-amber-400" />
            ) : (
              <StarOff className="h-4 w-4 text-zinc-400" />
            )}
          </Button>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8">
                <MoreHorizontal className="h-4 w-4 text-zinc-400" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem>
                <Eye className="mr-2 h-4 w-4" /> View Details
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Edit3 className="mr-2 h-4 w-4" /> Edit Formula
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Copy className="mr-2 h-4 w-4" /> Duplicate
              </DropdownMenuItem>
              <DropdownMenuItem>
                <FileText className="mr-2 h-4 w-4" /> Export
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem className="text-red-600">
                <Trash2 className="mr-2 h-4 w-4" /> Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* DNA Visualization */}
      <div className="border-y border-zinc-100 bg-zinc-50 px-4 py-2">
        <FormulaDNACard dna={formula.dna} />
      </div>

      {/* Footer with stats and alerts */}
      <div className="flex items-center justify-between p-4 pt-2">
        <div className="flex items-center gap-4 text-xs text-zinc-500">
          <span className="flex items-center gap-1">
            <Beaker className="h-3.5 w-3.5" />
            {formula.ingredientCount} ingredients
          </span>
          <span className="flex items-center gap-1">
            <DollarSign className="h-3.5 w-3.5" />
            €{formula.totalCost.toFixed(2)}/kg
          </span>
        </div>
        <div className="flex items-center gap-2">
          {formula.alerts.length > 0 && (
            <Badge variant="outline" className="gap-1 border-amber-200 bg-amber-50 text-amber-700">
              <AlertTriangle className="h-3 w-3" />
              {formula.alerts.length}
            </Badge>
          )}
          <div className={cn("flex items-center gap-1", complianceStyles[formula.complianceStatus])}>
            {formula.complianceStatus === 'compliant' ? (
              <CheckCircle2 className="h-4 w-4" />
            ) : formula.complianceStatus === 'warning' ? (
              <AlertTriangle className="h-4 w-4" />
            ) : (
              <Clock className="h-4 w-4" />
            )}
          </div>
        </div>
      </div>

      {/* Hover overlay */}
      <div className="absolute inset-0 flex items-center justify-center bg-gradient-to-t from-slate-900/80 via-slate-900/40 to-transparent opacity-0 transition-opacity group-hover:opacity-100">
        <Button className="translate-y-4 transition-transform group-hover:translate-y-0">
          Open Formula
          <ArrowUpRight className="ml-2 h-4 w-4" />
        </Button>
      </div>
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function MyFormulasPage() {
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid')
  const [searchTerm, setSearchTerm] = useState('')
  const [favorites, setFavorites] = useState<Set<string>>(new Set(['f1', 'f2']))
  const [activeTab, setActiveTab] = useState('all')

  const toggleFavorite = (id: string) => {
    setFavorites(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const filteredFormulas = mockFormulas.filter(formula => {
    const matchesSearch = formula.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         formula.code.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesTab = activeTab === 'all' ||
                      (activeTab === 'favorites' && favorites.has(formula.id)) ||
                      (activeTab === 'recent' && true) || // Mock: all are recent
                      (activeTab === 'drafts' && formula.status === 'draft')
    return matchesSearch && matchesTab
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">My Formulas</h1>
            <p className="text-zinc-500">Your personal formulation workspace</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Formula
          </Button>
        </div>

        {/* Morning Briefing */}
        <MorningBriefingWidget briefing={mockMorningBriefing} />

        {/* Filters and Search */}
        <div className="flex items-center justify-between gap-4">
          <Tabs value={activeTab} onValueChange={setActiveTab} className="w-auto">
            <TabsList>
              <TabsTrigger value="all">All</TabsTrigger>
              <TabsTrigger value="favorites" className="gap-1">
                <Star className="h-3.5 w-3.5" />
                Favorites
              </TabsTrigger>
              <TabsTrigger value="recent" className="gap-1">
                <Clock className="h-3.5 w-3.5" />
                Recent
              </TabsTrigger>
              <TabsTrigger value="drafts">Drafts</TabsTrigger>
            </TabsList>
          </Tabs>

          <div className="flex items-center gap-2">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
              <Input
                placeholder="Search formulas..."
                className="w-64 pl-9"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <Button variant="outline" size="icon">
              <Filter className="h-4 w-4" />
            </Button>
            <div className="flex rounded-lg border border-zinc-200 bg-white p-0.5">
              <Button
                variant={viewMode === 'grid' ? 'secondary' : 'ghost'}
                size="icon"
                className="h-8 w-8"
                onClick={() => setViewMode('grid')}
              >
                <Grid3X3 className="h-4 w-4" />
              </Button>
              <Button
                variant={viewMode === 'list' ? 'secondary' : 'ghost'}
                size="icon"
                className="h-8 w-8"
                onClick={() => setViewMode('list')}
              >
                <List className="h-4 w-4" />
              </Button>
            </div>
          </div>
        </div>

        {/* Formula Grid */}
        <div className={cn(
          "grid gap-4",
          viewMode === 'grid' ? "grid-cols-1 md:grid-cols-2 lg:grid-cols-3" : "grid-cols-1"
        )}>
          {filteredFormulas.map(formula => (
            <FormulaCard
              key={formula.id}
              formula={formula}
              isFavorite={favorites.has(formula.id)}
              onToggleFavorite={() => toggleFavorite(formula.id)}
            />
          ))}
        </div>

        {filteredFormulas.length === 0 && (
          <div className="flex flex-col items-center justify-center rounded-lg border-2 border-dashed border-zinc-200 py-12">
            <Beaker className="mb-4 h-12 w-12 text-zinc-300" />
            <h3 className="text-lg font-medium text-zinc-700">No formulas found</h3>
            <p className="text-sm text-zinc-500">Try adjusting your search or filters</p>
          </div>
        )}
      </div>
    </div>
  )
}
