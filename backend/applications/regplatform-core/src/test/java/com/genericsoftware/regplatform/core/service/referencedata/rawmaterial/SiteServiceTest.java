package com.genericsoftware.regplatform.core.service.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateSiteRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.SiteResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateSiteRequest;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceInUseException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.EquipmentRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for SiteService.
 *
 * <p>
 * Tests CRUD operations with proper exception handling for duplicate and not found scenarios.
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SiteService Unit Tests")
class SiteServiceTest {

    @Mock
    private SiteReferenceDataRepository repository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @InjectMocks
    private SiteService service;

    private UUID testId;
    private String testCode;
    private String testName;
    private Site testEntity;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testCode = "SITE001";
        testName = "Main Warehouse";
        testEntity = Site.builder().id(testId).code(testCode).name(testName).build();
    }

    // ==================== Create Tests ====================

    @Test
    @DisplayName("create returns SiteResponse when site is created successfully")
    void create_returnsResponse_when_successfullyCreated() {
        // Given
        CreateSiteRequest request = new CreateSiteRequest(testCode, testName);
        when(repository.existsByCode(testCode)).thenReturn(false);
        when(repository.save(any(Site.class))).thenReturn(testEntity);

        // When
        SiteResponse result = service.create(request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).existsByCode(testCode);
        verify(repository).save(any(Site.class));
    }

    @Test
    @DisplayName("create throws DuplicateResourceException when site code already exists")
    void create_throwsDuplicateException_when_siteCodeExists() {
        // Given
        CreateSiteRequest request = new CreateSiteRequest(testCode, testName);
        when(repository.existsByCode(testCode)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).existsByCode(testCode);
        verify(repository, never()).save(any());
    }

    // ==================== Get By ID Tests ====================

    @Test
    @DisplayName("getById returns SiteResponse when site exists")
    void getById_returnsResponse_when_siteExists() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));

        // When
        SiteResponse result = service.getById(testId);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.id()).isEqualTo(testId);
        assertThat(result.code()).isEqualTo(testCode);
        assertThat(result.name()).isEqualTo(testName);
        verify(repository).findById(testId);
    }

    @Test
    @DisplayName("getById throws ResourceNotFoundException when site not found")
    void getById_throwsNotFoundException_when_siteNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.getById(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
    }

    // ==================== Get All Tests ====================

    @Test
    @DisplayName("getAll returns Page of SiteResponse when sites exist")
    void getAll_returnsPage_when_sitesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Site> page = new PageImpl<>(List.of(testEntity), pageable, 1);
        when(repository.findAll(pageable)).thenReturn(page);

        // When
        Page<SiteResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(1);
        verify(repository).findAll(pageable);
    }

    @Test
    @DisplayName("getAll returns empty Page when no sites exist")
    void getAll_returnsEmptyPage_when_noSitesExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 20);
        Page<Site> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(repository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<SiteResponse> result = service.getAll(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isZero();
        assertThat(result.getContent()).isEmpty();
        verify(repository).findAll(pageable);
    }

    // ==================== Update Tests ====================

    @Test
    @DisplayName("update returns SiteResponse when site is updated successfully")
    void update_returnsResponse_when_successfullyUpdated() {
        // Given
        String updatedCode = "SITE002";
        String updatedName = "Secondary Warehouse";
        UpdateSiteRequest request =
                new UpdateSiteRequest(Optional.of(updatedCode), Optional.of(updatedName), Optional.empty());
        Site updatedEntity = Site.builder().id(testId).code(updatedCode).name(updatedName).build();

        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(updatedCode, testId)).thenReturn(false);
        when(repository.save(any(Site.class))).thenReturn(updatedEntity);

        // When
        SiteResponse result = service.update(testId, request);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.code()).isEqualTo(updatedCode);
        assertThat(result.name()).isEqualTo(updatedName);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(updatedCode, testId);
        verify(repository).save(any(Site.class));
    }

    @Test
    @DisplayName("update throws ResourceNotFoundException when site not found")
    void update_throwsNotFoundException_when_siteNotFound() {
        // Given
        UpdateSiteRequest request =
                new UpdateSiteRequest(Optional.of("UPDATED"), Optional.of("Updated"), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository).findById(testId);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("update throws DuplicateResourceException when new code already exists")
    void update_throwsDuplicateException_when_newCodeExists() {
        // Given
        String newCode = "SITE002";
        UpdateSiteRequest request = new UpdateSiteRequest(Optional.of(newCode), Optional.empty(), Optional.empty());
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(repository.existsByCodeAndIdNot(newCode, testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.update(testId, request)).isInstanceOf(DuplicateResourceException.class);
        verify(repository).findById(testId);
        verify(repository).existsByCodeAndIdNot(newCode, testId);
        verify(repository, never()).save(any());
    }

    // ==================== Delete Tests ====================

    @Test
    @DisplayName("delete succeeds when site exists and has no equipment")
    void delete_succeeds_when_siteExistsWithoutEquipment() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(equipmentRepository.existsBySiteId(testId)).thenReturn(false);

        // When
        service.delete(testId);

        // Then
        verify(repository).delete(testEntity);
        verify(repository).flush();
    }

    @Test
    @DisplayName("delete throws ResourceNotFoundException when site not found")
    void delete_throwsNotFoundException_when_siteNotFound() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).delete(any(Site.class));
        verify(equipmentRepository, never()).existsBySiteId(any());
    }

    @Test
    @DisplayName("delete throws ResourceInUseException naming the site when it has equipment")
    void delete_throwsInUse_when_siteHasEquipment() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(equipmentRepository.existsBySiteId(testId)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOfSatisfying(ResourceInUseException.class, ex -> {
            assertThat(ex.getMessageKey()).isEqualTo("exception.site.in.use.by.equipment");
            assertThat(ex.getParameters()).containsExactly(testName);
        });
        verify(repository, never()).delete(any(Site.class));
    }

    @Test
    @DisplayName("delete turns the equipment foreign key firing in a race into the in-use refusal")
    void delete_throwsInUse_when_equipmentForeignKeyFiresDuringDelete() {
        // Given
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(equipmentRepository.existsBySiteId(testId)).thenReturn(false);
        doThrow(violation("fk_equipment_site")).when(repository).flush();

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isInstanceOfSatisfying(ResourceInUseException.class,
                ex -> assertThat(ex.getMessageKey()).isEqualTo("exception.site.in.use.by.equipment"));
    }

    @Test
    @DisplayName("delete lets another table's foreign key violation propagate unchanged")
    void delete_propagatesViolation_when_otherForeignKeyFires() {
        // Given
        DataIntegrityViolationException other = violation("fk_rawmaterial_batch_site");
        when(repository.findById(testId)).thenReturn(Optional.of(testEntity));
        when(equipmentRepository.existsBySiteId(testId)).thenReturn(false);
        doThrow(other).when(repository).flush();

        // When & Then
        assertThatThrownBy(() -> service.delete(testId)).isSameAs(other);
    }

    private static DataIntegrityViolationException violation(String constraintName) {
        return new DataIntegrityViolationException("integrity violation", new ConstraintViolationException(
                "integrity violation", new SQLException("boom", "23503"), constraintName));
    }
}
