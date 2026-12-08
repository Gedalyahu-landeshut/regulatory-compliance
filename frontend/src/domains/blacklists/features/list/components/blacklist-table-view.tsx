"use client"

import * as React from "react"
import { useRouter } from "next/navigation"
import {
  Plus,
  Search,
  Eye,
  TestTube2,
  FlaskConical,
  AlertTriangle,
  MapPin,
  Globe,
} from "lucide-react"
import type { BlacklistListItem } from "@/domains/blacklists/types"
import { mockBlacklistListItems } from "@/domains/blacklists/lib/mock-data"
import { RULE_TYPE_INFO } from "@/domains/blacklists/types"
import { CreateBlacklistDialog, type CreateBlacklistFormData } from "./create-blacklist-dialog"
import { Input } from "@/shared/ui/input"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/shared/ui/table"
import { Card } from "@/shared/ui/card"
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from "@/shared/ui/tooltip"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { Label } from "@/shared/ui/label"
import { toast } from "sonner"
import type { RuleType } from "@/domains/blacklists/types"

// Icon mapping for rule types
const RULE_TYPE_ICONS: Record<RuleType, React.ComponentType<{ className?: string }>> = {
  substance: TestTube2,
  impurity: FlaskConical,
  warning: AlertTriangle,
  origin: MapPin,
  regulatory: Globe,
}

/**
 * BlacklistTableView - Simplified version
 *
 * Uses basic shadcn components for mock data display
 */
