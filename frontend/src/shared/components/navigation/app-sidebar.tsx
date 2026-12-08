"use client"

import Link from "next/link"
import { usePathname } from "next/navigation"
import { useSession, signOut } from "next-auth/react"
import {
  Beaker,
  BookOpen,
  ChevronDown,
  ChevronUp,
  FlaskConical,
  LogOut,
  Package,
  Palette,
  Settings,
  TestTube2,
  AlertTriangle,
  User2,
  Shield,
  Loader2,
  ShieldAlert,
  Folder as FolderIcon,
  GitFork,
  Calendar,
  FileText,
  ClipboardCheck,
  FileBarChart,
  Book,
  ShieldCheck,
  Library,
  FileWarning,
  LayoutDashboard,
  Database,
  Building2,
  FolderKanban,
  Tag,
} from "lucide-react"

import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from "@/shared/ui/collapsible"
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"
import {
  Sidebar,
  SidebarContent,
  SidebarFooter,
  SidebarGroup,
  SidebarGroupContent,
  SidebarGroupLabel,
  SidebarHeader,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem,
  SidebarMenuSub,
  SidebarMenuSubButton,
  SidebarMenuSubItem,
  SidebarTrigger,
} from "@/shared/ui/sidebar"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"

const ingredientsItems = [
  {
    href: "/substances",
    label: "Substance",
    icon: FlaskConical,
  },
  {
    href: "/inci",
    label: "INCI",
    icon: BookOpen,
  },
  {
    href: "/impurities",
    label: "Impurity",
    icon: AlertTriangle,
  },
]

const formulationItems = [
  {
    href: "/brands-list",
    label: "Brands List",
    icon: LayoutDashboard,
  },
  {
    href: "/my-formulas",
    label: "My Formulas",
    icon: FlaskConical,
  },
  {
    href: "/projects",
    label: "Projects List",
    icon: FolderIcon,
  },
  {
    href: "/formulation-routes",
    label: "Formulation Routes",
    icon: GitFork,
  },
  {
    href: "/planning",
    label: "Planning",
    icon: Calendar,
  },
  {
    href: "/formula-workspace",
    label: "Formulas",
    icon: Beaker,
  },
  {
    href: "/operating-instructions",
    label: "Operating Instructions",
    icon: FileText,
  },
  {
    href: "/tests",
    label: "Tests",
    icon: TestTube2,
  },
  {
    href: "/specifications",
    label: "Specifications",
    icon: ClipboardCheck,
  },
  {
    href: "/batches",
    label: "Batches",
    icon: Package,
  },
  {
    href: "/formula-reports",
    label: "Formula Reports",
    icon: FileBarChart,
  },
  {
    href: "/dossier",
    label: "Dossier",
    icon: Book,
  },
  {
    href: "/regulatory-analysis",
    label: "Regulatory analysis",
    icon: ShieldCheck,
  },
  {
    href: "/project-library",
    label: "Project library",
    icon: Library,
  },
  {
    href: "/brand-library",
    label: "Brand library",
    icon: Library,
  },
  {
    href: "/general-library",
    label: "General library",
    icon: Library,
  },
  {
    href: "/sds",
    label: "SDS",
    icon: FileWarning,
  },
]

const otherNavItems = [
  {
    href: "/raw-materials",
    label: "Raw Material",
    icon: Package,
  },
  {
    href: "/blacklists",
    label: "Blacklist",
    icon: ShieldAlert,
  },
  {
    href: "/companies",
    label: "Companies",
    icon: Building2,
  },
  {
    href: "/admin",
    label: "Admin",
    icon: Database,
  },
]

const formulationNavItems = [
  {
    href: "/formulation/projects",
    label: "Projects",
    icon: FolderKanban,
  },
  {
    href: "/formulation/variants",
    label: "Variants",
    icon: Palette,
  },
  {
    href: "/formulation/formulas",
    label: "Formulas",
    icon: FlaskConical,
  },
  {
    href: "/formulation/brands",
    label: "Brands",
    icon: Tag,
  },
]

