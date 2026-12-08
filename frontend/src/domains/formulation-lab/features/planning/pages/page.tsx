"use client"

import { useState } from "react"
import {
  Calendar,
  Clock,
  Beaker,
  Users,
  AlertTriangle,
  CheckCircle2,
  Sparkles,
  Brain,
  Filter,
  Search,
  Plus,
  ChevronLeft,
  ChevronRight,
  Settings,
  Zap,
  Activity,
  Thermometer,
  FlaskConical,
  GripVertical,
  MoreHorizontal,
  X,
  Info,
  MapPin
} from "lucide-react"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/shared/ui/card"
import { Button } from "@/shared/ui/button"
import { Badge } from "@/shared/ui/badge"
import { Avatar, AvatarFallback, AvatarImage } from "@/shared/ui/avatar"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/shared/ui/tooltip"
import { cn } from "@/shared/lib/utils"
import { mockPlanningEvents, mockEquipment, mockLabs, mockUsers } from "../../../lib/mock-data"
import type { PlanningEvent, Equipment, Lab } from "../../../types"

// ============================================================================
// EQUIPMENT HEATMAP
// ============================================================================

function EquipmentHeatmap({ events }: { events: PlanningEvent[] }) {
  const hours = Array.from({ length: 10 }, (_, i) => i + 8) // 8 AM to 5 PM

  const getHeatLevel = (equipment: Equipment, hour: number) => {
    const eventAtHour = events.filter(e => {
      const start = new Date(e.startTime).getHours()
      const end = new Date(e.endTime).getHours()
      return e.equipment?.some(eq => eq.id === equipment.id) && hour >= start && hour < end
    })
    if (eventAtHour.length === 0) return 0
    if (eventAtHour.length === 1) return 1
    return 2 // Conflict!
  }

  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Activity className="h-5 w-5 text-zinc-600" />
            <CardTitle className="text-base">Equipment Heatmap</CardTitle>
          </div>
          <div className="flex items-center gap-2 text-xs">
            <div className="flex items-center gap-1">
              <div className="h-3 w-3 rounded bg-green-100" />
              <span className="text-zinc-500">Available</span>
            </div>
            <div className="flex items-center gap-1">
              <div className="h-3 w-3 rounded bg-violet-400" />
              <span className="text-zinc-500">In Use</span>
            </div>
            <div className="flex items-center gap-1">
              <div className="h-3 w-3 rounded bg-red-400" />
              <span className="text-zinc-500">Conflict</span>
            </div>
          </div>
        </div>
      </CardHeader>
      <CardContent>
        <div className="overflow-x-auto">
          <table className="w-full">
            <thead>
              <tr>
                <th className="w-32 px-2 py-1 text-left text-xs font-medium text-zinc-500">Equipment</th>
                {hours.map(hour => (
                  <th key={hour} className="px-1 py-1 text-center text-xs font-medium text-zinc-500">
                    {hour}:00
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {mockEquipment.slice(0, 6).map(equipment => (
                <tr key={equipment.id}>
                  <td className="px-2 py-1">
                    <div className="flex items-center gap-2">
                      <div className={cn(
                        "h-2 w-2 rounded-full",
                        equipment.status === 'available' ? 'bg-green-500' :
                        equipment.status === 'in-use' ? 'bg-violet-500' : 'bg-amber-500'
                      )} />
                      <span className="text-xs font-medium truncate max-w-[100px]">{equipment.name}</span>
                    </div>
                  </td>
                  {hours.map(hour => {
                    const heat = getHeatLevel(equipment, hour)
                    return (
                      <td key={hour} className="px-0.5 py-1">
                        <div className={cn(
                          "h-6 w-full rounded-sm transition-colors cursor-pointer hover:ring-2 hover:ring-slate-300",
                          heat === 0 ? 'bg-green-100 hover:bg-green-200' :
                          heat === 1 ? 'bg-violet-400 hover:bg-violet-500' :
                          'bg-red-400 hover:bg-red-500'
                        )} />
                      </td>
                    )
                  })}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </CardContent>
    </Card>
  )
}

// ============================================================================
// SMART SCHEDULER SUGGESTIONS
// ============================================================================

function SmartSchedulerSuggestions() {
  const suggestions = [
    {
      id: 1,
      type: 'optimization',
      message: 'Move "T3M Stability Reading" to 9:00 AM to avoid equipment conflict',
      impact: 'Frees Brookfield DV2T for another test',
      confidence: 92
    },
    {
      id: 2,
      type: 'warning',
      message: 'Pilot Batch Production may exceed lab capacity on Friday',
      impact: 'Consider splitting across 2 days',
      confidence: 78
    },
    {
      id: 3,
      type: 'suggestion',
      message: 'Schedule E-004 Trial for tomorrow morning',
      impact: 'Silverson Mixer available, Marie is free',
      confidence: 88
    }
  ]

  return (
    <Card className="border-zinc-200 bg-zinc-100">
      <CardHeader className="pb-2">
        <div className="flex items-center gap-2">
          <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-purple-100">
            <Brain className="h-4 w-4 text-purple-600" />
          </div>
          <div>
            <CardTitle className="text-base">Smart Scheduler</CardTitle>
            <CardDescription>AI-powered scheduling suggestions</CardDescription>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-2">
        {suggestions.map(suggestion => (
          <div key={suggestion.id} className="flex items-start gap-3 rounded-lg bg-white p-3 shadow-sm">
            <div className={cn(
              "mt-0.5 h-6 w-6 flex-shrink-0 rounded-full flex items-center justify-center",
              suggestion.type === 'warning' ? 'bg-amber-100' :
              suggestion.type === 'optimization' ? 'bg-violet-100' : 'bg-green-100'
            )}>
              {suggestion.type === 'warning' ? (
                <AlertTriangle className="h-3.5 w-3.5 text-amber-600" />
              ) : suggestion.type === 'optimization' ? (
                <Zap className="h-3.5 w-3.5 text-violet-600" />
              ) : (
                <Sparkles className="h-3.5 w-3.5 text-green-600" />
              )}
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-sm font-medium text-zinc-800">{suggestion.message}</p>
              <p className="text-xs text-zinc-500 mt-0.5">{suggestion.impact}</p>
            </div>
            <div className="flex items-center gap-2">
              <Badge variant="outline" className="text-xs">
                {suggestion.confidence}%
              </Badge>
              <Button size="sm" variant="ghost" className="h-7 text-xs">
                Apply
              </Button>
            </div>
          </div>
        ))}
      </CardContent>
    </Card>
  )
}

// ============================================================================
// CALENDAR EVENT
// ============================================================================

function CalendarEvent({ event, onDragStart }: { event: PlanningEvent; onDragStart?: () => void }) {
  const typeStyles = {
    experiment: { bg: 'bg-violet-100 border-violet-300 hover:bg-violet-200', text: 'text-violet-800', icon: FlaskConical },
    testing: { bg: 'bg-purple-100 border-purple-300 hover:bg-purple-200', text: 'text-purple-800', icon: Beaker },
    meeting: { bg: 'bg-amber-100 border-amber-300 hover:bg-amber-200', text: 'text-amber-800', icon: Users },
    review: { bg: 'bg-green-100 border-green-300 hover:bg-green-200', text: 'text-green-800', icon: CheckCircle2 },
    production: { bg: 'bg-red-100 border-red-300 hover:bg-red-200', text: 'text-red-800', icon: Settings },
    other: { bg: 'bg-zinc-100 border-zinc-300 hover:bg-zinc-200', text: 'text-zinc-800', icon: Clock },
  }

  const config = typeStyles[event.type] || typeStyles.other
  const Icon = config.icon

  const startTime = new Date(event.startTime)
  const endTime = new Date(event.endTime)

  return (
    <div
      className={cn(
        "group cursor-move rounded-lg border p-2 transition-all",
        config.bg,
        event.aiScheduled && "ring-2 ring-purple-300"
      )}
      draggable
      onDragStart={onDragStart}
    >
      <div className="flex items-start gap-2">
        <GripVertical className="h-4 w-4 text-zinc-400 opacity-0 group-hover:opacity-100" />
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-1.5">
            <Icon className={cn("h-3.5 w-3.5", config.text)} />
            <span className={cn("text-sm font-medium truncate", config.text)}>{event.title}</span>
            {event.aiScheduled && (
              <Sparkles className="h-3 w-3 text-purple-500" />
            )}
          </div>
          <div className="mt-1 flex items-center gap-2 text-xs text-zinc-600">
            <Clock className="h-3 w-3" />
            <span>
              {startTime.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })} -
              {endTime.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
            </span>
          </div>
          {event.lab && (
            <div className="mt-1 flex items-center gap-1 text-xs text-zinc-500">
              <MapPin className="h-3 w-3" />
              <span>{event.lab.name}</span>
            </div>
          )}
        </div>
        {event.assignee && (
          <Avatar className="h-6 w-6">
            <AvatarImage src={event.assignee.avatar} />
            <AvatarFallback className="text-xs">
              {event.assignee.name.split(' ').map(n => n[0]).join('')}
            </AvatarFallback>
          </Avatar>
        )}
      </div>

      {event.conflictAlerts && event.conflictAlerts.length > 0 && (
        <div className="mt-2 flex items-center gap-1 rounded bg-red-50 px-2 py-1 text-xs text-red-700">
          <AlertTriangle className="h-3 w-3" />
          {event.conflictAlerts[0].message}
        </div>
      )}
    </div>
  )
}

// ============================================================================
// DAY COLUMN
// ============================================================================

function DayColumn({ date, events, isToday }: { date: Date; events: PlanningEvent[]; isToday: boolean }) {
  const dayName = date.toLocaleDateString('en-US', { weekday: 'short' })
  const dayNumber = date.getDate()
  const hours = Array.from({ length: 10 }, (_, i) => i + 8) // 8 AM to 5 PM

  const getEventsForHour = (hour: number) => {
    return events.filter(e => {
      const eventHour = new Date(e.startTime).getHours()
      return eventHour === hour
    })
  }

  return (
    <div className={cn(
      "flex-1 min-w-[200px] border-r border-zinc-200 last:border-r-0",
      isToday && "bg-zinc-50"
    )}>
      {/* Day Header */}
      <div className={cn(
        "sticky top-0 z-10 border-b border-zinc-200 bg-white/95 backdrop-blur p-2 text-center",
        isToday && "bg-zinc-50/95"
      )}>
        <p className="text-xs font-medium text-zinc-500">{dayName}</p>
        <p className={cn(
          "text-lg font-bold",
          isToday ? "text-violet-600" : "text-zinc-800"
        )}>
          {dayNumber}
        </p>
      </div>

      {/* Hour Slots */}
      <div className="divide-y divide-zinc-100">
        {hours.map(hour => {
          const hourEvents = getEventsForHour(hour)
          return (
            <div
              key={hour}
              className="min-h-[80px] p-1 hover:bg-zinc-50"
              onDragOver={(e) => e.preventDefault()}
            >
              {hourEvents.map(event => (
                <CalendarEvent key={event.id} event={event} />
              ))}
            </div>
          )
        })}
      </div>
    </div>
  )
}

// ============================================================================
// MAIN PAGE
// ============================================================================

export default function PlanningPage() {
  const [currentDate, setCurrentDate] = useState(new Date())
  const [view, setView] = useState<'week' | 'day'>('week')

  // Generate week days
  const getWeekDays = () => {
    const days: Date[] = []
    const start = new Date(currentDate)
    start.setDate(start.getDate() - start.getDay() + 1) // Start from Monday

    for (let i = 0; i < 5; i++) { // Work week only
      const day = new Date(start)
      day.setDate(start.getDate() + i)
      days.push(day)
    }
    return days
  }

  const weekDays = getWeekDays()
  const today = new Date()

  const getEventsForDay = (date: Date) => {
    return mockPlanningEvents.filter(e => {
      const eventDate = new Date(e.startTime)
      return eventDate.toDateString() === date.toDateString()
    })
  }

  const navigateWeek = (direction: number) => {
    const newDate = new Date(currentDate)
    newDate.setDate(newDate.getDate() + (direction * 7))
    setCurrentDate(newDate)
  }

  const goToToday = () => {
    setCurrentDate(new Date())
  }

  return (
    <div className="min-h-screen bg-zinc-50">
      <div className="mx-auto max-w-[1600px] space-y-6 p-6">
        {/* Page Header */}
        <div className="flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-zinc-900">Planning</h1>
            <p className="text-zinc-500">Lab scheduling and resource management</p>
          </div>
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            New Event
          </Button>
        </div>

        {/* Smart Scheduler & Heatmap Row */}
        <div className="grid gap-6 lg:grid-cols-2">
          <SmartSchedulerSuggestions />
          <EquipmentHeatmap events={mockPlanningEvents} />
        </div>

        {/* Calendar Navigation */}
        <Card>
          <CardHeader className="pb-2">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-4">
                <div className="flex items-center gap-1">
                  <Button variant="ghost" size="icon" onClick={() => navigateWeek(-1)}>
                    <ChevronLeft className="h-4 w-4" />
                  </Button>
                  <Button variant="ghost" size="icon" onClick={() => navigateWeek(1)}>
                    <ChevronRight className="h-4 w-4" />
                  </Button>
                </div>
                <div>
                  <CardTitle className="text-lg">
                    {weekDays[0].toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}
                  </CardTitle>
                  <CardDescription>
                    Week of {weekDays[0].toLocaleDateString('en-US', { month: 'short', day: 'numeric' })} -
                    {weekDays[4].toLocaleDateString('en-US', { month: 'short', day: 'numeric' })}
                  </CardDescription>
                </div>
              </div>
              <div className="flex items-center gap-2">
                <Button variant="outline" size="sm" onClick={goToToday}>
                  Today
                </Button>
                <div className="flex rounded-lg border border-zinc-200 bg-white p-0.5">
                  <Button
                    variant={view === 'week' ? 'secondary' : 'ghost'}
                    size="sm"
                    onClick={() => setView('week')}
                  >
                    Week
                  </Button>
                  <Button
                    variant={view === 'day' ? 'secondary' : 'ghost'}
                    size="sm"
                    onClick={() => setView('day')}
                  >
                    Day
                  </Button>
                </div>
              </div>
            </div>
          </CardHeader>
          <CardContent className="p-0">
            {/* Time Column + Day Columns */}
            <div className="flex overflow-x-auto">
              {/* Time labels */}
              <div className="sticky left-0 z-20 w-16 flex-shrink-0 border-r border-zinc-200 bg-white">
                <div className="h-[52px] border-b border-zinc-200" /> {/* Header spacer */}
                <div className="divide-y divide-zinc-100">
                  {Array.from({ length: 10 }, (_, i) => i + 8).map(hour => (
                    <div key={hour} className="h-[80px] pr-2 pt-1 text-right text-xs text-zinc-400">
                      {hour}:00
                    </div>
                  ))}
                </div>
              </div>

              {/* Day columns */}
              {weekDays.map(day => (
                <DayColumn
                  key={day.toISOString()}
                  date={day}
                  events={getEventsForDay(day)}
                  isToday={day.toDateString() === today.toDateString()}
                />
              ))}
            </div>
          </CardContent>
        </Card>

        {/* Legend */}
        <div className="flex flex-wrap items-center gap-4 text-xs text-zinc-500">
          <span className="font-medium">Event Types:</span>
          <div className="flex items-center gap-1">
            <div className="h-3 w-3 rounded bg-violet-200" />
            <span>Experiment</span>
          </div>
          <div className="flex items-center gap-1">
            <div className="h-3 w-3 rounded bg-purple-200" />
            <span>Testing</span>
          </div>
          <div className="flex items-center gap-1">
            <div className="h-3 w-3 rounded bg-amber-200" />
            <span>Meeting</span>
          </div>
          <div className="flex items-center gap-1">
            <div className="h-3 w-3 rounded bg-red-200" />
            <span>Production</span>
          </div>
          <div className="flex items-center gap-1">
            <Sparkles className="h-3 w-3 text-purple-500" />
            <span>AI Scheduled</span>
          </div>
        </div>
      </div>
    </div>
  )
}
