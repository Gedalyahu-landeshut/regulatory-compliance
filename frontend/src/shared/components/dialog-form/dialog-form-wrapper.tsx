/**
 * DialogFormWrapper Component
 *
 * Reusable dialog container with consistent header/footer structure
 * Standardizes dialog layout across all form dialogs in the application
 */

import * as React from "react"
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/shared/ui/dialog"
import { Button } from "@/shared/ui/button"
import { Separator } from "@/shared/ui/separator"
import { formatDate } from "@/domains/impurities/lib/utils"

export interface AuditInfo {
  createdDate: string
  createdBy: string
  modifiedDate: string
  modifiedBy: string
}

export interface DialogFormWrapperProps {
  /** Whether dialog is open */
  open: boolean
  /** Callback when dialog open state changes */
  onOpenChange: (open: boolean) => void
  /** Dialog title */
  title: string
  /** Dialog description */
  description: string
  /** Whether form is currently submitting */
  isSubmitting: boolean
  /** Form submission handler */
  onSubmit: () => void | Promise<void>
  /** Cancel/close handler */
  onCancel: () => void
  /** Submit button text (default: "Save" or "Create" based on isEdit) */
  submitText?: string
  /** Cancel button text (default: "Cancel") */
  cancelText?: string
  /** Form content (children) */
  children: React.ReactNode
  /** Maximum width CSS class (default: "sm:max-w-2xl") */
  maxWidth?: string
  /** Maximum height CSS class (optional) */
  maxHeight?: string
  /** Enable scrolling in content area */
  scrollable?: boolean
  /** Audit information to display (edit mode only) */
  auditInfo?: AuditInfo
}

/**
 * Reusable dialog wrapper for form dialogs
 *
 * Provides consistent structure with:
 * - Dialog header (title + description)
 * - Scrollable content area
 * - Optional audit information section
 * - Dialog footer (cancel + submit buttons)
 *
 * @example
 * ```typescript
 * <DialogFormWrapper
 *   open={open}
 *   onOpenChange={setOpen}
 *   title={isEdit ? "Edit Item" : "Add Item"}
 *   description={isEdit ? "Update details" : "Add new item"}
 *   isSubmitting={isSubmitting}
 *   onSubmit={handleSubmit}
 *   onCancel={() => setOpen(false)}
 *   submitText={isEdit ? "Update" : "Create"}
 *   auditInfo={editingEntry}
 * >
 *   <div className="space-y-4">
 *     <Input label="Name" {...} />
 *     <Textarea label="Comment" {...} />
 *   </div>
 * </DialogFormWrapper>
 * ```
 */
export function DialogFormWrapper({
  open,
  onOpenChange,
  title,
  description,
  isSubmitting,
  onSubmit,
  onCancel,
  submitText = "Save",
  cancelText = "Cancel",
  children,
  maxWidth = "sm:max-w-2xl",
  maxHeight,
  scrollable = false,
  auditInfo,
}: DialogFormWrapperProps) {
  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    await onSubmit()
  }

  const contentClassName = scrollable
    ? `${maxWidth} ${maxHeight || "max-h-[90vh]"} overflow-y-auto`
    : maxWidth

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className={contentClassName}>
        <DialogHeader>
          <DialogTitle>{title}</DialogTitle>
          <DialogDescription>{description}</DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-6">
          <div className="space-y-4">{children}</div>

          {/* Audit Information Section (if provided) */}
          {auditInfo && (
            <>
              <Separator />
              <div className="space-y-3">
                <h4 className="text-sm font-semibold text-slate-700">
                  Audit Information
                </h4>
                <div className="grid grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="font-medium text-slate-600">
                      Created On:
                    </span>
                    <p className="text-slate-900">
                      {formatDate(auditInfo.createdDate)}
                    </p>
                  </div>
                  <div>
                    <span className="font-medium text-slate-600">
                      Created By:
                    </span>
                    <p className="text-slate-900">{auditInfo.createdBy}</p>
                  </div>
                  <div>
                    <span className="font-medium text-slate-600">
                      Updated On:
                    </span>
                    <p className="text-slate-900">
                      {formatDate(auditInfo.modifiedDate)}
                    </p>
                  </div>
                  <div>
                    <span className="font-medium text-slate-600">
                      Updated By:
                    </span>
                    <p className="text-slate-900">{auditInfo.modifiedBy}</p>
                  </div>
                </div>
              </div>
            </>
          )}

          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={onCancel}
              disabled={isSubmitting}
            >
              {cancelText}
            </Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? "Saving..." : submitText}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  )
}