export function AppSidebar() {
  const pathname = usePathname()
  const { data: session, status } = useSession()

  // Extract user data from session
  const user = session?.user
  const displayName = user?.name || user?.preferredUsername || "User"
  const displayEmail = user?.email || ""
  const initials = displayName
    .split(" ")
    .map((n) => n[0])
    .join("")
    .toUpperCase()
    .slice(0, 2)

  // Get primary role for display
  const roles = user?.roles || []
  const roleLabel = roles.length > 0
    ? roles[0].replace(/_/g, " ").replace(/\b\w/g, (c) => c.toUpperCase())
    : "User"

  const handleSignOut = async () => {
    await signOut({ callbackUrl: "/" })
  }

  return (
    <Sidebar collapsible="icon" variant="sidebar">
      <SidebarHeader className="border-b border-sidebar-border">
        <div className="flex items-center gap-2 px-2 py-2 group-data-[collapsible=icon]:flex-col group-data-[collapsible=icon]:gap-1">
          <Link
            href="/"
            className="flex flex-col items-center justify-center hover:bg-sidebar-accent rounded-md transition-colors px-3 py-2 flex-1 min-w-0 group-data-[collapsible=icon]:hidden"
          >
            <span className="w-full text-center text-base font-semibold uppercase tracking-[0.2em] text-sidebar-primary truncate">
              regulatory-platform
            </span>
            <p className="text-xs text-sidebar-foreground/60">v1.2</p>
          </Link>
          <SidebarTrigger className="flex-shrink-0 group-data-[collapsible=icon]:w-full group-data-[collapsible=icon]:order-first" />
        </div>
      </SidebarHeader>
      <SidebarContent>
        <SidebarGroup>
          <SidebarGroupLabel className="text-xs font-semibold text-sidebar-foreground/70 px-3 py-2">
            Modules
          </SidebarGroupLabel>
          <SidebarGroupContent>
            <SidebarMenu className="space-y-1 px-2 group-data-[collapsible=icon]:px-0">
              {/* Ingredients Collapsible Group */}
              <Collapsible defaultOpen className="group/collapsible">
                <SidebarMenuItem>
                  <CollapsibleTrigger asChild>
                    <SidebarMenuButton
                      className="py-6 px-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:px-0 group-data-[collapsible=icon]:w-full"
                    >
                      <TestTube2 className="h-5 w-5 flex-shrink-0" />
                      <span className="flex-1 text-sm font-medium leading-tight group-data-[collapsible=icon]:hidden">
                        Ingredient
                      </span>
                      <ChevronDown className="ml-auto h-4 w-4 transition-transform group-data-[state=open]/collapsible:rotate-180 group-data-[collapsible=icon]:hidden" />
                    </SidebarMenuButton>
                  </CollapsibleTrigger>
                  <CollapsibleContent>
                    <SidebarMenuSub className="pr-0 ml-0 border-l-0 pl-6 group-data-[collapsible=icon]:pl-0">
                      {ingredientsItems.map((item) => {
                        const isActive =
                          pathname === item.href ||
                          (pathname?.startsWith(item.href) && item.href !== "/")

                        return (
                          <SidebarMenuSubItem key={item.href}>
                            <SidebarMenuSubButton
                              asChild
                              isActive={isActive}
                              className="group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full"
                            >
                              <Link href={item.href} className="flex items-center gap-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full">
                                <item.icon className="h-4 w-4 flex-shrink-0" />
                                <span className="text-sm font-medium leading-tight truncate group-data-[collapsible=icon]:hidden">
                                  {item.label}
                                </span>
                              </Link>
                            </SidebarMenuSubButton>
                          </SidebarMenuSubItem>
                        )
                      })}
                    </SidebarMenuSub>
                  </CollapsibleContent>
                </SidebarMenuItem>
              </Collapsible>

              {/* Other Navigation Items */}
              {otherNavItems.map((item) => {
                const isActive =
                  pathname === item.href ||
                  (pathname?.startsWith(item.href) && item.href !== "/")

                return (
                  <SidebarMenuItem key={item.href}>
                    <SidebarMenuButton
                      asChild
                      isActive={isActive}
                      className="px-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:px-0 group-data-[collapsible=icon]:w-full"
                    >
                      <Link href={item.href} className="flex items-center gap-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full">
                        <item.icon className="h-5 w-5 flex-shrink-0" />
                        <span className="text-sm font-medium leading-tight truncate group-data-[collapsible=icon]:hidden">
                          {item.label}
                        </span>
                      </Link>
                    </SidebarMenuButton>
                  </SidebarMenuItem>
                )
              })}

              {/* Formulation Collapsible Group */}
              <Collapsible defaultOpen className="group/collapsible">
                <SidebarMenuItem>
                  <CollapsibleTrigger asChild>
                    <SidebarMenuButton
                      className="py-6 px-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:px-0 group-data-[collapsible=icon]:w-full"
                    >
                      <Beaker className="h-5 w-5 flex-shrink-0" />
                      <span className="flex-1 text-sm font-medium leading-tight group-data-[collapsible=icon]:hidden">
                        Formulation
                      </span>
                      <ChevronDown className="ml-auto h-4 w-4 transition-transform group-data-[state=open]/collapsible:rotate-180 group-data-[collapsible=icon]:hidden" />
                    </SidebarMenuButton>
                  </CollapsibleTrigger>
                  <CollapsibleContent>
                    <SidebarMenuSub className="pr-0 ml-0 border-l-0 pl-6 group-data-[collapsible=icon]:pl-0">
                      {formulationNavItems.map((item) => {
                        const isActive =
                          pathname === item.href ||
                          (pathname?.startsWith(item.href) && item.href !== "/")

                        return (
                          <SidebarMenuSubItem key={item.href}>
                            <SidebarMenuSubButton
                              asChild
                              isActive={isActive}
                              className="group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full"
                            >
                              <Link href={item.href} className="flex items-center gap-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full">
                                <item.icon className="h-4 w-4 flex-shrink-0" />
                                <span className="text-sm font-medium leading-tight truncate group-data-[collapsible=icon]:hidden">
                                  {item.label}
                                </span>
                              </Link>
                            </SidebarMenuSubButton>
                          </SidebarMenuSubItem>
                        )
                      })}
                    </SidebarMenuSub>
                  </CollapsibleContent>
                </SidebarMenuItem>
              </Collapsible>

              {/* Formulation Lab Design Collapsible Group */}
              <Collapsible defaultOpen className="group/collapsible">
                <SidebarMenuItem>
                  <CollapsibleTrigger asChild>
                    <SidebarMenuButton
                      className="py-6 px-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:px-0 group-data-[collapsible=icon]:w-full"
                    >
                      <Beaker className="h-5 w-5 flex-shrink-0" />
                      <span className="flex-1 text-sm font-medium leading-tight group-data-[collapsible=icon]:hidden">
                        Formulation Lab Design
                      </span>
                      <ChevronDown className="ml-auto h-4 w-4 transition-transform group-data-[state=open]/collapsible:rotate-180 group-data-[collapsible=icon]:hidden" />
                    </SidebarMenuButton>
                  </CollapsibleTrigger>
                  <CollapsibleContent>
                    <SidebarMenuSub className="pr-0 ml-0 border-l-0 pl-6 group-data-[collapsible=icon]:pl-0">
                      {formulationItems.map((item) => {
                        const isActive =
                          pathname === item.href ||
                          (pathname?.startsWith(item.href) && item.href !== "/")

                        return (
                          <SidebarMenuSubItem key={item.href}>
                            <SidebarMenuSubButton
                              asChild
                              isActive={isActive}
                              className="group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full"
                            >
                              <Link href={item.href} className="flex items-center gap-3 group-data-[collapsible=icon]:justify-center group-data-[collapsible=icon]:w-full">
                                <item.icon className="h-4 w-4 flex-shrink-0" />
                                <span className="text-sm font-medium leading-tight truncate group-data-[collapsible=icon]:hidden">
                                  {item.label}
                                </span>
                              </Link>
                            </SidebarMenuSubButton>
                          </SidebarMenuSubItem>
                        )
                      })}
                    </SidebarMenuSub>
                  </CollapsibleContent>
                </SidebarMenuItem>
              </Collapsible>
            </SidebarMenu>
          </SidebarGroupContent>
        </SidebarGroup>
      </SidebarContent>
      <SidebarFooter className="border-t border-sidebar-border">
        <SidebarMenu>
          <SidebarMenuItem>
            {status === "loading" ? (
              <SidebarMenuButton size="lg" disabled>
                <Loader2 className="h-8 w-8 animate-spin" />
                <span className="group-data-[collapsible=icon]:hidden">Loading...</span>
              </SidebarMenuButton>
            ) : (
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <SidebarMenuButton
                  size="lg"
                  className="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground"
                >
                  <Avatar className="h-8 w-8 rounded-lg">
                    <AvatarFallback className="rounded-lg bg-primary text-primary-foreground">
                      {initials}
                    </AvatarFallback>
                  </Avatar>
                  <div className="grid flex-1 text-left text-sm leading-tight group-data-[collapsible=icon]:hidden">
                    <span className="truncate font-semibold">{displayName}</span>
                    <span className="truncate text-xs text-muted-foreground">
                      {displayEmail}
                    </span>
                  </div>
                  <ChevronUp className="ml-auto size-4 group-data-[collapsible=icon]:hidden" />
                </SidebarMenuButton>
              </DropdownMenuTrigger>
              <DropdownMenuContent
                className="w-[--radix-dropdown-menu-trigger-width] min-w-56 rounded-lg"
                side="top"
                align="end"
                sideOffset={4}
              >
                <DropdownMenuLabel className="p-0 font-normal">
                  <div className="flex items-center gap-2 px-1 py-1.5 text-left text-sm">
                    <Avatar className="h-8 w-8 rounded-lg">
                      <AvatarFallback className="rounded-lg bg-primary text-primary-foreground">
                        {initials}
                      </AvatarFallback>
                    </Avatar>
                    <div className="grid flex-1 text-left text-sm leading-tight">
                      <span className="truncate font-semibold">{displayName}</span>
                      <span className="truncate text-xs text-muted-foreground">
                        {displayEmail}
                      </span>
                    </div>
                  </div>
                </DropdownMenuLabel>
                <DropdownMenuSeparator />
                <DropdownMenuItem disabled className="cursor-default">
                  <Shield className="mr-2 h-4 w-4" />
                  <span className="text-xs">{roleLabel}</span>
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem className="cursor-pointer">
                  <User2 className="mr-2 h-4 w-4" />
                  Account
                </DropdownMenuItem>
                <DropdownMenuItem className="cursor-pointer">
                  <Settings className="mr-2 h-4 w-4" />
                  Settings
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem
                  className="cursor-pointer text-destructive focus:text-destructive"
                  onClick={handleSignOut}
                >
                  <LogOut className="mr-2 h-4 w-4" />
                  Log out
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
            )}
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarFooter>
    </Sidebar>
  )
}
