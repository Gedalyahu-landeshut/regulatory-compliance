package com.genericsoftware.regplatform.core.dto.project;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Search criteria for filtering projects, mirroring the frontend's {@code ProjectFilters} shape exactly so the All
 * Projects and My Work tabs can share one search endpoint contract.
 *
 * <p>
 * All fields are wrapped in {@code Optional} to distinguish "not provided" from "provided with an empty value".
 *
 * @param search free-text search matched against project name and code
 * @param statusIds filter by one or more project status IDs
 * @param brandId filter by brand
 * @param teamMemberId filter by a team member assigned to the project (My Work fixes this to the current user
 * server-side and omits it from the query params)
 * @param subcontractorId filter by subcontractor company
 * @param labId filter by lab
 * @param formulationProductTypeId filter by formulation product type
 * @param launchDateFrom inclusive lower bound on target launch date (projects with no launch date are excluded when
 * this or {@code launchDateTo} is set)
 * @param launchDateTo inclusive upper bound on target launch date
 * @since 1.0
 */
public record ProjectSearchCriteria(Optional<String> search, Optional<Set<UUID>> statusIds, Optional<UUID> brandId,
        Optional<UUID> teamMemberId, Optional<UUID> subcontractorId, Optional<UUID> labId,
        Optional<UUID> formulationProductTypeId, Optional<LocalDate> launchDateFrom, Optional<LocalDate> launchDateTo) {
}
