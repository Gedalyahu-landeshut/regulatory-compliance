"use client"

import type { Trial } from "../../../types"

interface TotalsFooterProps {
  trial: Trial
}

export function TotalsFooter({ trial }: TotalsFooterProps) {

  return (
    <footer className="flex flex-col border-t bg-background text-xs">
      {/* Top Row: Totals */}
      <div className="flex items-center gap-4 px-2 py-1 border-b bg-gray-50/50">
        <div className="flex items-center gap-4 mr-4">
          <label className="flex items-center gap-1 cursor-pointer">
            <div className="w-3 h-3 rounded-full border border-gray-400"></div>
            <span>Quantity</span>
          </label>
          <label className="flex items-center gap-1 cursor-pointer">
            <div className="w-3 h-3 rounded-full border-[3px] border-violet-600"></div>
            <span className="text-violet-700 font-medium">Percentage</span>
          </label>
        </div>

        <div className="flex flex-col">
          <span className="text-[10px] text-violet-700">Total %</span>
          <div className="bg-orange-300 px-2 py-0.5 min-w-[100px] text-right font-medium">101,400000</div>
        </div>

        <div className="flex flex-col">
          <span className="text-[10px] text-violet-700">Quantity</span>
          <div className="flex items-center gap-2">
            <div className="bg-orange-300 px-2 py-0.5 min-w-[100px] text-right font-medium">405,600000</div>
            <div className="bg-white border px-2 py-0.5 w-10 text-center">g</div>
          </div>
        </div>

        <div className="flex-1"></div>

        <div className="flex flex-col">
          <span className="text-[10px] text-violet-700">Cost / kg</span>
          <div className="bg-yellow-400 px-2 py-0.5 min-w-[100px] text-right font-medium">11,5453</div>
        </div>

        <div className="flex flex-col">
          <span className="text-[10px] text-violet-700">Trial cost</span>
          <div className="flex items-center gap-2">
            <div className="bg-white border px-2 py-0.5 min-w-[80px] text-right">4,6181</div>
            <span className="text-violet-700">EUR</span>
          </div>
        </div>

        <div className="flex flex-col ml-4">
          <span className="text-[10px] text-violet-700">Price unit</span>
          <select className="border rounded-sm px-1 py-0.5 text-xs">
            <option>kg</option>
          </select>
        </div>
      </div>

      {/* Bottom Row: Dates & Flags */}
      <div className="flex items-center justify-between px-2 py-1 bg-gray-100 text-[10px] text-gray-500">
        <div className="flex items-center gap-8">
          <div className="flex gap-2">
            <span>Creation Date</span>
            <span className="font-medium">11/11/2025</span>
            <span>by</span>
            <span className="font-medium">ECH</span>
          </div>
          <div className="flex gap-2">
            <span>Update</span>
            <span className="font-medium">11/11/2025</span>
            <span>by</span>
            <span className="font-medium">ECH</span>
          </div>
        </div>


      </div>
    </footer>
  )
}
