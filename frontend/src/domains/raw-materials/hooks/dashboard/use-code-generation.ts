"use client"

import { useCallback, useState } from "react"
import { toast } from "sonner"
import { generateCodePreview } from "@/domains/raw-materials/api/sites"

// ============================================================================
// Types
// ============================================================================

export interface UseCodeGenerationReturn {
  isGenerating: boolean
  generateCode: () => Promise<string>
}

// ============================================================================
// Hook
// ============================================================================

/**
 * Hook for generating code previews
 * Handles API calls and loading state for code generation
 */
export function useCodeGeneration(): UseCodeGenerationReturn {
  const [isGenerating, setIsGenerating] = useState(false)

  const generateCode = useCallback(async (): Promise<string> => {
    try {
      setIsGenerating(true)
      const code = await generateCodePreview()
      toast.success(`Code generated: ${code}`)
      return code
    } catch (error: any) {
      const errorMessage = error?.message || "Failed to generate code"
      toast.error(errorMessage)
      throw error
    } finally {
      setIsGenerating(false)
    }
  }, [])

  return {
    isGenerating,
    generateCode,
  }
}
