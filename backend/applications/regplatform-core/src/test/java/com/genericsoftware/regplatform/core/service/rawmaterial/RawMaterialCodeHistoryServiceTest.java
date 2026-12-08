package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialCodeHistory;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialCodeHistoryResponse;
import com.genericsoftware.regplatform.core.repository.RawMaterialCodeHistoryRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.ZonedDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for RawMaterialCodeHistoryService.
 *
 * @since 5.1
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialCodeHistoryService Unit Tests")
class RawMaterialCodeHistoryServiceTest {

    @Mock
    private RawMaterialCodeHistoryRepository codeHistoryRepository;

    @Mock
    private SiteReferenceDataRepository siteRepository;

    @InjectMocks
    private RawMaterialCodeHistoryService service;

    private UUID testRawmaterialId;
    private UUID testSiteId;
    private UUID testHistoryId;
    private RawMaterialCodeHistory testHistory;
    private Site testSite;

    @BeforeEach
    void setUp() {
        testRawmaterialId = UUID.randomUUID();
        testSiteId = UUID.randomUUID();
        testHistoryId = UUID.randomUUID();

        testSite = Site.builder().id(testSiteId).code("SITE001").name("Main Site").build();

        testHistory = RawMaterialCodeHistory.builder().id(testHistoryId).rawmaterialId(testRawmaterialId)
                .siteId(testSiteId).previousCode("OLD-CODE-001").build();
        testHistory.setCreatedDate(ZonedDateTime.now(ZoneOffset.UTC));
        testHistory.setCreatedBy("admin");
    }

    @Test
    @DisplayName("getCodeHistory returns paginated code history with site names")
    void getCodeHistory_returnsPaginatedHistory_when_historyExists() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialCodeHistory> historyPage = new PageImpl<>(List.of(testHistory), pageable, 1);

        when(codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable))
                .thenReturn(historyPage);
        when(siteRepository.findAllById(anyList())).thenReturn(List.of(testSite));

        // When
        Page<RawMaterialCodeHistoryResponse> result = service.getCodeHistory(testRawmaterialId, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);

        RawMaterialCodeHistoryResponse response = result.getContent().getFirst();
        assertThat(response.id()).isEqualTo(testHistoryId);
        assertThat(response.rawmaterialId()).isEqualTo(testRawmaterialId);
        assertThat(response.siteId()).isEqualTo(testSiteId);
        assertThat(response.siteName()).isEqualTo("Main Site");
        assertThat(response.previousCode()).isEqualTo("OLD-CODE-001");
        assertThat(response.createdBy()).isEqualTo("admin");

        verify(codeHistoryRepository).findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable);
        verify(siteRepository).findAllById(anyList());
    }

    @Test
    @DisplayName("getCodeHistory returns empty page when no history exists")
    void getCodeHistory_returnsEmptyPage_when_noHistoryExists() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialCodeHistory> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable))
                .thenReturn(emptyPage);
        when(siteRepository.findAllById(anyList())).thenReturn(List.of());

        // When
        Page<RawMaterialCodeHistoryResponse> result = service.getCodeHistory(testRawmaterialId, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();

        verify(codeHistoryRepository).findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable);
    }

    @Test
    @DisplayName("getCodeHistory handles multiple history records with different sites")
    void getCodeHistory_returnsMultipleRecords_when_multipleHistoryExists() {
        // Given
        UUID siteId2 = UUID.randomUUID();
        Site site2 = Site.builder().id(siteId2).code("SITE002").name("Secondary Site").build();

        RawMaterialCodeHistory history2 = RawMaterialCodeHistory.builder().id(UUID.randomUUID())
                .rawmaterialId(testRawmaterialId).siteId(siteId2).previousCode("OLD-CODE-002").build();
        history2.setCreatedDate(ZonedDateTime.now(ZoneOffset.UTC).minusHours(1));
        history2.setCreatedBy("user");

        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialCodeHistory> historyPage = new PageImpl<>(List.of(testHistory, history2), pageable, 2);

        when(codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable))
                .thenReturn(historyPage);
        when(siteRepository.findAllById(anyList())).thenReturn(List.of(testSite, site2));

        // When
        Page<RawMaterialCodeHistoryResponse> result = service.getCodeHistory(testRawmaterialId, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);

        RawMaterialCodeHistoryResponse response1 = result.getContent().get(0);
        assertThat(response1.siteId()).isEqualTo(testSiteId);
        assertThat(response1.siteName()).isEqualTo("Main Site");

        RawMaterialCodeHistoryResponse response2 = result.getContent().get(1);
        assertThat(response2.siteId()).isEqualTo(siteId2);
        assertThat(response2.siteName()).isEqualTo("Secondary Site");

        verify(codeHistoryRepository).findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable);
        verify(siteRepository).findAllById(anyList());
    }

    @Test
    @DisplayName("getCodeHistory handles unknown sites gracefully")
    void getCodeHistory_handlesUnknownSite_when_siteNotFound() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<RawMaterialCodeHistory> historyPage = new PageImpl<>(List.of(testHistory), pageable, 1);

        when(codeHistoryRepository.findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable))
                .thenReturn(historyPage);
        when(siteRepository.findAllById(anyList())).thenReturn(List.of()); // Site not found

        // When
        Page<RawMaterialCodeHistoryResponse> result = service.getCodeHistory(testRawmaterialId, pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        RawMaterialCodeHistoryResponse response = result.getContent().getFirst();
        assertThat(response.siteName()).isEqualTo("Unknown");

        verify(codeHistoryRepository).findByRawmaterialIdOrderByCreatedDateDesc(testRawmaterialId, pageable);
    }
}
