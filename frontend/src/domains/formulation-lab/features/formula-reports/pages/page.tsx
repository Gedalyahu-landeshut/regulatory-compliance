"use client"

import { useState } from "react"
import {
  FileText,
  Layout,
  Table,
  BarChart3,
  Image,
  Type,
  Plus,
  GripVertical,
  Download,
  Share2,
  Link2,
  Eye,
  Edit3,
  Trash2,
  Copy,
  Clock,
  CheckCircle2,
  Users,
  Sparkles,
  ExternalLink,
  ChevronDown
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Input } from "@/shared/ui/input"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { cn } from "@/shared/lib/utils"

// ============================================================================
// BLOCK TYPES
// ============================================================================

type BlockType = 'text' | 'table' | 'chart' | 'image' | 'heading'

interface Block {
  id: string
  type: BlockType
  content: any
}

// ============================================================================
// BLOCK PALETTE
// ============================================================================

function BlockPalette({ onAddBlock }: { onAddBlock: (type: BlockType) => void }) {
  const blocks = [
    { type: 'heading' as BlockType, icon: Type, label: 'Heading' },
    { type: 'text' as BlockType, icon: FileText, label: 'Text' },
    { type: 'table' as BlockType, icon: Table, label: 'Table' },
    { type: 'chart' as BlockType, icon: BarChart3, label: 'Chart' },
    { type: 'image' as BlockType, icon: Image, label: 'Image' },
  ]

  return (
    <div className="flex flex-wrap gap-2 rounded-lg border border-dashed border-zinc-300 bg-zinc-50 p-4">
      <p className="w-full text-xs font-medium text-zinc-500 mb-2">Add Block</p>
      {blocks.map(block => (
        <Button
          key={block.type}
          variant="outline"
          size="sm"
          className="gap-1.5"
          onClick={() => onAddBlock(block.type)}
        >
          <block.icon className="h-4 w-4" />
          {block.label}
        </Button>
      ))}
    </div>
  )
}

// ============================================================================
// REPORT BLOCK
// ============================================================================

function ReportBlock({ block, onDelete, isEditing }: {
  block: Block
  onDelete: () => void
  isEditing: boolean
}) {
  const renderContent = () => {
    switch (block.type) {
      case 'heading':
        return (
          <h2
            className="text-xl font-bold text-zinc-900 outline-none focus:ring-2 focus:ring-violet-200 focus:ring-offset-2 rounded"
            contentEditable={isEditing}
            suppressContentEditableWarning={true}
          >
            {block.content.text || 'Click to edit heading...'}
          </h2>
        )
      case 'text':
        return (
          <p
            className="text-zinc-700 outline-none focus:ring-2 focus:ring-violet-200 focus:ring-offset-2 rounded"
            contentEditable={isEditing}
            suppressContentEditableWarning={true}
          >
            {block.content.text || 'Click to add text...'}
          </p>
        )
      case 'table':
        return (
          <div className="overflow-x-auto">
            <table className="w-full border-collapse">
              <thead>
                <tr className="bg-zinc-100">
                  <th className="border border-zinc-200 px-4 py-2 text-left text-sm font-medium">Parameter</th>
                  <th className="border border-zinc-200 px-4 py-2 text-left text-sm font-medium">Specification</th>
                  <th className="border border-zinc-200 px-4 py-2 text-left text-sm font-medium">Result</th>
                </tr>
              </thead>
              <tbody>
                <tr>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">pH</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">5.5 - 6.5</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm text-green-600">5.8 ✓</td>
                </tr>
                <tr>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">Viscosity</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">40,000 - 55,000 cPs</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm text-green-600">45,000 cPs ✓</td>
                </tr>
                <tr>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">Appearance</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm">White cream</td>
                  <td className="border border-zinc-200 px-4 py-2 text-sm text-green-600">Conform ✓</td>
                </tr>
              </tbody>
            </table>
          </div>
        )
      case 'chart':
        return (
          <div className="flex h-48 items-center justify-center rounded-lg bg-gradient-to-br from-violet-50 to-violet-50">
            <div className="text-center">
              <BarChart3 className="mx-auto h-12 w-12 text-violet-400" />
              <p className="mt-2 text-sm text-zinc-500">Stability Trend Chart</p>
              <p className="text-xs text-zinc-400">pH over time (T0 - T3M)</p>
            </div>
          </div>
        )
      case 'image':
        return (
          <div className="flex h-48 items-center justify-center rounded-lg border-2 border-dashed border-zinc-300 bg-zinc-50">
            <div className="text-center">
              <Image className="mx-auto h-12 w-12 text-zinc-400" aria-label="Upload image icon" />
              <p className="mt-2 text-sm text-zinc-500">Click to upload image</p>
            </div>
          </div>
        )
      default:
        return null
    }
  }

  return (
    <div className="group relative rounded-lg border border-zinc-200 bg-white p-4 hover:border-zinc-300 hover:shadow-sm">
      {isEditing && (
        <div className="absolute -left-10 top-1/2 -translate-y-1/2 opacity-0 group-hover:opacity-100 transition-opacity">
          <Button variant="ghost" size="icon" className="h-8 w-8 cursor-grab">
            <GripVertical className="h-4 w-4 text-zinc-400" />
          </Button>
        </div>
      )}

      {renderContent()}

      {isEditing && (
        <div className="absolute -right-2 top-2 flex gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
          <Button variant="ghost" size="icon" className="h-7 w-7 bg-white shadow-sm">
            <Edit3 className="h-3 w-3" />
          </Button>
          <Button variant="ghost" size="icon" className="h-7 w-7 bg-white shadow-sm text-red-500" onClick={onDelete}>
            <Trash2 className="h-3 w-3" />
          </Button>
        </div>
      )}
    </div>
  )
}

