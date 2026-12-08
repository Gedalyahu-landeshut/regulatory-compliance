"use client"

import { useState, createContext, useContext } from "react"
import Link from "next/link"
import { notFound } from "next/navigation"
import {
  ArrowLeft,
  Calendar,
  Users,
  AlertTriangle,
  CheckCircle2,
  Clock,
  TrendingUp,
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
  ChevronRight,
  MoreHorizontal,
  Plus,
  Edit3,
  MessageSquare,
  Circle
} from "lucide-react"
import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"
import { Progress } from "@/shared/ui/progress"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import {
  getProjectById,
  getProjectFormulas,
  getProjectMilestones,
  getProjectActivities,
  type Project,
  type Formula,
  type Milestone,
  type Activity as ActivityType
} from "../lib/mock-data"

// ============================================================================
// PROJECT CONTEXT
// ============================================================================

interface ProjectContextType {
  project: Project
  formulas: Formula[]
  milestones: Milestone[]
  activities: ActivityType[]
}

const ProjectContext = createContext<ProjectContextType | null>(null)

function useProject() {
  const context = useContext(ProjectContext)
  if (!context) {
    throw new Error("useProject must be used within ProjectProvider")
  }
  return context
}

// ============================================================================
// PROJECT HEADER
// ============================================================================

function ProjectHeader() {
  const { project, formulas } = useProject()
  const daysToLaunch = Math.ceil((new Date(project.launchDate).getTime() - new Date().getTime()) / (1000 * 60 * 60 * 24))
  const budgetUsed = (project.spent / project.budget) * 100
  const isUrgent = daysToLaunch <= 60

  return (
    <div className="space-y-4">
      {/* Breadcrumb */}
      <div className="flex items-center gap-2 text-sm text-zinc-500">
        <Link href="/projects">
          <Button variant="ghost" size="sm" className="gap-1 -ml-2 text-zinc-600 hover:text-zinc-900">
            <ArrowLeft className="h-4 w-4" />
            Projects
          </Button>
        </Link>
        <ChevronRight className="h-4 w-4" />
        <span>{project.brand.name}</span>
        <ChevronRight className="h-4 w-4" />
        <span className="text-zinc-900 font-medium">{project.code}</span>
      </div>

      {/* Main Header */}
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-4">
          <div className="h-14 w-14 rounded-lg bg-violet-600 flex items-center justify-center text-white font-semibold text-lg">
            {project.brand.logo}
          </div>
          <div>
            <div className="flex items-center gap-3">
              <h1 className="text-xl font-semibold text-zinc-900">{project.name}</h1>
              <span className="text-xs text-zinc-500 border border-zinc-200 rounded px-2 py-0.5">New Product</span>
              <span className="text-xs text-zinc-700 bg-zinc-100 rounded px-2 py-0.5">Development</span>
            </div>
            <p className="text-sm text-zinc-500 mt-1 max-w-2xl">{project.description}</p>
            <div className="flex items-center gap-4 mt-2 text-xs text-zinc-500">
              <span>Client: <span className="text-zinc-700 font-medium">{project.client.name}</span></span>
              <span className="text-zinc-300">|</span>
              <span>Code: <span className="font-mono text-zinc-700">{project.code}</span></span>
            </div>
          </div>
        </div>

        <div className="flex gap-2">
          <Button variant="outline" className="gap-2 border-zinc-200 text-zinc-700">
            <Edit3 className="h-4 w-4" />
            Edit
          </Button>
          <Button className="gap-2 bg-violet-600 hover:bg-violet-700">
            <Plus className="h-4 w-4" />
            New Formula
          </Button>
        </div>
      </div>

      {/* Metrics Bar */}
      <div className="grid grid-cols-6 gap-3">
        <Card className="border-zinc-200">
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Formulas</p>
                <p className="text-lg font-semibold text-zinc-900">{formulas.length}</p>
              </div>
              <FlaskConical className="h-4 w-4 text-violet-500" />
            </div>
          </CardContent>
        </Card>

        <Card className={cn("border-zinc-200", isUrgent && "border-zinc-900")}>
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Days to Launch</p>
                <p className={cn("text-lg font-semibold", isUrgent ? "text-zinc-900" : "text-zinc-700")}>{daysToLaunch}</p>
              </div>
              <Calendar className={cn("h-4 w-4", isUrgent ? "text-zinc-900" : "text-zinc-400")} />
            </div>
          </CardContent>
        </Card>

        <Card className="border-zinc-200">
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Success Rate</p>
                <p className="text-lg font-semibold text-zinc-900">{project.kpis.stabilityPassRate}%</p>
              </div>
              <Target className="h-4 w-4 text-violet-500" />
            </div>
          </CardContent>
        </Card>

        <Card className="border-zinc-200">
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Natural Index</p>
                <p className="text-lg font-semibold text-zinc-900">{project.kpis.naturalIndex}%</p>
              </div>
              <Leaf className="h-4 w-4 text-violet-500" />
            </div>
          </CardContent>
        </Card>

        <Card className="border-zinc-200">
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Clean Score</p>
                <p className="text-lg font-semibold text-zinc-900">{project.kpis.cleanBeautyScore}</p>
              </div>
              <Award className="h-4 w-4 text-violet-500" />
            </div>
          </CardContent>
        </Card>

        <Card className={cn("border-zinc-200", budgetUsed > 90 && "border-zinc-400")}>
          <CardContent className="p-3">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Budget Used</p>
                <p className="text-lg font-semibold text-zinc-900">{Math.round(budgetUsed)}%</p>
              </div>
              <DollarSign className="h-4 w-4 text-zinc-400" />
            </div>
          </CardContent>
        </Card>
      </div>
    </div>

  )
}

