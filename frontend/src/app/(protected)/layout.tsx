import { Toaster } from "sonner"
import { AppSidebar } from "@/shared/components/navigation/app-sidebar"
import { SidebarInset, SidebarProvider } from "@/shared/ui/sidebar"
import { verifySession } from "@/lib/auth-dal"

/**
 * Protected Layout
 *
 * This layout wraps all protected routes (inside the (protected) route group).
 * It handles server-side authentication and provides the sidebar navigation.
 * Inherits HTML/body tags from the root layout.
 */
export default async function ProtectedLayout({
    children,
}: Readonly<{
    children: React.ReactNode
}>) {
    // AUTH DISABLED FOR LOCAL DEV
    await verifySession()

    return (
        <SidebarProvider>
            <AppSidebar />
            <SidebarInset>
                <main className="flex-1 px-4 pb-4 sm:px-6 sm:pb-6 lg:px-8 lg:pb-8">
                    {children}
                </main>
            </SidebarInset>
            <Toaster richColors position="top-right" />
        </SidebarProvider>
    )
}
