import { Toaster } from "sonner"
import { AppHeader } from "@/shared/components/navigation/app-header"
import { verifySession } from "@/lib/auth-dal"

export default async function ProtectedLayout({ children }: Readonly<{ children: React.ReactNode }>) {
    await verifySession()

    return (
        <div className="flex min-h-screen flex-col bg-background">
            <AppHeader />
            <main className="min-w-0 flex-1 px-4 pb-6 sm:px-6 lg:px-8">{children}</main>
            <Toaster richColors position="top-right" />
        </div>
    )
}
