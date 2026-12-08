"use client"

import { Clock, User } from "lucide-react"

import type { Impurity } from "../../../types"
import { formatDate } from "../../../lib/utils"
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/shared/ui/card"

interface AuditCardProps {
  impurity: Impurity
}

export function AuditCard({ impurity }: AuditCardProps) {
  return (
    <Card>
      <CardHeader>
        <CardTitle>Audit Trail</CardTitle>
        <CardDescription>
          Track record information
        </CardDescription>
      </CardHeader>
      <CardContent>
        <div className="grid grid-cols-2 gap-6">
          {/* Created Information */}
          <div className="space-y-3">
            <div>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mb-1">
                <Clock className="h-4 w-4" />
                <span>Created</span>
              </div>
              <p className="text-sm text-slate-900 ml-6">
                {formatDate(impurity.createdDate)}
              </p>
            </div>
            <div>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mb-1">
                <User className="h-4 w-4" />
                <span>Created By</span>
              </div>
              <p className="text-sm text-slate-900 ml-6">
                {impurity.createdBy}
              </p>
            </div>
          </div>

          {/* Updated Information */}
          <div className="space-y-3">
            <div>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mb-1">
                <Clock className="h-4 w-4" />
                <span>Last Modified</span>
              </div>
              <p className="text-sm text-slate-900 ml-6">
                {formatDate(impurity.modifiedDate)}
              </p>
            </div>
            <div>
              <div className="flex items-center gap-2 text-sm font-medium text-slate-700 mb-1">
                <User className="h-4 w-4" />
                <span>Modified By</span>
              </div>
              <p className="text-sm text-slate-900 ml-6">
                {impurity.modifiedBy}
              </p>
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  )
}