// ============================================================================
// FORMULA PIPELINE
// ============================================================================

function FormulaPipeline() {
  const { formulas } = useProject()
  const statusLabels: Record<string, string> = {
    development: "Development",
    stability: "Stability",
    "scale-up": "Scale-Up",
    approved: "Approved",
  }

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <CardTitle className="text-sm font-medium text-zinc-900">Formula Pipeline</CardTitle>
          <Button size="sm" variant="outline" className="gap-1 h-7 text-xs border-zinc-200">
            <Plus className="h-3 w-3" />
            Add
          </Button>
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-2">
          {formulas.map(formula => (
            <div
              key={formula.id}
              className="flex items-center justify-between p-3 rounded-lg border border-zinc-200 hover:bg-zinc-50 transition-colors cursor-pointer"
            >
              <div className="flex items-center gap-3">
                <div className="h-8 w-8 rounded bg-violet-100 flex items-center justify-center">
                  <Beaker className="h-4 w-4 text-violet-600" />
                </div>
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-medium text-zinc-900">{formula.name}</span>
                    <span className="font-mono text-[10px] text-zinc-400">{formula.version}</span>
                    {formula.lead && (
                      <span className="text-[10px] font-medium text-violet-700 bg-violet-100 rounded px-1.5 py-0.5">LEAD</span>
                    )}
                  </div>
                  <div className="flex items-center gap-2 text-[11px] text-zinc-500">
                    <span className="font-mono">{formula.code}</span>
                    <span>•</span>
                    <span>{formula.trials} trials</span>
                    {formula.stabilityStatus && (
                      <>
                        <span>•</span>
                        <span className={formula.stabilityStatus.includes("Pass") ? "text-zinc-900 font-medium" : ""}>
                          {formula.stabilityStatus}
                        </span>
                      </>
                    )}
                  </div>
                </div>
              </div>

              <div className="flex items-center gap-3">
                <span className="text-xs text-zinc-600">{formula.naturalIndex}%</span>
                <span className="text-xs text-zinc-700 bg-zinc-100 rounded px-2 py-0.5">{statusLabels[formula.status]}</span>
                <Button variant="ghost" size="icon" className="h-7 w-7">
                  <MoreHorizontal className="h-4 w-4 text-zinc-400" />
                </Button>
              </div>
            </div>
          ))}
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MILESTONES TIMELINE
// ============================================================================

function MilestonesTimeline() {
  const { milestones } = useProject()

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-zinc-900">Milestones</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="relative">
          <div className="absolute left-3 top-0 bottom-0 w-px bg-zinc-200" />

          <div className="space-y-3">
            {milestones.map((milestone) => {
              const isCompleted = milestone.status === "completed"
              const isInProgress = milestone.status === "in-progress"

              return (
                <div key={milestone.id} className="flex items-start gap-3 relative">
                  <div className={cn(
                    "h-6 w-6 rounded-full flex items-center justify-center z-10 border-2",
                    isCompleted ? "bg-violet-600 border-violet-600" :
                      isInProgress ? "bg-white border-violet-600" : "bg-white border-zinc-300"
                  )}>
                    {isCompleted ? (
                      <CheckCircle2 className="h-3 w-3 text-white" />
                    ) : isInProgress ? (
                      <Circle className="h-2 w-2 fill-violet-600 text-violet-600" />
                    ) : (
                      <Circle className="h-2 w-2 text-zinc-300" />
                    )}
                  </div>

                  <div className="flex-1 pb-3">
                    <div className="flex items-center justify-between">
                      <p className={cn(
                        "text-sm",
                        isCompleted ? "text-zinc-500" :
                          isInProgress ? "text-zinc-900 font-medium" : "text-zinc-700"
                      )}>
                        {milestone.title}
                      </p>
                      <span className={cn(
                        "text-[11px]",
                        isCompleted ? "text-zinc-400" :
                          isInProgress ? "text-zinc-900" : "text-zinc-500"
                      )}>
                        {new Date(milestone.date).toLocaleDateString("en-US", { month: "short", day: "numeric" })}
                      </span>
                    </div>
                  </div>
                </div>
              )
            })}
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// TEAM WORKLOAD
// ============================================================================

function TeamWorkload() {
  const { project } = useProject()

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <CardTitle className="text-sm font-medium text-zinc-900">Team</CardTitle>
          <Button size="sm" variant="ghost" className="gap-1 h-6 text-[11px] text-zinc-500">
            Manage <ChevronRight className="h-3 w-3" />
          </Button>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        {project.team.map(member => (
          <div key={member.id} className="flex items-center gap-3">
            <Avatar className="h-8 w-8">
              <AvatarFallback className="text-[10px] bg-zinc-200 text-zinc-600">
                {member.name.split(' ').map(n => n[0]).join('')}
              </AvatarFallback>
            </Avatar>
            <div className="flex-1">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-xs font-medium text-zinc-900">{member.name}</p>
                  <p className="text-[11px] text-zinc-500">{member.role}</p>
                </div>
                <span className={cn(
                  "text-xs font-medium",
                  member.workload > 80 ? "text-zinc-900" : "text-zinc-500"
                )}>
                  {member.workload}%
                </span>
              </div>
              <div className="h-1 bg-zinc-100 rounded-full mt-1.5 overflow-hidden">
                <div
                  className={cn("h-full rounded-full", member.workload > 80 ? "bg-violet-600" : "bg-violet-400")}
                  style={{ width: `${member.workload}%` }}
                />
              </div>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// RISKS PANEL
// ============================================================================

function RisksPanel() {
  const { project } = useProject()

  return (
    <Card className={cn("border-zinc-200", project.risks.length > 0 && "border-zinc-400")}>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <CardTitle className="text-sm font-medium text-zinc-900">Risks & Issues</CardTitle>
          {project.risks.length > 0 && (
            <span className="text-xs font-medium text-zinc-700 bg-zinc-200 rounded px-1.5 py-0.5">{project.risks.length}</span>
          )}
        </div>
      </CardHeader>
      <CardContent>
        {project.risks.length > 0 ? (
          <div className="space-y-2">
            {project.risks.map(risk => (
              <div key={risk.id} className="p-3 rounded-lg bg-zinc-50 border border-zinc-200">
                <div className="flex items-start justify-between">
                  <div>
                    <div className="flex items-center gap-2">
                      <p className="text-sm font-medium text-zinc-900">{risk.title}</p>
                      <span className={cn(
                        "text-[10px] px-1.5 py-0.5 rounded border",
                        risk.severity === "high" ? "border-zinc-900 text-zinc-900" : "border-zinc-300 text-zinc-600"
                      )}>
                        {risk.severity}
                      </span>
                    </div>
                    <p className="text-[11px] text-zinc-500 mt-1">
                      <span className="font-medium">Mitigation:</span> {risk.mitigation}
                    </p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="text-center py-6 text-zinc-500">
            <Shield className="h-6 w-6 mx-auto mb-2 text-zinc-300" />
            <p className="text-xs">No risks identified</p>
          </div>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// RECENT ACTIVITY
// ============================================================================

function RecentActivity() {
  const { activities } = useProject()
  const typeIcons: Record<string, any> = {
    formula: Beaker,
    test: TestTube2,
    document: FileText,
    trial: GitBranch,
    comment: MessageSquare,
  }

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-zinc-900">Activity</CardTitle>
      </CardHeader>
      <CardContent>
        <div className="space-y-3">
          {activities.map(activity => {
            const Icon = typeIcons[activity.type] || Activity
            return (
              <div key={activity.id} className="flex items-start gap-3">
                <div className="h-7 w-7 rounded-full bg-zinc-100 flex items-center justify-center flex-shrink-0">
                  <Icon className="h-3.5 w-3.5 text-zinc-500" />
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-xs text-zinc-700">
                    <span className="font-medium text-zinc-900">{activity.user}</span>
                    {" "}{activity.action}{" "}
                    <span className="text-zinc-900">{activity.target}</span>
                  </p>
                  <p className="text-[11px] text-zinc-400">{activity.time}</p>
                </div>
              </div>
            )
          })}
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// KPI DETAILS
// ============================================================================

function KPIDetails() {
  const { project } = useProject()
  const trialsEfficiency = Math.round((project.kpis.avgTrialsIndustry / project.kpis.trialsToApproval) * 100)

  return (
    <Card className="border-zinc-200">
      <CardHeader className="pb-2">
        <CardTitle className="text-sm font-medium text-zinc-900">Performance</CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Trials Efficiency */}
        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-zinc-600">Trials to Approval</span>
            <div className="flex items-center gap-2">
              <span className="font-semibold text-zinc-900">{project.kpis.trialsToApproval}</span>
              <span className="text-zinc-400">(avg: {project.kpis.avgTrialsIndustry})</span>
            </div>
          </div>
          <div className="h-1.5 bg-zinc-100 rounded-full overflow-hidden">
            <div className="h-full bg-violet-600 rounded-full" style={{ width: `${Math.min(100, trialsEfficiency)}%` }} />
          </div>
          <p className="text-[11px] text-zinc-500">{trialsEfficiency - 100}% more efficient</p>
        </div>

        {/* Time to Market */}
        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="text-zinc-600">Time to Market</span>
            <div className="flex items-center gap-2">
              <span className="font-semibold text-zinc-900">{project.kpis.timeToMarket}d</span>
              <span className="text-zinc-400">(target: {project.kpis.targetTimeToMarket})</span>
            </div>
          </div>
          <div className="h-1.5 bg-zinc-100 rounded-full overflow-hidden">
            <div className="h-full bg-violet-500 rounded-full" style={{ width: `${(project.kpis.timeToMarket / project.kpis.targetTimeToMarket) * 100}%` }} />
          </div>
          <p className="text-[11px] text-zinc-500">{project.kpis.targetTimeToMarket - project.kpis.timeToMarket}d ahead of target</p>
        </div>

        {/* Cost per Formula */}
        <div className="p-3 rounded-lg bg-zinc-50 border border-zinc-200">
          <div className="flex items-center justify-between">
            <span className="text-xs text-zinc-600">Cost per Formula</span>
            <span className="text-sm font-semibold text-zinc-900">€{project.kpis.costPerFormula.toLocaleString()}</span>
          </div>
        </div>

        {/* Compliance Scores */}
        <div className="grid grid-cols-2 gap-2">
          <div className="p-3 rounded-lg bg-zinc-50 border border-zinc-200 text-center">
            <p className="text-lg font-semibold text-zinc-900">{project.kpis.naturalIndex}%</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Natural</p>
          </div>
          <div className="p-3 rounded-lg bg-zinc-50 border border-zinc-200 text-center">
            <p className="text-lg font-semibold text-zinc-900">{project.kpis.cleanBeautyScore}</p>
            <p className="text-[10px] text-zinc-500 uppercase tracking-wide">Clean</p>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

interface ProjectDetailPageProps {
  projectId: string
}

export default function ProjectDetailPage({ projectId }: ProjectDetailPageProps) {
  const [activeTab, setActiveTab] = useState("overview")

  // Load project data from shared mock data
  const project = getProjectById(projectId)

  // Handle project not found
  if (!project) {
    notFound()
  }

  // Load related data
  const formulas = getProjectFormulas(projectId)
  const milestones = getProjectMilestones(projectId)
  const activities = getProjectActivities(projectId)

  // Create context value
  const contextValue: ProjectContextType = {
    project,
    formulas,
    milestones,
    activities,
  }

  return (
    <ProjectContext.Provider value={contextValue}>
      <div className="min-h-screen bg-zinc-50">
        <div className="mx-auto max-w-[1600px] space-y-6 p-6">
          <ProjectHeader />

          <Tabs value={activeTab} onValueChange={setActiveTab}>
            <TabsList className="bg-white border border-zinc-200">
              <TabsTrigger value="overview">Overview</TabsTrigger>
              <TabsTrigger value="formulas">Formulas ({formulas.length})</TabsTrigger>
              <TabsTrigger value="trials">Trials</TabsTrigger>
              <TabsTrigger value="stability">Stability</TabsTrigger>
              <TabsTrigger value="documents">Documents</TabsTrigger>
            </TabsList>

            <TabsContent value="overview" className="mt-6">
              <div className="grid gap-6 xl:grid-cols-3">
                <div className="xl:col-span-2 space-y-4">
                  <FormulaPipeline />
                  <div className="grid gap-4 md:grid-cols-2">
                    <MilestonesTimeline />
                    <RisksPanel />
                  </div>
                </div>

                <div className="space-y-4">
                  <KPIDetails />
                  <TeamWorkload />
                  <RecentActivity />
                </div>
              </div>
            </TabsContent>

            <TabsContent value="formulas" className="mt-6">
              <FormulaPipeline />
            </TabsContent>

            <TabsContent value="trials" className="mt-6">
              <Card className="border-zinc-200">
                <CardContent className="p-12 text-center text-zinc-500">
                  <TestTube2 className="h-10 w-10 mx-auto mb-3 text-zinc-300" />
                  <p className="text-sm">Trial management coming soon</p>
                </CardContent>
              </Card>
            </TabsContent>

            <TabsContent value="stability" className="mt-6">
              <Card className="border-zinc-200">
                <CardContent className="p-12 text-center text-zinc-500">
                  <Timer className="h-10 w-10 mx-auto mb-3 text-zinc-300" />
                  <p className="text-sm">Stability tracking coming soon</p>
                </CardContent>
              </Card>
            </TabsContent>

            <TabsContent value="documents" className="mt-6">
              <Card className="border-zinc-200">
                <CardContent className="p-12 text-center text-zinc-500">
                  <FileText className="h-10 w-10 mx-auto mb-3 text-zinc-300" />
                  <p className="text-sm">Document management coming soon</p>
                </CardContent>
              </Card>
            </TabsContent>
          </Tabs>
        </div>
      </div>
    </ProjectContext.Provider>
  )
}
