package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCodeHistoryResponse;
import com.genericsoftware.regplatform.core.mapper.RawMaterialCodeHistoryMapper;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing raw material code history.
 *
 * <p>
 * Provides operations for retrieving and managing the historical record of code changes for raw materials across
 * different sites.
 *
 * @since 5.1
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class RawMaterialCodeHistoryService {

    private final RawMaterialCodeHistoryRepository codeHistoryRepository;
    private final SiteReferenceDataRepository siteRepository;

    /**
     * Retrieves the code change history for a raw material with pagination.
     *
     * <p>
     * Returns a paginated list of all code changes for the specified raw material, ordered by creation date descending
     * (most recent first). Site names are resolved from the site repository to provide human-readable context.
     *
     * @param rawmaterialId the raw material ID
     * @param pageable pagination information
     * @return page of code history records with site names
     */
    public Page<RawMaterialCodeHistoryResponse> getCodeHistory(UUID rawmaterialId, Pageable pageable) {
        log.debug("Fetching code history for rawmaterial ID: {}", rawmaterialId);

        Page<RawMaterialCodeHistory> historyPage =
                codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(rawmaterialId, pageable);

        // Collect all unique site IDs to fetch site names in one query
        var siteIds = historyPage.getContent().stream().map(RawMaterialCodeHistory::getSiteId).distinct()
                .collect(Collectors.toList());

        // Fetch all sites at once and create a map for efficient lookup
        Map<UUID, String> siteNameMap = siteRepository.findAllById(siteIds).stream()
                .collect(Collectors.toMap(site -> site.getId(), site -> site.getName()));

        // Map entities to responses with site names
        return historyPage.map(history -> RawMaterialCodeHistoryMapper.toResponse(history,
                siteNameMap.getOrDefault(history.getSiteId(), "Unknown")));
    }
}
