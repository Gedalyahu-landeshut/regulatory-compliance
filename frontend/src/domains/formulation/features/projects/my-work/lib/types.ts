// src/domains/formulation/features/projects/my-work/lib/types.ts

export type UrgencyLevel = "urgent" | "normal"

export type ActionIconKind = "review" | "submit" | "alert" | "warning" | "info"

export interface ActionItem {
  id: string
  iconKind: ActionIconKind
  title: string
  subtitle: string
  urgency: UrgencyLevel
  urgencyLabel: string
  href: string
}

export interface ActivityItem {
  id: string
  iconKind: ActionIconKind
  title: string
  subtitle: string
  timestamp: string
  href: string
}
