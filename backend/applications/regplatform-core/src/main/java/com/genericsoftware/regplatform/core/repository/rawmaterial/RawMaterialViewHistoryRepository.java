package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialViewHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for RawMaterialViewHistory entity with JPA support.
 *
 * <p>
 * Provides operations for tracking and retrieving user view history. Includes methods for adding views, fetching recent
 * views, and cleaning up old history entries. The composite index on (user_id, viewed_at) ensures efficient queries for
 * recent views.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Get recent views for quick search (last 3)
 * Pageable top3 = PageRequest.of(0, 3);
 * List&lt;RawMaterialViewHistory&gt; recent = repository.findByUserIdOrderByViewedAtDesc(userId, top3);
 *
 * // Add a new view
 * RawMaterialViewHistory history = RawMaterialViewHistory.builder().userId(userId).rawMaterial(rawMaterial)
 *         .viewedAt(ZonedDateTime.now(ZoneOffset.UTC)).build();
 * repository.save(history);
 *
 * // Cleanup old views (keep only last 50)
 * repository.deleteOldViewsExceptRecent(userId, 50);
 * </pre>
 *
 * @see RawMaterialViewHistory
 * @since 1.0
 */
@Repository
public interface RawMaterialViewHistoryRepository extends JpaRepository<RawMaterialViewHistory, UUID> {

    /**
     * Finds recent views for a user, ordered by view time (most recent first).
     *
     * <p>
     * Use Pageable to limit results (typically top 3 for quick search, top 50 for full history).
     *
     * @param userId the user identifier from Keycloak
     * @param pageable pagination parameters (use PageRequest.of(0, limit) for top N results)
     * @return a list of view history ordered by viewed date descending
     */
    List<RawMaterialViewHistory> findByUserIdOrderByViewedAtDesc(String userId, Pageable pageable);

    /**
     * Finds all views for a user, ordered by view time (most recent first).
     *
     * @param userId the user identifier from Keycloak
     * @return a list of all view history ordered by viewed date descending
     */
    List<RawMaterialViewHistory> findByUserIdOrderByViewedAtDesc(String userId);

    /**
     * Finds the most recent view of a specific raw material by a user.
     *
     * <p>
     * Used to check if a material was recently viewed before adding a new view entry (to avoid duplicate views in rapid
     * succession).
     *
     * @param userId the user identifier from Keycloak
     * @param rawMaterialId the raw material ID
     * @param pageable pagination parameters (use PageRequest.of(0, 1) for single result)
     * @return a list with the most recent view, or empty list if never viewed
     */
    List<RawMaterialViewHistory> findByUserIdAndRawMaterialIdOrderByViewedAtDesc(String userId, UUID rawMaterialId,
            Pageable pageable);

    /**
     * Counts the total number of views for a user.
     *
     * @param userId the user identifier from Keycloak
     * @return the total count of view history entries
     */
    long countByUserId(String userId);

    /**
     * Deletes old view history entries for a user, keeping only the most recent N entries.
     *
     * <p>
     * This method is used for periodic cleanup to maintain optimal database performance. Recommended to run as a
     * scheduled job (e.g., daily) to keep only the last 50 views per user.
     *
     * @param userId the user identifier from Keycloak
     * @param keepCount the number of most recent views to keep (typically 50)
     */
    @Modifying
    @Query(value = "DELETE FROM rawmaterial_view_history WHERE id IN (" + "SELECT id FROM rawmaterial_view_history "
            + "WHERE user_id = :userId " + "ORDER BY viewed_at DESC " + "OFFSET :keepCount)", nativeQuery = true)
    void deleteOldViewsExceptRecent(@Param("userId") String userId, @Param("keepCount") int keepCount);

    /**
     * Deletes view history entries older than a specific date for a user.
     *
     * <p>
     * Alternative cleanup strategy based on time (e.g., delete views older than 90 days).
     *
     * @param userId the user identifier from Keycloak
     * @param before the cutoff date (views before this date will be deleted)
     * @return the number of deleted records
     */
    int deleteByUserIdAndViewedAtBefore(String userId, ZonedDateTime before);

    /**
     * Finds distinct raw materials viewed by a user, ordered by most recent view.
     *
     * <p>
     * Returns unique raw materials (no duplicates) ordered by the latest view time. Useful for showing a deduplicated
     * recent list.
     *
     * @param userId the user identifier from Keycloak
     * @param pageable pagination parameters (use PageRequest.of(0, limit) for top N results)
     * @return a list of distinct view history ordered by latest view descending
     */
    @Query("SELECT vh FROM RawMaterialViewHistory vh " + "WHERE vh.userId = :userId "
            + "AND vh.viewedAt = (SELECT MAX(vh2.viewedAt) FROM RawMaterialViewHistory vh2 "
            + "                    WHERE vh2.userId = vh.userId AND vh2.rawMaterial.id = vh.rawMaterial.id) "
            + "ORDER BY vh.viewedAt DESC")
    List<RawMaterialViewHistory> findDistinctByUserIdOrderByViewedAtDesc(@Param("userId") String userId,
            Pageable pageable);

    /**
     * Finds all view history entries for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of view history entries for the raw material
     */
    List<RawMaterialViewHistory> findByRawMaterialId(UUID rawMaterialId);
}
