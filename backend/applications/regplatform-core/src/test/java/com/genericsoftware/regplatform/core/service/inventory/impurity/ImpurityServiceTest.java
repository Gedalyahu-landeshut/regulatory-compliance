package com.genericsoftware.regplatform.core.service.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.UpdateImpurityRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.ImpurityCasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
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
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpurityService Unit Tests")
class ImpurityServiceTest {

    @Mock
    private ImpurityRepository impurityRepository;

    @Mock
    private com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository impurityRestrictionRepository;

    @Mock
    private ImpurityCasNumberRepository impurityCasNumberRepository;

    @Mock
    private CasNumberRepository casNumberRepository;

    @InjectMocks
    private ImpurityService impurityService;

    private Impurity createImpurityWithCasNumbers(UUID id, String name, String... casNumbers) {
        Impurity impurity = Impurity.builder().id(id).name(name).casNumbers(new ArrayList<>()).build();
        for (String cas : casNumbers) {
            CasNumber casNumberEntity = CasNumber.builder().value(cas).build();
            ImpurityCasNumber casNumber = ImpurityCasNumber.builder().id(UUID.randomUUID()).impurity(impurity)
                    .casNumber(casNumberEntity).build();
            impurity.getCasNumbers().add(casNumber);
        }
        return impurity;
    }

