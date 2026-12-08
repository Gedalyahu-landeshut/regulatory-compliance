package com.genericsoftware.regplatform.core.dto.project;

import org.springframework.data.domain.Page;

/**
 * Wrapper around a paged project search result that adds an {@code activeCount}, so the All Projects header can render
 * "24 projects · 18 active" without a second round-trip.
 *
 * @param page the paged project summaries
 * @param activeCount the count of matching projects whose status is not a terminal status (Completed/Cancelled)
 * @since 1.0
 */
public record ProjectSearchResponse(Page<ProjectSummaryResponse> page, long activeCount) {
}