// ============================================================================
// LIVE SHARE WIDGET
// ============================================================================

function LiveShareWidget() {
  const [shareLink, setShareLink] = useState('')

  const generateLink = () => {
    setShareLink('https://regplatform.app/reports/ECN-RPT-001?token=abc123')
  }

  return (
    <Card className="border-green-200 bg-gradient-to-br from-green-50/50 to-emerald-50/50">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <Share2 className="h-5 w-5 text-green-600" />
          <CardTitle className="text-base">Live Share</CardTitle>
        </div>
        <CardDescription>Share a live-updating link instead of static PDF</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        {shareLink ? (
          <>
            <div className="flex items-center gap-2 rounded-lg bg-white p-2">
              <Link2 className="h-4 w-4 text-green-600" />
              <span className="flex-1 truncate text-xs font-mono">{shareLink}</span>
              <Button size="sm" variant="ghost">
                <Copy className="h-4 w-4" />
              </Button>
            </div>
            <div className="flex items-center gap-2 text-xs text-green-700">
              <CheckCircle2 className="h-4 w-4" />
              Link active - updates in real-time
            </div>
          </>
        ) : (
          <Button onClick={generateLink} className="w-full gap-2">
            <Link2 className="h-4 w-4" />
            Generate Live Link
          </Button>
        )}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// REPORT TEMPLATES
// ============================================================================

function ReportTemplates() {
  const templates = [
    { name: 'Stability Report', icon: Clock },
    { name: 'QC Summary', icon: CheckCircle2 },
    { name: 'Regulatory Dossier', icon: FileText },
    { name: 'Client Presentation', icon: Users },
  ]

  return (
    <Card>
      <CardHeader className="pb-2">
        <CardTitle className="text-base">Templates</CardTitle>
        <CardDescription>Quick-start with pre-built layouts</CardDescription>
      </CardHeader>
      <CardContent className="space-y-2">
        {templates.map(template => (
          <Button
            key={template.name}
            variant="outline"
            className="w-full justify-start gap-2"
          >
            <template.icon className="h-4 w-4" />
            {template.name}
          </Button>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function FormulaReportsPage() {
  const [isEditing, setIsEditing] = useState(true)
  const [blocks, setBlocks] = useState<Block[]>([
    { id: '1', type: 'heading', content: { text: 'Hydrating Day Cream - Formula Report' } },
    { id: '2', type: 'text', content: { text: 'This report summarizes the development and testing of formula ECN-2024-001 for the Summer Collection 2025 project.' } },
    { id: '3', type: 'table', content: {} },
    { id: '4', type: 'chart', content: {} },
  ])

  const addBlock = (type: BlockType) => {
    setBlocks([...blocks, {
      id: Date.now().toString(),
      type,
      content: type === 'heading' ? { text: 'New Section' } : type === 'text' ? { text: 'Add your content here...' } : {}
    }])
  }

  const deleteBlock = (id: string) => {
    setBlocks(blocks.filter(b => b.id !== id))
  }

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-7xl space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Formula Reports</h1>
            <p className="text-zinc-500">Notion-style report builder with live sharing</p>
          </div>
          <div className="flex gap-2">
            <Button variant="outline" onClick={() => setIsEditing(!isEditing)}>
              {isEditing ? (
                <>
                  <Eye className="mr-2 h-4 w-4" />
                  Preview
                </>
              ) : (
                <>
                  <Edit3 className="mr-2 h-4 w-4" />
                  Edit
                </>
              )}
            </Button>
            <Button variant="outline" className="gap-2">
              <Download className="h-4 w-4" />
              Export PDF
            </Button>
            <Button className="gap-2">
              <Sparkles className="h-4 w-4" />
              Generate with AI
            </Button>
          </div>
        </div>

        {/* Main Content */}
        <div className="grid gap-6 lg:grid-cols-4">
          {/* Report Builder */}
          <div className="lg:col-span-3 space-y-4">
            <Card>
              <CardContent className="p-6 space-y-4">
                {blocks.map(block => (
                  <ReportBlock
                    key={block.id}
                    block={block}
                    onDelete={() => deleteBlock(block.id)}
                    isEditing={isEditing}
                  />
                ))}

                {isEditing && <BlockPalette onAddBlock={addBlock} />}
              </CardContent>
            </Card>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            <LiveShareWidget />
            <ReportTemplates />

            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-base">Export Formats</CardTitle>
              </CardHeader>
              <CardContent className="space-y-2">
                <Button variant="outline" className="w-full justify-start gap-2">
                  <FileText className="h-4 w-4" />
                  PDF Document
                </Button>
                <Button variant="outline" className="w-full justify-start gap-2">
                  <Table className="h-4 w-4" />
                  Excel Spreadsheet
                </Button>
                <Button variant="outline" className="w-full justify-start gap-2">
                  <ExternalLink className="h-4 w-4" />
                  PowerPoint
                </Button>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </div>
  )
}
