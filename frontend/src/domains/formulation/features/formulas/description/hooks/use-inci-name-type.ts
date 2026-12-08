// src/domains/formulation/features/formulas/description/hooks/use-inci-name-type.ts
"use client"

import * as React from "react"
import { listInciNameTypes } from "../../api/formula-composition"
import {
  BUILT_IN_INCI_NAME_TYPES,
  INCI_NAME_TYPE_EU,
} from "../../lib/inci-names"
import type { InciNameTypeId, InciNameTypeOption } from "../../types"

/**
 * Where the chosen name type is remembered. Per user in the sense
 * `use-column-visibility.ts` means it: `localStorage`, one browser profile, one
 * key for the whole app — the INCI column is the same column on every formula,
 * so a per-formula key would make the preference feel forgotten.
 */
const STORAGE_KEY = "formula-composition-inci-name-type"

export interface UseInciNameTypeResult {
  /** EU, US, and every substance alias type. Never empty — the built-ins are always there. */
  options: InciNameTypeOption[]
  /** The selected identifier. Always one of `options` once they have loaded. */
  selectedId: InciNameTypeId
  setSelectedId: (id: InciNameTypeId) => void
}

/**
 * Reads the stored preference. EU whenever there is nothing usable to read —
 * server render, storage disabled, or a value written by an older build.
 */
function readStoredId(): InciNameTypeId {
  if (typeof window === "undefined") return INCI_NAME_TYPE_EU
  try {
    const stored = window.localStorage.getItem(STORAGE_KEY)
    return stored !== null && stored.length > 0 ? stored : INCI_NAME_TYPE_EU
  } catch {
    // Storage disabled or blocked by policy: the default is still correct.
    return INCI_NAME_TYPE_EU
  }
}

/**
 * Owns the INCI column's name selector (AC18): its option list, the selected
 * identifier, and the per-user persistence of that choice.
 *
 * THE SELECTION IS AN OPAQUE IDENTIFIER. Only the two built-ins are ever named
 * in code; every other option is an alias-type id this hook never interprets,
 * so a type added in the admin console appears with no code change.
 *
 * A STORED VALUE THAT IS NO LONGER AN OPTION FALLS BACK TO EU — an alias type
 * deleted or deactivated since the choice was made, or a key left by an older
 * build. The check runs once the list has loaded, because until then the only
 * options known are the built-ins and resetting eagerly would discard a
 * perfectly valid alias-type choice on every mount.
 *
 * A FAILED LOAD IS NOT AN ERROR STATE and is not toasted: `listInciNameTypes`
 * resolves to the two built-ins on failure, so the selector keeps EU and US and
 * the grid renders as usual. There
 * is no `loading` flag for the same reason — the column has something correct to
 * show from the first frame.
 */
export function useInciNameType(): UseInciNameTypeResult {
  const [options, setOptions] = React.useState<InciNameTypeOption[]>([
    ...BUILT_IN_INCI_NAME_TYPES,
  ])
  const [selectedId, setSelectedId] = React.useState<InciNameTypeId>(readStoredId)

  React.useEffect(() => {
    let active = true
    void listInciNameTypes()
      .then((loaded) => {
        if (!active || loaded.length === 0) return
        setOptions(loaded)
        // Validated against the list rather than against a literal: an id that
        // is no longer offered would render an empty selector and, worse, a
        // whole column of muted EU fallbacks that look like missing data.
        setSelectedId((current) =>
          loaded.some((option) => option.id === current) ? current : INCI_NAME_TYPE_EU,
        )
      })
      .catch(() => {
        // Degraded to the built-ins, silently. See the note above.
      })
    return () => {
      active = false
    }
  }, [])

  // Synchronising with storage outside React, which is what an effect is for.
  React.useEffect(() => {
    try {
      window.localStorage.setItem(STORAGE_KEY, selectedId)
    } catch {
      // Storage disabled or over quota: the choice still applies to this page.
    }
  }, [selectedId])

  return { options, selectedId, setSelectedId }
}
