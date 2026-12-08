"use client"

import { useState } from "react"
import {
  GitBranch,
  GitCommit,
  GitMerge,
  GitPullRequest,
  Plus,
  Search,
  Filter,
  ChevronRight,
  ChevronDown,
  Sparkles,
  Brain,
  Eye,
  Edit3,
  Copy,
  ArrowUpRight,
  CheckCircle2,
  Clock,
  AlertTriangle,
  Beaker,
  FlaskConical,
  Diff,
  Maximize2
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockRoutes, mockTrials, mockProjects } from "../../../lib/mock-data"
import type { FormulationRoute, Trial, AISuggestion } from "../../../types"

// ============================================================================
// GIT GRAPH NODE
// ============================================================================

function GitNode({ trial, isSelected, isLast, onSelect }: {
  trial: Trial
  isSelected: boolean
  isLast: boolean
  onSelect: () => void
}) {
  const statusStyles = {
    draft: { icon: Clock, color: 'bg-slate-400' },
    testing: { icon: FlaskConical, color: 'bg-violet-500' },
    validated: { icon: CheckCircle2, color: 'bg-green-500' },
    rejected: { icon: AlertTriangle, color: 'bg-red-500' },
  }

  const config = statusStyles[trial.status]
  const Icon = config.icon

  return (
    <div className="relative flex items-center gap-4">
      {/* Vertical Line */}
      {!isLast && (
        <div className="absolute left-[19px] top-10 h-full w-0.5 bg-zinc-300" />
      )}

      {/* Node Circle */}
      <button
        className={cn(
          "relative z-10 flex h-10 w-10 flex-shrink-0 items-center justify-center rounded-full border-4 border-white transition-all",
          config.color,
          isSelected && "ring-4 ring-violet-200 scale-110"
        )}
        onClick={onSelect}
      >
        <Icon className="h-4 w-4 text-white" />
      </button>

      {/* Trial Info */}
      <div className={cn(
        "flex-1 rounded-lg border p-3 transition-all cursor-pointer",
        isSelected ? "border-violet-300 bg-violet-50" : "border-zinc-200 bg-white hover:border-zinc-300"
      )}
        onClick={onSelect}
      >
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span className="font-mono text-sm font-medium">{trial.code}</span>
            <span className="text-xs text-zinc-500">v{trial.version}</span>
            <Badge className={cn(
              "capitalize",
              trial.status === 'validated' ? 'bg-green-100 text-green-700' :
              trial.status === 'testing' ? 'bg-violet-100 text-violet-700' :
              trial.status === 'rejected' ? 'bg-red-100 text-red-700' :
              'bg-zinc-100 text-zinc-700'
            )}>
              {trial.status}
            </Badge>
          </div>
          <div className="flex items-center gap-2">
            <Avatar className="h-6 w-6">
              <AvatarFallback className="text-xs">
                {trial.createdBy.name.split(' ').map(n => n[0]).join('')}
              </AvatarFallback>
            </Avatar>
            <span className="text-xs text-zinc-400">
              {trial.createdAt.toLocaleDateString()}
            </span>
          </div>
        </div>
        {trial.objective && (
          <p className="mt-1 text-sm text-zinc-600">{trial.objective}</p>
        )}
        {trial.aiSuggestions && trial.aiSuggestions.length > 0 && (
          <div className="mt-2 flex items-center gap-1.5 text-xs text-purple-600">
            <Sparkles className="h-3.5 w-3.5" />
            {trial.aiSuggestions.length} AI suggestion(s)
          </div>
        )}
      </div>
    </div>
  )
}

// ============================================================================
// GIT GRAPH
// ============================================================================

function GitGraph({ route, selectedTrials, onSelectTrial }: {
  route: FormulationRoute
  selectedTrials: string[]
  onSelectTrial: (id: string) => void
}) {
  const trials = mockTrials.filter(t => t.route.id === route.id)

  return (
    <div className="space-y-0">
      {trials.map((trial, index) => (
        <GitNode
          key={trial.id}
          trial={trial}
          isSelected={selectedTrials.includes(trial.id)}
          isLast={index === trials.length - 1}
          onSelect={() => onSelectTrial(trial.id)}
        />
      ))}
    </div>
  )
}

// ============================================================================
// DIFF VIEW
// ============================================================================

