package com.genericsoftware.regplatform.core.controller.project;

import com.genericsoftware.regplatform.core.dto.project.ActivityItemResponse;
import com.genericsoftware.regplatform.core.dto.project.PendingActionResponse;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchCriteria;
import com.genericsoftware.regplatform.core.dto.project.ProjectSearchResponse;
import com.genericsoftware.regplatform.core.service.project.MyWorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * REST controller for the My Work tab (MP-605).
 *
 * <p>
 * Unlike the All Projects search endpoint, {@code teamMemberId} is never accepted as a query param here - it is always
 * fixed to the current authenticated user server-side, matching the MP-642 spec's removal of the "All team members"
 * filter from My Work (redundant, since the list is already scoped to the current user).
 *
 * @since 1.0
 */
@RestController
@RequestMapping("/v1/projects/my-work")
@RequiredArgsConstructor
public class MyWorkController {

    private final MyWorkService myWorkService;

    /**
     * Searches the current user's projects with the same filter surface as All Projects, minus team member.
     *
     * @param search free-text search matched against project name and code, nullable
     * @param statusIds filter by one or more project status IDs, nullable
     * @param brandId filter by brand, nullable
     * @param subcontractorId filter by subcontractor company, nullable
     * @param labId filter by lab, nullable
     * @param formulationProductTypeId filter by product type, nullable
     * @param launchDateFrom inclusive lower bound on target launch date, nullable
     * @param launchDateTo inclusive upper bound on target launch date, nullable
     * @param pageable pagination parameters
     * @return 200 OK with the matching project summaries and active count
     */
    @GetMapping
    public ResponseEntity<ProjectSearchResponse> searchMyProjects(@RequestParam(required = false) String search,
            @RequestParam(required = false) Set<UUID> statusIds, @RequestParam(required = false) UUID brandId,
            @RequestParam(required = false) UUID subcontractorId, @RequestParam(required = false) UUID labId,
            @RequestParam(required = false) UUID formulationProductTypeId,
            @RequestParam(required = false) LocalDate launchDateFrom,
            @RequestParam(required = false) LocalDate launchDateTo,
            @PageableDefault(size = 20, sort = "createdDate", direction = Sort.Direction.DESC) Pageable pageable) {
        ProjectSearchCriteria criteria = new ProjectSearchCriteria(Optional.ofNullable(search),
                statusIds == null || statusIds.isEmpty() ? Optional.empty() : Optional.of(statusIds),
                Optional.ofNullable(brandId), Optional.empty(), Optional.ofNullable(subcontractorId),
                Optional.ofNullable(labId), Optional.ofNullable(formulationProductTypeId),
                Optional.ofNullable(launchDateFrom), Optional.ofNullable(launchDateTo));
        return ResponseEntity.ok(myWorkService.searchMyProjects(criteria, pageable));
    }

    /**
     * Computed Pending Actions for the current user (late or on-hold projects they are on the team of).
     *
     * @return 200 OK with the pending action items
     */
    @GetMapping("/pending-actions")
    public ResponseEntity<List<PendingActionResponse>> findPendingActions() {
        return ResponseEntity.ok(myWorkService.findPendingActions());
    }

    /**
     * Recent activity feed for projects the current user is on the team of.
     *
     * @return 200 OK with the recent activity items, most recent first
     */
    @GetMapping("/activity")
    public ResponseEntity<List<ActivityItemResponse>> findRecentActivity() {
        return ResponseEntity.ok(myWorkService.findRecentActivity());
    }
}