export function BlacklistTableView() {
  const router = useRouter()

  // Simple filter state
  const [searchTerm, setSearchTerm] = React.useState("")
  const [brandFilter, setBrandFilter] = React.useState("")

  // Dialog state
  const [isCreateDialogOpen, setIsCreateDialogOpen] = React.useState(false)

  // Extract unique brands for filter dropdown
  const availableBrands = React.useMemo(() => {
    const brands = new Set<string>()
    mockBlacklistListItems.forEach((bl) => {
      bl.brands.forEach((brand) => brands.add(brand))
    })
    return Array.from(brands).sort()
  }, [])

  // Simple filtering
  const filteredBlacklists = React.useMemo(() => {
    let filtered = mockBlacklistListItems

    // Apply search filter
    if (searchTerm.trim()) {
      const search = searchTerm.toLowerCase()
      filtered = filtered.filter((bl) =>
        bl.name.toLowerCase().includes(search)
      )
    }

    // Apply brand filter
    if (brandFilter) {
      filtered = filtered.filter((bl) => bl.brands.includes(brandFilter))
    }

    return filtered
  }, [searchTerm, brandFilter])

  // Handlers
  const handleView = (blacklist: BlacklistListItem) => {
    router.push(`/blacklists/${blacklist.id}`)
  }

  const handleCreate = () => {
    setIsCreateDialogOpen(true)
  }

  const handleConfirmCreate = async (data: CreateBlacklistFormData) => {
    await new Promise((resolve) => setTimeout(resolve, 500))
    toast.success(`Created "${data.name}"`)
  }

  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Header */}
      <div className="shrink-0">
        <h1 className="text-2xl md:text-3xl font-bold text-slate-900">Blacklist</h1>
        <p className="text-sm text-slate-600 mt-1">
          Manage custom rule sets for substance usage, impurity limits, and regulatory
          compliance
        </p>
      </div>

      {/* Filters - Search + Brand filter + Create button */}
      <div className="shrink-0 flex flex-col gap-3 lg:flex-row lg:items-end">
        {/* Search */}
        <div className="flex flex-col gap-1 lg:max-w-md lg:flex-1">
          <Label className="text-xs uppercase tracking-wide text-muted-foreground">
            Search
          </Label>
          <div className="relative">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-slate-400" />
            <Input
              placeholder="Search blacklists..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="pl-9"
            />
          </div>
        </div>

        {/* Brand Filter */}
        <div className="flex flex-col gap-1 lg:w-[200px]">
          <Label className="text-xs uppercase tracking-wide text-muted-foreground">
            Filter by Brand
          </Label>
          <Select
            value={brandFilter}
            onValueChange={(value) => setBrandFilter(value === "__all__" ? "" : value)}
          >
            <SelectTrigger>
              <SelectValue placeholder="All Brands" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="__all__">All Brands</SelectItem>
              {availableBrands.map((brand) => (
                <SelectItem key={brand} value={brand}>
                  {brand}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
        </div>

        {/* Create Button */}
        <div className="lg:ml-auto">
          <Button onClick={handleCreate} className="gap-2 w-full lg:w-auto">
            <Plus className="h-4 w-4" />
            Create
          </Button>
        </div>
      </div>

      {/* Table */}
      <Card className="flex-1 min-h-0 overflow-hidden">
        <div className="h-full overflow-auto">
          <Table>
            <TableHeader className="sticky top-0 bg-slate-50">
              <TableRow>
                <TableHead className="w-[35%]">Name</TableHead>
                <TableHead className="w-[25%]">Brands</TableHead>
                <TableHead className="w-[10%] text-center">Rules</TableHead>
                <TableHead className="w-[15%]">Rule Types</TableHead>
                <TableHead className="w-[15%] text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {filteredBlacklists.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={5} className="h-24 text-center text-slate-500">
                    {searchTerm || brandFilter
                      ? "No blacklists match your search criteria."
                      : "No blacklists found. Create your first blacklist to get started."}
                  </TableCell>
                </TableRow>
              ) : (
                filteredBlacklists.map((blacklist) => (
                  <TableRow
                    key={blacklist.id}
                    className="cursor-pointer hover:bg-slate-50"
                    onClick={() => handleView(blacklist)}
                  >
                    <TableCell className="font-medium text-blue-600">
                      {blacklist.name}
                    </TableCell>
                    <TableCell>
                      <div className="flex flex-wrap gap-1">
                        {blacklist.brands.slice(0, 2).map((brand) => (
                          <Badge key={brand} variant="secondary" className="text-xs">
                            {brand}
                          </Badge>
                        ))}
                        {blacklist.brands.length > 2 && (
                          <Badge variant="outline" className="text-xs">
                            +{blacklist.brands.length - 2}
                          </Badge>
                        )}
                      </div>
                    </TableCell>
                    <TableCell className="text-center">
                      <Badge variant="outline">{blacklist.rulesCount}</Badge>
                    </TableCell>
                    <TableCell>
                      <TooltipProvider>
                        <div className="flex flex-wrap gap-1">
                          {blacklist.ruleTypes.map((type) => {
                            const info = RULE_TYPE_INFO[type]
                            const Icon = RULE_TYPE_ICONS[type]
                            return (
                              <Tooltip key={type}>
                                <TooltipTrigger asChild>
                                  <Badge
                                    variant="secondary"
                                    className={`text-xs ${info.color} px-1.5`}
                                  >
                                    <Icon className="h-3.5 w-3.5" />
                                  </Badge>
                                </TooltipTrigger>
                                <TooltipContent>
                                  <p>{info.label}</p>
                                </TooltipContent>
                              </Tooltip>
                            )
                          })}
                        </div>
                      </TooltipProvider>
                    </TableCell>
                    <TableCell className="text-right">
                      <TooltipProvider>
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="sm"
                              className="h-8 w-8 p-0"
                              onClick={(e) => {
                                e.stopPropagation()
                                handleView(blacklist)
                              }}
                            >
                              <Eye className="h-4 w-4" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>
                            <p>View</p>
                          </TooltipContent>
                        </Tooltip>
                      </TooltipProvider>
                    </TableCell>
                  </TableRow>
                ))
              )}
            </TableBody>
          </Table>
        </div>
      </Card>

      {/* Create Dialog */}
      <CreateBlacklistDialog
        open={isCreateDialogOpen}
        onOpenChange={setIsCreateDialogOpen}
        onSubmit={handleConfirmCreate}
      />
    </div>
  )
}
