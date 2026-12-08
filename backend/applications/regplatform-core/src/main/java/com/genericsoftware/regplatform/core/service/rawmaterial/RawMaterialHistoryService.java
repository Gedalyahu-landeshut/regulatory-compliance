package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialViewHistory;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSummaryDto;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialViewHistoryRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing user view history for raw materials.
 *
 * <p>
 * Handles business logic for tracking when users view raw materials and retrieving recent views. All operations are
 * scoped to the current authenticated user from SecurityContext.
 *
 * <p>
 * The service automatically prevents duplicate views within a short time window (5 minutes) to avoid cluttering history
 * with rapid navigations.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Track view
 * historyService.trackView(rawMaterialId);
 *
 * // Get recent views (deduplicated)
 * List&lt;RawMaterialSummaryDto&gt; recent = historyService.getRecentViews(10);
 *
 * // Get top 3 for quick search
 * List&lt;RawMaterialSummaryDto&gt; topRecent = historyService.getTopRecentViews(3);
 *
 * // Cleanup old history
 * historyService.cleanupOldHistory(50); // Keep only last 50
 * </pre>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialHistoryService {

    private final RawMaterialViewHistoryRepository historyRepository;
    private final RawMaterialRepository rawMaterialRepository;

    private static final int DUPLICATE_VIEW_THRESHOLD_MINUTES = 5;

    /**
     * Tracks a view of a raw material by the current user.
     *
     * <p>
     * Prevents duplicate views within a 5-minute window to avoid cluttering history with rapid navigation. If the same
     * material was viewed recently, this operation is skipped.
     *
     * @param rawMaterialId the ID of the raw material being viewed
     * @throws ResourceNotFoundException if the raw material does not exist
     */
    public void trackView(UUID rawMaterialId) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("Tracking view for user {} on raw material {}", userId, rawMaterialId);

        // Check if viewed recently (within threshold)
        Pageable lastView = PageRequest.of(0, 1);
        List<RawMaterialViewHistory> recentViews =
                historyRepository.findByUserIdAndRawMaterialIdOrderByViewedAtDesc(userId, rawMaterialId, lastView);

        if (!recentViews.isEmpty()) {
            RawMaterialViewHistory lastViewEntry = recentViews.get(0);
            ZonedDateTime threshold = ZonedDateTime.now(ZoneOffset.UTC).minusMinutes(DUPLICATE_VIEW_THRESHOLD_MINUTES);

            if (lastViewEntry.getViewedAt().isAfter(threshold)) {
                log.debug("Skipping duplicate view tracking: material {} was viewed by {} less than {} minutes ago",
                        rawMaterialId, userId, DUPLICATE_VIEW_THRESHOLD_MINUTES);
                return; // Skip tracking duplicate view
            }
        }

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId));

        // Create view history entry
        RawMaterialViewHistory history = RawMaterialViewHistory.builder().userId(userId).rawMaterial(rawMaterial)
                .viewedAt(ZonedDateTime.now(ZoneOffset.UTC)).build();

        historyRepository.save(history);
        log.info("View tracked: user {} viewed {}", userId, rawMaterial.getCommercialName());

        // Async cleanup suggestion: periodically clean up old history
        // This could be moved to a scheduled job to avoid performance impact
        long totalViews = historyRepository.countByUserId(userId);
        if (totalViews > 100) {
            log.debug("User {} has {} views, consider cleanup", userId, totalViews);
        }
    }

    /**
     * Gets recent views for the current user (all duplicates included).
     *
     * @param limit the maximum number of views to return
     * @return a list of recent views as summary DTOs
     */
    @Transactional(readOnly = true)
    public List<RawMaterialSummaryDto> getRecentViews(int limit) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("Fetching {} recent views for user: {}", limit, userId);

        Pageable pageable = PageRequest.of(0, limit);
        List<RawMaterialViewHistory> history = historyRepository.findByUserIdOrderByViewedAtDesc(userId, pageable);

        return history.stream().map(h -> {
            RawMaterial rm = h.getRawMaterial();
            return RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName());
        }).toList();
    }

    /**
     * Gets distinct recent views for the current user (no duplicates - one entry per material).
     *
     * <p>
     * Returns unique raw materials ordered by their latest view time. Useful for "recently viewed" lists where
     * duplicates are not desired.
     *
     * @param limit the maximum number of distinct materials to return
     * @return a list of distinct recent views as summary DTOs
     */
    @Transactional(readOnly = true)
    public List<RawMaterialSummaryDto> getDistinctRecentViews(int limit) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("Fetching {} distinct recent views for user: {}", limit, userId);

        Pageable pageable = PageRequest.of(0, limit);
        List<RawMaterialViewHistory> history =
                historyRepository.findDistinctByUserIdOrderByViewedAtDesc(userId, pageable);

        return history.stream().map(h -> {
            RawMaterial rm = h.getRawMaterial();
            return RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName());
        }).toList();
    }

    /**
     * Gets the top N recent views for the current user (for quick search feature).
     *
     * <p>
     * Returns distinct materials (no duplicates) ordered by latest view time.
     *
     * @param limit the maximum number of recent views to return (typically 3)
     * @return a list of top recent views as summary DTOs
     */
    @Transactional(readOnly = true)
    public List<RawMaterialSummaryDto> getTopRecentViews(int limit) {
        return getDistinctRecentViews(limit);
    }

    /**
     * Cleans up old view history for the current user, keeping only the most recent N entries.
     *
     * <p>
     * This method should be called periodically (e.g., via a scheduled job) to maintain optimal database performance.
     * Recommended to keep 50-100 most recent views per user.
     *
     * @param keepCount the number of most recent views to keep (recommended: 50)
     */
    public void cleanupOldHistory(int keepCount) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.info("Cleaning up old view history for user {}, keeping {} most recent", userId, keepCount);

        historyRepository.deleteOldViewsExceptRecent(userId, keepCount);
        log.info("Old view history cleaned up for user {}", userId);
    }

    /**
     * Cleans up view history older than the specified number of days.
     *
     * @param days the number of days to keep (views older than this will be deleted)
     * @return the number of deleted records
     */
    public int cleanupByAge(int days) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.info("Cleaning up view history older than {} days for user {}", days, userId);

        ZonedDateTime cutoffDate = ZonedDateTime.now(ZoneOffset.UTC).minusDays(days);
        int deleted = historyRepository.deleteByUserIdAndViewedAtBefore(userId, cutoffDate);

        log.info("Deleted {} old view history entries for user {}", deleted, userId);
        return deleted;
    }

    /**
     * Gets the total count of view history entries for the current user.
     *
     * @return the total number of views tracked
     */
    @Transactional(readOnly = true)
    public long getUserViewCount() {
        String userId = SecurityContextHelper.getCurrentUsername();
        return historyRepository.countByUserId(userId);
    }
}
