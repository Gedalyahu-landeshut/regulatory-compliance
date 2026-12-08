"use client"

import { Card, CardContent, CardHeader, CardTitle } from "@/shared/ui/card"
import { Badge } from "@/shared/ui/badge"
import { Button } from "@/shared/ui/button"
import { Input } from "@/shared/ui/input"
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/shared/ui/table"
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from "@/shared/ui/dropdown-menu"
import {
    Search,
    MoreHorizontal,
    TrendingUp,
    Package,
    AlertCircle,
    CheckCircle2,
    ArrowUpRight,
    ArrowDownRight,
    Plus
} from "lucide-react"

export default function BrandsListPage() {
    // Mock KPI Data
    const kpis = [
        {
            title: "Total Brands",
            value: "12",
            change: "+2 this month",
            trend: "up",
            icon: Package,
            color: "text-blue-600",
            bgColor: "bg-blue-50",
        },
        {
            title: "Active Projects",
            value: "45",
            change: "+12% vs last month",
            trend: "up",
            icon: TrendingUp,
            color: "text-violet-600",
            bgColor: "bg-violet-50",
        },
        {
            title: "Compliance Issues",
            value: "3",
            change: "-2 vs last week",
            trend: "down",
            icon: AlertCircle,
            color: "text-amber-600",
            bgColor: "bg-amber-50",
        },
        {
            title: "Launch Ready",
            value: "8",
            change: "On track",
            trend: "neutral",
            icon: CheckCircle2,
            color: "text-green-600",
            bgColor: "bg-green-50",
        },
    ]

    // Mock Brands Data
    const brands = [
        {
            id: "1",
            name: "Lumière Paris",
            code: "LUM",
            projects: 12,
            activeFormulas: 45,
            market: "Global",
            status: "active",
            lastActivity: "2 hours ago",
            performance: "+15%",
        },
        {
            id: "2",
            name: "Nature & Pure",
            code: "NAT",
            projects: 8,
            activeFormulas: 28,
            market: "EU, US",
            status: "active",
            lastActivity: "1 day ago",
            performance: "+8%",
        },
        {
            id: "3",
            name: "DermaTech Solutions",
            code: "DTS",
            projects: 15,
            activeFormulas: 62,
            market: "Global",
            status: "active",
            lastActivity: "4 hours ago",
            performance: "+22%",
        },
        {
            id: "4",
            name: "SunGuard Professional",
            code: "SGP",
            projects: 5,
            activeFormulas: 18,
            market: "EU, AU",
            status: "warning",
            lastActivity: "2 days ago",
            performance: "-3%",
        },
        {
            id: "5",
            name: "BabyCare Essentials",
            code: "BCE",
            projects: 6,
            activeFormulas: 14,
            market: "Global",
            status: "active",
            lastActivity: "5 hours ago",
            performance: "+5%",
        },
    ]

    return (
        <div className="flex-1 p-8 space-y-8 bg-slate-50/50 min-h-screen">
            {/* Header */}
            <div className="flex items-center justify-between">
                <div>
                    <h1 className="text-3xl font-bold tracking-tight text-slate-900">Brands Dashboard</h1>
                    <p className="text-muted-foreground mt-1">
                        Overview of all brand portfolios and performance metrics
                    </p>
                </div>
                <Button className="gap-2 bg-violet-600 hover:bg-violet-700">
                    <Plus className="h-4 w-4" />
                    New Brand
                </Button>
            </div>

            {/* KPI Cards */}
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
                {kpis.map((kpi) => (
                    <Card key={kpi.title} className="border-slate-200 shadow-sm hover:shadow-md transition-shadow">
                        <CardContent className="p-6">
                            <div className="flex items-center justify-between space-y-0 pb-2">
                                <p className="text-sm font-medium text-muted-foreground">
                                    {kpi.title}
                                </p>
                                <div className={`${kpi.bgColor} p-2 rounded-full`}>
                                    <kpi.icon className={`h-4 w-4 ${kpi.color}`} />
                                </div>
                            </div>
                            <div className="flex items-baseline gap-2 mt-2">
                                <div className="text-2xl font-bold text-slate-900">{kpi.value}</div>
                                <div className={`text-xs font-medium flex items-center ${kpi.trend === "up" ? "text-green-600" :
                                        kpi.trend === "down" ? "text-green-600" : // For issues, down is good (green)
                                            "text-slate-500"
                                    }`}>
                                    {kpi.trend === "up" && <ArrowUpRight className="h-3 w-3 mr-1" />}
                                    {kpi.trend === "down" && <ArrowDownRight className="h-3 w-3 mr-1" />}
                                    {kpi.change}
                                </div>
                            </div>
                        </CardContent>
                    </Card>
                ))}
            </div>

            {/* Brands List */}
            <Card className="border-slate-200 shadow-sm">
                <CardHeader className="border-b border-slate-100 bg-white/50 px-6 py-4">
                    <div className="flex items-center justify-between">
                        <CardTitle className="text-lg font-semibold text-slate-900">Brand Portfolio</CardTitle>
                        <div className="flex items-center gap-2">
                            <div className="relative w-64">
                                <Search className="absolute left-2 top-2.5 h-4 w-4 text-muted-foreground" />
                                <Input placeholder="Search brands..." className="pl-8 bg-white" />
                            </div>
                            <Button variant="outline">Filter</Button>
                        </div>
                    </div>
                </CardHeader>
                <CardContent className="p-0">
                    <Table>
                        <TableHeader>
                            <TableRow className="bg-slate-50/50 hover:bg-slate-50/50">
                                <TableHead className="w-[250px] font-semibold">Brand Name</TableHead>
                                <TableHead className="font-semibold">Code</TableHead>
                                <TableHead className="text-right font-semibold">Projects</TableHead>
                                <TableHead className="text-right font-semibold">Formulas</TableHead>
                                <TableHead className="font-semibold">Market</TableHead>
                                <TableHead className="font-semibold">Status</TableHead>
                                <TableHead className="font-semibold">Performance</TableHead>
                                <TableHead className="text-right font-semibold">Last Activity</TableHead>
                                <TableHead className="w-[50px]"></TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {brands.map((brand) => (
                                <TableRow key={brand.id} className="hover:bg-slate-50/50 transition-colors">
                                    <TableCell className="font-medium">
                                        <div className="flex items-center gap-3">
                                            <div className="h-8 w-8 rounded-full bg-slate-100 flex items-center justify-center text-xs font-bold text-slate-600 border border-slate-200">
                                                {brand.code.substring(0, 2)}
                                            </div>
                                            {brand.name}
                                        </div>
                                    </TableCell>
                                    <TableCell className="font-mono text-xs text-muted-foreground">
                                        {brand.code}
                                    </TableCell>
                                    <TableCell className="text-right tabular-nums">
                                        {brand.projects}
                                    </TableCell>
                                    <TableCell className="text-right tabular-nums">
                                        {brand.activeFormulas}
                                    </TableCell>
                                    <TableCell>
                                        <Badge variant="outline" className="bg-white text-slate-600 font-normal">
                                            {brand.market}
                                        </Badge>
                                    </TableCell>
                                    <TableCell>
                                        <Badge
                                            className={`${brand.status === "active"
                                                    ? "bg-emerald-100 text-emerald-700 hover:bg-emerald-100 border-emerald-200"
                                                    : "bg-amber-100 text-amber-700 hover:bg-amber-100 border-amber-200"
                                                }`}
                                        >
                                            {brand.status === "active" ? "Active" : "Review"}
                                        </Badge>
                                    </TableCell>
                                    <TableCell>
                                        <span className={`text-xs font-medium ${brand.performance.startsWith("+") ? "text-emerald-600" : "text-rose-600"
                                            }`}>
                                            {brand.performance}
                                        </span>
                                    </TableCell>
                                    <TableCell className="text-right text-muted-foreground text-xs">
                                        {brand.lastActivity}
                                    </TableCell>
                                    <TableCell>
                                        <DropdownMenu>
                                            <DropdownMenuTrigger asChild>
                                                <Button variant="ghost" className="h-8 w-8 p-0">
                                                    <span className="sr-only">Open menu</span>
                                                    <MoreHorizontal className="h-4 w-4" />
                                                </Button>
                                            </DropdownMenuTrigger>
                                            <DropdownMenuContent align="end">
                                                <DropdownMenuItem>View Dashboard</DropdownMenuItem>
                                                <DropdownMenuItem>Manage Projects</DropdownMenuItem>
                                                <DropdownMenuItem>Brand Settings</DropdownMenuItem>
                                            </DropdownMenuContent>
                                        </DropdownMenu>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </CardContent>
            </Card>
        </div>
    )
}
