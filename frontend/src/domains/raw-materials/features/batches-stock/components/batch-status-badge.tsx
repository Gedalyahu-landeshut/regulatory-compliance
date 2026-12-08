"use client"

import type { BatchStatusId } from "@/domains/raw-materials/types/batches"
import { getStatus } from "@/domains/raw-materials/lib/batches-reference-data"
import { Badge } from "@/shared/ui/badge"
import { cn } from "@/shared/lib/utils"

interface BatchStatusBadgeProps {
  statusId: BatchStatusId
  className?: string
}

/** Colour-coded batch status badge (§4). Resolves the status id to its label + colour. */
export function BatchStatusBadge({ statusId, className }: BatchStatusBadgeProps) {
  const status = getStatus(statusId)
  return (
    <Badge className={cn("border font-medium", status.colorClass, className)}>
      {status.label}
    </Badge>
  )
}
