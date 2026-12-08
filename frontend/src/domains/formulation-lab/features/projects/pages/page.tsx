"use client"

import { useState } from "react"
import Link from "next/link"
import {
  Building2,
  Calendar,
  Users,
  AlertTriangle,
  CheckCircle2,
  Clock,
  TrendingUp,
  TrendingDown,
  Filter,
  Search,
  Plus,
  ChevronRight,
  ChevronDown,
  ArrowUpRight,
  FlaskConical,
  TestTube2,
  Beaker,
  Target,
  Activity,
  Eye,
  FileText,
  Package,
  DollarSign,
  Timer,
  Shield,
  Leaf,
  Award,
  BarChart3,
  GitBranch,
  Pause,
  Circle
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"
import { Progress } from "@/shared/ui/progress"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { brands, projects, type Project, type Brand } from "../lib/mock-data"

// ============================================================================
// GLOBAL KPI SUMMARY
// ============================================================================

function GlobalKPISummary() {
  const totalFormulas = projects.reduce((sum, p) => sum + p.formulas.total, 0)
  const totalTrialsThisWeek = projects.reduce((sum, p) => sum + p.trials.thisWeek, 0)
  const avgSuccessRate = Math.round(projects.reduce((sum, p) => sum + p.trials.successRate, 0) / projects.length)
  const formulasInStability = projects.reduce((sum, p) => sum + p.formulas.inStability, 0)
  const criticalProjects = projects.filter(p => p.priority === "critical" || p.risks.length > 0).length

  return (
    <div className="grid gap-4 md:grid-cols-5">
      <Card className="border-zinc-200">
        <CardContent className="p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wide font-medium">Active Formulas</p>
              <p className="text-2xl font-semibold text-zinc-900 mt-1">{totalFormulas}</p>
              <p className="text-xs text-zinc-400 mt-0.5">across {projects.length} projects</p>
            </div>
            <div className="h-10 w-10 rounded-lg bg-violet-100 flex items-center justify-center">
              <FlaskConical className="h-5 w-5 text-violet-600" />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card className="border-zinc-200">
        <CardContent className="p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wide font-medium">Trials This Week</p>
              <p className="text-2xl font-semibold text-zinc-900 mt-1">{totalTrialsThisWeek}</p>
              <div className="flex items-center gap-1 mt-0.5">
                <TrendingUp className="h-3 w-3 text-zinc-500" />
                <span className="text-xs text-zinc-500">+23% vs last week</span>
              </div>
            </div>
            <div className="h-10 w-10 rounded-lg bg-violet-100 flex items-center justify-center">
              <TestTube2 className="h-5 w-5 text-violet-600" />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card className="border-zinc-200">
        <CardContent className="p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wide font-medium">Success Rate</p>
              <p className="text-2xl font-semibold text-zinc-900 mt-1">{avgSuccessRate}%</p>
              <p className="text-xs text-zinc-400 mt-0.5">industry avg: 65%</p>
            </div>
            <div className="h-10 w-10 rounded-lg bg-violet-100 flex items-center justify-center">
              <Target className="h-5 w-5 text-violet-600" />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card className="border-zinc-200">
        <CardContent className="p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wide font-medium">In Stability</p>
              <p className="text-2xl font-semibold text-zinc-900 mt-1">{formulasInStability}</p>
              <p className="text-xs text-zinc-400 mt-0.5">T0-T3M testing</p>
            </div>
            <div className="h-10 w-10 rounded-lg bg-violet-100 flex items-center justify-center">
              <Timer className="h-5 w-5 text-violet-600" />
            </div>
          </div>
        </CardContent>
      </Card>

      <Card className={cn("border-zinc-200", criticalProjects > 0 && "border-zinc-400")}>
        <CardContent className="p-4">
          <div className="flex items-center justify-between">
            <div>
              <p className="text-xs text-zinc-500 uppercase tracking-wide font-medium">Attention Required</p>
              <p className="text-2xl font-semibold text-zinc-900 mt-1">{criticalProjects}</p>
              <p className="text-xs text-zinc-400 mt-0.5">
                {criticalProjects > 0 ? "needs review" : "all clear"}
              </p>
            </div>
            <div className={cn(
              "h-10 w-10 rounded-lg flex items-center justify-center",
              criticalProjects > 0 ? "bg-zinc-900" : "bg-zinc-100"
            )}>
              <AlertTriangle className={cn("h-5 w-5", criticalProjects > 0 ? "text-white" : "text-zinc-600")} />
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  )
}

// ============================================================================
// BRAND SECTION
// ============================================================================

function BrandSection({ brand, brandProjects }: { brand: Brand; brandProjects: Project[] }) {
  const [isExpanded, setIsExpanded] = useState(true)

  const totalFormulas = brandProjects.reduce((sum, p) => sum + p.formulas.total, 0)
  const approvedFormulas = brandProjects.reduce((sum, p) => sum + p.formulas.approved, 0)
  const avgNaturalIndex = Math.round(brandProjects.reduce((sum, p) => sum + p.kpis.naturalIndex, 0) / brandProjects.length)
  const avgCleanScore = Math.round(brandProjects.reduce((sum, p) => sum + p.kpis.cleanBeautyScore, 0) / brandProjects.length)

  return (
    <div className="space-y-3">
      {/* Brand Header */}
      <button
        onClick={() => setIsExpanded(!isExpanded)}
        className="w-full flex items-center justify-between rounded-lg border border-zinc-200 bg-white px-4 py-3 hover:bg-zinc-50 transition-colors"
      >
        <div className="flex items-center gap-3">
          <div className="h-10 w-10 rounded-lg bg-violet-600 flex items-center justify-center text-white font-semibold text-sm">
            {brand.logo}
          </div>
          <div className="text-left">
            <h2 className="text-base font-semibold text-zinc-900">{brand.name}</h2>
            <p className="text-xs text-zinc-500">{brandProjects.length} active projects</p>
          </div>
        </div>

        <div className="flex items-center gap-6">
          <div className="text-right">
            <p className="text-lg font-semibold text-zinc-900">{totalFormulas}</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Formulas</p>
          </div>
          <div className="h-8 w-px bg-zinc-200" />
          <div className="text-right">
            <p className="text-lg font-semibold text-zinc-900">{approvedFormulas}</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Approved</p>
          </div>
          <div className="h-8 w-px bg-zinc-200" />
          <div className="text-right">
            <p className="text-lg font-semibold text-zinc-900">{avgNaturalIndex}%</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Natural</p>
          </div>
          <div className="text-right">
            <p className="text-lg font-semibold text-zinc-900">{avgCleanScore}</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Clean</p>
          </div>
          <ChevronDown className={cn(
            "h-4 w-4 text-zinc-400 transition-transform",
            isExpanded && "rotate-180"
          )} />
        </div>
      </button>

      {/* Projects Grid */}
      {isExpanded && (
        <div className="grid gap-3 md:grid-cols-2 xl:grid-cols-3 pl-3">
          {brandProjects.map(project => (
            <ProjectCard key={project.id} project={project} />
          ))}
        </div>
      )}
    </div>
  )
}

// ============================================================================
// PROJECT CARD
// ============================================================================

function ProjectCard({ project }: { project: Project }) {
  const statusConfig = {
    briefing: { label: "Briefing", icon: FileText },
    development: { label: "Development", icon: Beaker },
    stability: { label: "Stability", icon: Timer },
    "scale-up": { label: "Scale-Up", icon: Package },
    "launch-ready": { label: "Launch Ready", icon: CheckCircle2 },
    "on-hold": { label: "On Hold", icon: Pause },
  }

  const typeLabels = {
    "new-product": "New Product",
    reformulation: "Reformulation",
    "line-extension": "Line Extension",
    "cost-optimization": "Cost Opt.",
  }

  const config = statusConfig[project.status]
  const StatusIcon = config.icon

  const daysToLaunch = Math.ceil((new Date(project.launchDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24))
  const isUrgent = daysToLaunch <= 60
  const trialsEfficiency = Math.round((project.kpis.avgTrialsIndustry / project.kpis.trialsToApproval) * 100)

  return (
    <Card className={cn(
      "group cursor-pointer transition-all hover:shadow-md border-zinc-200",
      project.priority === "critical" && "border-zinc-900 border-2"
    )}>
      <CardContent className="p-4 space-y-4">
        {/* Header */}
        <div className="flex items-start justify-between">
          <div>
            <div className="flex items-center gap-2 mb-1">
              <span className="font-mono text-[11px] text-zinc-400">{project.code}</span>
              <span className="text-[11px] text-zinc-500">{typeLabels[project.type]}</span>
            </div>
            <h3 className="font-medium text-zinc-900 line-clamp-1">{project.name}</h3>
          </div>
          <div className="flex items-center gap-1.5 px-2 py-1 rounded bg-zinc-100 text-zinc-700">
            <StatusIcon className="h-3 w-3" />
            <span className="text-[11px] font-medium">{config.label}</span>
          </div>
        </div>

        {/* Formula Pipeline */}
        <div className="flex items-center gap-2">
          <TooltipProvider>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className="flex-1 h-2 bg-zinc-100 rounded-full overflow-hidden flex">
                  <div
                    className="h-full bg-violet-600"
                    style={{ width: `${(project.formulas.approved / project.formulas.total) * 100}%` }}
                  />
                  <div
                    className="h-full bg-violet-400"
                    style={{ width: `${(project.formulas.inStability / project.formulas.total) * 100}%` }}
                  />
                  <div
                    className="h-full bg-violet-200"
                    style={{ width: `${(project.formulas.leads / project.formulas.total) * 100}%` }}
                  />
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <div className="space-y-1 text-xs">
                  <p>{project.formulas.approved} Approved</p>
                  <p>{project.formulas.inStability} In Stability</p>
                  <p>{project.formulas.leads} Lead Candidates</p>
                  <p className="font-medium pt-1 border-t">{project.formulas.total} Total</p>
                </div>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>
          <span className="text-xs font-medium text-zinc-600">{project.formulas.total}</span>
        </div>

        {/* KPIs Grid */}
        <div className="grid grid-cols-3 gap-2">
          <TooltipProvider>
            <Tooltip>
              <TooltipTrigger asChild>
                <div className="p-2 rounded bg-zinc-50 text-center">
                  <p className={cn(
                    "text-sm font-semibold",
                    trialsEfficiency >= 100 ? "text-zinc-900" : "text-zinc-500"
                  )}>
                    {project.kpis.trialsToApproval}
                  </p>
                  <p className="text-[10px] text-zinc-500">Trials/Appr</p>
                </div>
              </TooltipTrigger>
              <TooltipContent>
                <p className="text-xs">Industry avg: {project.kpis.avgTrialsIndustry} trials</p>
              </TooltipContent>
            </Tooltip>
          </TooltipProvider>

          <div className="p-2 rounded bg-zinc-50 text-center">
            <p className={cn(
              "text-sm font-semibold",
              project.kpis.stabilityPassRate >= 80 ? "text-zinc-900" : "text-zinc-500"
            )}>
              {project.kpis.stabilityPassRate}%
            </p>
            <p className="text-[10px] text-zinc-500">Stability</p>
          </div>

          <div className="p-2 rounded bg-zinc-50 text-center">
            <p className="text-sm font-semibold text-zinc-900">{project.kpis.naturalIndex}%</p>
            <p className="text-[10px] text-zinc-500">Natural</p>
          </div>
        </div>

        {/* Timeline & Budget */}
        <div className="flex items-center justify-between text-xs">
          <div className={cn(
            "flex items-center gap-1 px-2 py-1 rounded",
            isUrgent ? "bg-zinc-900 text-white" : "bg-zinc-100 text-zinc-600"
          )}>
            <Calendar className="h-3 w-3" />
            <span className="font-medium">{daysToLaunch}d</span>
          </div>

          <div className={cn(
            "flex items-center gap-1",
            project.kpis.budgetVariance > 0 ? "text-zinc-900" : "text-zinc-500"
          )}>
            <DollarSign className="h-3 w-3" />
            <span className="font-medium">
              {project.kpis.budgetVariance > 0 ? "+" : ""}{project.kpis.budgetVariance}%
            </span>
          </div>

          <div className="flex items-center gap-1 text-zinc-500">
            <Award className="h-3 w-3" />
            <span className="font-medium">{project.kpis.cleanBeautyScore}</span>
          </div>
        </div>

        {/* Risks */}
        {project.risks.length > 0 && (
          <div className="flex items-start gap-2 p-2 rounded bg-zinc-100 border border-zinc-200">
            <AlertTriangle className="h-3.5 w-3.5 text-zinc-600 mt-0.5 flex-shrink-0" />
            <div className="text-[11px] text-zinc-600">
              {project.risks.slice(0, 2).map((risk) => (
                <p key={risk.id}>{risk.title}</p>
              ))}
            </div>
          </div>
        )}

        {/* Team & Activity */}
        <div className="flex items-center justify-between pt-2 border-t border-zinc-100">
          <div className="flex -space-x-2">
            {project.team.slice(0, 3).map((member) => (
              <TooltipProvider key={member.id}>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <Avatar className="h-6 w-6 border-2 border-white">
                      <AvatarFallback className="text-[10px] bg-zinc-200 text-zinc-600">
                        {member.name.split(' ').map(n => n[0]).join('')}
                      </AvatarFallback>
                    </Avatar>
                  </TooltipTrigger>
                  <TooltipContent>
                    <p className="text-xs font-medium">{member.name}</p>
                    <p className="text-xs text-zinc-500">{member.role}</p>
                  </TooltipContent>
                </Tooltip>
              </TooltipProvider>
            ))}
            {project.team.length > 3 && (
              <div className="flex h-6 w-6 items-center justify-center rounded-full border-2 border-white bg-zinc-100 text-[10px] font-medium text-zinc-600">
                +{project.team.length - 3}
              </div>
            )}
          </div>
          <span className="text-[11px] text-zinc-400">{project.lastActivity}</span>
        </div>

        {/* Hover Actions */}
        <div className="flex gap-2 opacity-0 group-hover:opacity-100 transition-opacity">
          <Link href={`/projects/${project.id}`} className="flex-1">
            <Button size="sm" variant="outline" className="w-full h-8 text-xs border-violet-200 text-violet-700 hover:bg-violet-50">
              <Eye className="h-3 w-3 mr-1" />
              Details
            </Button>
          </Link>
          <Link href={`/projects/${project.id}`} className="flex-1">
            <Button size="sm" className="w-full h-8 text-xs bg-violet-600 hover:bg-violet-700">
              <ArrowUpRight className="h-3 w-3 mr-1" />
              Open
            </Button>
          </Link>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// SIDEBAR WIDGETS
// ============================================================================

function TrialsActivityWidget() {
  const recentTrials = [
    { formula: "HDC-v3.2", result: "pass", test: "Viscosity", time: "2h ago", value: "45,200 cPs" },
    { formula: "AAS-v2.1", result: "fail", test: "pH Stability", time: "3h ago", value: "6.8 (target: 5.5-6.0)" },
    { formula: "SSL-v1.4", result: "pass", test: "Micro Challenge", time: "5h ago", value: "< 10 CFU/g" },
    { formula: "HDC-v3.2", result: "pass", test: "Centrifuge", time: "6h ago", value: "No separation" },
    { formula: "VCB-v1.5", result: "pending", test: "T1M Stability", time: "1d ago", value: "In progress" },
  ]

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <CardTitle className="text-sm font-medium text-zinc-900">Recent Trials</CardTitle>
          <span className="text-xs text-zinc-500">{recentTrials.length} today</span>
        </div>
      </CardHeader>
      <CardContent className="space-y-1">
        {recentTrials.map((trial, i) => (
          <div key={i} className="flex items-center justify-between py-2 border-b border-zinc-100 last:border-0">
            <div className="flex items-center gap-2">
              <Circle className={cn(
                "h-2 w-2",
                trial.result === "pass" ? "fill-violet-600 text-violet-600" :
                trial.result === "fail" ? "fill-zinc-400 text-zinc-400" : "fill-zinc-300 text-zinc-300"
              )} />
              <div>
                <p className="text-xs font-medium text-zinc-900">{trial.formula}</p>
                <p className="text-[11px] text-zinc-500">{trial.test}</p>
              </div>
            </div>
            <div className="text-right">
              <p className="text-[11px] font-mono text-zinc-600">{trial.value}</p>
              <p className="text-[10px] text-zinc-400">{trial.time}</p>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

function ComplianceRadar() {
  const compliance = [
    { label: "COSMOS Organic", count: 8, total: 12 },
    { label: "Vegan", count: 11, total: 12 },
    { label: "Clean at Sephora", count: 7, total: 12 },
    { label: "EU Compliant", count: 12, total: 12 },
    { label: "China NMPA", count: 4, total: 12 },
  ]

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-zinc-900">Compliance</CardTitle>
      </CardHeader>
      <CardContent className="space-y-3">
        {compliance.map((item) => (
          <div key={item.label} className="space-y-1">
            <div className="flex items-center justify-between text-xs">
              <span className="text-zinc-600">{item.label}</span>
              <span className="font-medium text-zinc-900">{item.count}/{item.total}</span>
            </div>
            <div className="h-1.5 bg-zinc-100 rounded-full overflow-hidden">
              <div
                className="h-full bg-violet-600 rounded-full"
                style={{ width: `${(item.count / item.total) * 100}%` }}
              />
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function ProjectsPage() {
  const [searchTerm, setSearchTerm] = useState("")
  const [statusFilter, setStatusFilter] = useState<string>("all")
  const [selectedBrand, setSelectedBrand] = useState<string>("all")

  const filteredProjects = projects.filter(project => {
    const matchesSearch = project.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         project.code.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesStatus = statusFilter === "all" || project.status === statusFilter
    const matchesBrand = selectedBrand === "all" || project.brandId === selectedBrand
    return matchesSearch && matchesStatus && matchesBrand
  })

  const projectsByBrand = brands
    .map(brand => ({
      brand,
      projects: filteredProjects.filter(p => p.brandId === brand.id)
    }))
    .filter(group => group.projects.length > 0)

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-[1600px] space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-xl font-semibold text-zinc-900">Projects</h1>
            <p className="text-sm text-zinc-500">Formula development portfolio</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2 border-zinc-200 text-zinc-700">
              <BarChart3 className="h-4 w-4" />
              Analytics
            </Button>
            <Button className="gap-2 bg-violet-600 hover:bg-violet-700">
              <Plus className="h-4 w-4" />
              New Project
            </Button>
          </div>
        </div>

        {/* Global KPI Summary */}
        <GlobalKPISummary />

        {/* Filters */}
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-1 p-1 bg-white rounded-lg border border-zinc-200">
            <Button
              size="sm"
              variant={selectedBrand === "all" ? "secondary" : "ghost"}
              onClick={() => setSelectedBrand("all")}
              className="h-7 text-xs"
            >
              All Brands
            </Button>
            {brands.map(brand => (
              <Button
                key={brand.id}
                size="sm"
                variant={selectedBrand === brand.id ? "secondary" : "ghost"}
                onClick={() => setSelectedBrand(brand.id)}
                className="h-7 text-xs"
              >
                {brand.name}
              </Button>
            ))}
          </div>

          <div className="flex items-center gap-2">
            <div className="relative">
              <Search className="absolute left-2.5 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
              <Input
                placeholder="Search projects..."
                className="w-56 pl-8 h-8 text-sm border-zinc-200"
                value={searchTerm}
                onChange={(e) => setSearchTerm(e.target.value)}
              />
            </div>
            <select
              className="h-8 rounded-md border border-zinc-200 px-2 text-sm bg-white"
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
            >
              <option value="all">All Status</option>
              <option value="briefing">Briefing</option>
              <option value="development">Development</option>
              <option value="stability">Stability</option>
              <option value="scale-up">Scale-Up</option>
              <option value="launch-ready">Launch Ready</option>
            </select>
          </div>
        </div>

        {/* Main Content */}
        <div className="grid gap-6 xl:grid-cols-4">
          <div className="xl:col-span-3 space-y-4">
            {projectsByBrand.map(({ brand, projects }) => (
              <BrandSection key={brand.id} brand={brand} brandProjects={projects} />
            ))}
          </div>

          <div className="space-y-4">
            <TrialsActivityWidget />
            <ComplianceRadar />
          </div>
        </div>
      </div>
    </div>
  )
}
