import { redirect } from "next/navigation"

export default function AdminPage() {
  // Redirect to the first entity (substance-family)
  redirect("/admin/substance-family")
}
