"use client"

import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/shared/ui/tabs"
import { useWorkspace } from "../../../../contexts/workspace-context"
import { ComplianceTab } from "./compliance-tab"
import { InstructionsTab } from "./instructions-tab"

export function WorkspaceSidebar() {
  const { state, setActiveTab } = useWorkspace()

  return (
    <div className="h-full flex flex-col">
      <Tabs
        value={state.activeTab}
        onValueChange={(value) =>
          setActiveTab(value as "compliance" | "instructions")
        }
        className="flex flex-col h-full"
      >
        <div className="p-3 border-b">
          <TabsList className="w-full grid grid-cols-2">
            <TabsTrigger value="instructions" className="text-xs">
              Operating Instructions
            </TabsTrigger>
            <TabsTrigger value="compliance" className="text-xs">
              Compliance
            </TabsTrigger>
          </TabsList>
        </div>

        <TabsContent value="instructions" className="flex-1 overflow-auto m-0">
          <InstructionsTab />
        </TabsContent>

        <TabsContent value="compliance" className="flex-1 overflow-auto m-0">
          <ComplianceTab />
        </TabsContent>
      </Tabs>
    </div>
  )
}
