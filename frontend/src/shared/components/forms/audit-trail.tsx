import { format } from "date-fns"

interface AuditTrailProps {
  /**
   * Created date (ISO string or Date)
   */
  createdDate?: string | Date | null

  /**
   * User who created the entity
   */
  createdBy?: string | null

  /**
   * Last modified date (ISO string or Date)
   */
  modifiedDate?: string | Date | null

  /**
   * User who last modified the entity
   */
  modifiedBy?: string | null

  /**
   * Whether to show created fields (default: true)
   * Set to false for entities that only track updates (e.g., Conditions of Use)
   */
  showCreated?: boolean

  /**
   * Title for the audit trail section
   */
  title?: string

  /**
   * Custom date format (defaults to "PPpp" - localized date and time)
   */
  dateFormat?: string

  /**
   * Optional helper text displayed under the grid
   */
  footnote?: string
}

/**
 * Shared component for displaying audit trail information.
 * Shows created/modified dates and users with consistent styling.
 *
 * @example
 * // Full audit trail (created + modified)
 * <AuditTrail
 *   createdDate="2024-01-15T10:30:00Z"
 *   createdBy="jsmith"
 *   modifiedDate="2024-01-20T14:15:00Z"
 *   modifiedBy="mdoe"
 * />
 *
 * @example
 * // Modified only (for Conditions of Use)
 * <AuditTrail
 *   modifiedDate="2024-01-20T14:15:00Z"
 *   modifiedBy="mdoe"
 *   showCreated={false}
 *   title="Change Tracking"
 * />
 */
export function AuditTrail({
  createdDate,
  createdBy,
  modifiedDate,
  modifiedBy,
  showCreated = true,
  title = "Audit Trail",
  dateFormat = "PPpp",
  footnote,
}: AuditTrailProps) {
  const hasData = showCreated
    ? Boolean(createdDate || createdBy || modifiedDate || modifiedBy)
    : Boolean(modifiedDate || modifiedBy)

  if (!hasData) {
    return null
  }

  const formatDateValue = (value?: string | Date | null) => {
    if (!value) {
      return "Not available"
    }

    try {
      return format(new Date(value), dateFormat)
    } catch {
      return "Not available"
    }
  }

  const formatUser = (value?: string | null) => value || "Not available"

  return (
    <div className="border-t border-slate-200 pt-4 mt-6">
      <div className="text-xs font-medium text-slate-500 mb-3">{title}</div>
      <div className="grid gap-3 md:grid-cols-2 text-sm">
        {showCreated && (
          <>
            <div>
              <div className="text-xs font-medium text-slate-500">
                Created On
              </div>
              <p className="text-slate-700">
                {formatDateValue(createdDate)}
              </p>
            </div>
            <div>
              <div className="text-xs font-medium text-slate-500">
                Created By
              </div>
              <p className="text-slate-700">{formatUser(createdBy)}</p>
            </div>
          </>
        )}
        <div>
          <div className="text-xs font-medium text-slate-500">Updated On</div>
          <p className="text-slate-700">
            {formatDateValue(modifiedDate)}
          </p>
        </div>
        <div>
          <div className="text-xs font-medium text-slate-500">Updated By</div>
          <p className="text-slate-700">{formatUser(modifiedBy)}</p>
        </div>
      </div>
      {footnote && (
        <p className="text-xs text-slate-400 mt-3 italic">{footnote}</p>
      )}
    </div>
  )
}
