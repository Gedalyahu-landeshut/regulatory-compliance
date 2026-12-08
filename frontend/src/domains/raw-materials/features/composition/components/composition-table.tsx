"use client"

import * as React from "react"
import {
  Plus,
  Edit,
  Trash2,
  History,
  Save,
  X,
  AlertTriangle,
  CheckCircle2,
  GitBranch,
} from "lucide-react"
import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { toast } from "sonner"

import type { CompositionEntry, CompositionVersion, Substance } from "@/shared/types"
import { Button } from "@/shared/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
  TableFooter,
} from "@/shared/ui/table"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import {
  Form,
  FormControl,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
  FormDescription,
} from "@/shared/ui/form"
import { Input } from "@/shared/ui/input"
import { Textarea } from "@/shared/ui/textarea"
import { Combobox } from "@/shared/ui/combobox"
import { Badge } from "@/shared/ui/badge"
import { Alert, AlertDescription } from "@/shared/ui/alert"
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/shared/ui/select"

// Mock data for substances - replace with API call
const MOCK_SUBSTANCES = [
  {
    id: "sub-1",
    euName: "Aqua",
    usName: "Water",
    casEinecsPairs: [
      { id: "cas-1", cas: "7732-18-5", einecs: "231-791-2", createdDate: "", createdBy: "" },
    ],
    families: ["Solvents"],
    functions: ["Solvent"],
    restrictions: [],
    allergens26: [],
    functionsInventory: [],
    documents: [],
    notes: [],
    status: "active" as const,
    createdDate: "",
    createdBy: "",
    modifiedDate: "",
    modifiedBy: "",
  },
]

// Mock composition data
const MOCK_COMPOSITION: CompositionVersion = {
  id: "ver-1",
  rawMaterialId: "rm-1",
  versionNumber: 1,
  status: "active",
  comment: "Initial composition",
  entries: [],
  totalPercentage: 0,
  createdAt: "2024-01-01T00:00:00Z",
  createdBy: "Admin",
}

// Validation schema with proper number coercion
const entrySchema = z.object({
  substanceId: z.string().min(1, "Substance is required"),
  selectedCasNumber: z.string().optional(),
  percentageUsed: z.number().min(0).max(100, "Must be between 0 and 100"),
  percentageMin: z.number().min(0).max(100).optional(),
  percentageMax: z.number().min(0).max(100).optional(),
  origins: z.string().optional(),
  reachRegistrationNumber: z.string().optional(),
})

// Infer FormData type from schema
type FormData = z.infer<typeof entrySchema>

interface CompositionTableProps {
  rawMaterialId: string
  onEntriesChange?: (entries: CompositionEntry[]) => void
}

