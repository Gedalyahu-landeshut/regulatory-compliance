"use client"

import { useState, useEffect, useCallback, useRef } from "react"
import { toast } from "sonner"

import type { Substance } from "@/domains/substances/types"
import type { RestrictionData } from "@/domains/substances/api/restrictions"
import { getSubstances } from "@/domains/substances/api/substances"
import { copySubstanceRestrictions } from "@/domains/substances/api/restrictions"

// Debounce delay for search
const SEARCH_DEBOUNCE_MS = 300

/**
 * Copy dialog result details
 */
export interface CopyResultDetail {
  substanceId: string
  substanceName: string
  status: "success" | "error"
  copiedCount: number
  skippedCount: number
  overwrittenCount: number
  error?: string
}

/**
 * Copy operation results
 */
export interface CopyResults {
  totalSubstances: number
  successCount: number
  errorCount: number
  totalCopied: number
  totalSkipped: number
  totalOverwritten: number
  details: CopyResultDetail[]
}

/**
 * Copy progress tracking
 */
interface CopyProgress {
  [substanceId: string]: {
    status: "pending" | "copying" | "success" | "error"
    message?: string
    copiedCount?: number
    skippedCount?: number
    overwrittenCount?: number
  }
}

/**
 * useRestrictionsCopyDialog Hook
 *
 * Manages all logic for the copy restrictions dialog:
 * - Dialog open/close state
 * - Selected substances management
 * - Fetching available substances
 * - Copy operation processing
 * - Progress and results tracking
 *
 * Separates copy dialog logic from main table component
 */
