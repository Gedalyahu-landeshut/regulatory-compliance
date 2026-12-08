import { useCallback } from "react"
import type {
  IngredientCompositionResponse,
  AllergenCompositionResponse,
} from "@/domains/raw-materials/api/composition"
import type { CompositionRow } from "@/domains/raw-materials/models"

interface UseCompositionTableActionsProps {
  ingredients: IngredientCompositionResponse[]
  allergens: AllergenCompositionResponse[]
  onDeleteIngredient: (ingredientId: string) => Promise<boolean>
  onDeleteAllergen: (allergenId: string) => Promise<boolean>
  onEditIngredient: (ingredient: IngredientCompositionResponse) => void
  onEditAllergen: (allergen: AllergenCompositionResponse) => void
  onToggleAllergenInMain: (allergenId: string, includeInMain: boolean) => Promise<boolean>
  onUpdateIngredient: (ingredientId: string, data: { includeInAllergens: boolean }) => Promise<boolean>
  onSetTogglingId: (id: string | null) => void
  onSetIsDeleting: (isDeleting: boolean) => void
}

/**
 * Handles all row action callbacks for composition table:
 * - Delete (with loading state management)
 * - Edit (dispatches to parent handler)
 * - Toggle allergen inclusion
 */
export function useCompositionTableActions({
  ingredients,
  allergens,
  onDeleteIngredient,
  onDeleteAllergen,
  onEditIngredient,
  onEditAllergen,
  onToggleAllergenInMain,
  onUpdateIngredient,
  onSetTogglingId,
  onSetIsDeleting,
}: UseCompositionTableActionsProps) {
  const handleDelete = useCallback(
    async (row: CompositionRow) => {
      onSetIsDeleting(true)
      try {
        if (row.type === "ingredient") {
          await onDeleteIngredient(row.id)
        } else {
          await onDeleteAllergen(row.id)
        }
      } finally {
        onSetIsDeleting(false)
      }
    },
    [onDeleteIngredient, onDeleteAllergen, onSetIsDeleting]
  )

  const handleEdit = useCallback(
    (row: CompositionRow) => {
      if (row.type === "ingredient") {
        const ingredient = ingredients.find((i) => i.id === row.id)
        if (ingredient) onEditIngredient(ingredient)
      } else {
        const allergen = allergens.find((a) => a.id === row.id)
        if (allergen) onEditAllergen(allergen)
      }
    },
    [ingredients, allergens, onEditIngredient, onEditAllergen]
  )

  const handleToggle = useCallback(
    async (row: CompositionRow) => {
      onSetTogglingId(row.id)
      try {
        if (row.type === "allergen") {
          // Allergen in allergen table -> toggle to include in main ingredients
          await onToggleAllergenInMain(row.id, !row.includeInMainIngredients)
        } else if (row.type === "ingredient" && row.isAllergenSubstance) {
          // Allergen substance in ingredient table -> toggle to exclude (move to allergen table)
          await onUpdateIngredient(row.id, { includeInAllergens: true })
        }
      } finally {
        onSetTogglingId(null)
      }
    },
    [onToggleAllergenInMain, onUpdateIngredient, onSetTogglingId]
  )

  return {
    handleDelete,
    handleEdit,
    handleToggle,
  }
}