export function CompositionTable({ rawMaterialId, onEntriesChange }: CompositionTableProps) {
  const [currentVersion, setCurrentVersion] = React.useState<CompositionVersion>(MOCK_COMPOSITION)
  const [entries, setEntries] = React.useState<CompositionEntry[]>([])
  const [isAddDialogOpen, setIsAddDialogOpen] = React.useState(false)
  const [isEditDialogOpen, setIsEditDialogOpen] = React.useState(false)
  const [isVersionDialogOpen, setIsVersionDialogOpen] = React.useState(false)
  const [selectedEntry, setSelectedEntry] = React.useState<CompositionEntry | null>(null)
  const [selectedSubstance, setSelectedSubstance] = React.useState<Substance | null>(null)
  const [versionComment, setVersionComment] = React.useState("")

  const form = useForm<FormData>({
    resolver: zodResolver(entrySchema),
    defaultValues: {
      substanceId: "",
      selectedCasNumber: "",
      percentageUsed: 0,
      percentageMin: undefined,
      percentageMax: undefined,
      origins: "",
      reachRegistrationNumber: "",
    },
  })

  // Notify parent component when entries change
  React.useEffect(() => {
    if (onEntriesChange) {
      onEntriesChange(entries)
    }
  }, [entries, onEntriesChange])

  // Calculate total percentage
  const totalPercentage = React.useMemo(() => {
    return entries.reduce((sum, entry) => sum + entry.percentageUsed, 0)
  }, [entries])

  // Get status of total percentage
  const getTotalStatus = () => {
    if (totalPercentage < 100) {
      return {
        type: "warning",
        message: `⚠️ Composition incomplete: Total = ${totalPercentage.toFixed(2)}%`,
        color: "bg-orange-50 border-orange-200 text-orange-800",
      }
    } else if (totalPercentage > 100) {
      return {
        type: "error",
        message: `❌ Invalid composition: Total = ${totalPercentage.toFixed(2)}%`,
        color: "bg-red-50 border-red-200 text-red-800",
      }
    }
    return {
      type: "success",
      message: `✓ Valid composition: Total = ${totalPercentage.toFixed(2)}%`,
      color: "bg-green-50 border-green-200 text-green-800",
    }
  }

  const status = getTotalStatus()

  const handleAddEntry = () => {
    form.reset()
    setSelectedSubstance(null)
    setIsAddDialogOpen(true)
  }

  const handleEditEntry = (entry: CompositionEntry) => {
    setSelectedEntry(entry)
    form.reset({
      substanceId: entry.substanceId,
      selectedCasNumber: entry.selectedCasNumber,
      percentageUsed: entry.percentageUsed,
      percentageMin: entry.percentageMin,
      percentageMax: entry.percentageMax,
      origins: entry.origins,
      reachRegistrationNumber: entry.reachRegistrationNumber,
    })

    // Find and set the substance for CAS dropdown
    const substance = MOCK_SUBSTANCES.find((s) => s.id === entry.substanceId)
    if (substance) {
      setSelectedSubstance(substance as any)
    }

    setIsEditDialogOpen(true)
  }

  const handleSubstanceChange = (substanceId: string) => {
    const substance = MOCK_SUBSTANCES.find((s) => s.id === substanceId)
    if (substance) {
      setSelectedSubstance(substance as any)

      // Auto-select CAS if only one available
      if ((substance as any).casEinecsPairs?.length === 1) {
        form.setValue("selectedCasNumber", (substance as any).casEinecsPairs[0].cas)
      }
    }
  }

  const onSubmitAdd = async (data: FormData) => {
    try {
      const substance = MOCK_SUBSTANCES.find((s) => s.id === data.substanceId)
      if (!substance) return

      // Check for duplicates
      const duplicate = entries.find(
        (e) => e.substanceId === data.substanceId && e.selectedCasNumber === data.selectedCasNumber
      )

      if (duplicate) {
        toast.error("This substance with the selected CAS number already exists in the composition")
        return
      }

      const newEntry: CompositionEntry = {
        id: `entry-${Date.now()}`,
        rawMaterialId,
        versionId: currentVersion.id,
        substanceId: data.substanceId,
        inciNameEU: substance.euName,
        inciNameUS: substance.usName,
        selectedCasNumber: data.selectedCasNumber ?? "",
        percentageUsed: data.percentageUsed,
        percentageMin: data.percentageMin,
        percentageMax: data.percentageMax,
        origins: data.origins,
        reachRegistrationNumber: data.reachRegistrationNumber,
        createdAt: new Date().toISOString(),
        createdBy: "Current User",
        updatedAt: new Date().toISOString(),
        updatedBy: "Current User",
      }

      setEntries((prev) => [...prev, newEntry])
      setIsAddDialogOpen(false)
      toast.success("Composition entry added successfully")
    } catch (error) {
      toast.error("Failed to add composition entry")
      console.error(error)
    }
  }

  const onSubmitEdit = async (data: FormData) => {
    try {
      if (!selectedEntry) return

      const substance = MOCK_SUBSTANCES.find((s) => s.id === data.substanceId)
      if (!substance) return

      setEntries((prev) =>
        prev.map((entry) =>
          entry.id === selectedEntry.id
            ? {
              ...entry,
              substanceId: data.substanceId,
              inciNameEU: substance.euName,
              inciNameUS: substance.usName,
              selectedCasNumber: data.selectedCasNumber ?? "",
              percentageUsed: data.percentageUsed,
              percentageMin: data.percentageMin,
              percentageMax: data.percentageMax,
              origins: data.origins,
              reachRegistrationNumber: data.reachRegistrationNumber,
              updatedAt: new Date().toISOString(),
              updatedBy: "Current User",
            }
            : entry
        )
      )

      setIsEditDialogOpen(false)
      toast.success("Composition entry updated successfully")
    } catch (error) {
      toast.error("Failed to update composition entry")
      console.error(error)
    }
  }

  const handleDeleteEntry = (entry: CompositionEntry) => {
    setEntries((prev) => prev.filter((e) => e.id !== entry.id))
    toast.success("Composition entry deleted")
  }

  const handleCreateVersion = () => {
    if (!versionComment.trim()) {
      toast.error("Please provide a comment explaining the changes")
      return
    }

    // TODO: API call to create new version
    const newVersion: CompositionVersion = {
      id: `ver-${Date.now()}`,
      rawMaterialId,
      versionNumber: currentVersion.versionNumber + 1,
      status: "active",
      comment: versionComment,
      entries: entries,
      totalPercentage,
      createdAt: new Date().toISOString(),
      createdBy: "Current User",
    }

    // Archive current version
    setCurrentVersion(newVersion)
    setVersionComment("")
    setIsVersionDialogOpen(false)
    toast.success(`Version ${newVersion.versionNumber} created successfully`)
  }

  // Transform substances for combobox
  const substanceOptions = MOCK_SUBSTANCES.map((s) => ({
    label: `${s.euName} / ${s.usName}`,
    value: s.id,
    searchTerms: [s.euName, s.usName, ...s.casEinecsPairs.map((c) => c.cas)].join(" "),
  }))

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-start justify-between">
            <div className="flex-1">
              <div className="flex items-center gap-3">
                <CardTitle>Composition</CardTitle>
                <Badge variant="outline" className="gap-1">
                  <GitBranch className="h-3 w-3" />
                  Version {currentVersion.versionNumber}
                </Badge>
              </div>
            </div>
            <div className="flex gap-2">
              <Button variant="outline" size="sm" className="gap-2">
                <History className="h-4 w-4" />
                History
              </Button>
              <Button
                variant="outline"
                size="sm"
                onClick={() => setIsVersionDialogOpen(true)}
                className="gap-2"
              >
                <GitBranch className="h-4 w-4" />
                New Version
              </Button>
              <Button onClick={handleAddEntry} size="sm" className="gap-2">
                <Plus className="h-4 w-4" />
                Add Substance
              </Button>
            </div>
          </div>
        </CardHeader>
        <CardContent className="space-y-4">
          {/* Total Percentage Alert */}
          <Alert className={status.color}>
            <AlertDescription className="font-medium">{status.message}</AlertDescription>
          </Alert>

          {/* Composition Table */}
          <div className="rounded-md border">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>INCI Name (EU)</TableHead>
                  <TableHead>INCI Name (US)</TableHead>
                  <TableHead>CAS Number</TableHead>
                  <TableHead className="text-right">% Used</TableHead>
                  <TableHead className="text-right">% Min</TableHead>
                  <TableHead className="text-right">% Max</TableHead>
                  <TableHead>Origins</TableHead>
                  <TableHead>REACH No.</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {entries.length === 0 ? (
                  <TableRow>
                    <TableCell colSpan={9} className="text-center text-muted-foreground py-8">
                      No composition entries yet. Click &quot;Add Substance&quot; to begin.
                    </TableCell>
                  </TableRow>
                ) : (
                  entries.map((entry) => (
                    <TableRow key={entry.id}>
                      <TableCell className="font-medium">{entry.inciNameEU}</TableCell>
                      <TableCell>{entry.inciNameUS}</TableCell>
                      <TableCell className="font-mono text-sm">{entry.selectedCasNumber}</TableCell>
                      <TableCell className="text-right font-medium">
                        {entry.percentageUsed.toFixed(6)}%
                      </TableCell>
                      <TableCell className="text-right">
                        {entry.percentageMin ? `${entry.percentageMin.toFixed(6)}%` : "—"}
                      </TableCell>
                      <TableCell className="text-right">
                        {entry.percentageMax ? `${entry.percentageMax.toFixed(6)}%` : "—"}
                      </TableCell>
                      <TableCell className="max-w-[120px] truncate">{entry.origins || "—"}</TableCell>
                      <TableCell className="font-mono text-xs">
                        {entry.reachRegistrationNumber || "—"}
                      </TableCell>
                      <TableCell className="text-right">
                        <div className="flex justify-end gap-2">
                          <Button
                            variant="ghost"
                            size="icon"
                            onClick={() => handleEditEntry(entry)}
                          >
                            <Edit className="h-4 w-4" />
                          </Button>
                          <Button
                            variant="ghost"
                            size="icon"
                            onClick={() => handleDeleteEntry(entry)}
                          >
                            <Trash2 className="h-4 w-4" />
                          </Button>
                        </div>
                      </TableCell>
                    </TableRow>
                  ))
                )}
              </TableBody>
              {entries.length > 0 && (
                <TableFooter>
                  <TableRow>
                    <TableCell colSpan={3} className="font-semibold">
                      Total
                    </TableCell>
                    <TableCell className="text-right font-bold">
                      {totalPercentage.toFixed(6)}%
                    </TableCell>
                    <TableCell colSpan={5} />
                  </TableRow>
                </TableFooter>
              )}
            </Table>
          </div>
        </CardContent>
      </Card>

      {/* Add/Edit Entry Dialog */}
      <Dialog
        open={isAddDialogOpen || isEditDialogOpen}
        onOpenChange={(open) => {
          if (!open) {
            setIsAddDialogOpen(false)
            setIsEditDialogOpen(false)
          }
        }}
      >
        <DialogContent className="max-w-3xl">
          <DialogHeader>
            <DialogTitle>{isEditDialogOpen ? "Edit" : "Add"} Composition Entry</DialogTitle>
            <DialogDescription>
              {isEditDialogOpen
                ? "Update the substance details in this composition"
                : "Add a new substance to this composition"}
            </DialogDescription>
          </DialogHeader>

          <Form {...form}>
            <form
              onSubmit={form.handleSubmit(isEditDialogOpen ? onSubmitEdit : onSubmitAdd)}
              className="space-y-4"
            >
              <div className="grid gap-4 md:grid-cols-2">
                {/* Substance Selection */}
                <FormField
                  control={form.control}
                  name="substanceId"
                  render={({ field }) => (
                    <FormItem className="md:col-span-2">
                      <FormLabel>Substance (INCI Name) *</FormLabel>
                      <FormControl>
                        <Combobox
                          options={substanceOptions}
                          value={field.value}
                          onValueChange={(value) => {
                            field.onChange(value)
                            handleSubstanceChange(value)
                          }}
                          placeholder="Search by INCI name or CAS number..."
                          searchPlaceholder="Search substances..."
                          emptyText="No substance found"
                        />
                      </FormControl>
                      <FormDescription>
                        Search by INCI name (EU/US) or CAS number
                      </FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* CAS Number Selection */}
                <FormField
                  control={form.control}
                  name="selectedCasNumber"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>CAS Number</FormLabel>
                      <Select
                        onValueChange={field.onChange}
                        value={field.value}
                        disabled={!selectedSubstance}
                      >
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select CAS number" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {(selectedSubstance as any)?.casEinecsPairs?.map((pair: any) => (
                            <SelectItem key={pair.id} value={pair.cas}>
                              {pair.cas}
                              {pair.einecs && ` (EINECS: ${pair.einecs})`}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      <FormDescription>
                        {selectedSubstance && (selectedSubstance as any).casEinecsPairs?.length > 1
                          ? "Multiple CAS numbers available - select one"
                          : "Selected from substance data"}
                      </FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* Percentage Used */}
                <FormField
                  control={form.control}
                  name="percentageUsed"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>% Used *</FormLabel>
                      <FormControl>
                        <Input
                          type="number"
                          step="0.000001"
                          min="0"
                          max="100"
                          placeholder="0.000000"
                          {...field}
                          onChange={(e) => field.onChange(e.target.valueAsNumber)}
                        />
                      </FormControl>
                      <FormDescription>Up to 6 decimal places</FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* Percentage Min */}
                <FormField
                  control={form.control}
                  name="percentageMin"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>% Min (Optional)</FormLabel>
                      <FormControl>
                        <Input
                          type="number"
                          step="0.000001"
                          min="0"
                          max="100"
                          placeholder="0.000000"
                          {...field}
                          onChange={(e) => field.onChange(e.target.value ? e.target.valueAsNumber : undefined)}
                        />
                      </FormControl>
                      <FormDescription>Minimum usage percentage</FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* Percentage Max */}
                <FormField
                  control={form.control}
                  name="percentageMax"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>% Max (Optional)</FormLabel>
                      <FormControl>
                        <Input
                          type="number"
                          step="0.000001"
                          min="0"
                          max="100"
                          placeholder="0.000000"
                          {...field}
                          onChange={(e) => field.onChange(e.target.value ? e.target.valueAsNumber : undefined)}
                        />
                      </FormControl>
                      <FormDescription>Maximum usage percentage</FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* Origins */}
                <FormField
                  control={form.control}
                  name="origins"
                  render={({ field }) => (
                    <FormItem className="md:col-span-2">
                      <FormLabel>Origins (Optional)</FormLabel>
                      <FormControl>
                        <Input placeholder="e.g., Plant-based, Europe" {...field} />
                      </FormControl>
                      <FormDescription>
                        Specific origin of this substance within this material
                      </FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                {/* REACH Registration Number */}
                <FormField
                  control={form.control}
                  name="reachRegistrationNumber"
                  render={({ field }) => (
                    <FormItem className="md:col-span-2">
                      <FormLabel>REACH Registration Number (Optional)</FormLabel>
                      <FormControl>
                        <Input
                          placeholder="e.g., 01-2119457610-43-XXXX"
                          className="font-mono"
                          {...field}
                        />
                      </FormControl>
                      <FormDescription>
                        REACH registration number for this substance in this material
                      </FormDescription>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => {
                    setIsAddDialogOpen(false)
                    setIsEditDialogOpen(false)
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit">{isEditDialogOpen ? "Save Changes" : "Add Entry"}</Button>
              </DialogFooter>
            </form>
          </Form>
        </DialogContent>
      </Dialog>

      {/* Create New Version Dialog */}
      <Dialog open={isVersionDialogOpen} onOpenChange={setIsVersionDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Create New Version</DialogTitle>
            <DialogDescription>
              Explain the reason for creating a new version. This helps maintain a clear history of
              changes.
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-4">
            <div>
              <label className="text-sm font-medium">Version Comment *</label>
              <Textarea
                value={versionComment}
                onChange={(e) => setVersionComment(e.target.value)}
                rows={4}
                placeholder="e.g., Updated supplier specification, Regulatory compliance adjustment..."
                className="mt-2"
              />
              <p className="text-xs text-muted-foreground mt-2">
                This comment is mandatory and will be permanently associated with this version.
              </p>
            </div>

            <Alert>
              <AlertDescription>
                <strong>Current Version:</strong> {currentVersion.versionNumber}
                <br />
                <strong>New Version:</strong> {currentVersion.versionNumber + 1}
                <br />
                <strong>Entries:</strong> {entries.length} substances
                <br />
                <strong>Total:</strong> {totalPercentage.toFixed(2)}%
              </AlertDescription>
            </Alert>
          </div>

          <DialogFooter>
            <Button variant="outline" onClick={() => setIsVersionDialogOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleCreateVersion}>Create Version</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  )
}
