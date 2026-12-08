import { Metadata } from "next"
import Link from "next/link"
import { Button } from "@/shared/ui/button"
import { ArrowLeft } from "lucide-react"

export const metadata: Metadata = {
    title: "INCI Detail | Regulatory Compliance Platform",
    description: "INCI entry details",
}

// Placeholder page - to be implemented
export default function InciDetailPage() {
    return (
        <div className="flex h-[calc(100vh-1rem)] sm:h-[calc(100vh-1.5rem)] lg:h-[calc(100vh-2rem)] flex-col gap-4 p-8">
            <Link href="/inci">
                <Button variant="ghost" className="gap-2">
                    <ArrowLeft className="h-4 w-4" />
                    Back to INCI
                </Button>
            </Link>
            <div className="flex flex-1 items-center justify-center">
                <div className="text-center">
                    <h1 className="text-2xl font-bold text-slate-900 mb-2">INCI Detail Page</h1>
                    <p className="text-muted-foreground">This page is under development</p>
                </div>
            </div>
        </div>
    )
}

