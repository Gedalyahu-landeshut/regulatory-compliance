import { Skeleton } from "@/shared/ui/skeleton"
import { cn } from "@/shared/lib/utils"

interface FieldDisplayProps {
  label: string
  value?: string | null
  loading?: boolean
  skeletonClassName?: string
  valueClassName?: string
  placeholder?: string
  multiline?: boolean
  containerClassName?: string
}

/**
 * Reusable field display component that handles loading states with skeleton UI
 *
 * @example
 * // Single-line field
 * <FieldDisplay
 *   label="Name"
 *   value={data?.name}
 *   loading={isLoading}
 *   skeletonClassName="h-5 w-48"
 * />
 *
 * @example
 * // Multi-line field (e.g., comments)
 * <FieldDisplay
 *   label="Comment"
 *   value={data?.comment}
 *   loading={isLoading}
 *   multiline
 *   placeholder="No comment"
 * />
 */
export function FieldDisplay({
  label,
  value,
  loading = false,
  skeletonClassName = "h-5 w-48",
  valueClassName = "text-sm text-slate-900",
  placeholder = "—",
  multiline = false,
  containerClassName,
}: FieldDisplayProps) {
  return (
    <div className={containerClassName}>
      <label className="text-sm font-medium text-slate-700">{label}</label>
      <div className="mt-1">
        {loading ? (
          multiline ? (
            <div className="space-y-2">
              <Skeleton className="h-4 w-full" />
              <Skeleton className="h-4 w-3/4" />
            </div>
          ) : (
            <Skeleton className={skeletonClassName} />
          )
        ) : (
          <p className={cn(valueClassName)}>
            {value || <span className="text-slate-400">{placeholder}</span>}
          </p>
        )}
      </div>
    </div>
  )
}
