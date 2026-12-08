package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.CompanyContact;
import com.genericsoftware.regplatform.core.domain.company.CompanySite;
import com.genericsoftware.regplatform.core.dto.company.CompanyContactResponse;
import com.genericsoftware.regplatform.core.dto.company.CreateCompanyContactRequest;
import com.genericsoftware.regplatform.core.dto.company.UpdateCompanyContactRequest;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.company.CompanyContactRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanySiteRepository;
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
 * Unit tests for CompanyContactService.
 *
 * <p>
 * Tests CRUD operations with ownership validation.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyContactService Unit Tests")
class CompanyContactServiceTest {

    @Mock
    private CompanyContactRepository contactRepository;

    @Mock
    private CompanySiteRepository siteRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyContactService service;

    private UUID companyId;
    private UUID siteId;
    private UUID contactId;
    private CompanySite testSite;
    private CompanyContact testContact;

    @BeforeEach
    void setUp() {
        companyId = UUID.randomUUID();
        siteId = UUID.randomUUID();
        contactId = UUID.randomUUID();
        testSite = CompanySite.builder().id(siteId).companyId(companyId).siteName("Main Site").countryCode("FR")
                .city("Paris").build();
        testContact = CompanyContact.builder().id(contactId).siteId(siteId).lastName("Dupont").firstName("Jean")
                .email("jean.dupont@example.com").build();
    }

    // ==================== Find By Company ID Tests ====================

    @Test
    @DisplayName("findByCompanyId returns contacts with resolved site names")
    void findByCompanyId_returnsContacts_when_companyExists() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(siteRepository.findByCompanyId(companyId)).thenReturn(List.of(testSite));
        when(contactRepository.findBySiteIdIn(List.of(siteId))).thenReturn(List.of(testContact));

        // When
        List<CompanyContactResponse> result = service.findByCompanyId(companyId);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).lastName()).isEqualTo("Dupont");
        assertThat(result.get(0).siteName()).isEqualTo("Main Site");
    }

    @Test
    @DisplayName("findByCompanyId throws ResourceNotFoundException when company not found")
    void findByCompanyId_throwsNotFoundException_when_companyNotFound() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> service.findByCompanyId(companyId)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findByCompanyId returns empty list when company has no sites")
    void findByCompanyId_returnsEmptyList_when_noSites() {
        // Given
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(siteRepository.findByCompanyId(companyId)).thenReturn(List.of());

        // When
        List<CompanyContactResponse> result = service.findByCompanyId(companyId);

        // Then
        assertThat(result).isEmpty();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns CompanyContactResponse when contact is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateCompanyContactRequest request =
                new CreateCompanyContactRequest(siteId, null, "Dupont", "Jean", null, null, "jean@example.com");
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));
        when(contactRepository.save(any(CompanyContact.class))).thenReturn(testContact);

        // When
        CompanyContactResponse result = service.create(companyId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.lastName()).isEqualTo("Dupont");
        assertThat(result.siteName()).isEqualTo("Main Site");
        verify(contactRepository).save(any(CompanyContact.class));
    }

    @Test
    @DisplayName("create throws ResourceNotFoundException when site does not belong to company")
    void create_throwsNotFoundException_when_siteNotInCompany() {
        // Given
        CreateCompanyContactRequest request =
                new CreateCompanyContactRequest(siteId, null, "Dupont", null, null, null, null);
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.create(companyId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).save(any());
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns CompanyContactResponse when contact is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        UpdateCompanyContactRequest request = new UpdateCompanyContactRequest(Optional.empty(), Optional.empty(),
                Optional.of("Martin"), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        CompanyContact updatedContact =
                CompanyContact.builder().id(contactId).siteId(siteId).lastName("Martin").firstName("Jean").build();

        when(contactRepository.findById(contactId)).thenReturn(Optional.of(testContact));
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));
        when(contactRepository.save(any(CompanyContact.class))).thenReturn(updatedContact);
        when(siteRepository.findById(siteId)).thenReturn(Optional.of(testSite));

        // When
        CompanyContactResponse result = service.update(companyId, contactId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.lastName()).isEqualTo("Martin");
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when contact not found")
    void update_throwsNotFoundException_when_contactNotFound() {
        // Given
        UpdateCompanyContactRequest request = new UpdateCompanyContactRequest(Optional.empty(), Optional.empty(),
                Optional.of("Martin"), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        when(contactRepository.findById(contactId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(companyId, contactId, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when contact exists and belongs to company")
    void delete_succeeds_when_contactExists() {
        // Given
        when(contactRepository.findById(contactId)).thenReturn(Optional.of(testContact));
        when(siteRepository.findByIdAndCompanyId(siteId, companyId)).thenReturn(Optional.of(testSite));

        // When
        service.delete(companyId, contactId);

        // Then
        verify(contactRepository).delete(testContact);
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when contact not found")
    void delete_throwsNotFoundException_when_contactNotFound() {
        // Given
        when(contactRepository.findById(contactId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.delete(companyId, contactId)).isInstanceOf(ResourceNotFoundException.class);
        verify(contactRepository, never()).delete(any(CompanyContact.class));
    }
}
