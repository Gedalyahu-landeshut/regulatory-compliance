"use client"

import { useState } from "react"
import {
  Library,
  FolderOpen,
  FileText,
  Beaker,
  Search,
  Filter,
  Plus,
  Star,
  Sparkles,
  Brain,
  Eye,
  Copy,
  Download,
  Tag,
  Building,
  Folder,
  ChevronRight,
  Grid3X3,
  List,
  Atom,
  Box
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"
import { mockLibraries, mockBrands, mockFormulas } from "../../../lib/mock-data"
import type { Library as LibraryType, LibraryItem } from "../../../types"

// ============================================================================
// SEMANTIC SEARCH
// ============================================================================

function SemanticSearch() {
  const [query, setQuery] = useState('')
  const [results, setResults] = useState<{ name: string; match: number; reason: string }[]>([])

  const handleSearch = () => {
    // Mock semantic search results
    setResults([
      { name: 'O/W Light Moisturizer Base', match: 94, reason: 'Similar texture profile to Nivea Soft' },
      { name: 'Hydrating Serum Template', match: 87, reason: 'Matching sensory attributes' },
      { name: 'Day Cream ECN-2023', match: 82, reason: 'Comparable ingredient matrix' },
    ])
  }

  return (
    <Card className="border-purple-200 bg-gradient-to-br from-purple-50/50 to-violet-50/50">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Brain className="h-5 w-5 text-purple-600" />
          <CardTitle className="text-base">Semantic Search</CardTitle>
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
          <Button onClick={handleSearch} className="gap-1">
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
                  <p className="text-xs text-slate-500">{result.reason}</p>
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
// 3D MOLECULE VIEWER (Placeholder)
// ============================================================================

function MoleculeViewer() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Atom className="h-5 w-5 text-violet-600" />
          <CardTitle className="text-base">Molecule Viewer</CardTitle>
        </div>
        <CardDescription>3D structure visualization</CardDescription>
      </CardHeader>
      <CardContent>
        <div className="flex h-48 items-center justify-center rounded-lg bg-gradient-to-br from-slate-900 to-slate-800">
          <div className="text-center">
            <Atom className="mx-auto h-12 w-12 text-violet-400 animate-pulse" />
            <p className="mt-2 text-sm text-slate-400">Select a raw material</p>
            <p className="text-xs text-slate-500">to view 3D structure</p>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// SUPPLIER CONNECT (Mock)
// ============================================================================

function SupplierConnect() {
  const supplierData = [
    { name: 'BASF Care Chemicals', status: 'in-stock', price: 12.50, leadTime: '5 days' },
    { name: 'Evonik Industries', status: 'low-stock', price: 11.80, leadTime: '10 days' },
    { name: 'Ashland', status: 'out-of-stock', price: 13.20, leadTime: '21 days' },
  ]

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Building className="h-5 w-5 text-green-600" />
          <CardTitle className="text-base">Supplier Connect</CardTitle>
        </div>
        <CardDescription>Real-time price & stock levels</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {supplierData.map((supplier, i) => (
          <div key={i} className="flex items-center justify-between rounded-lg border border-slate-200 bg-white p-2">
            <div>
              <p className="text-sm font-medium">{supplier.name}</p>
              <p className="text-xs text-slate-500">Lead time: {supplier.leadTime}</p>
            </div>
            <div className="text-right">
              <p className="font-mono text-sm font-medium">€{supplier.price.toFixed(2)}/kg</p>
              <Badge className={cn(
                "text-xs",
                supplier.status === 'in-stock' ? 'bg-green-100 text-green-700' :
                supplier.status === 'low-stock' ? 'bg-amber-100 text-amber-700' :
                'bg-red-100 text-red-700'
              )}>
                {supplier.status.replace('-', ' ')}
              </Badge>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// LIBRARY ITEM CARD
// ============================================================================

function LibraryItemCard({ item }: { item: LibraryItem }) {
  const typeStyles = {
    formula: { icon: Beaker, color: 'bg-violet-100 text-violet-600' },
    template: { icon: FileText, color: 'bg-purple-100 text-purple-600' },
    base: { icon: Box, color: 'bg-green-100 text-green-600' },
    concept: { icon: Sparkles, color: 'bg-amber-100 text-amber-600' },
  }

  const config = typeStyles[item.type]
  const Icon = config.icon

  return (
    <Card className="group cursor-pointer transition-all hover:border-slate-300 hover:shadow-md">
      <CardContent className="p-4">
        <div className="flex items-start gap-3">
          <div className={cn("flex h-10 w-10 items-center justify-center rounded-lg", config.color)}>
            <Icon className="h-5 w-5" />
          </div>
          <div className="flex-1 min-w-0">
            <div className="flex items-center gap-2">
              <h3 className="font-medium truncate">{item.name}</h3>
              <Badge variant="outline" className="text-xs capitalize">
                {item.type}
              </Badge>
            </div>
            <p className="mt-1 text-sm text-slate-500 line-clamp-2">{item.description}</p>
            <div className="mt-2 flex flex-wrap gap-1">
              {item.tags.slice(0, 3).map(tag => (
                <Badge key={tag} variant="secondary" className="text-xs">
                  {tag}
                </Badge>
              ))}
              {item.tags.length > 3 && (
                <Badge variant="secondary" className="text-xs">
                  +{item.tags.length - 3}
                </Badge>
              )}
            </div>
          </div>
        </div>

        {/* Hover Actions */}
        <div className="mt-3 flex gap-2 opacity-0 transition-opacity group-hover:opacity-100">
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <Eye className="h-3 w-3" />
            View
          </Button>
          <Button size="sm" variant="outline" className="flex-1 gap-1">
            <Copy className="h-3 w-3" />
            Use
          </Button>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// LIBRARY SECTION
// ============================================================================

function LibrarySection({ library }: { library: LibraryType }) {
  const [isExpanded, setIsExpanded] = useState(true)

  const typeStyles = {
    general: { icon: Library, color: 'bg-violet-100 text-violet-600' },
    brand: { icon: Star, color: 'bg-amber-100 text-amber-600' },
    project: { icon: Folder, color: 'bg-green-100 text-green-600' },
  }

  const config = typeStyles[library.type]
  const Icon = config.icon

  return (
    <div className="space-y-3">
      <button
        className="flex w-full items-center justify-between rounded-lg border border-slate-200 bg-white p-3 hover:bg-slate-50"
        onClick={() => setIsExpanded(!isExpanded)}
      >
        <div className="flex items-center gap-3">
          <div className={cn("flex h-10 w-10 items-center justify-center rounded-lg", config.color)}>
            <Icon className="h-5 w-5" />
          </div>
          <div className="text-left">
            <h3 className="font-medium">{library.name}</h3>
            {library.description && (
              <p className="text-sm text-slate-500">{library.description}</p>
            )}
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Badge variant="secondary">{library.items.length} items</Badge>
          <ChevronRight className={cn(
            "h-5 w-5 text-slate-400 transition-transform",
            isExpanded && "rotate-90"
          )} />
        </div>
      </button>

      {isExpanded && (
        <div className="grid gap-3 pl-4 sm:grid-cols-2">
          {library.items.map(item => (
            <LibraryItemCard key={item.id} item={item} />
          ))}
        </div>
      )}
    </div>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function LibrariesPage() {
  const [searchTerm, setSearchTerm] = useState('')
  const [activeTab, setActiveTab] = useState('all')
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid')

  const filteredLibraries = mockLibraries.filter(lib => {
    const matchesTab = activeTab === 'all' || lib.type === activeTab
    const matchesSearch = lib.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         lib.items.some(item =>
                           item.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                           item.tags.some(tag => tag.toLowerCase().includes(searchTerm.toLowerCase()))
                         )
    return matchesTab && matchesSearch
  })

  const totalItems = mockLibraries.reduce((acc, lib) => acc + lib.items.length, 0)

  return (
    <div className="min-h-screen bg-slate-50/50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Libraries</h1>
            <p className="text-slate-500">Formula templates, bases, and knowledge management</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Item
          </Button>
        </div>

        {/* Stats */}
        <div className="grid gap-4 md:grid-cols-4">
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-violet-100">
                <Library className="h-6 w-6 text-violet-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{mockLibraries.length}</p>
                <p className="text-sm text-slate-500">Libraries</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-green-100">
                <FileText className="h-6 w-6 text-green-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">{totalItems}</p>
                <p className="text-sm text-slate-500">Total Items</p>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-amber-100">
                <Star className="h-6 w-6 text-amber-600" />
              </div>
              <div>
                <p className="text-2xl font-bold">
                  {mockLibraries.filter(l => l.type === 'brand').length}
                </p>
                <p className="text-sm text-slate-500">Brand Libraries</p>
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
                  {mockLibraries.reduce((acc, l) =>
                    acc + l.items.filter(i => i.type === 'template').length, 0
                  )}
                </p>
                <p className="text-sm text-slate-500">Templates</p>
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
                  <TabsTrigger value="general">General</TabsTrigger>
                  <TabsTrigger value="brand">Brand</TabsTrigger>
                  <TabsTrigger value="project">Project</TabsTrigger>
                </TabsList>
              </Tabs>

              <div className="flex items-center gap-2">
                <div className="relative">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-400" />
                  <Input
                    placeholder="Search libraries..."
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

            {/* Libraries */}
            <div className="space-y-6">
              {filteredLibraries.map(library => (
                <LibrarySection key={library.id} library={library} />
              ))}
            </div>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            <SemanticSearch />
            <MoleculeViewer />
            <SupplierConnect />
          </div>
        </div>
      </div>
    </div>
  )
}
