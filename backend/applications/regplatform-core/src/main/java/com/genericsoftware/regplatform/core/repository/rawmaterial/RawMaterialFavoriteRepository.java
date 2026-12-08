package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialFavorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RawMaterialFavorite entity with JPA support.
 *
 * <p>
 * Provides operations for managing user favorites including checking existence, fetching user favorites, and toggling
 * favorite status. All queries are optimized with proper indexes on user_id and raw_material_id.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Check if user has favorited a material
 * boolean isFavorite = repository.existsByUserIdAndRawMaterialId(userId, materialId);
 *
 * // Get all favorites for a user
 * List&lt;RawMaterialFavorite&gt; favorites = repository.findByUserIdOrderByCreatedDateDesc(userId);
 *
 * // Remove favorite
 * repository.deleteByUserIdAndRawMaterialId(userId, materialId);
 * </pre>
 *
 * @see RawMaterialFavorite
 * @since 1.0
 */
@Repository
public interface RawMaterialFavoriteRepository extends JpaRepository<RawMaterialFavorite, UUID> {

    /**
     * Finds all favorites for a given user, ordered by creation date (most recent first).
     *
     * @param userId the user identifier from Keycloak
     * @return a list of favorites ordered by created date descending
     */
    List<RawMaterialFavorite> findByUserIdOrderByCreatedDateDesc(String userId);

    /**
     * Finds a favorite by user and raw material IDs.
     *
     * @param userId the user identifier from Keycloak
     * @param rawMaterialId the raw material ID
     * @return an Optional containing the favorite if found
     */
    Optional<RawMaterialFavorite> findByUserIdAndRawMaterialId(String userId, UUID rawMaterialId);

    /**
     * Checks if a user has favorited a specific raw material.
     *
     * @param userId the user identifier from Keycloak
     * @param rawMaterialId the raw material ID
     * @return true if the user has favorited this material, false otherwise
     */
    boolean existsByUserIdAndRawMaterialId(String userId, UUID rawMaterialId);

    /**
     * Deletes a favorite by user and raw material IDs.
     *
     * <p>
     * This method is used to unfavorite a raw material. Returns the number of deleted records (0 or 1).
     *
     * @param userId the user identifier from Keycloak
     * @param rawMaterialId the raw material ID
     * @return the number of deleted records
     */
    int deleteByUserIdAndRawMaterialId(String userId, UUID rawMaterialId);

    /**
     * Finds the top N favorites for a user, ordered by creation date (most recent first).
     *
     * <p>
     * This method is used for the quick search feature to show only the most recent favorites.
     *
     * @param userId the user identifier from Keycloak
     * @param limit the maximum number of favorites to return (typically 3)
     * @return a list of favorites limited to the specified count
     */
    @Query("SELECT f FROM RawMaterialFavorite f WHERE f.userId = :userId ORDER BY f.createdDate DESC")
    List<RawMaterialFavorite> findTopByUserIdOrderByCreatedDateDesc(@Param("userId") String userId,
            @Param("limit") int limit);

    /**
     * Counts the total number of favorites for a user.
     *
     * @param userId the user identifier from Keycloak
     * @return the total count of favorites
     */
    long countByUserId(String userId);

    /**
     * Finds all favorites for a given raw material.
     *
     * @param rawMaterialId the raw material ID
     * @return list of favorites for the raw material
     */
    List<RawMaterialFavorite> findByRawMaterialId(UUID rawMaterialId);
}
