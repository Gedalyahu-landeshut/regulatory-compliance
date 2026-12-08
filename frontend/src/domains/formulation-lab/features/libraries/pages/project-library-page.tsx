"use client"

import { useState } from "react"
import {
  FolderKanban,
  FileText,
  Beaker,
  Search,
  Filter,
  Plus,
  Star,
  Sparkles,
  Eye,
  Copy,
  Download,
  Tag,
  Clock,
  Users,
  ChevronRight,
  ArrowRight,
  CheckCircle2,
  AlertCircle,
  GitBranch,
  Target,
  Layers,
  FlaskConical
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Progress } from "@/shared/ui/progress"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// TYPES
// ============================================================================

interface ProjectFormula {
  id: string
  name: string
  code: string
  version: string
  status: "draft" | "in-review" | "approved" | "production"
  progress: number
  lastModified: string
  author: string
  tags: string[]
  trialCount: number
}

interface ProjectTemplate {
  id: string
  name: string
  description: string
  category: string
  usageCount: number
  lastUsed: string
}

// ============================================================================
// MOCK DATA
// ============================================================================

const currentProject = {
  id: "proj-001",
  name: "Summer Collection 2025",
  code: "SC-2025",
  client: "L'Oréal",
  deadline: "2025-03-15",
  formulaCount: 12,
  progress: 68
}

const projectFormulas: ProjectFormula[] = [
  {
    id: "f1",
    name: "Hydrating Day Cream",
    code: "SC25-HDC-001",
    version: "v3.2",
    status: "in-review",
    progress: 85,
    lastModified: "2 hours ago",
    author: "Marie Curie",
    tags: ["moisturizer", "day cream", "SPF"],
    trialCount: 8
  },
  {
    id: "f2",
    name: "Anti-Aging Serum",
    code: "SC25-AAS-002",
    version: "v2.1",
    status: "draft",
    progress: 45,
    lastModified: "1 day ago",
    author: "Jean Dupont",
    tags: ["serum", "anti-aging", "retinol"],
    trialCount: 5
  },
  {
    id: "f3",
    name: "Vitamin C Booster",
    code: "SC25-VCB-003",
    version: "v1.5",
    status: "approved",
    progress: 100,
    lastModified: "3 days ago",
    author: "Marie Curie",
    tags: ["booster", "vitamin c", "brightening"],
    trialCount: 12
  },
  {
    id: "f4",
    name: "Night Recovery Mask",
    code: "SC25-NRM-004",
    version: "v4.0",
    status: "production",
    progress: 100,
    lastModified: "1 week ago",
    author: "Pierre Martin",
    tags: ["mask", "night", "recovery"],
    trialCount: 15
  }
]

const projectTemplates: ProjectTemplate[] = [
  {
    id: "t1",
    name: "L'Oréal O/W Emulsion Base",
    description: "Standard O/W base approved for L'Oréal submissions",
    category: "Emulsion",
    usageCount: 8,
    lastUsed: "Today"
  },
  {
    id: "t2",
    name: "SC25 Fragrance Profile",
    description: "Summer Collection signature scent blend",
    category: "Fragrance",
    usageCount: 4,
    lastUsed: "Yesterday"
  },
  {
    id: "t3",
    name: "SPF 30 Active Complex",
    description: "Pre-approved UV filter combination",
    category: "Active",
    usageCount: 3,
    lastUsed: "3 days ago"
  }
]

const recentActivity = [
  { action: "Modified", item: "Hydrating Day Cream", user: "Marie C.", time: "2h ago" },
  { action: "Approved", item: "Vitamin C Booster", user: "Jean D.", time: "3d ago" },
  { action: "Created", item: "Night Recovery Mask v4", user: "Pierre M.", time: "1w ago" },
  { action: "Commented", item: "Anti-Aging Serum", user: "Sophie L.", time: "1w ago" }
]

// ============================================================================
// PROJECT HEADER
// ============================================================================

