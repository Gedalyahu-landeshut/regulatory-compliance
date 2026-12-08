"use client"

import { useForm } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import * as z from "zod"
import { useMemo } from "react"
import type {
  SubstanceAliasTypeWithValues,
  AliasesFormValues,
} from "../../../types"

/**
 * Zod schema for aliases form
 * Accepts any object with string keys (alias type IDs) and string values
 * No strict validation needed since values are set by InciSelector component
 */
const aliasesSchema = z.record(z.string(), z.string())

/**
 * Hook for managing aliases form state and transformations
 *
 * Handles:
 * - Transforming backend grouped data to form values
 * - Form initialization with React Hook Form
 * - Comparing old vs new values to determine operations (create/delete/update)
 *
 * @param substanceId - The ID of the substance
 * @param aliasesData - Aliases grouped by type from backend
 * @returns Form object and helper functions
 *
 * @example
 * ```tsx
 * const { form, getOperations } = useAliasesForm(substanceId, aliasesData)
 * const operations = getOperations(formData)
 * // operations.create = [{aliasTypeId, inciId}, ...]
 * // operations.delete = [{substanceId, assignmentId}, ...]
 * ```
 */
export function useAliasesForm(
  substanceId: string,
  aliasesData: SubstanceAliasTypeWithValues[]
) {
  // Transform backend data to form initial values
  // Takes first value for each alias type (one INCI per type)
  const initialValues = useMemo(() => {
    const values: AliasesFormValues = {}

    for (const item of aliasesData) {
      const firstValue = item.values[0]
      if (firstValue) {
        values[item.aliasType.id] = firstValue.inci.id
      } else {
        values[item.aliasType.id] = ""
      }
    }

    return values
  }, [aliasesData])

  const form = useForm<AliasesFormValues>({
    resolver: zodResolver(aliasesSchema),
    defaultValues: initialValues,
  })

  // Determine the desired alias assignments for PUT endpoint
  const getOperations = (formData: AliasesFormValues) => {
    const assignments: Array<{
      aliasTypeId: string
      inciId: string | null
    }> = []

    for (const item of aliasesData) {
      const aliasTypeId = item.aliasType.id
      const newValue = formData[aliasTypeId]

      // Convert empty string to null (null means remove assignment)
      assignments.push({
        aliasTypeId,
        inciId: newValue || null,
      })
    }

    return { assignments }
  }

  return {
    form,
    getOperations,
  }
}
