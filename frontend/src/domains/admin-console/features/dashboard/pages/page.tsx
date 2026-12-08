"use client"

import { useParams } from "next/navigation"
import { ENTITY_CONFIG_MAP } from "../../../config/entities"
import { ReferenceDataTableView } from "../components/reference-data-table-view"
import { AlertCircle } from "lucide-react"
import { Alert, AlertTitle, AlertDescription } from "@/shared/ui/alert"

/**
 * Dynamic admin console page that accepts an entity slug parameter
 * Routes to the correct EntityConfig and renders the generic table view
 */
export default function AdminConsolePage() {
  const params = useParams()

  const slug = params?.entity as string

  // Derived during render, not in an effect. Resolving the config is a synchronous Map lookup -
  // there is nothing to await and no external system to subscribe to - so an effect only bought a
  // second render on every navigation and a skeleton for work that costs nothing. React flags the
  // setState-in-effect form as cascading renders; see react.dev "You Might Not Need an Effect".
  const config = slug ? ENTITY_CONFIG_MAP.get(slug) ?? null : null
  const error = !slug
    ? "No entity specified"
    : !config
      ? `Unknown entity: ${slug}`
      : null

  if (error || !config) {
    return (
      <Alert variant="destructive">
        <AlertCircle className="h-4 w-4" />
        <AlertTitle>Error</AlertTitle>
        <AlertDescription>{error || "Configuration not found"}</AlertDescription>
      </Alert>
    )
  }

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-3xl font-bold">{config.pluralLabel}</h1>
        {config.description && (
          <p className="text-sm text-slate-600 mt-1">{config.description}</p>
        )}
      </div>

      <ReferenceDataTableView config={config} />
    </div>
  )
}