function DiffView({ trial1, trial2 }: { trial1: Trial; trial2: Trial }) {
  // Mock diff data
  const changes = {
    added: [
      { ingredient: 'Niacinamide', percentage: 2.0 },
      { ingredient: 'Allantoin', percentage: 0.5 },
    ],
    removed: [
      { ingredient: 'Dimethicone', percentage: 1.5 },
    ],
    modified: [
      { ingredient: 'Glycerin', before: 5.0, after: 7.0 },
      { ingredient: 'Xanthan Gum', before: 0.3, after: 0.4 },
    ],
  }

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Diff className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">Formula Diff</CardTitle>
        </div>
        <CardDescription>
          Comparing {trial1.code} → {trial2.code}
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Added */}
        {changes.added.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-green-700">
              <Plus className="h-4 w-4" />
              Added Ingredients
            </h4>
            <div className="space-y-1">
              {changes.added.map((item, i) => (
                <div key={i} className="flex items-center justify-between rounded-lg bg-green-50 px-3 py-2 text-sm">
                  <span className="text-green-800">{item.ingredient}</span>
                  <span className="font-mono text-green-600">+{item.percentage}%</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Removed */}
        {changes.removed.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-red-700">
              <AlertTriangle className="h-4 w-4" />
              Removed Ingredients
            </h4>
            <div className="space-y-1">
              {changes.removed.map((item, i) => (
                <div key={i} className="flex items-center justify-between rounded-lg bg-red-50 px-3 py-2 text-sm">
                  <span className="text-red-800">{item.ingredient}</span>
                  <span className="font-mono text-red-600">-{item.percentage}%</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Modified */}
        {changes.modified.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-amber-700">
              <Edit3 className="h-4 w-4" />
              Modified Ingredients
            </h4>
            <div className="space-y-1">
              {changes.modified.map((item, i) => (
                <div key={i} className="flex items-center justify-between rounded-lg bg-amber-50 px-3 py-2 text-sm">
                  <span className="text-amber-800">{item.ingredient}</span>
                  <div className="flex items-center gap-2 font-mono">
                    <span className="text-red-600">{item.before}%</span>
                    <ArrowUpRight className="h-3 w-3 text-amber-600" />
                    <span className="text-green-600">{item.after}%</span>
                  </div>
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
// AI BRANCH SUGGESTION
// ============================================================================

function AIBranchSuggestion() {
  const suggestions = [
    {
      problem: 'Stability issue at T3M',
      suggestion: 'Increase emulsifier concentration by 0.5% and add stabilizer',
      confidence: 88,
    },
    {
      problem: 'Cost reduction needed',
      suggestion: 'Replace Hyaluronic Acid with Sodium Hyaluronate',
      confidence: 92,
    },
    {
      problem: 'Natural index improvement',
      suggestion: 'Substitute synthetic preservative with fermented alternative',
      confidence: 75,
    },
  ]

  return (
    <Card className="border-zinc-200 bg-zinc-100">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Brain className="h-5 w-5 text-purple-600" />
          <CardTitle className="text-base">AI Evolution</CardTitle>
        </div>
        <CardDescription>Suggested new branches to solve specific problems</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        {suggestions.map((s, i) => (
          <div key={i} className="rounded-lg border border-white bg-white p-3 shadow-sm">
            <div className="flex items-start justify-between gap-2">
              <div>
                <p className="text-sm font-medium text-zinc-800">{s.problem}</p>
                <p className="mt-0.5 text-xs text-zinc-500">{s.suggestion}</p>
              </div>
              <Badge variant="outline" className="text-xs">
                {s.confidence}%
              </Badge>
            </div>
            <Button size="sm" className="mt-2 gap-1">
              <GitBranch className="h-3 w-3" />
              Create Branch
            </Button>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// ROUTE CARD
// ============================================================================

function RouteCard({ route, isSelected, onSelect }: {
  route: FormulationRoute
  isSelected: boolean
  onSelect: () => void
}) {
  const trials = mockTrials.filter(t => t.route.id === route.id)
  const validatedCount = trials.filter(t => t.status === 'validated').length

  const statusStyles = {
    active: 'bg-green-100 text-green-700 border-green-200',
    merged: 'bg-violet-100 text-violet-700 border-violet-200',
    abandoned: 'bg-red-100 text-red-700 border-red-200',
    archived: 'bg-zinc-100 text-zinc-700 border-zinc-200',
  }

  return (
    <button
      className={cn(
        "w-full rounded-lg border p-4 text-left transition-all",
        isSelected ? "border-violet-300 bg-violet-50 ring-2 ring-violet-200" : "border-zinc-200 bg-white hover:border-zinc-300"
      )}
      onClick={onSelect}
    >
      <div className="flex items-start justify-between">
        <div>
          <div className="flex items-center gap-2">
            <GitBranch className="h-4 w-4 text-zinc-600" />
            <span className="font-mono text-sm font-medium">{route.code}</span>
            <Badge className={statusStyles[route.status]}>
              {route.status}
            </Badge>
          </div>
          <p className="mt-1 font-medium">{route.name}</p>
          {route.description && (
            <p className="mt-0.5 text-xs text-zinc-500">{route.description}</p>
          )}
        </div>
        <div className="text-right">
          <p className="text-sm font-medium">{trials.length} trials</p>
          <p className="text-xs text-zinc-500">{validatedCount} validated</p>
        </div>
      </div>
    </button>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function FormulationRoutesPage() {
  const [selectedRoute, setSelectedRoute] = useState<FormulationRoute | null>(mockRoutes[0])
  const [selectedTrials, setSelectedTrials] = useState<string[]>([])
  const [searchTerm, setSearchTerm] = useState('')

  const toggleTrialSelection = (id: string) => {
    setSelectedTrials(prev => {
      if (prev.includes(id)) {
        return prev.filter(t => t !== id)
      }
      if (prev.length < 2) {
        return [...prev, id]
      }
      return [prev[1], id]
    })
  }

  const filteredRoutes = mockRoutes.filter(route =>
    route.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    route.code.toLowerCase().includes(searchTerm.toLowerCase())
  )

  const selectedTrialObjects = mockTrials.filter(t => selectedTrials.includes(t.id))

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Formulation Routes</h1>
            <p className="text-zinc-500">Git-like version control for formula development</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2">
              <GitPullRequest className="h-4 w-4" />
              Merge Routes
            </Button>
            <Button className="gap-2">
              <GitBranch className="h-4 w-4" />
              New Branch
            </Button>
          </div>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <GitBranch className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockRoutes.length}</p>
                <p className="text-sm text-zinc-500">Active Routes</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <GitCommit className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockTrials.length}</p>
                <p className="text-sm text-zinc-500">Total Trials</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <CheckCircle2 className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockTrials.filter(t => t.status === 'validated').length}
                </p>
                <p className="text-sm text-zinc-500">Validated</p>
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
                  {mockTrials.filter(t => t.aiSuggestions && t.aiSuggestions.length > 0).length}
                </p>
                <p className="text-sm text-zinc-500">AI Insights</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-4">
          {/* Routes List */}
          <div className="space-y-4">
            <div className="relative">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
              <Input
                placeholder="Search routes..."
                className="pl-9"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <div className="space-y-2">
              {filteredRoutes.map(route => (
                <RouteCard
                  key={route.id}
                  route={route}
                  isSelected={selectedRoute?.id === route.id}
                  onSelect={() => setSelectedRoute(route)}
                />
              ))}
            </div>
          </div>

          {/* Git Graph */}
          <div className="lg:col-span-2 space-y-4">
            <Card>
              <CardHeader className="pb-2">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-2">
                    <GitCommit className="h-5 w-5 text-violet-600" />
                    <CardTitle>
                      {selectedRoute?.name || 'Select a Route'}
                    </CardTitle>
                  </div>
                  {selectedTrials.length === 2 && (
                    <Button variant="outline" size="sm" className="gap-1">
                      <Diff className="h-4 w-4" />
                      Compare Selected
                    </Button>
                  )}
                </div>
                <CardDescription>
                  Click trials to compare (select up to 2)
                </CardDescription>
              </CardHeader>
              <CardContent>
                {selectedRoute ? (
                  <GitGraph
                    route={selectedRoute}
                    selectedTrials={selectedTrials}
                    onSelectTrial={toggleTrialSelection}
                  />
                ) : (
                  <div className="flex flex-col items-center justify-center py-12 text-center">
                    <GitBranch className="mb-2 h-10 w-10 text-zinc-300" />
                    <p className="text-zinc-500">Select a route to view trials</p>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Diff View */}
            {selectedTrialObjects.length === 2 && (
              <DiffView
                trial1={selectedTrialObjects[0]}
                trial2={selectedTrialObjects[1]}
              />
            )}
          </div>

          {/* AI Suggestions */}
          <div>
            <AIBranchSuggestion />
          </div>
        </div>
      </div>
    </div>
  )
}