export function useRestrictionsCopyDialog(substanceId: string) {
  // Dialog state
  const [isCopyDialogOpen, setIsCopyDialogOpen] = useState(false)
  const [selectedSubstances, setSelectedSubstances] = useState<string[]>([])

  // Substances list for copy
  const [substancesForCopy, setSubstancesForCopy] = useState<Substance[]>([])
  const [isLoadingSubstances, setIsLoadingSubstances] = useState(false)

  // Search state for server-side filtering
  const [searchTerm, setSearchTerm] = useState("")
  const [debouncedSearchTerm, setDebouncedSearchTerm] = useState("")
  const debounceTimerRef = useRef<NodeJS.Timeout | null>(null)

  // Progress dialog state
  const [isProgressDialogOpen, setIsProgressDialogOpen] = useState(false)
  const [copyProgress, setCopyProgress] = useState<CopyProgress>({})

  // Results dialog state
  const [isResultsDialogOpen, setIsResultsDialogOpen] = useState(false)
  const [copyResults, setCopyResults] = useState<CopyResults | null>(null)

  // Debounce search term
  useEffect(() => {
    if (debounceTimerRef.current) {
      clearTimeout(debounceTimerRef.current)
    }

    debounceTimerRef.current = setTimeout(() => {
      // Only trigger search after 3+ characters, or when cleared
      setDebouncedSearchTerm(searchTerm.length >= 3 ? searchTerm : "")
    }, SEARCH_DEBOUNCE_MS)

    return () => {
      if (debounceTimerRef.current) {
        clearTimeout(debounceTimerRef.current)
      }
    }
  }, [searchTerm])

  // Fetch substances when copy dialog opens or search term changes
  useEffect(() => {
    if (!isCopyDialogOpen) return

    const fetchSubstances = async () => {
      try {
        setIsLoadingSubstances(true)
        // Use server-side search with larger page size
        const response = await getSubstances({
          text: debouncedSearchTerm || undefined,
          textOperator: "CONTAINS",
          size: 100, // Fetch up to 100 substances
        })

        // Filter out the current substance
        const filtered = response.content.filter((s) => s.id !== substanceId)

        setSubstancesForCopy(filtered)
      } catch (error) {
        console.error("[useRestrictionsCopyDialog] Error fetching substances:", error)
        toast.error("Failed to load substances")
      } finally {
        setIsLoadingSubstances(false)
      }
    }

    fetchSubstances()
  }, [isCopyDialogOpen, substanceId, debouncedSearchTerm])

  // Handler: Open copy dialog
  const handleOpenCopyDialog = useCallback(() => {
    setIsCopyDialogOpen(true)
  }, [])

  // Handler: Close copy dialog
  const handleCloseCopyDialog = useCallback(() => {
    setIsCopyDialogOpen(false)
    setSelectedSubstances([])
    setSearchTerm("")
    setDebouncedSearchTerm("")
  }, [])

  // Handler: Copy restrictions to selected substances
  const handleCopyRestrictions = useCallback(
    async (selectedRestrictions: RestrictionData[]) => {
      // Close copy dialog and open progress dialog
      setIsCopyDialogOpen(false)
      setIsProgressDialogOpen(true)

      // Initialize progress for all substances
      const initialProgress: CopyProgress = {}
      selectedSubstances.forEach((id) => {
        initialProgress[id] = { status: "pending" }
      })
      setCopyProgress(initialProgress)

      // Prepare results
      const results: CopyResults = {
        totalSubstances: selectedSubstances.length,
        successCount: 0,
        errorCount: 0,
        totalCopied: 0,
        totalSkipped: 0,
        totalOverwritten: 0,
        details: [],
      }

      // Process each substance
      for (const targetSubstanceId of selectedSubstances) {
        const targetSubstance = substancesForCopy.find((s) => s.id === targetSubstanceId)
        const substanceName = targetSubstance?.euName || targetSubstanceId

        // Update progress to "copying"
        setCopyProgress((prev) => ({
          ...prev,
          [targetSubstanceId]: { status: "copying", message: "Copying restrictions..." },
        }))

        try {
          // Call backend API to copy restrictions
          const sourceRestrictionIds = selectedRestrictions.map((r) => r.id)
          const response = await copySubstanceRestrictions(substanceId, {
            sourceRestrictionIds,
            targetSubstanceIds: [targetSubstanceId],
          })

          // Backend returns counts from the response
          const copiedCount = response.createdRestrictionIds?.length || 0
          const skippedCount = 0
          const overwrittenCount = 0

          // Update progress to "success"
          setCopyProgress((prev) => ({
            ...prev,
            [targetSubstanceId]: {
              status: "success",
              message: `Copied: ${copiedCount}, Skipped: ${skippedCount}, Overwritten: ${overwrittenCount}`,
              copiedCount,
              skippedCount,
              overwrittenCount,
            },
          }))

          // Update results
          results.successCount++
          results.totalCopied += copiedCount
          results.totalSkipped += skippedCount
          results.totalOverwritten += overwrittenCount
          results.details.push({
            substanceId: targetSubstanceId,
            substanceName,
            status: "success",
            copiedCount,
            skippedCount,
            overwrittenCount,
          })
        } catch (error) {
          // Update progress to "error"
          const errorMessage = error instanceof Error ? error.message : "Unknown error"
          setCopyProgress((prev) => ({
            ...prev,
            [targetSubstanceId]: {
              status: "error",
              message: errorMessage,
            },
          }))

          // Update results
          results.errorCount++
          results.details.push({
            substanceId: targetSubstanceId,
            substanceName,
            status: "error",
            copiedCount: 0,
            skippedCount: 0,
            overwrittenCount: 0,
            error: errorMessage,
          })
        }
      }

      // Store final results
      setCopyResults(results)

      // Wait a bit before showing results
      await new Promise((resolve) => setTimeout(resolve, 1000))

      // Close progress dialog and show results
      setIsProgressDialogOpen(false)
      setIsResultsDialogOpen(true)

      // Reset copy dialog state
      setSelectedSubstances([])
    },
    [selectedSubstances, substanceId, substancesForCopy]
  )

  // Handler: Close results dialog
  const handleCloseResultsDialog = useCallback(() => {
    setIsResultsDialogOpen(false)
    setCopyResults(null)
  }, [])

  return {
    // Copy dialog state
    isCopyDialogOpen,
    setIsCopyDialogOpen,
    selectedSubstances,
    setSelectedSubstances,

    // Substances list
    substancesForCopy,
    isLoadingSubstances,

    // Search state (for server-side filtering)
    searchTerm,
    setSearchTerm,

    // Progress dialog
    isProgressDialogOpen,
    setIsProgressDialogOpen,
    copyProgress,

    // Results dialog
    isResultsDialogOpen,
    setIsResultsDialogOpen,
    copyResults,

    // Handlers
    handleOpenCopyDialog,
    handleCloseCopyDialog,
    handleCopyRestrictions,
    handleCloseResultsDialog,
  }
}
