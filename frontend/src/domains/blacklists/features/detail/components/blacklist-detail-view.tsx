"use client"

import * as React from "react"
import Link from "next/link"
import { ArrowLeft, Edit, Save, X } from "lucide-react"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardHeader } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"
import { toast } from "sonner"
import {
  getBlacklistById,
  getRulesForBlacklist,
  mockBrandOptions,
} from "@/domains/blacklists/lib/mock-data"
import type {
  Blacklist,
  SubstanceRule,
  ImpurityRule,
  WarningRule,
  OriginRule,
  RegulatoryScope,
} from "@/domains/blacklists/types"
import { SubstancesTab } from "./tabs/substances-tab"
import { ImpuritiesTab } from "./tabs/impurities-tab"
import { WarningsTab } from "./tabs/warnings-tab"
import { OriginsTab } from "./tabs/origins-tab"
import { RegulatoryTab } from "./tabs/regulatory-tab"

interface BlacklistDetailViewProps {
  blacklistId: string
}

/**
 * BlacklistDetailView
 *
 * Main detail/edit view for a single blacklist.
 * Features:
 * - Editable header (name, brands, comments)
 * - 5 tabs for different rule types
 * - Back navigation to list
 */
export function BlacklistDetailView({ blacklistId }: BlacklistDetailViewProps) {
  // Fetch blacklist data (mock) - memoized to prevent infinite loops
  const blacklist = React.useMemo(
    () => getBlacklistById(blacklistId),
    [blacklistId]
  )

  const rules = React.useMemo(
    () => getRulesForBlacklist(blacklistId),
    [blacklistId]
  )

  // Header edit state
  const [isEditing, setIsEditing] = React.useState(false)
  const [editedName, setEditedName] = React.useState(blacklist?.name || "")
  const [editedBrands, setEditedBrands] = React.useState<string[]>(blacklist?.brands || [])
  const [editedComments, setEditedComments] = React.useState(blacklist?.comments || "")
  const [isSaving, setIsSaving] = React.useState(false)

  // Active tab state
  const [activeTab, setActiveTab] = React.useState("substances")

  // Reset edit state when blacklist ID changes (not object reference)
  React.useEffect(() => {
    if (blacklist) {
      setEditedName(blacklist.name)
      setEditedBrands(blacklist.brands)
      setEditedComments(blacklist.comments || "")
    }
  }, [blacklist])

  if (!blacklist) {
    return (
      <div className="flex h-[calc(100vh-2rem)] items-center justify-center">
        <div className="text-center">
          <h1 className="text-2xl font-bold text-slate-900">Blacklist Not Found</h1>
          <p className="text-slate-600 mt-2">
            The blacklist you are looking for does not exist.
          </p>
          <Link href="/blacklists">
            <Button variant="outline" className="mt-4">
              <ArrowLeft className="mr-2 h-4 w-4" />
              Back to Blacklists
            </Button>
          </Link>
        </div>
      </div>
    )
  }

  const handleStartEditing = () => {
    setIsEditing(true)
  }

  const handleCancelEditing = () => {
    setEditedName(blacklist.name)
    setEditedBrands(blacklist.brands)
    setEditedComments(blacklist.comments || "")
    setIsEditing(false)
  }

  const handleSave = async () => {
    if (!editedName.trim()) {
      toast.error("Blacklist name is required")
      return
    }

    setIsSaving(true)
    try {
      // Mock API call
      await new Promise((resolve) => setTimeout(resolve, 500))
      toast.success("Blacklist updated successfully")
      setIsEditing(false)
    } catch (error) {
      toast.error("Failed to update blacklist")
    } finally {
      setIsSaving(false)
    }
  }

  const handleAddBrand = (brand: string) => {
    if (brand && !editedBrands.includes(brand)) {
      setEditedBrands([...editedBrands, brand])
    }
  }

  const handleRemoveBrand = (brand: string) => {
    setEditedBrands(editedBrands.filter((b) => b !== brand))
  }

  // Get available brands (exclude already selected)
  const availableBrands = mockBrandOptions.filter(
    (b) => !editedBrands.includes(b.name)
  )

  // Count rules for each tab
  const substanceCount = rules.substanceRules.length
  const impurityCount = rules.impurityRules.length
  const warningCount = rules.warningRules.length
  const originCount = rules.originRules.length
  const regulatoryCount = rules.regulatoryScope?.regions.length || 0

  return (
    <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4">
      {/* Back Navigation */}
      <div className="shrink-0">
        <Link
          href="/blacklists"
          className="inline-flex items-center text-sm text-slate-600 hover:text-slate-900 transition-colors"
        >
          <ArrowLeft className="mr-1 h-4 w-4" />
          Back to Blacklists
        </Link>
      </div>

      {/* Header Card */}
      <Card className="shrink-0 border-slate-200 bg-white shadow-sm">
        <CardHeader className="pb-4">
          <div className="flex items-start justify-between">
            <div className="flex-1 min-w-0">
              {isEditing ? (
                <Input
                  value={editedName}
                  onChange={(e) => setEditedName(e.target.value)}
                  className="text-xl font-bold max-w-md"
                  placeholder="Blacklist name"
                  autoFocus
                />
              ) : (
                <h1 className="text-xl md:text-2xl font-bold text-slate-900 truncate">
                  {blacklist.name}
                </h1>
              )}
            </div>

            {/* Edit/Save buttons */}
            <div className="flex items-center gap-2 ml-4">
              {isEditing ? (
                <>
                  <Button
                    variant="ghost"
                    size="sm"
                    onClick={handleCancelEditing}
                    disabled={isSaving}
                  >
                    <X className="h-4 w-4 mr-1" />
                    Cancel
                  </Button>
                  <Button size="sm" onClick={handleSave} disabled={isSaving}>
                    <Save className="h-4 w-4 mr-1" />
                    {isSaving ? "Saving..." : "Save"}
                  </Button>
                </>
              ) : (
                <Button variant="outline" size="sm" onClick={handleStartEditing}>
                  <Edit className="h-4 w-4 mr-1" />
                  Edit
                </Button>
              )}
            </div>
          </div>
        </CardHeader>

        <CardContent className="space-y-4">
          {/* Brands */}
          <div>
            <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
              Brands
            </label>
            {isEditing ? (
              <div className="mt-1 space-y-2">
                <Select value="" onValueChange={handleAddBrand}>
                  <SelectTrigger className="max-w-xs">
                    <SelectValue placeholder="Add a brand..." />
                  </SelectTrigger>
                  <SelectContent>
                    {availableBrands.length > 0 ? (
                      availableBrands.map((brand) => (
                        <SelectItem key={brand.id} value={brand.name}>
                          {brand.name}
                        </SelectItem>
                      ))
                    ) : (
                      <div className="px-2 py-1.5 text-sm text-slate-500">
                        All brands selected
                      </div>
                    )}
                  </SelectContent>
                </Select>

                {editedBrands.length > 0 && (
                  <div className="flex flex-wrap gap-1">
                    {editedBrands.map((brand) => (
                      <Badge
                        key={brand}
                        variant="secondary"
                        className="text-xs bg-blue-50 text-blue-700 gap-1"
                      >
                        {brand}
                        <button
                          type="button"
                          onClick={() => handleRemoveBrand(brand)}
                          className="hover:bg-blue-100 rounded-full p-0.5"
                        >
                          <X className="h-3 w-3" />
                        </button>
                      </Badge>
                    ))}
                  </div>
                )}
              </div>
            ) : (
              <div className="mt-1 flex flex-wrap gap-1">
                {blacklist.brands.length > 0 ? (
                  blacklist.brands.map((brand) => (
                    <Badge
                      key={brand}
                      variant="secondary"
                      className="text-xs bg-slate-100 text-slate-700"
                    >
                      {brand}
                    </Badge>
                  ))
                ) : (
                  <span className="text-sm text-slate-500">No brands associated</span>
                )}
              </div>
            )}
          </div>

          {/* Comments */}
          <div>
            <label className="text-xs font-medium text-slate-500 uppercase tracking-wide">
              Comments
            </label>
            {isEditing ? (
              <Textarea
                value={editedComments}
                onChange={(e) => setEditedComments(e.target.value)}
                className="mt-1 min-h-[60px]"
                placeholder="Add notes about this blacklist..."
              />
            ) : (
              <p className="mt-1 text-sm text-slate-700">
                {blacklist.comments || (
                  <span className="text-slate-500 italic">No comments</span>
                )}
              </p>
            )}
          </div>

          {/* Metadata */}
          <div className="text-xs text-slate-500 pt-2 border-t border-slate-100">
            Created {new Date(blacklist.createdAt).toLocaleDateString()} by{" "}
            {blacklist.createdBy} • Modified{" "}
            {new Date(blacklist.updatedAt).toLocaleDateString()} by {blacklist.updatedBy}
          </div>
        </CardContent>
      </Card>

      {/* Tabs */}
      <div className="flex-1 min-h-0">
        <Tabs value={activeTab} onValueChange={setActiveTab} className="h-full flex flex-col">
          <TabsList className="shrink-0 w-full justify-start bg-slate-100 rounded-lg p-1 h-auto flex-wrap">
            <TabsTrigger
              value="substances"
              className="data-[state=active]:bg-white data-[state=active]:shadow-sm rounded-md px-3 py-2"
            >
              Substances
              {substanceCount > 0 && (
                <Badge variant="secondary" className="ml-2 text-xs bg-blue-50 text-blue-700">
                  {substanceCount}
                </Badge>
              )}
            </TabsTrigger>
            <TabsTrigger
              value="impurities"
              className="data-[state=active]:bg-white data-[state=active]:shadow-sm rounded-md px-3 py-2"
            >
              Impurities
              {impurityCount > 0 && (
                <Badge variant="secondary" className="ml-2 text-xs bg-purple-50 text-purple-700">
                  {impurityCount}
                </Badge>
              )}
            </TabsTrigger>
            <TabsTrigger
              value="warnings"
              className="data-[state=active]:bg-white data-[state=active]:shadow-sm rounded-md px-3 py-2"
            >
              RM Warnings
              {warningCount > 0 && (
                <Badge variant="secondary" className="ml-2 text-xs bg-amber-50 text-amber-700">
                  {warningCount}
                </Badge>
              )}
            </TabsTrigger>
            <TabsTrigger
              value="origins"
              className="data-[state=active]:bg-white data-[state=active]:shadow-sm rounded-md px-3 py-2"
            >
              Origins
              {originCount > 0 && (
                <Badge variant="secondary" className="ml-2 text-xs bg-green-50 text-green-700">
                  {originCount}
                </Badge>
              )}
            </TabsTrigger>
            <TabsTrigger
              value="regulatory"
              className="data-[state=active]:bg-white data-[state=active]:shadow-sm rounded-md px-3 py-2"
            >
              Regulatory Scope
              {regulatoryCount > 0 && (
                <Badge variant="secondary" className="ml-2 text-xs bg-slate-100 text-slate-700">
                  {regulatoryCount}
                </Badge>
              )}
            </TabsTrigger>
          </TabsList>

          <div className="flex-1 min-h-0 mt-4">
            <TabsContent value="substances" className="h-full m-0">
              <SubstancesTab
                blacklistId={blacklistId}
                rules={rules.substanceRules}
              />
            </TabsContent>

            <TabsContent value="impurities" className="h-full m-0">
              <ImpuritiesTab
                blacklistId={blacklistId}
                rules={rules.impurityRules}
              />
            </TabsContent>

            <TabsContent value="warnings" className="h-full m-0">
              <WarningsTab
                blacklistId={blacklistId}
                rules={rules.warningRules}
              />
            </TabsContent>

            <TabsContent value="origins" className="h-full m-0">
              <OriginsTab
                blacklistId={blacklistId}
                rules={rules.originRules}
              />
            </TabsContent>

            <TabsContent value="regulatory" className="h-full m-0">
              <RegulatoryTab
                blacklistId={blacklistId}
                scope={rules.regulatoryScope || null}
              />
            </TabsContent>
          </div>
        </Tabs>
      </div>
    </div>
  )
}
