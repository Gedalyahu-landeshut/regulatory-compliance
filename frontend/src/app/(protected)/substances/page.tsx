import type { Metadata } from "next"

// Re-export component from domains architecture
export { default } from "@/domains/substances/features/dashboard/pages/page"

export const metadata: Metadata = {
  title: "Substance | Regulatory Compliance Platform",
  description: "Manage substances and their properties",
}
