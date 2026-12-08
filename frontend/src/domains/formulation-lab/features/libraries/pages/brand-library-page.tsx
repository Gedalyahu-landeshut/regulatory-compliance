"use client"

import { useState } from "react"
import {
  Star,
  Palette,
  FileText,
  Search,
  Filter,
  Plus,
  Sparkles,
  Eye,
  Copy,
  Download,
  Tag,
  Crown,
  Shield,
  Droplets,
  Leaf,
  Sun,
  Heart,
  ChevronRight,
  Building2,
  BookOpen,
  Layers,
  CheckCircle2,
  AlertTriangle,
  Info
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// TYPES
// ============================================================================

interface BrandGuideline {
  id: string
  title: string
  description: string
  category: "mandatory" | "recommended" | "optional"
  lastUpdated: string
}

interface BrandTemplate {
  id: string
  name: string
  description: string
  category: string
  claims: string[]
  compliance: string[]
  usageCount: number
}

interface BrandIngredient {
  id: string
  name: string
  inci: string
  status: "approved" | "restricted" | "banned"
  maxConcentration?: number
  notes?: string
}

// ============================================================================
// MOCK DATA
// ============================================================================

const currentBrand = {
  id: "brand-001",
  name: "EcoLuxe",
  tagline: "Sustainable Luxury Skincare",
  logo: "EL",
  color: "#059669",
  certifications: ["COSMOS Organic", "Vegan", "Cruelty-Free", "B-Corp"],
  markets: ["EU", "US", "UK", "Canada"]
}

const brandGuidelines: BrandGuideline[] = [
  {
    id: "g1",
    title: "Natural Origin Index",
    description: "Minimum 95% natural origin ingredients required for all products",
    category: "mandatory",
    lastUpdated: "2024-01-15"
  },
  {
    id: "g2",
    title: "Fragrance Policy",
    description: "Only naturally-derived fragrances, no synthetic musks or allergens from EU 26 list",
    category: "mandatory",
    lastUpdated: "2024-02-01"
  },
  {
    id: "g3",
    title: "Packaging Requirements",
    description: "Minimum 50% PCR content, fully recyclable or refillable",
    category: "mandatory",
    lastUpdated: "2024-01-20"
  },
  {
    id: "g4",
    title: "Color Palette",
    description: "Use brand-approved earth tones and botanical greens only",
    category: "recommended",
    lastUpdated: "2023-12-01"
  },
  {
    id: "g5",
    title: "Texture Profile",
    description: "Light, fast-absorbing textures preferred for facial care",
    category: "recommended",
    lastUpdated: "2023-11-15"
  }
]

const brandTemplates: BrandTemplate[] = [
  {
    id: "t1",
    name: "EcoLuxe Face Serum Base",
    description: "Lightweight water-based serum with hyaluronic acid complex",
    category: "Serum",
    claims: ["95% Natural", "Vegan", "Hydrating"],
    compliance: ["COSMOS", "EU Organic"],
    usageCount: 24
  },
  {
    id: "t2",
    name: "EcoLuxe Rich Cream Base",
    description: "Nourishing O/W emulsion with shea butter and botanical oils",
    category: "Moisturizer",
    claims: ["98% Natural", "Vegan", "Nourishing"],
    compliance: ["COSMOS", "EU Organic"],
    usageCount: 18
  },
  {
    id: "t3",
    name: "EcoLuxe Cleansing Base",
    description: "Gentle micellar formula with plant-derived surfactants",
    category: "Cleanser",
    claims: ["100% Natural", "Vegan", "Gentle"],
    compliance: ["COSMOS", "EU Organic"],
    usageCount: 12
  },
  {
    id: "t4",
    name: "EcoLuxe Body Butter Base",
    description: "Rich anhydrous formula with mango and cocoa butters",
    category: "Body Care",
    claims: ["99% Natural", "Vegan", "Intensive Care"],
    compliance: ["COSMOS"],
    usageCount: 8
  }
]

const brandIngredients: BrandIngredient[] = [
  { id: "i1", name: "Hyaluronic Acid", inci: "Sodium Hyaluronate", status: "approved", maxConcentration: 2 },
  { id: "i2", name: "Vitamin C", inci: "Ascorbyl Glucoside", status: "approved", maxConcentration: 5 },
  { id: "i3", name: "Retinol", inci: "Retinol", status: "restricted", maxConcentration: 0.3, notes: "Requires stability testing" },
  { id: "i4", name: "Niacinamide", inci: "Niacinamide", status: "approved", maxConcentration: 10 },
  { id: "i5", name: "Silicones", inci: "Dimethicone", status: "banned", notes: "Not allowed per brand policy" },
  { id: "i6", name: "Parabens", inci: "Methylparaben", status: "banned", notes: "Not allowed per brand policy" },
  { id: "i7", name: "Bakuchiol", inci: "Bakuchiol", status: "approved", maxConcentration: 1 },
  { id: "i8", name: "Squalane", inci: "Squalane", status: "approved", notes: "Plant-derived only" }
]

// ============================================================================
// BRAND HEADER
// ============================================================================

function BrandHeader() {
  return (
    <Card className="border-emerald-200 bg-zinc-100">
      <CardContent className="p-6">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-4">
            <div
              className="flex h-16 w-16 items-center justify-center rounded-xl text-white text-xl font-bold"
              style={{ backgroundColor: currentBrand.color }}
            >
              {currentBrand.logo}
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold text-zinc-900">{currentBrand.name}</h2>
                <Crown className="h-5 w-5 text-amber-500" />
              </div>
              <p className="text-zinc-600">{currentBrand.tagline}</p>
              <div className="mt-2 flex flex-wrap gap-1">
                {currentBrand.certifications.map(cert => (
                  <Badge key={cert} variant="outline" className="text-xs bg-white">
                    {cert}
                  </Badge>
                ))}
              </div>
            </div>
          </div>
          <div className="text-right">
            <p className="text-sm text-zinc-500">Markets</p>
            <div className="mt-1 flex gap-1">
              {currentBrand.markets.map(market => (
                <Badge key={market} className="bg-emerald-100 text-emerald-700">
                  {market}
                </Badge>
              ))}
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// BRAND GUIDELINES
// ============================================================================

function BrandGuidelines() {
  const categoryConfig = {
    mandatory: { color: "bg-red-100 text-red-700 border-red-200", icon: Shield },
    recommended: { color: "bg-amber-100 text-amber-700 border-amber-200", icon: Star },
    optional: { color: "bg-violet-100 text-violet-700 border-violet-200", icon: Info }
  }

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BookOpen className="h-5 w-5 text-emerald-600" />
            <CardTitle className="text-base">Brand Guidelines</CardTitle>
          </div>
          <Button size="sm" variant="ghost" className="gap-1 text-xs">
            View All <ChevronRight className="h-3 w-3" />
          </Button>
        </div>
        <CardDescription>Standards and requirements for EcoLuxe formulations</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        {brandGuidelines.map(guideline => {
          const config = categoryConfig[guideline.category]
          const Icon = config.icon
          return (
            <div
              key={guideline.id}
              className={cn("rounded-lg border p-3", config.color.split(" ")[2])}
            >
              <div className="flex items-start gap-3">
                <div className={cn("flex h-8 w-8 items-center justify-center rounded-lg", config.color.split(" ").slice(0, 2).join(" "))}>
                  <Icon className="h-4 w-4" />
                </div>
                <div className="flex-1">
                  <div className="flex items-center justify-between">
                    <h4 className="font-medium text-sm">{guideline.title}</h4>
                    <Badge variant="outline" className="text-xs capitalize">
                      {guideline.category}
                    </Badge>
                  </div>
                  <p className="text-xs text-zinc-600 mt-1">{guideline.description}</p>
                </div>
              </div>
            </div>
          )
        })}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// BRAND TEMPLATES
// ============================================================================

function BrandTemplateCard({ template }: { template: BrandTemplate }) {
  return (
    <Card className="group cursor-pointer transition-all hover:border-emerald-300 hover:shadow-md">
      <CardContent className="p-4">
        <div className="flex items-start justify-between">
          <div>
            <div className="flex items-center gap-2">
              <h3 className="font-medium">{template.name}</h3>
            </div>
            <p className="text-sm text-zinc-500 mt-1">{template.description}</p>
          </div>
          <Badge variant="outline">{template.category}</Badge>
        </div>

        <div className="mt-3 flex flex-wrap gap-1">
          {template.claims.map(claim => (
            <Badge key={claim} className="bg-emerald-100 text-emerald-700 text-xs">
              {claim}
            </Badge>
          ))}
        </div>

        <div className="mt-3 flex items-center justify-between text-xs text-zinc-500">
          <div className="flex items-center gap-2">
            {template.compliance.map(comp => (
              <Badge key={comp} variant="secondary" className="text-xs">
                {comp}
              </Badge>
            ))}
          </div>
          <span>Used {template.usageCount}x</span>
        </div>

        <div className="mt-3 flex gap-2 opacity-0 transition-opacity group-hover:opacity-100">
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <Eye className="h-3 w-3" />
            Preview
          </Button>
          <Button size="sm" className="flex-1 gap-1 bg-emerald-600 hover:bg-emerald-700">
            <Copy className="h-3 w-3" />
            Use Template
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// INGREDIENT STATUS
// ============================================================================

function IngredientStatus() {
  const [filter, setFilter] = useState<string>("all")

  const statusConfig = {
    approved: { color: "bg-green-100 text-green-700", icon: CheckCircle2 },
    restricted: { color: "bg-amber-100 text-amber-700", icon: AlertTriangle },
    banned: { color: "bg-red-100 text-red-700", icon: Shield }
  }

  const filteredIngredients = brandIngredients.filter(
    ing => filter === "all" || ing.status === filter
  )

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Droplets className="h-5 w-5 text-violet-600" />
            <CardTitle className="text-base">Ingredient Policy</CardTitle>
          </div>
          <select
            className="rounded-md border border-zinc-200 px-2 py-1 text-xs"
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
          >
            <option value="all">All</option>
            <option value="approved">Approved</option>
            <option value="restricted">Restricted</option>
            <option value="banned">Banned</option>
          </select>
        </div>
        <CardDescription>Brand-specific ingredient allowances</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="space-y-2">
          {filteredIngredients.map(ingredient => {
            const config = statusConfig[ingredient.status]
            const Icon = config.icon
            return (
              <div
                key={ingredient.id}
                className="flex items-center justify-between rounded-lg border border-zinc-200 p-2 hover:bg-zinc-50"
              >
                <div className="flex items-center gap-3">
                  <div className={cn("flex h-7 w-7 items-center justify-center rounded", config.color)}>
                    <Icon className="h-3.5 w-3.5" />
                  </div>
                  <div>
                    <p className="font-medium text-sm">{ingredient.name}</p>
                    <p className="text-xs text-zinc-400 font-mono">{ingredient.inci}</p>
                  </div>
                </div>
                <div className="text-right">
                  {ingredient.maxConcentration && (
                    <p className="text-xs font-medium">Max: {ingredient.maxConcentration}%</p>
                  )}
                  {ingredient.notes && (
                    <p className="text-xs text-zinc-400">{ingredient.notes}</p>
                  )}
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
// QUICK STATS
// ============================================================================

function QuickStats() {
  const stats = [
    { label: "Templates", value: brandTemplates.length, icon: Layers, color: "bg-emerald-100 text-emerald-600" },
    { label: "Guidelines", value: brandGuidelines.length, icon: BookOpen, color: "bg-violet-100 text-violet-600" },
    { label: "Approved Ingredients", value: brandIngredients.filter(i => i.status === "approved").length, icon: CheckCircle2, color: "bg-green-100 text-green-600" },
    { label: "Banned Ingredients", value: brandIngredients.filter(i => i.status === "banned").length, icon: Shield, color: "bg-red-100 text-red-600" }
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

export default function BrandLibraryPage() {
  const [searchTerm, setSearchTerm] = useState("")
  const [activeTab, setActiveTab] = useState("templates")

  const filteredTemplates = brandTemplates.filter(template =>
    template.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    template.category.toLowerCase().includes(searchTerm.toLowerCase())
  )

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Brand Library</h1>
            <p className="text-zinc-500">Brand-specific guidelines, templates, and ingredient policies</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Export Guidelines
            </Button>
            <Button className="gap-2" style={{ backgroundColor: currentBrand.color }}>
              <Plus className="h-4 w-4" />
              New Template
            </Button>
          </div>
        </div>

        {/* Brand Header */}
        <BrandHeader />

        {/* Quick Stats */}
        <QuickStats />

        {/* Tabs */}
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="templates">Templates</TabsTrigger>
            <TabsTrigger value="guidelines">Guidelines</TabsTrigger>
            <TabsTrigger value="ingredients">Ingredients</TabsTrigger>
          </TabsList>

          <TabsContent value="templates" className="mt-4">
            <div className="grid gap-6 lg:grid-cols-3">
              <div className="lg:col-span-2 space-y-4">
                {/* Search */}
                <div className="flex items-center gap-4">
                  <div className="relative flex-1">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
                    <Input
                      placeholder="Search templates..."
                      className="pl-9"
                      value={searchTerm}
                      onChange={(e) => setSearchTerm(e.target.value)}
                    />
                  </div>
                  <Button variant="outline" size="icon">
                    <Filter className="h-4 w-4" />
                  </Button>
                </div>

                {/* Template Grid */}
                <div className="grid gap-4 sm:grid-cols-2">
                  {filteredTemplates.map(template => (
                    <BrandTemplateCard key={template.id} template={template} />
                  ))}
                </div>
              </div>

              {/* Sidebar */}
              <div className="space-y-6">
                <IngredientStatus />
              </div>
            </div>
          </TabsContent>

          <TabsContent value="guidelines" className="mt-4">
            <div className="max-w-3xl">
              <BrandGuidelines />
            </div>
          </TabsContent>

          <TabsContent value="ingredients" className="mt-4">
            <div className="max-w-3xl">
              <IngredientStatus />
            </div>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  )
}
