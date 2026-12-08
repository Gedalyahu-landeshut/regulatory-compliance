// src/domains/formulation/features/formulas/hooks/use-unlock-formula-permission.ts
"use client"

import * as React from "react"
import { useSession } from "next-auth/react"
import { hasUnlockFormulaPermission } from "../lib/permissions"

/**
 * Whether the connected user may unlock a locked composition (§4.4). The
 * "Unlock composition" button is rendered only when this is true AND the formula
 * is locked.
 *
 * True only for sessions holding `SYSTEM_ADMINISTRATOR` (see `lib/permissions.ts`),
 * the same role the server enforces on `POST /v1/formulas/{id}/unlock`. Until the
 * session has loaded, this is false.
 */
export function useUnlockFormulaPermission(): boolean {
  const { data: session } = useSession()
  return React.useMemo(
    () => hasUnlockFormulaPermission(session?.user?.roles),
    [session?.user?.roles],
  )
}
