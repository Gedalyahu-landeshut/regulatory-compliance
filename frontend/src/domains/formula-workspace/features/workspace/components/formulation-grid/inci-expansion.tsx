"use client"

import type { InciComponent } from "../../../../types"

interface InciExpansionProps {
  components: InciComponent[]
}

export function InciExpansion({ components }: InciExpansionProps) {
  return (
    <div className="ml-12 mr-4 mb-2 p-3 rounded-lg bg-purple-50/50 border border-purple-100">
      <h4 className="text-xs font-medium text-purple-900 mb-2">
        INCI Composition
      </h4>
      <div className="space-y-1">
        {components.map((component) => (
          <div
            key={component.id}
            className="flex items-center justify-between text-xs"
          >
            <div className="flex items-center gap-2">
              <span className="font-medium text-purple-800">
                {component.inciName}
              </span>
              {component.casNumber && (
                <span className="text-purple-600 font-mono">
                  (CAS: {component.casNumber})
                </span>
              )}
            </div>
            <span className="text-purple-700 tabular-nums">
              {component.percentage.toFixed(2)}%
            </span>
          </div>
        ))}
      </div>
    </div>
  )
}
