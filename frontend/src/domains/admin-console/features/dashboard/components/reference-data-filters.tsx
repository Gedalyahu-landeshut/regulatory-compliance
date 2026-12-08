"use client"

import { Button } from "@/shared/ui/button"
import { SearchInput } from "@/shared/components/search-input"
import { Plus } from "lucide-react"
import { EntityConfig, ReferenceDataSearchCriteria } from "../../../types"

interface ReferenceDataFiltersProps {
  config: EntityConfig
  criteria: ReferenceDataSearchCriteria
  onCriteriaChange: (criteria: ReferenceDataSearchCriteria) => void
  onCreateClick: () => void
}

/**
 * Filter bar for reference data tables
 */
export function ReferenceDataFilters({
  config,
  criteria,
  onCriteriaChange,
  onCreateClick,
}: ReferenceDataFiltersProps) {
  const handleSearch = (search: string) => {
    onCriteriaChange({
      ...criteria,
      search,
      page: 0, // Reset to first page on search
    })
  }

  return (
    <div className="flex gap-2 mb-4">
      <SearchInput
        placeholder={`Search ${config.pluralLabel.toLowerCase()}...`}
        value={criteria.search || ""}
        onChange={handleSearch}
      />
      <Button onClick={onCreateClick} size="sm" className="gap-2">
        <Plus className="h-4 w-4" />
        Add {config.label}
      </Button>
    </div>
  )
}
