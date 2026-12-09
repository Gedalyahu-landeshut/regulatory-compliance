"use client"

import Link from "next/link"
import { usePathname } from "next/navigation"
import { signOut, useSession } from "next-auth/react"
import { ChevronDown, LogOut } from "lucide-react"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"

const navigation = [
  { label: "Ingredients", items: [
    { href: "/substances", label: "Substances" },
    { href: "/inci", label: "INCI" },
    { href: "/impurities", label: "Impurities" },
  ] },
  { href: "/raw-materials", label: "Raw materials" },
  { label: "Formulation", items: [
    { href: "/formulation/projects", label: "Projects" },
    { href: "/formulation/variants", label: "Variants" },
    { href: "/formulation/formulas", label: "Formulas" },
    { href: "/formulation/brands", label: "Brands" },
  ] },
  { href: "/blacklists", label: "Blacklists" },
  { href: "/companies", label: "Companies" },
  { href: "/admin", label: "Admin" },
]

function isCurrent(pathname: string, href: string) {
  return pathname === href || pathname.startsWith(`${href}/`)
}

export function AppHeader() {
  const pathname = usePathname() || "/"
  const { data: session, status } = useSession()
  const user = session?.user
  const name = user?.name || user?.preferredUsername || "User"
  const initials = name.split(" ").filter(Boolean).map(part => part[0]).join("").toUpperCase().slice(0, 2)

  const navClass = (active: boolean) =>
    `inline-flex h-11 shrink-0 items-center gap-1 border-b-2 px-3 text-sm font-medium transition-colors ${active
      ? "border-primary text-foreground"
      : "border-transparent text-muted-foreground hover:border-border hover:text-foreground"}`

  return (
    <header className="sticky top-0 z-40 border-b border-border bg-background">
      <div className="flex h-14 items-center justify-between gap-4 px-4 sm:px-6 lg:px-8">
        <Link href="/" className="flex shrink-0 items-center gap-2.5 text-sm font-semibold tracking-tight text-foreground">
          <span aria-hidden="true" className="flex h-7 w-7 items-center justify-center rounded bg-primary text-xs font-bold text-primary-foreground">R</span>
          Regulatory Platform
        </Link>
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <button type="button" aria-label="Account menu" className="flex items-center gap-2 rounded px-2 py-1.5 text-sm hover:bg-muted focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ring">
              <span className="flex h-7 w-7 items-center justify-center rounded-full bg-secondary text-xs font-semibold text-secondary-foreground">{status === "loading" ? "…" : initials}</span>
              <span className="hidden max-w-36 truncate font-medium sm:block">{name}</span>
              <ChevronDown className="h-4 w-4 text-muted-foreground" />
            </button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="w-56">
            <DropdownMenuLabel className="font-normal">
              <span className="block truncate font-medium">{name}</span>
              {user?.email && <span className="block truncate text-xs text-muted-foreground">{user.email}</span>}
            </DropdownMenuLabel>
            <DropdownMenuSeparator />
            <DropdownMenuItem onSelect={() => void signOut({ callbackUrl: "/" })}>
              <LogOut className="mr-2 h-4 w-4" /> Log out
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
      <nav aria-label="Main navigation" className="overflow-x-auto border-t border-border/60 px-1 sm:px-3 lg:px-5">
        <div className="flex w-max min-w-full items-center">
          {navigation.map(item => item.items ? (
            <DropdownMenu key={item.label}>
              <DropdownMenuTrigger className={navClass(item.items.some(child => isCurrent(pathname, child.href)))}>
                {item.label}<ChevronDown className="h-3.5 w-3.5" />
              </DropdownMenuTrigger>
              <DropdownMenuContent align="start" className="min-w-44">
                {item.items.map(child => (
                  <DropdownMenuItem key={child.href} asChild>
                    <Link href={child.href} aria-current={isCurrent(pathname, child.href) ? "page" : undefined}>
                      {child.label}
                    </Link>
                  </DropdownMenuItem>
                ))}
              </DropdownMenuContent>
            </DropdownMenu>
          ) : (
            <Link key={item.href} href={item.href!} aria-current={isCurrent(pathname, item.href!) ? "page" : undefined} className={navClass(isCurrent(pathname, item.href!))}>
              {item.label}
            </Link>
          ))}
        </div>
      </nav>
    </header>
  )
}
