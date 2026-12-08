"use client"

import { useState } from "react"
import {
  Globe,
  Map,
  AlertTriangle,
  CheckCircle2,
  Clock,
  Sparkles,
  Brain,
  Search,
  Filter,
  ArrowRight,
  ExternalLink,
  Newspaper,
  TrendingUp,
  Shield,
  RefreshCw,
  Beaker,
  ChevronRight,
  ChevronDown,
  Wand2,
  X
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockRegulatoryAnalysis, mockFormulas, mockRawMaterials } from "../../../lib/mock-data"
import type { RegulatoryAnalysis, RegionCompliance, RegulatoryIssue, RegulatoryRecommendation, Region } from "../../../types"

// ============================================================================
// WORLD MAP (Simplified Interactive)
// ============================================================================

function InteractiveWorldMap({ analysis, onSelectRegion }: {
  analysis: RegulatoryAnalysis
  onSelectRegion: (region: Region | null) => void
}) {
  const [hoveredRegion, setHoveredRegion] = useState<string | null>(null)

  // Region markers calibrated to match the simplified SVG continent shapes
  // SVG viewBox is 1000x500, positions are percentages of the container
  const regions = [
    { code: 'EU', name: 'European Union', flag: '🇪🇺', x: 49, y: 26 },      // Europe continent center
    { code: 'US', name: 'United States', flag: '🇺🇸', x: 17, y: 32 },      // North America (USA area)
    { code: 'CN', name: 'China', flag: '🇨🇳', x: 77, y: 36 },              // Asia (China area)
    { code: 'JP', name: 'Japan', flag: '🇯🇵', x: 94, y: 36 },              // Japan island
    { code: 'KR', name: 'South Korea', flag: '🇰🇷', x: 86, y: 40 },        // Asia (Korea area)
    { code: 'BR', name: 'Brazil', flag: '🇧🇷', x: 29, y: 86 },             // South America center
    { code: 'IN', name: 'India', flag: '🇮🇳', x: 68, y: 62 },              // Asia (India area)
    { code: 'AU', name: 'Australia', flag: '🇦🇺', x: 91, y: 86 },          // Australia center
  ]

  const getRegionStatus = (code: string) => {
    const region = analysis.regions.find(r => r.region.code === code)
    return region?.status || 'pending'
  }

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'compliant': return 'bg-green-500 border-green-600 shadow-green-500/50'
      case 'warning': return 'bg-amber-500 border-amber-600 shadow-amber-500/50'
      case 'non-compliant': return 'bg-red-500 border-red-600 shadow-red-500/50'
      default: return 'bg-slate-400 border-slate-500 shadow-slate-400/50'
    }
  }

  return (
    <Card className="overflow-hidden">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Globe className="h-5 w-5 text-violet-600" />
          <CardTitle>Global Compliance Status</CardTitle>
        </div>
        <CardDescription>Click a region to see detailed compliance information</CardDescription>
      </CardHeader>
      <CardContent className="p-0">
        {/* High-fidelity world map visualization */}
        <div className="relative h-[400px] bg-gradient-to-b from-sky-50 via-blue-50 to-cyan-50 overflow-hidden">
          {/* Ocean texture pattern */}
          <div className="absolute inset-0 opacity-30">
            <svg className="h-full w-full">
              <defs>
                <pattern id="oceanPattern" width="100" height="100" patternUnits="userSpaceOnUse">
                  <circle cx="25" cy="25" r="1" fill="#93c5fd" opacity="0.5" />
                  <circle cx="75" cy="75" r="1" fill="#93c5fd" opacity="0.5" />
                  <circle cx="50" cy="50" r="0.5" fill="#bfdbfe" opacity="0.3" />
                </pattern>
              </defs>
              <rect width="100%" height="100%" fill="url(#oceanPattern)" />
            </svg>
          </div>

          {/* Clean World Map SVG - Simple continent shapes */}
          <svg
            className="absolute inset-0 h-full w-full"
            viewBox="0 0 1000 500"
            preserveAspectRatio="xMidYMid meet"
          >
            <defs>
              {/* Land gradient - subtle earth tones */}
              <linearGradient id="landGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                <stop offset="0%" stopColor="#d4d4d8" />
                <stop offset="100%" stopColor="#a1a1aa" />
              </linearGradient>
              {/* Subtle shadow for depth */}
              <filter id="landShadow" x="-5%" y="-5%" width="110%" height="110%">
                <feDropShadow dx="2" dy="3" stdDeviation="3" floodColor="#000" floodOpacity="0.2"/>
              </filter>
            </defs>

            <g fill="url(#landGradient)" stroke="#71717a" strokeWidth="1" filter="url(#landShadow)">

              {/* ==================== NORTH AMERICA ==================== */}
              {/* Single unified shape for North America (Canada, USA, Mexico, Central America) */}
              <path d="
                M 50,95
                C 60,80 90,70 120,65
                C 160,58 200,55 240,58
                C 280,55 310,60 340,75
                L 330,95
                C 310,100 285,108 260,112
                L 280,120
                C 290,125 295,135 292,150
                C 288,165 275,178 260,188
                L 250,195
                C 255,210 258,230 255,245
                L 245,260
                C 235,255 228,240 225,225
                L 220,200
                C 200,195 175,195 150,200
                C 120,205 100,215 90,235
                C 85,250 88,265 100,280
                L 120,290
                C 135,305 150,320 160,340
                L 155,355
                C 145,350 130,340 120,325
                C 100,300 80,280 70,255
                C 55,220 50,180 55,145
                C 52,125 48,110 50,95
                Z
              " />

              {/* Greenland */}
              <path d="
                M 340,40
                C 360,35 385,38 405,50
                C 420,62 425,80 420,100
                C 412,120 395,135 370,140
                C 345,142 325,130 315,110
                C 308,90 315,65 330,50
                C 333,45 337,42 340,40
                Z
              " />

              {/* ==================== SOUTH AMERICA ==================== */}
              {/* Single unified shape for South America */}
              <path d="
                M 200,345
                C 230,330 270,325 310,330
                C 350,335 380,350 395,380
                C 408,410 405,445 390,475
                C 370,505 340,525 305,535
                C 270,542 235,535 210,515
                C 190,495 180,470 180,440
                C 175,410 180,380 195,355
                L 200,345
                Z
              " />

              {/* ==================== EUROPE ==================== */}
              {/* Single unified shape for Europe (including British Isles) */}
              <path d="
                M 440,75
                C 455,68 475,65 495,68
                C 520,65 545,70 565,85
                C 580,100 585,120 580,140
                C 575,160 560,175 540,185
                C 520,192 495,195 475,190
                C 455,192 438,200 425,215
                C 415,200 420,180 430,165
                C 425,155 415,145 415,130
                C 418,110 430,95 445,85
                L 440,75
                Z
              " />

              {/* ==================== AFRICA ==================== */}
              {/* Single unified shape for Africa */}
              <path d="
                M 430,215
                C 470,205 520,208 565,220
                C 600,232 625,255 635,290
                C 645,330 640,375 620,415
                C 595,455 555,480 510,490
                C 465,495 420,480 390,450
                C 365,420 355,380 360,340
                C 358,305 370,270 395,245
                C 405,232 418,222 430,215
                Z
              " />

              {/* ==================== ASIA ==================== */}
              {/* Single unified shape for Asia (Russia + Central + East + South Asia) */}
              <path d="
                M 580,55
                C 640,45 720,40 800,48
                C 870,55 930,70 970,100
                C 990,130 985,170 960,205
                C 940,235 905,260 865,280
                C 830,295 790,310 750,330
                C 720,350 695,380 680,415
                C 665,395 645,370 640,340
                C 630,310 635,275 655,250
                C 640,240 620,225 610,205
                C 595,180 590,150 600,120
                C 585,105 575,85 580,65
                L 580,55
                Z
              " />

              {/* Japan (separate island) */}
              <path d="
                M 920,140
                C 935,130 955,135 965,150
                C 975,170 970,195 955,215
                C 940,230 918,235 905,225
                C 895,210 900,185 915,165
                C 918,155 920,145 920,140
                Z
              " />

              {/* ==================== AUSTRALIA ==================== */}
              {/* Single unified shape for Australia */}
              <path d="
                M 820,355
                C 860,340 910,345 950,365
                C 985,385 1005,420 1000,460
                C 995,495 970,520 935,530
                C 895,540 850,530 820,505
                C 790,480 775,445 785,410
                C 792,380 805,360 820,355
                Z
              " />

            </g>
          </svg>

          {/* Animated region markers with pulse effect */}
          {regions.map((region) => {
            const status = getRegionStatus(region.code)
            const regionData = analysis.regions.find(r => r.region.code === region.code)
            const issueCount = regionData?.issues.length || 0

            return (
              <TooltipProvider key={region.code}>
                <Tooltip>
                  <TooltipTrigger asChild>
                    <button
                      className={cn(
                        "absolute flex h-11 w-11 -translate-x-1/2 -translate-y-1/2 items-center justify-center rounded-full border-2 shadow-lg transition-all duration-300 hover:scale-125 hover:z-20",
                        getStatusColor(status),
                        hoveredRegion === region.code && "scale-125 z-20",
                        status === 'non-compliant' && "animate-pulse"
                      )}
                      style={{ left: `${region.x}%`, top: `${region.y}%` }}
                      onMouseEnter={() => setHoveredRegion(region.code)}
                      onMouseLeave={() => setHoveredRegion(null)}
                      onClick={() => onSelectRegion(region)}
                    >
                      <span className="text-lg drop-shadow-sm">{region.flag}</span>
                      {issueCount > 0 && (
                        <span className="absolute -right-1 -top-1 flex h-5 w-5 items-center justify-center rounded-full bg-red-600 text-xs font-bold text-white shadow-md ring-2 ring-white">
                          {issueCount}
                        </span>
                      )}
                    </button>
                  </TooltipTrigger>
                  <TooltipContent className="max-w-xs" side="top">
                    <div className="space-y-1.5">
                      <p className="font-semibold">{region.name}</p>
                      <div className="flex items-center gap-2">
                        <span className={cn(
                          "inline-block h-2 w-2 rounded-full",
                          status === 'compliant' ? 'bg-green-500' :
                            status === 'warning' ? 'bg-amber-500' :
                              status === 'non-compliant' ? 'bg-red-500' : 'bg-zinc-400'
                        )} />
                        <p className={cn(
                          "text-sm font-medium capitalize",
                          status === 'compliant' ? 'text-green-600' :
                            status === 'warning' ? 'text-amber-600' :
                              status === 'non-compliant' ? 'text-red-600' : 'text-zinc-500'
                        )}>
                          {status.replace('-', ' ')}
                        </p>
                      </div>
                      {issueCount > 0 && (
                        <p className="text-xs text-red-600 font-medium">{issueCount} issue{issueCount !== 1 ? 's' : ''} found</p>
                      )}
                      <p className="text-xs text-zinc-400">Click for details</p>
                    </div>
                  </TooltipContent>
                </Tooltip>
              </TooltipProvider>
            )
          })}
        </div>

        {/* Enhanced Legend */}
        <div className="flex items-center justify-center gap-8 border-t border-zinc-200 bg-white/90 backdrop-blur-sm p-4">
          <div className="flex items-center gap-2">
            <div className="h-3.5 w-3.5 rounded-full bg-green-500 shadow-sm shadow-green-500/50" />
            <span className="text-sm text-zinc-700 font-medium">Compliant</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="h-3.5 w-3.5 rounded-full bg-amber-500 shadow-sm shadow-amber-500/50" />
            <span className="text-sm text-zinc-700 font-medium">Warning</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="h-3.5 w-3.5 rounded-full bg-red-500 shadow-sm shadow-red-500/50 animate-pulse" />
            <span className="text-sm text-zinc-700 font-medium">Non-Compliant</span>
          </div>
          <div className="flex items-center gap-2">
            <div className="h-3.5 w-3.5 rounded-full bg-slate-400 shadow-sm" />
            <span className="text-sm text-zinc-700 font-medium">Not Analyzed</span>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// REGULATION NEWS FEED
// ============================================================================

function RegulationNewsFeed() {
  const news = [
    {
      id: 1,
      title: 'EU updates fragrance allergen labeling requirements',
      summary: 'New threshold limits for 26 allergens effective January 2025',
      region: { code: 'EU', flag: '🇪🇺' },
      date: new Date('2024-11-15'),
      impact: 'high',
      affectedFormulas: 12
    },
    {
      id: 2,
      title: 'China NMPA publishes new cosmetic ingredient catalog',
      summary: '50 new ingredients added to positive list',
      region: { code: 'CN', flag: '🇨🇳' },
      date: new Date('2024-11-10'),
      impact: 'medium',
      affectedFormulas: 3
    },
    {
      id: 3,
      title: 'California Proposition 65 adds new warning requirements',
      summary: 'Updated labeling for products containing certain ingredients',
      region: { code: 'US', flag: '🇺🇸' },
      date: new Date('2024-11-08'),
      impact: 'low',
      affectedFormulas: 1
    }
  ]

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Newspaper className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">Regulation Watch</CardTitle>
        </div>
        <CardDescription>Recent regulatory changes affecting your formulas</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        {news.map(item => (
          <div key={item.id} className="rounded-lg border border-zinc-200 bg-white p-3 hover:border-zinc-300 cursor-pointer transition-colors">
            <div className="flex items-start gap-3">
              <span className="text-xl">{item.region.flag}</span>
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2">
                  <p className="text-sm font-medium line-clamp-1">{item.title}</p>
                  <Badge className={cn(
                    "text-xs",
                    item.impact === 'high' ? 'bg-red-100 text-red-700' :
                      item.impact === 'medium' ? 'bg-amber-100 text-amber-700' :
                        'bg-green-100 text-green-700'
                  )}>
                    {item.impact}
                  </Badge>
                </div>
                <p className="text-xs text-zinc-500 mt-0.5 line-clamp-1">{item.summary}</p>
                <div className="flex items-center justify-between mt-2">
                  <span className="text-xs text-zinc-400">
                    {item.date.toLocaleDateString()}
                  </span>
                  {item.affectedFormulas > 0 && (
                    <span className="text-xs text-red-600">
                      {item.affectedFormulas} formulas affected
                    </span>
                  )}
                </div>
              </div>
              <ExternalLink className="h-4 w-4 text-zinc-400 flex-shrink-0" />
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// REFORMULATION WIZARD
// ============================================================================

function ReformulationWizard({ issue, onClose }: { issue: RegulatoryIssue; onClose: () => void }) {
  const alternatives = [
    { name: 'Sodium Benzoate + Potassium Sorbate', naturalOrigin: 100, cost: 6.20, compatibility: 95 },
    { name: 'Ethylhexylglycerin + Phenethyl Alcohol', naturalOrigin: 80, cost: 12.50, compatibility: 88 },
    { name: 'Lactobacillus Ferment', naturalOrigin: 100, cost: 25.00, compatibility: 75 },
  ]

  return (
    <Card className="border-purple-200 bg-gradient-to-br from-purple-50 to-violet-50">
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Wand2 className="h-5 w-5 text-purple-600" />
            <CardTitle className="text-base">Reformulation Wizard</CardTitle>
          </div>
          <Button variant="ghost" size="icon" onClick={onClose}>
            <X className="h-4 w-4" />
          </Button>
        </div>
        <CardDescription>
          AI-suggested alternatives to fix: {issue.issue}
        </CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        <div className="rounded-lg bg-white/50 p-2 text-sm">
          <span className="text-zinc-600">Replacing: </span>
          <span className="font-medium">{issue.ingredient.inciName}</span>
        </div>

        <div className="space-y-2">
          {alternatives.map((alt, i) => (
            <div key={i} className="rounded-lg border border-white bg-white p-3 hover:border-purple-200 cursor-pointer transition-colors">
              <div className="flex items-center justify-between">
                <div>
                  <p className="font-medium text-sm">{alt.name}</p>
                  <div className="flex items-center gap-4 mt-1 text-xs text-zinc-500">
                    <span>Natural: {alt.naturalOrigin}%</span>
                    <span>Cost: €{alt.cost.toFixed(2)}/kg</span>
                    <span>Compatibility: {alt.compatibility}%</span>
                  </div>
                </div>
                <Button size="sm" variant="outline" className="gap-1">
                  <Sparkles className="h-3 w-3" />
                  Apply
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
// REGION DETAIL PANEL
// ============================================================================

function RegionDetailPanel({ compliance, onClose, onOpenWizard }: {
  compliance: RegionCompliance
  onClose: () => void
  onOpenWizard: (issue: RegulatoryIssue) => void
}) {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <span className="text-2xl">{compliance.region.flag}</span>
            <div>
              <CardTitle>{compliance.region.name}</CardTitle>
              <Badge className={cn(
                "mt-1 capitalize",
                compliance.status === 'compliant' ? 'bg-green-100 text-green-700' :
                  compliance.status === 'warning' ? 'bg-amber-100 text-amber-700' :
                    'bg-red-100 text-red-700'
              )}>
                {compliance.status}
              </Badge>
            </div>
          </div>
          <Button variant="ghost" size="icon" onClick={onClose}>
            <X className="h-4 w-4" />
          </Button>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Issues */}
        {compliance.issues.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-red-700">
              <AlertTriangle className="h-4 w-4" />
              Compliance Issues
            </h4>
            <div className="space-y-2">
              {compliance.issues.map(issue => (
                <div key={issue.id} className="rounded-lg border border-red-200 bg-red-50 p-3">
                  <div className="flex items-start justify-between">
                    <div>
                      <p className="text-sm font-medium text-red-800">{issue.issue}</p>
                      <p className="text-xs text-red-600 mt-0.5">
                        {issue.ingredient.inciName} · {issue.regulation}
                      </p>
                    </div>
                    <Badge className={cn(
                      "text-xs",
                      issue.severity === 'high' ? 'bg-red-200 text-red-800' :
                        issue.severity === 'medium' ? 'bg-amber-200 text-amber-800' :
                          'bg-zinc-200 text-zinc-800'
                    )}>
                      {issue.severity}
                    </Badge>
                  </div>
                  <Button
                    size="sm"
                    variant="outline"
                    className="mt-2 gap-1 border-red-200 text-red-700 hover:bg-red-100"
                    onClick={() => onOpenWizard(issue)}
                  >
                    <Wand2 className="h-3 w-3" />
                    Fix with AI
                  </Button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Recommendations */}
        {compliance.recommendations.length > 0 && (
          <div>
            <h4 className="mb-2 flex items-center gap-2 text-sm font-medium text-violet-700">
              <Sparkles className="h-4 w-4" />
              Recommendations
            </h4>
            <div className="space-y-2">
              {compliance.recommendations.map(rec => (
                <div key={rec.id} className="rounded-lg border border-violet-200 bg-violet-50 p-3">
                  <p className="text-sm text-violet-800">{rec.suggestion}</p>
                </div>
              ))}
            </div>
          </div>
        )}

        {compliance.issues.length === 0 && compliance.recommendations.length === 0 && (
          <div className="flex flex-col items-center justify-center py-6 text-center">
            <CheckCircle2 className="mb-2 h-10 w-10 text-green-500" />
            <p className="font-medium text-green-700">Fully Compliant</p>
            <p className="text-sm text-zinc-500">No issues or recommendations for this region</p>
          </div>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function RegulatoryAnalysisPage() {
  const [selectedRegion, setSelectedRegion] = useState<Region | null>(null)
  const [wizardIssue, setWizardIssue] = useState<RegulatoryIssue | null>(null)
  const analysis = mockRegulatoryAnalysis[0]

  const selectedCompliance = selectedRegion
    ? analysis.regions.find(r => r.region.code === selectedRegion.code)
    : null

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Regulatory Analysis</h1>
            <p className="text-zinc-500">Global compliance checking for {analysis.formula.name}</p>
          </div>
          <Button className="gap-2">
            <RefreshCw className="h-4 w-4" />
            Re-Analyze
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <CheckCircle2 className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {analysis.regions.filter(r => r.status === 'compliant').length}
                </p>
                <p className="text-sm text-zinc-500">Compliant Regions</p>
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
                  {analysis.regions.filter(r => r.status === 'warning').length}
                </p>
                <p className="text-sm text-zinc-500">Warnings</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-red-100">
                <Shield className="h-6 w-6 text-red-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {analysis.regions.filter(r => r.status === 'non-compliant').length}
                </p>
                <p className="text-sm text-zinc-500">Non-Compliant</p>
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
                  {analysis.regions.reduce((acc, r) => acc + r.recommendations.length, 0)}
                </p>
                <p className="text-sm text-zinc-500">AI Suggestions</p>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="lg:col-span-2">
            <InteractiveWorldMap
              analysis={analysis}
              onSelectRegion={setSelectedRegion}
            />
          </div>
          <div className="space-y-6">
            {wizardIssue && (
              <ReformulationWizard
                issue={wizardIssue}
                onClose={() => setWizardIssue(null)}
              />
            )}

            {selectedCompliance && !wizardIssue && (
              <RegionDetailPanel
                compliance={selectedCompliance}
                onClose={() => setSelectedRegion(null)}
                onOpenWizard={setWizardIssue}
              />
            )}

            <RegulationNewsFeed />
          </div>
        </div>
      </div>
    </div>
  )
}
