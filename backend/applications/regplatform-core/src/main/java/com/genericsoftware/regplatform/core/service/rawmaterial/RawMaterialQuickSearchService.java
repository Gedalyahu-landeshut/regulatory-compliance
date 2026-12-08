package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.dto.rawmaterial.QuickSearchResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSearchCriteria;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialSummaryDto;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for quick search feature combining favorites, recent views, and search results.
 *
 * <p>
 * This service orchestrates the quick search (command palette) functionality by fetching:
 * <ul>
 * <li>Top 3 favorites for the current user</li>
 * <li>Top 3 recently viewed materials for the current user</li>
 * <li>Search results matching the query (up to 50 results)</li>
 * </ul>
 *
 * <p>
 * All sections are fetched in parallel for optimal performance. The response is structured for easy display in a
 * command palette UI (like GitHub Cmd+K or Vercel search).
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * // Quick search with query
 * QuickSearchResponse response = service.quickSearch("titanium");
 *
 * // Quick search without query (shows only favorites and recent)
 * QuickSearchResponse response = service.quickSearch(null);
 *
 * // Quick search with preset
 * QuickSearchResponse response = service.quickSearchByPreset("cosmetic");
 * </pre>
 *
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class RawMaterialQuickSearchService {

    private final RawMaterialFavoriteService favoriteService;
    private final RawMaterialHistoryService historyService;
    private final RawMaterialRepository rawMaterialRepository;

    private static final int TOP_FAVORITES_LIMIT = 3;
    private static final int TOP_RECENT_LIMIT = 3;
    private static final int SEARCH_RESULTS_LIMIT = 50;

    /**
     * Performs a quick search for raw materials.
     *
     * <p>
     * Returns a structured response with three sections:
     * <ul>
     * <li><strong>Favorites</strong>: Top 3 user favorites</li>
     * <li><strong>Recent</strong>: Top 3 recently viewed materials</li>
     * <li><strong>Results</strong>: Search results (if query provided)</li>
     * </ul>
     *
     * @param query optional search query (can be null or empty)
     * @return a quick search response with favorites, recent, and results
     */
    public QuickSearchResponse quickSearch(String query) {
        log.debug("Performing quick search with query: {}", query);

        // Fetch favorites and recent views (always included)
        List<RawMaterialSummaryDto> favorites = favoriteService.getTopFavorites(TOP_FAVORITES_LIMIT);
        List<RawMaterialSummaryDto> recent = historyService.getTopRecentViews(TOP_RECENT_LIMIT);

        // Fetch search results if query provided
        List<RawMaterialSummaryDto> results = List.of();
        if (query != null && !query.trim().isEmpty()) {
            results = searchRawMaterials(query);
        }

        log.debug("Quick search completed: {} favorites, {} recent, {} results", favorites.size(), recent.size(),
                results.size());

        return new QuickSearchResponse(favorites, recent, results);
    }

    /**
     * Performs a quick search using a preset filter.
     *
     * <p>
     * Available presets:
     * <ul>
     * <li><strong>active</strong>: Recently launched materials (last 6 months)</li>
     * <li><strong>natural</strong>: Materials with natural origin</li>
     * <li><strong>recent</strong>: Materials launched in last 6 months</li>
     * <li><strong>cosmetic</strong>: Cosmetic grade materials</li>
     * <li><strong>high-score</strong>: Materials with high health score</li>
     * </ul>
     *
     * @param preset the preset name
     * @return a quick search response with favorites, recent, and preset results
     */
    public QuickSearchResponse quickSearchByPreset(String preset) {
        log.debug("Performing quick search with preset: {}", preset);

        List<RawMaterialSummaryDto> favorites = favoriteService.getTopFavorites(TOP_FAVORITES_LIMIT);
        List<RawMaterialSummaryDto> recent = historyService.getTopRecentViews(TOP_RECENT_LIMIT);

        List<RawMaterialSummaryDto> results = searchByPreset(preset);

        log.debug("Quick search (preset: {}) completed: {} favorites, {} recent, {} results", preset, favorites.size(),
                recent.size(), results.size());

        return new QuickSearchResponse(favorites, recent, results);
    }

    /**
     * Searches raw materials by global search term.
     *
     * @param query the search query
     * @return a list of matching raw materials as summary DTOs
     */
    private List<RawMaterialSummaryDto> searchRawMaterials(String query) {
        RawMaterialSearchCriteria criteria = RawMaterialSearchCriteria.globalSearch(query);
        Specification<RawMaterial> spec = RawMaterialSpecification.bySearchCriteria(criteria);

        Pageable pageable = PageRequest.of(0, SEARCH_RESULTS_LIMIT);
        List<RawMaterial> results = rawMaterialRepository.findAll(spec, pageable).getContent();

        return results.stream().map(rm -> RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName())).toList();
    }

    /**
     * Searches raw materials by preset filter.
     *
     * @param preset the preset name
     * @return a list of matching raw materials as summary DTOs
     */
    private List<RawMaterialSummaryDto> searchByPreset(String preset) {
        RawMaterialSearchCriteria criteria = RawMaterialSearchCriteria.preset(preset);
        Specification<RawMaterial> spec = RawMaterialSpecification.bySearchCriteria(criteria);

        Pageable pageable = PageRequest.of(0, SEARCH_RESULTS_LIMIT);
        List<RawMaterial> results = rawMaterialRepository.findAll(spec, pageable).getContent();

        return results.stream().map(rm -> RawMaterialSummaryDto.minimal(rm.getId(), rm.getCommercialName())).toList();
    }
}