    @Test
    @DisplayName("Should create impurity successfully with multiple CAS numbers")
    void create_returnsImpurityResponse_when_validRequest() {
        // Given
        CreateImpurityRequest request =
                new CreateImpurityRequest("Lead", List.of("7439-92-1", "7439-97-6"), "Heavy metal");
        Impurity impurity = createImpurityWithCasNumbers(UUID.randomUUID(), "Lead", "7439-92-1", "7439-97-6");

        // Mock CasNumber lookup/creation
        when(casNumberRepository.findByValue("7439-92-1"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-92-1").build()));
        when(casNumberRepository.findByValue("7439-97-6"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-97-6").build()));
        when(impurityRepository.save(any(Impurity.class))).thenReturn(impurity);

        // When
        ImpurityResponse response = impurityService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Lead");
        assertThat(response.casNumbers()).containsExactlyInAnyOrder("7439-92-1", "7439-97-6");
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should create impurity successfully with single CAS number")
    void create_returnsImpurityResponse_when_singleCasNumber() {
        // Given
        CreateImpurityRequest request = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal");
        Impurity impurity = createImpurityWithCasNumbers(UUID.randomUUID(), "Lead", "7439-92-1");

        // Mock CasNumber lookup/creation
        when(casNumberRepository.findByValue("7439-92-1"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-92-1").build()));
        when(impurityRepository.save(any(Impurity.class))).thenReturn(impurity);

        // When
        ImpurityResponse response = impurityService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Lead");
        assertThat(response.casNumbers()).containsExactly("7439-92-1");
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should create impurity successfully with no CAS numbers")
    void create_returnsImpurityResponse_when_noCasNumbers() {
        // Given
        CreateImpurityRequest request = new CreateImpurityRequest("Lead", null, "Heavy metal");
        Impurity impurity = Impurity.builder().id(UUID.randomUUID()).name("Lead").casNumbers(new ArrayList<>()).build();

        when(impurityRepository.save(any(Impurity.class))).thenReturn(impurity);

        // When
        ImpurityResponse response = impurityService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Lead");
        assertThat(response.casNumbers()).isEmpty();
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when creating impurity with duplicate CAS numbers")
    void create_throwsBusinessRuleException_when_duplicateCasNumbers() {
        // Given
        CreateImpurityRequest request =
                new CreateImpurityRequest("Lead", List.of("7439-92-1", "7439-92-1"), "Duplicate CAS");

        // When & Then
        assertThatThrownBy(() -> impurityService.create(request)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.impurity.duplicate.cas.numbers");

        verify(impurityRepository, never()).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should find impurity by ID successfully")
    void findById_returnsImpurityResponse_when_impurityExists() {
        // Given
        UUID impurityId = UUID.randomUUID();
        Impurity impurity = createImpurityWithCasNumbers(impurityId, "Mercury", "7439-97-6");

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(impurity));

        // When
        ImpurityResponse response = impurityService.findById(impurityId);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.id()).isEqualTo(impurityId);
        assertThat(response.name()).isEqualTo("Mercury");
        assertThat(response.casNumbers()).containsExactly("7439-97-6");
        verify(impurityRepository).findById(impurityId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when impurity not found by ID")
    void findById_throwsResourceNotFoundException_when_impurityNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        when(impurityRepository.findById(impurityId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> impurityService.findById(impurityId)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.not.found.by.id");

        verify(impurityRepository).findById(impurityId);
    }

    @Test
    @DisplayName("Should find all impurities with pagination")
    void findAll_returnsPageOfImpurities_when_called() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        UUID impurityId1 = UUID.randomUUID();
        UUID impurityId2 = UUID.randomUUID();
        List<Impurity> impurities = List.of(createImpurityWithCasNumbers(impurityId1, "Lead", "7439-92-1"),
                createImpurityWithCasNumbers(impurityId2, "Mercury", "7439-97-6"));
        Page<Impurity> page = new PageImpl<>(impurities, pageable, impurities.size());

        when(impurityRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(List.of(impurityId1, impurityId2)))
                .thenReturn(List.of());

        // When
        Page<ImpurityResponse> response = impurityService.findAll(pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(2);
        assertThat(response.getContent().get(0).name()).isEqualTo("Lead");
        assertThat(response.getContent().get(0).restrictionLists()).isEmpty();
        verify(impurityRepository).findAll(any(Specification.class), eq(pageable));
        verify(impurityRestrictionRepository).findByImpurityIdInWithRestrictionList(List.of(impurityId1, impurityId2));
    }

    @Test
    @DisplayName("Should search impurities by text")
    void search_returnsMatchingImpurities_when_textProvided() {
        // Given
        String text = "lead";
        Pageable pageable = PageRequest.of(0, 20);
        UUID impurityId = UUID.randomUUID();
        List<Impurity> impurities = List.of(createImpurityWithCasNumbers(impurityId, "Lead", "7439-92-1"));
        Page<Impurity> page = new PageImpl<>(impurities, pageable, impurities.size());

        when(impurityRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(page);
        when(impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(List.of(impurityId)))
                .thenReturn(List.of());

        // When
        ImpuritySearchCriteria criteria = new ImpuritySearchCriteria(Optional.of(text), Optional.empty());
        Page<ImpurityResponse> response = impurityService.search(criteria, pageable);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).name()).isEqualTo("Lead");
        assertThat(response.getContent().get(0).restrictionLists()).isEmpty();
        verify(impurityRepository).findAll(any(Specification.class), eq(pageable));
        verify(impurityRestrictionRepository).findByImpurityIdInWithRestrictionList(List.of(impurityId));
    }

    @Test
    @DisplayName("Should update impurity successfully with all fields")
    void update_returnsUpdatedImpurityResponse_when_validRequest() {
        // Given
        UUID impurityId = UUID.randomUUID();
        Impurity existingImpurity = createImpurityWithCasNumbers(impurityId, "Lead", "7439-92-1");

        UpdateImpurityRequest request = new UpdateImpurityRequest(Optional.of("Lead (Updated)"),
                Optional.of(List.of("7439-92-1", "7439-97-6")), Optional.of("Updated comment"));

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(existingImpurity));
        when(impurityRepository.save(any(Impurity.class))).thenReturn(existingImpurity);
        // Mock CasNumber lookup/creation for new CAS numbers
        when(casNumberRepository.findByValue("7439-97-6"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-97-6").build()));

        // When
        ImpurityResponse response = impurityService.update(impurityId, request);

        // Then
        assertThat(response).isNotNull();
        verify(impurityRepository).findById(impurityId);
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should update impurity and clear CAS numbers when empty list provided")
    void update_clearsCasNumbers_when_emptyListProvided() {
        // Given
        UUID impurityId = UUID.randomUUID();
        Impurity existingImpurity = createImpurityWithCasNumbers(impurityId, "Lead", "7439-92-1");

        UpdateImpurityRequest request =
                new UpdateImpurityRequest(Optional.of("Lead (Updated)"), Optional.of(List.of()), Optional.empty());

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(existingImpurity));
        when(impurityRepository.save(any(Impurity.class))).thenAnswer(invocation -> {
            Impurity saved = invocation.getArgument(0);
            assertThat(saved.getName()).isEqualTo("Lead (Updated)");
            assertThat(saved.getCasNumbers()).isEmpty();
            return saved;
        });

        // When
        ImpurityResponse response = impurityService.update(impurityId, request);

        // Then
        assertThat(response).isNotNull();
        verify(impurityRepository).findById(impurityId);
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when updating with duplicate CAS numbers")
    void update_throwsBusinessRuleException_when_duplicateCasNumbers() {
        // Given
        UUID impurityId = UUID.randomUUID();

        UpdateImpurityRequest request = new UpdateImpurityRequest(Optional.empty(),
                Optional.of(List.of("7439-92-1", "7439-92-1")), Optional.empty());

        // When & Then - Validation happens before repository access (fail fast)
        assertThatThrownBy(() -> impurityService.update(impurityId, request)).isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("exception.impurity.duplicate.cas.numbers");

        verify(impurityRepository, never()).findById(any());
        verify(impurityRepository, never()).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should delete impurity successfully")
    void delete_deletesImpurity_when_impurityExists() {
        // Given
        UUID impurityId = UUID.randomUUID();
        when(impurityRepository.existsById(impurityId)).thenReturn(true);

        // When
        impurityService.delete(impurityId);

        // Then
        verify(impurityRepository).existsById(impurityId);
        verify(impurityRestrictionRepository).deleteAllByImpurityId(impurityId);
        verify(impurityCasNumberRepository).deleteAllByImpurityId(impurityId);
        verify(impurityRepository).deleteById(impurityId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent impurity")
    void delete_throwsResourceNotFoundException_when_impurityNotFound() {
        // Given
        UUID impurityId = UUID.randomUUID();
        when(impurityRepository.existsById(impurityId)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> impurityService.delete(impurityId)).isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("exception.impurity.not.found.by.id");

        verify(impurityRepository).existsById(impurityId);
        verify(impurityRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should update impurity successfully when reducing CAS numbers (orphan removal)")
    void update_returnsUpdatedImpurity_when_reducingCasNumbers() {
        // Given - Impurity with 3 CAS numbers, updating to 2 different CAS numbers
        UUID impurityId = UUID.randomUUID();
        Impurity existingImpurity =
                createImpurityWithCasNumbers(impurityId, "Mercury Compound", "7439-97-6", "10045-94-0", "1344-48-5");

        UpdateImpurityRequest request = new UpdateImpurityRequest(Optional.of("Mercury Compound (Updated)"),
                Optional.of(List.of("7439-97-6", "10045-94-0")), Optional.of("Reduced to 2 CAS numbers"));

        when(impurityRepository.findById(impurityId)).thenReturn(Optional.of(existingImpurity));
        when(impurityRepository.save(any(Impurity.class))).thenAnswer(invocation -> {
            Impurity saved = invocation.getArgument(0);
            assertThat(saved.getName()).isEqualTo("Mercury Compound (Updated)");
            assertThat(saved.getCasNumbers()).hasSize(2); // Should have 2 CAS numbers
            return saved;
        });

        // When
        ImpurityResponse response = impurityService.update(impurityId, request);

        // Then
        assertThat(response).isNotNull();
        verify(impurityRepository).findById(impurityId);
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should create impurity successfully with five CAS numbers (stress test)")
    void create_returnsImpurityResponse_when_fiveCasNumbers() {
        // Given
        CreateImpurityRequest request = new CreateImpurityRequest("Complex Compound",
                List.of("7439-92-1", "7439-97-6", "301-04-2", "10045-94-0", "1344-48-5"),
                "Compound with 5 CAS numbers");
        Impurity impurity = createImpurityWithCasNumbers(UUID.randomUUID(), "Complex Compound", "7439-92-1",
                "7439-97-6", "301-04-2", "10045-94-0", "1344-48-5");

        // Mock CasNumber lookup/creation for all 5 CAS numbers
        when(casNumberRepository.findByValue("7439-92-1"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-92-1").build()));
        when(casNumberRepository.findByValue("7439-97-6"))
                .thenReturn(Optional.of(CasNumber.builder().value("7439-97-6").build()));
        when(casNumberRepository.findByValue("301-04-2"))
                .thenReturn(Optional.of(CasNumber.builder().value("301-04-2").build()));
        when(casNumberRepository.findByValue("10045-94-0"))
                .thenReturn(Optional.of(CasNumber.builder().value("10045-94-0").build()));
        when(casNumberRepository.findByValue("1344-48-5"))
                .thenReturn(Optional.of(CasNumber.builder().value("1344-48-5").build()));
        when(impurityRepository.save(any(Impurity.class))).thenReturn(impurity);

        // When
        ImpurityResponse response = impurityService.create(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.name()).isEqualTo("Complex Compound");
        assertThat(response.casNumbers()).hasSize(5);
        assertThat(response.casNumbers()).containsExactlyInAnyOrder("7439-92-1", "7439-97-6", "301-04-2", "10045-94-0",
                "1344-48-5");
        verify(impurityRepository).save(any(Impurity.class));
    }

    @Test
    @DisplayName("Should reuse existing CAS number when creating second impurity with same CAS")
    void create_reusesExistingCasNumber_when_casNumberAlreadyExists() {
        // Given - First impurity uses CAS "7439-92-1"
        CreateImpurityRequest firstRequest = new CreateImpurityRequest("Lead", List.of("7439-92-1"), "Heavy metal");
        Impurity firstImpurity = createImpurityWithCasNumbers(UUID.randomUUID(), "Lead", "7439-92-1");

        // Given - Second impurity tries to use the same CAS "7439-92-1"
        CreateImpurityRequest secondRequest =
                new CreateImpurityRequest("Lead Oxide", List.of("7439-92-1"), "Lead compound");
        Impurity secondImpurity = createImpurityWithCasNumbers(UUID.randomUUID(), "Lead Oxide", "7439-92-1");

        // Mock - CAS number exists in database, should be reused (NOT created again)
        CasNumber existingCasNumber = CasNumber.builder().value("7439-92-1").build();
        when(casNumberRepository.findByValue("7439-92-1")).thenReturn(Optional.of(existingCasNumber));
        when(impurityRepository.save(any(Impurity.class))).thenReturn(firstImpurity).thenReturn(secondImpurity);

        // When - Create both impurities
        ImpurityResponse firstResponse = impurityService.create(firstRequest);
        ImpurityResponse secondResponse = impurityService.create(secondRequest);

        // Then - Both impurities created successfully
        assertThat(firstResponse).isNotNull();
        assertThat(firstResponse.casNumbers()).containsExactly("7439-92-1");
        assertThat(secondResponse).isNotNull();
        assertThat(secondResponse.casNumbers()).containsExactly("7439-92-1");

        // Verify - CAS number lookup was called twice (once per impurity)
        verify(casNumberRepository, times(2)).findByValue("7439-92-1");
        // Verify - CAS number save was NEVER called (reused existing)
        verify(casNumberRepository, never()).save(any(CasNumber.class));
        // Verify - Both impurities were saved
        verify(impurityRepository, times(2)).save(any(Impurity.class));
    }
}
