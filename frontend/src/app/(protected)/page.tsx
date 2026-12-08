import { redirect } from "next/navigation"
import { verifySession } from "@/lib/auth-dal"

export default async function Home() {
  // Verify authentication before redirecting
  await verifySession()

  // User is authenticated, redirect to default page
  redirect("/substances")
}