function ProjectHeader() {
  return (
    <Card className="border-violet-200 bg-zinc-100">
      <CardContent className="p-6">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-4">
            <div className="flex h-14 w-14 items-center justify-center rounded-xl bg-zinc-800 text-white">
              <FolderKanban className="h-7 w-7" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold text-zinc-900">{currentProject.name}</h2>
                <Badge className="bg-violet-100 text-violet-700">{currentProject.code}</Badge>
              </div>
              <p className="text-zinc-600">Client: {currentProject.client}</p>
            </div>
          </div>
          <div className="text-right">
            <div className="flex items-center gap-2 text-sm text-zinc-500">
              <Clock className="h-4 w-4" />
              Deadline: {new Date(currentProject.deadline).toLocaleDateString()}
            </div>
            <div className="mt-2 flex items-center gap-3">
              <div className="text-right">
                <p className="text-2xl font-bold text-violet-600">{currentProject.progress}%</p>
                <p className="text-xs text-zinc-500">Complete</p>
              </div>
              <Progress value={currentProject.progress} className="w-32 h-2" />
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// FORMULA CARD
// ============================================================================

function FormulaCard({ formula }: { formula: ProjectFormula }) {
  const statusConfig = {
    draft: { color: "bg-zinc-100 text-zinc-700", icon: FileText },
    "in-review": { color: "bg-amber-100 text-amber-700", icon: AlertCircle },
    approved: { color: "bg-green-100 text-green-700", icon: CheckCircle2 },
    production: { color: "bg-violet-100 text-violet-700", icon: Target }
  }

  const config = statusConfig[formula.status]
  const StatusIcon = config.icon

  return (
    <Card className="group cursor-pointer transition-all hover:border-violet-300 hover:shadow-md">
      <CardContent className="p-4">
        <div className="flex items-start justify-between">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-violet-100">
              <FlaskConical className="h-5 w-5 text-violet-600" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="font-medium">{formula.name}</h3>
                <Badge variant="outline" className="text-xs font-mono">{formula.version}</Badge>
              </div>
              <p className="text-sm text-zinc-500 font-mono">{formula.code}</p>
            </div>
          </div>
          <Badge className={cn("gap-1", config.color)}>
            <StatusIcon className="h-3 w-3" />
            {formula.status.replace("-", " ")}
          </Badge>
        </div>

        <div className="mt-4">
          <div className="flex items-center justify-between text-sm mb-1">
            <span className="text-zinc-500">Progress</span>
            <span className="font-medium">{formula.progress}%</span>
          </div>
          <Progress value={formula.progress} className="h-1.5" />
        </div>

        <div className="mt-3 flex items-center justify-between text-xs text-zinc-500">
          <div className="flex items-center gap-1">
            <GitBranch className="h-3 w-3" />
            {formula.trialCount} trials
          </div>
          <div className="flex items-center gap-1">
            <Clock className="h-3 w-3" />
            {formula.lastModified}
          </div>
          <div className="flex items-center gap-1">
            <Users className="h-3 w-3" />
            {formula.author}
          </div>
        </div>

        <div className="mt-3 flex flex-wrap gap-1">
          {formula.tags.map(tag => (
            <Badge key={tag} variant="secondary" className="text-xs">
              {tag}
            </Badge>
          ))}
        </div>

        <div className="mt-3 flex gap-2 opacity-0 transition-opacity group-hover:opacity-100">
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <Eye className="h-3 w-3" />
            Open
          </Button>
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <GitBranch className="h-3 w-3" />
            Branch
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// PROJECT TEMPLATES
// ============================================================================

function ProjectTemplates() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Layers className="h-5 w-5 text-purple-600" />
            <CardTitle className="text-base">Project Templates</CardTitle>
          </div>
          <Button size="sm" variant="ghost" className="gap-1 text-xs">
            View All <ChevronRight className="h-3 w-3" />
          </Button>
        </div>
        <CardDescription>Reusable components for this project</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {projectTemplates.map(template => (
          <div
            key={template.id}
            className="flex items-center justify-between rounded-lg border border-zinc-200 p-3 hover:bg-zinc-50 cursor-pointer"
          >
            <div>
              <p className="font-medium text-sm">{template.name}</p>
              <p className="text-xs text-zinc-500">{template.description}</p>
            </div>
            <div className="text-right">
              <Badge variant="outline" className="text-xs">{template.category}</Badge>
              <p className="text-xs text-zinc-400 mt-1">Used {template.usageCount}x</p>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// RECENT ACTIVITY
// ============================================================================

function RecentActivity() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Clock className="h-5 w-5 text-green-600" />
          <CardTitle className="text-base">Recent Activity</CardTitle>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        {recentActivity.map((activity, i) => (
          <div key={i} className="flex items-center gap-3 text-sm">
            <div className="flex h-8 w-8 items-center justify-center rounded-full bg-zinc-100">
              <span className="text-xs font-medium">{activity.user.split(" ").map(n => n[0]).join("")}</span>
            </div>
            <div className="flex-1">
              <p>
                <span className="font-medium">{activity.user}</span>
                {" "}{activity.action.toLowerCase()}{" "}
                <span className="text-violet-600">{activity.item}</span>
              </p>
              <p className="text-xs text-zinc-400">{activity.time}</p>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// QUICK STATS
// ============================================================================

function QuickStats() {
  const stats = [
    { label: "Total Formulas", value: projectFormulas.length, icon: FlaskConical, color: "bg-violet-100 text-violet-600" },
    { label: "In Review", value: projectFormulas.filter(f => f.status === "in-review").length, icon: AlertCircle, color: "bg-amber-100 text-amber-600" },
    { label: "Approved", value: projectFormulas.filter(f => f.status === "approved").length, icon: CheckCircle2, color: "bg-green-100 text-green-600" },
    { label: "In Production", value: projectFormulas.filter(f => f.status === "production").length, icon: Target, color: "bg-purple-100 text-purple-600" }
  ]

  return (
    <div className="grid gap-4 md:grid-cols-4">
      {stats.map(stat => (
        <Card key={stat.label}>
          <CardContent className="flex items-center gap-4 p-4">
            <div className={cn("flex h-12 w-12 items-center justify-center rounded-xl", stat.color)}>
              <stat.icon className="h-6 w-6" />
            </div>
            <div>
              <p className="text-2xl font-bold">{stat.value}</p>
              <p className="text-sm text-zinc-500">{stat.label}</p>
            </div>
          </CardContent>
        </Card>
      ))}
    </div>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function ProjectLibraryPage() {
  const [searchTerm, setSearchTerm] = useState("")
  const [statusFilter, setStatusFilter] = useState<string>("all")

  const filteredFormulas = projectFormulas.filter(formula => {
    const matchesSearch = formula.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         formula.code.toLowerCase().includes(searchTerm.toLowerCase())
    const matchesStatus = statusFilter === "all" || formula.status === statusFilter
    return matchesSearch && matchesStatus
  })

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Project Library</h1>
            <p className="text-zinc-500">Formulas and templates for your current project</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Formula
          </Button>
        </div>

        {/* Project Header */}
        <ProjectHeader />

        {/* Quick Stats */}
        <QuickStats />

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="lg:col-span-2 space-y-4">
            {/* Search & Filters */}
            <div className="flex items-center gap-4">
              <div className="relative flex-1">
                <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
                <Input
                  placeholder="Search formulas..."
                  className="pl-9"
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </div>
              <select
                className="rounded-md border border-zinc-200 px-3 py-2 text-sm"
                value={statusFilter}
                onChange={(e) => setStatusFilter(e.target.value)}
              >
                <option value="all">All Status</option>
                <option value="draft">Draft</option>
                <option value="in-review">In Review</option>
                <option value="approved">Approved</option>
                <option value="production">Production</option>
              </select>
              <Button variant="outline" size="icon">
                <Filter className="h-4 w-4" />
              </Button>
            </div>

            {/* Formula Grid */}
            <div className="grid gap-4 sm:grid-cols-2">
              {filteredFormulas.map(formula => (
                <FormulaCard key={formula.id} formula={formula} />
              ))}
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            <ProjectTemplates />
            <RecentActivity />
          </div>
        </div>
      </div>
    </div>
  )
}
