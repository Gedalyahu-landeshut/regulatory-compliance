"use client"

import { SessionProvider } from "@/providers/SessionProvider"

export function Providers({ children }: { children: React.ReactNode }) {
  return <SessionProvider>{children}</SessionProvider>
}
