package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.dto.company.CompanySiteResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanySiteRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanySiteRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanySiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CompanySiteService.
 *
 * <p>
 * Tests CRUD operations with company existence and country validation.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CompanySiteService Unit Tests")
class CompanySiteServiceTest {

    @Mock
    private CompanySiteRepository siteRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private CountryRepository countryRepository;

    @InjectMocks
    private CompanySiteService service;

    private UUID companyId;
    private UUID siteId;
    private CompanySite testSite;
    private Country testCountry;

    @BeforeEach
    void setUp() {
        companyId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        testSite = CompanySite.builder().id(siteId).companyId(companyId).siteName("Main Site").countryCode("FR")
                .city("Paris").build();
        testCountry = Country.builder().code("FR").name("France").region("Europe").build();
    }

    // ==================== Find By Company ID Tests ====================

    @Test
    @DisplayName("findByCompanyId returns list of sites with resolved country names")
    void findByCompanyId_returnsList_when_companyExists() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(siteRepository.findByCompanyId(companyId)).thenReturn(List.of(testSite));
        when(countryRepository.findAllById(any())).thenReturn(List.of(testCountry));

        // When
        List<CompanySiteResponse> result = service.findByCompanyId(companyId);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).countryCode()).isEqualTo("FR");
        assertThat(result.get(0).countryName()).isEqualTo("France");
    }

    @Test
    @DisplayName("findByCompanyId throws ResourceNotFoundException when company not found")
    void findByCompanyId_throwsNotFoundException_when_companyNotFound() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.findByCompanyId(companyId)).isInstanceOf(ResourceNotFoundException.class);
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns CompanySiteResponse when site is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateCompanySiteRequest request =
                new CreateCompanySiteRequest("Main Site", "FR", "Paris", null, null, null, null, null, null);
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(countryRepository.findByCode("FR")).thenReturn(Optional.of(testCountry));
        when(siteRepository.save(any(CompanySite.class))).thenReturn(testSite);

        // When
        CompanySiteResponse result = service.create(companyId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.companyId()).isEqualTo(companyId);
        assertThat(result.countryCode()).isEqualTo("FR");
        assertThat(result.countryName()).isEqualTo("France");
        verify(siteRepository).save(any(CompanySite.class));
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when company not found")
    void create_throwsNotFoundException_when_companyNotFound() {
        // Given
        CreateCompanySiteRequest request =
                new CreateCompanySiteRequest("Site", "FR", "Paris", null, null, null, null, null, null);
        when(companyRepository.existsById(companyId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.create(companyId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(siteRepository, never()).save(any());
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when country code not found")
    void create_throwsNotFoundException_when_countryNotFound() {
        // Given
        CreateCompanySiteRequest request =
                new CreateCompanySiteRequest("Site", "XX", "City", null, null, null, null, null, null);
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(countryRepository.findByCode("XX")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(companyId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(siteRepository, never()).save(any());
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns CompanySiteResponse when site is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        Country germanyCountry = Country.builder().code("DE").name("Germany").region("Europe").build();
        UpdateCompanySiteRequest request = new UpdateCompanySiteRequest(Optional.empty(), Optional.of("DE"),
                Optional.of("Berlin"), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
        CompanySite updatedSite =
                CompanySite.builder().id(siteId).companyId(companyId).countryCode("DE").city("Berlin").build();

        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));
        when(countryRepository.findByCode("DE")).thenReturn(Optional.of(germanyCountry));
        when(siteRepository.save(any(CompanySite.class))).thenReturn(updatedSite);

        // When
        CompanySiteResponse result = service.update(companyId, siteId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.countryCode()).isEqualTo("DE");
        assertThat(result.countryName()).isEqualTo("Germany");
        verify(siteRepository).save(any(CompanySite.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when site not found for company")
    void update_throwsNotFoundException_when_siteNotFound() {
        // Given
        UpdateCompanySiteRequest request =
                new UpdateCompanySiteRequest(Optional.empty(), Optional.of("DE"), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(companyId, siteId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(siteRepository, never()).save(any());
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when new country code not found")
    void update_throwsNotFoundException_when_countryNotFound() {
        // Given
        UpdateCompanySiteRequest request =
                new UpdateCompanySiteRequest(Optional.empty(), Optional.of("XX"), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));
        when(countryRepository.findByCode("XX")).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(companyId, siteId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(siteRepository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when site exists for company")
    void delete_succeeds_when_siteExists() {
        // Given
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));

        // When
        service.delete(companyId, siteId);

        // Then
        verify(siteRepository).delete(testSite);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when site not found for company")
    void delete_throwsNotFoundException_when_siteNotFound() {
        // Given
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.delete(companyId, siteId)).isInstanceOf(ResourceNotFoundException.class);
        verify(siteRepository, never()).delete(any(CompanySite.class));
    }
}
