import { Card, CardContent, CardHeader } from "@/shared/ui/card"

export function CardSkeleton() {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div className="h-5 w-32 bg-slate-200 animate-pulse rounded" />
          <div className="h-9 w-16 bg-slate-200 animate-pulse rounded" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-4">
          {/* Grid of skeleton fields */}
          <div className="grid gap-4 md:grid-cols-3">
            <div className="space-y-2">
              <div className="h-3 w-20 bg-slate-200 animate-pulse rounded" />
              <div className="h-4 w-full bg-slate-100 animate-pulse rounded" />
            </div>
            <div className="space-y-2">
              <div className="h-3 w-24 bg-slate-200 animate-pulse rounded" />
              <div className="h-4 w-full bg-slate-100 animate-pulse rounded" />
            </div>
            <div className="space-y-2">
              <div className="h-3 w-20 bg-slate-200 animate-pulse rounded" />
              <div className="h-4 w-full bg-slate-100 animate-pulse rounded" />
            </div>
          </div>

          {/* More skeleton rows */}
          <div className="space-y-3">
            <div className="h-4 w-full bg-slate-200 animate-pulse rounded" />
            <div className="h-4 w-3/4 bg-slate-200 animate-pulse rounded" />
            <div className="h-4 w-5/6 bg-slate-200 animate-pulse rounded" />
          </div>
        </div>
      </CardContent>
    </Card>
  )
}

export function TableCardSkeleton() {
  return (
    <Card>
      <CardHeader>
        <div className="flex items-center gap-2">
          <div className="h-5 w-5 bg-slate-200 animate-pulse rounded" />
          <div className="h-5 w-48 bg-slate-200 animate-pulse rounded" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-3 rounded-md border p-4">
          {/* Table skeleton rows */}
          {[...Array(5)].map((_, i) => (
            <div key={i} className="flex items-center gap-4">
              <div className="h-4 w-1/3 bg-slate-200 animate-pulse rounded" />
              <div className="h-4 w-1/4 bg-slate-100 animate-pulse rounded" />
              <div className="h-4 w-1/4 bg-slate-100 animate-pulse rounded" />
            </div>
          ))}
        </div>
      </CardContent>
    </Card>
  )
}
