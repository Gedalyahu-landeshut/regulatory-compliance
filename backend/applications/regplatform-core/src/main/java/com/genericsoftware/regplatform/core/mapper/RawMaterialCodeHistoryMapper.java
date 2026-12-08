package com.genericsoftware.regplatform.core.mapper;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCodeHistoryResponse;

import java.util.List;

/**
 * Mapper for Raw Material Code History entities to DTOs.
 *
 * <p>
 * Static utility for converting {@code RawMaterialCodeHistory} domain entities to
 * {@code RawMaterialCodeHistoryResponse} DTOs. Site name must be provided separately as the history entity does not
 * maintain a direct reference to the Site entity to minimize memory footprint.
 *
 * @since 5.1
 */
public final class RawMaterialCodeHistoryMapper {

    private RawMaterialCodeHistoryMapper() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Convert a code history entity to response DTO.
     *
     * @param history the code history entity
     * @param siteName the site name for display
     * @return response DTO with site name populated
     */
    public static RawMaterialCodeHistoryResponse toResponse(RawMaterialCodeHistory history, String siteName) {
        return new RawMaterialCodeHistoryResponse(history.getId(), history.getRawmaterialId(), history.getSiteId(),
                siteName, history.getPreviousCode(), history.getPreviousCodeDate(), history.getCreatedDate(),
                history.getCreatedBy());
    }

    /**
     * Convert a list of code history entities to response DTOs.
     *
     * <p>
     * Note: This method requires pre-populated site name map. For single lookups, use
     * {@link #toResponse(RawMaterialCodeHistory, String)} directly.
     *
     * @param histories the code history entities
     * @param siteNameMap mapping of site ID to site name
     * @return list of response DTOs
     */
    public static List<RawMaterialCodeHistoryResponse> toResponseList(List<RawMaterialCodeHistory> histories,
            java.util.Map<java.util.UUID, String> siteNameMap) {
        return histories.stream()
                .map(history -> toResponse(history, siteNameMap.getOrDefault(history.getSiteId(), "Unknown"))).toList();
    }
}
