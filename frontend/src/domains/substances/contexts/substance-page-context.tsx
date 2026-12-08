"use client"

import React, { createContext, useContext, useState } from "react"

interface SubstancePageContextValue {
  /**
   * The current substance ID
   * Can be "new" for new substances or an actual UUID for existing substances
   */
  substanceId: string

  /**
   * Update the substance ID
   * Used when transitioning from "new" to actual ID after creation
   */
  setSubstanceId: (id: string) => void
}

const SubstancePageContext = createContext<SubstancePageContextValue | undefined>(undefined)

/**
 * SubstancePageProvider
 *
 * Provides substance ID state to all cards on the description page.
 * This allows smooth transitions when saving a new substance without full page reload.
 *
 * Flow:
 * 1. User creates substance at /substances/new/description (initialId = "new")
 * 2. User saves identification form
 * 3. Backend returns new substance ID
 * 4. setSubstanceId(newId) updates context state
 * 5. All cards receive new ID without unmounting
 * 6. URL updates via router.replace() (cosmetic, no reload)
 *
 * @example
 * ```tsx
 * <SubstancePageProvider initialId={params.id}>
 *   <IdentificationCard />
 *   <AliasesCard />
 * </SubstancePageProvider>
 * ```
 */
export function SubstancePageProvider({
  children,
  initialId,
}: {
  children: React.ReactNode
  initialId: string
}) {
  const [substanceId, setSubstanceId] = useState(initialId)

  return (
    <SubstancePageContext.Provider value={{ substanceId, setSubstanceId }}>
      {children}
    </SubstancePageContext.Provider>
  )
}

/**
 * useSubstancePageContext
 *
 * Hook to access substance ID from context.
 * Must be used within SubstancePageProvider.
 *
 * @throws Error if used outside of SubstancePageProvider
 *
 * @example
 * ```tsx
 * const { substanceId, setSubstanceId } = useSubstancePageContext()
 * ```
 */
export function useSubstancePageContext() {
  const context = useContext(SubstancePageContext)
  if (!context) {
    throw new Error("useSubstancePageContext must be used within SubstancePageProvider")
  }
  return context
}
