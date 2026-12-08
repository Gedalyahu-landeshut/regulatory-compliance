"use client"

import { useState } from "react"
import {
  Library,
  Database,
  FileText,
  Beaker,
  Search,
  Filter,
  Plus,
  Sparkles,
  Eye,
  Copy,
  Download,
  Tag,
  Atom,
  Layers,
  Box,
  ChevronRight,
  ChevronDown,
  Building,
  Globe,
  Droplets,
  FlaskConical,
  Leaf,
  Sun,
  Zap,
  Brain,
  TrendingUp,
  BarChart3,
  BookOpen,
  Star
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

interface IngredientCategory {
  id: string
  name: string
  icon: any
  color: string
  count: number
  description: string
}

interface BaseFormula {
  id: string
  name: string
  code: string
  type: string
  description: string
  ingredients: number
  usageCount: number
  rating: number
  tags: string[]
}

interface RawMaterial {
  id: string
  name: string
  inci: string
  supplier: string
  function: string
  naturalOrigin: number
  price: number
  inStock: boolean
}

interface KnowledgeArticle {
  id: string
  title: string
  category: string
  readTime: string
  views: number
}

// ============================================================================
// MOCK DATA
// ============================================================================

const ingredientCategories: IngredientCategory[] = [
  { id: "1", name: "Emollients", icon: Droplets, color: "bg-violet-100 text-violet-600", count: 245, description: "Skin softening agents" },
  { id: "2", name: "Humectants", icon: Droplets, color: "bg-cyan-100 text-cyan-600", count: 89, description: "Moisture retention" },
  { id: "3", name: "Emulsifiers", icon: Layers, color: "bg-purple-100 text-purple-600", count: 156, description: "Phase stabilizers" },
  { id: "4", name: "Actives", icon: Zap, color: "bg-amber-100 text-amber-600", count: 312, description: "Functional ingredients" },
  { id: "5", name: "Preservatives", icon: FlaskConical, color: "bg-red-100 text-red-600", count: 67, description: "Antimicrobial agents" },
  { id: "6", name: "Botanicals", icon: Leaf, color: "bg-green-100 text-green-600", count: 423, description: "Plant extracts" },
  { id: "7", name: "UV Filters", icon: Sun, color: "bg-orange-100 text-orange-600", count: 45, description: "Sun protection" },
  { id: "8", name: "Fragrances", icon: Sparkles, color: "bg-pink-100 text-pink-600", count: 189, description: "Scent compounds" }
]

const baseFormulas: BaseFormula[] = [
  {
    id: "bf1",
    name: "Classic O/W Cream Base",
    code: "BASE-OW-001",
    type: "Emulsion",
    description: "Versatile oil-in-water emulsion suitable for face and body care",
    ingredients: 12,
    usageCount: 156,
    rating: 4.8,
    tags: ["moisturizer", "face", "body", "starter"]
  },
  {
    id: "bf2",
    name: "Lightweight Serum Base",
    code: "BASE-SER-001",
    type: "Aqueous",
    description: "Water-based serum vehicle with excellent active delivery",
    ingredients: 8,
    usageCount: 234,
    rating: 4.9,
    tags: ["serum", "face", "actives", "hydrating"]
  },
  {
    id: "bf3",
    name: "Rich W/O Cream Base",
    code: "BASE-WO-001",
    type: "Emulsion",
    description: "Water-in-oil emulsion for intensive moisturization",
    ingredients: 14,
    usageCount: 89,
    rating: 4.6,
    tags: ["moisturizer", "dry skin", "night cream"]
  },
  {
    id: "bf4",
    name: "Micellar Water Base",
    code: "BASE-MIC-001",
    type: "Aqueous",
    description: "Gentle cleansing solution with micelle technology",
    ingredients: 6,
    usageCount: 112,
    rating: 4.7,
    tags: ["cleanser", "micellar", "gentle", "face"]
  },
  {
    id: "bf5",
    name: "Gel Cream Base",
    code: "BASE-GEL-001",
    type: "Gel",
    description: "Fresh gel-cream hybrid texture for oily skin",
    ingredients: 10,
    usageCount: 178,
    rating: 4.8,
    tags: ["moisturizer", "gel", "oily skin", "lightweight"]
  },
  {
    id: "bf6",
    name: "Anhydrous Balm Base",
    code: "BASE-BAL-001",
    type: "Anhydrous",
    description: "Water-free balm for lips, body, and multi-use products",
    ingredients: 7,
    usageCount: 67,
    rating: 4.5,
    tags: ["balm", "anhydrous", "lips", "body"]
  }
]

const rawMaterials: RawMaterial[] = [
  { id: "rm1", name: "Glycerin", inci: "Glycerin", supplier: "BASF", function: "Humectant", naturalOrigin: 100, price: 2.50, inStock: true },
  { id: "rm2", name: "Cetearyl Alcohol", inci: "Cetearyl Alcohol", supplier: "Evonik", function: "Emollient", naturalOrigin: 100, price: 4.80, inStock: true },
  { id: "rm3", name: "Hyaluronic Acid", inci: "Sodium Hyaluronate", supplier: "Bloomage", function: "Humectant", naturalOrigin: 100, price: 450.00, inStock: true },
  { id: "rm4", name: "Niacinamide", inci: "Niacinamide", supplier: "DSM", function: "Active", naturalOrigin: 0, price: 35.00, inStock: true },
  { id: "rm5", name: "Shea Butter", inci: "Butyrospermum Parkii Butter", supplier: "AAK", function: "Emollient", naturalOrigin: 100, price: 8.50, inStock: false },
  { id: "rm6", name: "Phenoxyethanol", inci: "Phenoxyethanol", supplier: "Clariant", function: "Preservative", naturalOrigin: 0, price: 12.00, inStock: true }
]

const knowledgeArticles: KnowledgeArticle[] = [
  { id: "k1", title: "Emulsion Stability: Best Practices", category: "Formulation", readTime: "8 min", views: 1234 },
  { id: "k2", title: "Natural Preservation Strategies", category: "Preservation", readTime: "12 min", views: 892 },
  { id: "k3", title: "Understanding HLB Values", category: "Theory", readTime: "6 min", views: 2341 },
  { id: "k4", title: "Active Ingredient Compatibility", category: "Actives", readTime: "10 min", views: 1567 }
]

// ============================================================================
// SEMANTIC SEARCH
// ============================================================================

function SemanticSearch() {
  const [query, setQuery] = useState('')
  const [results, setResults] = useState<{ name: string; match: number; reason: string }[]>([])

  const handleSearch = () => {
    setResults([
      { name: 'Lightweight Serum Base', match: 94, reason: 'Similar texture profile to Nivea Soft' },
      { name: 'Gel Cream Base', match: 87, reason: 'Matching sensory attributes' },
      { name: 'Classic O/W Cream Base', match: 82, reason: 'Comparable ingredient matrix' },
    ])
  }

  return (
    <Card className="border-zinc-200 bg-zinc-100">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Brain className="h-5 w-5 text-purple-600" />
          <CardTitle className="text-base">AI Semantic Search</CardTitle>
        </div>
        <CardDescription>Find formulas by texture, feel, or concept</CardDescription>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="flex gap-2">
          <Input
            placeholder="Find me a texture like Nivea Soft..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            className="flex-1"
          />
          <Button onClick={handleSearch} className="gap-1 bg-purple-600 hover:bg-purple-700">
            <Sparkles className="h-4 w-4" />
            Search
          </Button>
        </div>

        {results.length > 0 && (
          <div className="space-y-2">
            {results.map((result, i) => (
              <div key={i} className="flex items-center justify-between rounded-lg bg-white p-3 shadow-sm">
                <div>
                  <p className="text-sm font-medium">{result.name}</p>
                  <p className="text-xs text-zinc-500">{result.reason}</p>
                </div>
                <Badge className="bg-purple-100 text-purple-700">
                  {result.match}% match
                </Badge>
              </div>
            ))}
          </div>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MOLECULE VIEWER
// ============================================================================

function MoleculeViewer() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Atom className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">3D Molecule Viewer</CardTitle>
        </div>
        <CardDescription>Interactive structure visualization</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="flex h-48 items-center justify-center rounded-lg bg-gradient-to-br from-slate-900 to-slate-800">
          <div className="text-center">
            <Atom className="mx-auto h-12 w-12 text-violet-400 animate-pulse" />
            <p className="mt-2 text-sm text-zinc-400">Select a raw material</p>
            <p className="text-xs text-zinc-500">to view 3D structure</p>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// CATEGORY GRID
// ============================================================================

function CategoryGrid() {
  return (
    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
      {ingredientCategories.map(category => {
        const Icon = category.icon
        return (
          <Card key={category.id} className="cursor-pointer transition-all hover:border-zinc-300 hover:shadow-md">
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className={cn("flex h-10 w-10 items-center justify-center rounded-lg", category.color)}>
                  <Icon className="h-5 w-5" />
                </div>
                <div>
                  <h3 className="font-medium">{category.name}</h3>
                  <p className="text-xs text-zinc-500">{category.count} ingredients</p>
                </div>
              </div>
              <p className="mt-2 text-xs text-zinc-400">{category.description}</p>
            </CardContent>
          </Card>
        )
      })}
    </div>
  )
}

// ============================================================================
// BASE FORMULA CARD
// ============================================================================

function BaseFormulaCard({ formula }: { formula: BaseFormula }) {
  return (
    <Card className="group cursor-pointer transition-all hover:border-violet-300 hover:shadow-md">
      <CardContent className="p-4">
        <div className="flex items-start justify-between">
          <div className="flex items-start gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-violet-100">
              <Beaker className="h-5 w-5 text-violet-600" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h3 className="font-medium">{formula.name}</h3>
              </div>
              <p className="text-xs text-zinc-400 font-mono">{formula.code}</p>
            </div>
          </div>
          <Badge variant="outline">{formula.type}</Badge>
        </div>

        <p className="mt-3 text-sm text-zinc-500">{formula.description}</p>

        <div className="mt-3 flex flex-wrap gap-1">
          {formula.tags.slice(0, 4).map(tag => (
            <Badge key={tag} variant="secondary" className="text-xs">
              {tag}
            </Badge>
          ))}
        </div>

        <div className="mt-3 flex items-center justify-between text-xs text-zinc-500">
          <div className="flex items-center gap-1">
            <FlaskConical className="h-3 w-3" />
            {formula.ingredients} ingredients
          </div>
          <div className="flex items-center gap-1">
            <TrendingUp className="h-3 w-3" />
            Used {formula.usageCount}x
          </div>
          <div className="flex items-center gap-1">
            <Star className="h-3 w-3 text-amber-500" />
            {formula.rating}
          </div>
        </div>

        <div className="mt-3 flex gap-2 opacity-0 transition-opacity group-hover:opacity-100">
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <Eye className="h-3 w-3" />
            View
          </Button>
          <Button size="sm" className="flex-1 gap-1">
            <Copy className="h-3 w-3" />
            Use Base
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// RAW MATERIALS TABLE
// ============================================================================

function RawMaterialsTable() {
  const [searchTerm, setSearchTerm] = useState("")

  const filtered = rawMaterials.filter(rm =>
    rm.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    rm.inci.toLowerCase().includes(searchTerm.toLowerCase())
  )

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Database className="h-5 w-5 text-green-600" />
            <CardTitle className="text-base">Raw Materials Database</CardTitle>
          </div>
          <div className="relative">
            <Search className="absolute left-2 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-zinc-400" />
            <Input
              placeholder="Search..."
              className="h-8 w-48 pl-7 text-xs"
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-zinc-200">
                <th className="pb-2 text-left font-medium text-zinc-500">Name</th>
                <th className="pb-2 text-left font-medium text-zinc-500">INCI</th>
                <th className="pb-2 text-left font-medium text-zinc-500">Function</th>
                <th className="pb-2 text-left font-medium text-zinc-500">Natural</th>
                <th className="pb-2 text-right font-medium text-zinc-500">Price/kg</th>
                <th className="pb-2 text-center font-medium text-zinc-500">Stock</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map(rm => (
                <tr key={rm.id} className="border-b border-zinc-100 hover:bg-zinc-50">
                  <td className="py-2 font-medium">{rm.name}</td>
                  <td className="py-2 text-zinc-500 font-mono text-xs">{rm.inci}</td>
                  <td className="py-2">
                    <Badge variant="outline" className="text-xs">{rm.function}</Badge>
                  </td>
                  <td className="py-2">
                    <div className="flex items-center gap-1">
                      {rm.naturalOrigin === 100 && <Leaf className="h-3 w-3 text-green-500" />}
                      <span className={rm.naturalOrigin === 100 ? "text-green-600" : "text-zinc-500"}>
                        {rm.naturalOrigin}%
                      </span>
                    </div>
                  </td>
                  <td className="py-2 text-right font-mono">${rm.price.toFixed(2)}</td>
                  <td className="py-2 text-center">
                    <Badge className={rm.inStock ? "bg-green-100 text-green-700" : "bg-red-100 text-red-700"}>
                      {rm.inStock ? "In Stock" : "Out"}
                    </Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div className="mt-3 flex justify-center">
          <Button variant="ghost" size="sm" className="gap-1 text-xs">
            View All 1,526 Materials <ChevronRight className="h-3 w-3" />
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// KNOWLEDGE BASE
// ============================================================================

function KnowledgeBase() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <BookOpen className="h-5 w-5 text-amber-600" />
            <CardTitle className="text-base">Knowledge Base</CardTitle>
          </div>
          <Button size="sm" variant="ghost" className="gap-1 text-xs">
            Browse All <ChevronRight className="h-3 w-3" />
          </Button>
        </div>
        <CardDescription>Formulation guides and best practices</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {knowledgeArticles.map(article => (
          <div
            key={article.id}
            className="flex items-center justify-between rounded-lg border border-zinc-200 p-3 hover:bg-zinc-50 cursor-pointer"
          >
            <div>
              <p className="font-medium text-sm">{article.title}</p>
              <div className="flex items-center gap-2 mt-1">
                <Badge variant="outline" className="text-xs">{article.category}</Badge>
                <span className="text-xs text-zinc-400">{article.readTime}</span>
              </div>
            </div>
            <div className="text-right text-xs text-zinc-400">
              <BarChart3 className="h-3 w-3 inline mr-1" />
              {article.views} views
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
  const totalIngredients = ingredientCategories.reduce((sum, cat) => sum + cat.count, 0)

  const stats = [
    { label: "Raw Materials", value: totalIngredients.toLocaleString(), icon: Database, color: "bg-violet-100 text-violet-600" },
    { label: "Base Formulas", value: baseFormulas.length, icon: Beaker, color: "bg-green-100 text-green-600" },
    { label: "Categories", value: ingredientCategories.length, icon: Layers, color: "bg-purple-100 text-purple-600" },
    { label: "Knowledge Articles", value: "248", icon: BookOpen, color: "bg-amber-100 text-amber-600" }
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

export default function GeneralLibraryPage() {
  const [searchTerm, setSearchTerm] = useState("")
  const [activeTab, setActiveTab] = useState("bases")

  const filteredBases = baseFormulas.filter(formula =>
    formula.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
    formula.code.toLowerCase().includes(searchTerm.toLowerCase()) ||
    formula.tags.some(tag => tag.toLowerCase().includes(searchTerm.toLowerCase()))
  )

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">General Library</h1>
            <p className="text-zinc-500">Company-wide ingredients, bases, and knowledge resources</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Export Catalog
            </Button>
            <Button className="gap-2">
              <Plus className="h-4 w-4" />
              Add Material
            </Button>
          </div>
        </div>

        {/* Quick Stats */}
        <QuickStats />

        {/* Category Grid */}
        <div>
          <h2 className="text-lg font-semibold mb-3">Ingredient Categories</h2>
          <CategoryGrid />
        </div>

        {/* Tabs */}
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="bases">Base Formulas</TabsTrigger>
            <TabsTrigger value="materials">Raw Materials</TabsTrigger>
            <TabsTrigger value="knowledge">Knowledge Base</TabsTrigger>
          </TabsList>

          <TabsContent value="bases" className="mt-4">
            <div className="grid gap-6 lg:grid-cols-3">
              <div className="lg:col-span-2 space-y-4">
                {/* Search */}
                <div className="flex items-center gap-4">
                  <div className="relative flex-1">
                    <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-zinc-400" />
                    <Input
                      placeholder="Search base formulas..."
                      className="pl-9"
                      value={searchTerm}
                      onChange={(e) => setSearchTerm(e.target.value)}
                    />
                  </div>
                  <Button variant="outline" size="icon">
                    <Filter className="h-4 w-4" />
                  </Button>
                </div>

                {/* Base Formula Grid */}
                <div className="grid gap-4 sm:grid-cols-2">
                  {filteredBases.map(formula => (
                    <BaseFormulaCard key={formula.id} formula={formula} />
                  ))}
                </div>
              </div>

              {/* Sidebar */}
              <div className="space-y-6">
                <SemanticSearch />
                <MoleculeViewer />
              </div>
            </div>
          </TabsContent>

          <TabsContent value="materials" className="mt-4">
            <RawMaterialsTable />
          </TabsContent>

          <TabsContent value="knowledge" className="mt-4">
            <div className="grid gap-6 lg:grid-cols-3">
              <div className="lg:col-span-2">
                <KnowledgeBase />
              </div>
              <div>
                <SemanticSearch />
              </div>
            </div>
          </TabsContent>
        </Tabs>
      </div>
    </div>
  )
}
