package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.List;

/**
 * Response DTO for quick search feature (command palette).
 *
 * <p>
 * Organizes search results into three sections:
 * <ul>
 * <li><strong>Favorites</strong>: User's favorite raw materials (top 3)</li>
 * <li><strong>Recent</strong>: Recently viewed raw materials (top 3)</li>
 * <li><strong>Results</strong>: Search results matching the query (up to 50)</li>
 * </ul>
 *
 * <p>
 * This structure enables a command palette UI (like GitHub Cmd+K or Vercel search) where favorites and recent items are
 * shown prominently above search results.
 *
 * <p>
 * Usage example:
 * 
 * <pre>
 * QuickSearchResponse response = new QuickSearchResponse(
 *     List.of(favorite1, favorite2, favorite3),
 *     List.of(recent1, recent2, recent3),
 *     List.of(result1, result2, result3, ...)
 * );
 * </pre>
 *
 * @param favorites user's favorite raw materials (max 3)
 * @param recent recently viewed raw materials (max 3)
 * @param results search results matching the query (max 50)
 * @since 1.0
 */
public record QuickSearchResponse(List<RawMaterialSummaryDto> favorites, List<RawMaterialSummaryDto> recent,
        List<RawMaterialSummaryDto> results) {

    /**
     * Creates an empty quick search response (no favorites, no recent, no results).
     *
     * @return an empty quick search response
     */
    public static QuickSearchResponse empty() {
        return new QuickSearchResponse(List.of(), List.of(), List.of());
    }

    /**
     * Creates a quick search response with only search results (no favorites or recent).
     *
     * @param results the search results
     * @return a quick search response with only results
     */
    public static QuickSearchResponse resultsOnly(List<RawMaterialSummaryDto> results) {
        return new QuickSearchResponse(List.of(), List.of(), results);
    }
}
