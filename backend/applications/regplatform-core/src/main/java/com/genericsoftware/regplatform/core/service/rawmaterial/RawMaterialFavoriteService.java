package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialFavorite;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSummaryDto;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialFavoriteRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.util.SecurityContextHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing user favorites for raw materials.
 *
 * <p>
 * Handles business logic for favoriting/unfavoriting raw materials and retrieving user favorites. All operations are
 * scoped to the current authenticated user from SecurityContext.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Add favorite
 * favoriteService.addFavorite(rawMaterialId);
 *
 * // Remove favorite
 * favoriteService.removeFavorite(rawMaterialId);
 *
 * // Get all favorites
 * List&lt;RawMaterialSummaryDto&gt; favorites = favoriteService.getUserFavorites();
 *
 * // Get top 3 for quick search
 * List&lt;RawMaterialSummaryDto&gt; topFavorites = favoriteService.getTopFavorites(3);
 * </pre>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RawMaterialFavoriteService {

    private final RawMaterialFavoriteRepository favoriteRepository;
    private final RawMaterialRepository rawMaterialRepository;

    /**
     * Adds a raw material to the current user's favorites.
     *
     * <p>
     * If the raw material is already favorited, this operation is idempotent (no duplicate is created due to unique
     * constraint).
     *
     * @param rawMaterialId the ID of the raw material to favorite
     * @throws ResourceNotFoundException if the raw material does not exist
     */
    public void addFavorite(UUID rawMaterialId) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.info("User {} adding favorite: {}", userId, rawMaterialId);

        // Check if already favorited
        if (favoriteRepository.existsByUserIdAndRawMaterialId(userId, rawMaterialId)) {
            log.debug("Raw material {} already favorited by user {}", rawMaterialId, userId);
            return; // Idempotent operation
        }

        // Validate raw material exists
        RawMaterial rawMaterial = rawMaterialRepository.findById(rawMaterialId).orElseThrow(
                () -> new ResourceNotFoundException("exception.raw.material.not.found.by.id", rawMaterialId));

        // Create favorite
        RawMaterialFavorite favorite = RawMaterialFavorite.builder().userId(userId).rawMaterial(rawMaterial).build();

        favoriteRepository.save(favorite);
        log.info("User {} successfully added favorite: {}", userId, rawMaterial.getCommercialName());
    }

    /**
     * Removes a raw material from the current user's favorites.
     *
     * <p>
     * If the raw material is not favorited, this operation is idempotent (no error is thrown).
     *
     * @param rawMaterialId the ID of the raw material to unfavorite
     */
    public void removeFavorite(UUID rawMaterialId) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.info("User {} removing favorite: {}", userId, rawMaterialId);

        int deleted = favoriteRepository.deleteByUserIdAndRawMaterialId(userId, rawMaterialId);

        if (deleted > 0) {
            log.info("User {} successfully removed favorite: {}", userId, rawMaterialId);
        } else {
            log.debug("Raw material {} was not favorited by user {} (idempotent operation)", rawMaterialId, userId);
        }
    }

    /**
     * Toggles the favorite status of a raw material for the current user.
     *
     * <p>
     * If favorited, it will be removed. If not favorited, it will be added.
     *
     * @param rawMaterialId the ID of the raw material to toggle
     * @return true if the material was added to favorites, false if removed
     * @throws ResourceNotFoundException if the raw material does not exist (only when adding)
     */
    public boolean toggleFavorite(UUID rawMaterialId) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("User {} toggling favorite: {}", userId, rawMaterialId);

        if (favoriteRepository.existsByUserIdAndRawMaterialId(userId, rawMaterialId)) {
            removeFavorite(rawMaterialId);
            return false; // Removed
        } else {
            addFavorite(rawMaterialId);
            return true; // Added
        }
    }

    /**
     * Checks if a raw material is favorited by the current user.
     *
     * @param rawMaterialId the ID of the raw material to check
     * @return true if the material is favorited, false otherwise
     */
    @Transactional(readOnly = true)
    public boolean isFavorite(UUID rawMaterialId) {
        String userId = SecurityContextHelper.getCurrentUsername();
        return favoriteRepository.existsByUserIdAndRawMaterialId(userId, rawMaterialId);
    }

    /**
     * Gets all favorites for the current user, ordered by creation date (most recent first).
     *
     * @return a list of favorite raw materials as summary DTOs
     */
    @Transactional(readOnly = true)
    public List<RawMaterialSummaryDto> getUserFavorites() {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("Fetching all favorites for user: {}", userId);

        List<RawMaterialFavorite> favorites = favoriteRepository.findByUserIdOrderByCreatedDateDesc(userId);

        return favorites.stream().map(fav -> {
            RawMaterial rm = fav.getRawMaterial();
            return RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName());
        }).toList();
    }

    /**
     * Gets the top N favorites for the current user (for quick search feature).
     *
     * <p>
     * Returns the most recently added favorites, limited to the specified count.
     *
     * @param limit the maximum number of favorites to return (typically 3)
     * @return a list of top favorites as summary DTOs
     */
    @Transactional(readOnly = true)
    public List<RawMaterialSummaryDto> getTopFavorites(int limit) {
        String userId = SecurityContextHelper.getCurrentUsername();
        log.debug("Fetching top {} favorites for user: {}", limit, userId);

        List<RawMaterialFavorite> favorites = favoriteRepository.findTopByUserIdOrderByCreatedDateDesc(userId, limit);

        return favorites.stream().map(fav -> {
            RawMaterial rm = fav.getRawMaterial();
            return RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName());
        }).toList();
    }

    /**
     * Gets the total count of favorites for the current user.
     *
     * @return the total number of favorites
     */
    @Transactional(readOnly = true)
    public long getUserFavoritesCount() {
        String userId = SecurityContextHelper.getCurrentUsername();
        return favoriteRepository.countByUserId(userId);
    }
}
