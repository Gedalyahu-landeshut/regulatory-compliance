package com.genericsoftware.regplatform.core.service.brand;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.document.DocumentCore;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.dto.brand.BrandResponse;
import com.genericsoftware.regplatform.core.dto.brand.CreateBrandRequest;
import com.genericsoftware.regplatform.core.dto.brand.UpdateBrandRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.brand.BrandContactRepository;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandTypeRepository;
import com.genericsoftware.regplatform.core.service.document.DocumentCoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("BrandService Unit Tests")
class BrandServiceTest {

    @Mock
    private BrandRepository repository;

    @Mock
    private BrandContactRepository contactRepository;

    @Mock
    private BrandTypeRepository brandTypeRepository;

    @Mock
    private BrandStatusRepository brandStatusRepository;

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private DocumentCoreService documentCoreService;

    @InjectMocks
    private BrandService service;

    private UUID brandId;
    private UUID typeId;
    private UUID activeStatusId;
    private UUID archivedStatusId;
    private UUID companyId;
    private BrandType externalClient;
    private BrandStatus activeStatus;
    private BrandStatus archivedStatus;
    private Company acmeCo;
    private Brand brand;

    @BeforeEach
    void setUp() {
        brandId = UUID.randomUUID();
        typeId = UUID.randomUUID();
        activeStatusId = UUID.randomUUID();
        archivedStatusId = UUID.randomUUID();
        companyId = UUID.randomUUID();
        externalClient = BrandType.builder().id(typeId).name("External Client").active(true).build();
        activeStatus = BrandStatus.builder().id(activeStatusId).name("Active").active(true).build();
        archivedStatus = BrandStatus.builder().id(archivedStatusId).name("Archived").active(true).build();
        acmeCo = Company.builder().id(companyId).name("Acme Co").build();
        brand = Brand.builder().id(brandId).name("Acme").brandType(externalClient).brandStatus(activeStatus).build();
    }

    private CreateBrandRequest createRequest(String name, String code, Set<UUID> companyIds) {
        return new CreateBrandRequest(name, code, typeId, companyIds, null, null, null, null, null);
    }

    // ==================== create ====================

    @Test
    @DisplayName("create persists brand with active status resolved from reference table")
    void create_success() {
        when(repository.existsByNameIgnoreCase("Acme")).thenReturn(false);
        when(brandTypeRepository.findById(typeId)).thenReturn(Optional.of(externalClient));
        when(brandStatusRepository.findByNameIgnoreCase("Active")).thenReturn(Optional.of(activeStatus));
        when(repository.save(any(Brand.class))).thenReturn(brand);
        when(contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId)).thenReturn(List.of());

        BrandResponse response = service.create(createRequest("Acme", null, null));

        assertThat(response.name()).isEqualTo("Acme");
        assertThat(response.status().name()).isEqualTo("Active");
        ArgumentCaptor<Brand> captor = ArgumentCaptor.forClass(Brand.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getBrandStatus().getName()).isEqualTo("Active");
    }

    @Test
    @DisplayName("create rejects duplicate name")
    void create_duplicateName() {
        when(repository.existsByNameIgnoreCase("Acme")).thenReturn(true);

        assertThatThrownBy(() -> service.create(createRequest("Acme", null, null)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create rejects duplicate code when provided")
    void create_duplicateCode() {
        when(repository.existsByNameIgnoreCase("Acme")).thenReturn(false);
        when(repository.existsByBrandCodeIgnoreCase("ACME-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(createRequest("Acme", "ACME-1", null)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("create throws when brand type is missing")
    void create_typeMissing() {
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(brandTypeRepository.findById(typeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(createRequest("Acme", null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create throws when brand type is inactive")
    void create_typeInactive() {
        BrandType inactive = BrandType.builder().id(typeId).name("Old").active(false).build();
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(brandTypeRepository.findById(typeId)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> service.create(createRequest("Acme", null, null)))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @DisplayName("create throws when seeded Active status is missing")
    void create_seededActiveStatusMissing() {
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(brandTypeRepository.findById(typeId)).thenReturn(Optional.of(externalClient));
        when(brandStatusRepository.findByNameIgnoreCase("Active")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(createRequest("Acme", null, null)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("create throws when one of the companyIds is unknown")
    void create_unknownCompanyId() {
        UUID unknown = UUID.randomUUID();
        when(repository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(brandTypeRepository.findById(typeId)).thenReturn(Optional.of(externalClient));
        when(brandStatusRepository.findByNameIgnoreCase("Active")).thenReturn(Optional.of(activeStatus));
        when(companyRepository.findByIdIn(Set.of(companyId, unknown))).thenReturn(List.of(acmeCo));

        assertThatThrownBy(() -> service.create(createRequest("Acme", null, Set.of(companyId, unknown))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(repository, never()).save(any());
    }

    // ==================== update ====================

    @Test
    @DisplayName("update replaces companies when companyIds is present")
    void update_companyReplace() {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));
        when(companyRepository.findByIdIn(Set.of(companyId))).thenReturn(List.of(acmeCo));
        when(repository.save(any(Brand.class))).thenReturn(brand);
        when(contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId)).thenReturn(List.of());

        UpdateBrandRequest req = new UpdateBrandRequest(Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.of(Set.of(companyId)), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());
        service.update(brandId, req);

        assertThat(brand.getCompanies()).extracting(Company::getId).containsExactly(companyId);
    }

    @Test
    @DisplayName("update rejects duplicate name")
    void update_duplicateName() {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));
        when(repository.existsByNameIgnoreCaseAndIdNot("Other", brandId)).thenReturn(true);

        UpdateBrandRequest req = new UpdateBrandRequest(Optional.of("Other"), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty());
        assertThatThrownBy(() -> service.update(brandId, req)).isInstanceOf(DuplicateResourceException.class);
        verify(repository, never()).save(any());
    }

    // ==================== archive / restore ====================

    @Test
    @DisplayName("archive flips status to Archived")
    void archive_setsArchivedStatus() {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));
        when(brandStatusRepository.findByNameIgnoreCase("Archived")).thenReturn(Optional.of(archivedStatus));
        when(repository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0));
        when(contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId)).thenReturn(List.of());

        BrandResponse response = service.archive(brandId);

        assertThat(response.status().name()).isEqualTo("Archived");
        assertThat(brand.getBrandStatus().getId()).isEqualTo(archivedStatusId);
    }

    @Test
    @DisplayName("restore flips status to Active")
    void restore_setsActiveStatus() {
        brand.setBrandStatus(archivedStatus);
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));
        when(brandStatusRepository.findByNameIgnoreCase("Active")).thenReturn(Optional.of(activeStatus));
        when(repository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0));
        when(contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId)).thenReturn(List.of());

        BrandResponse response = service.restore(brandId);

        assertThat(response.status().name()).isEqualTo("Active");
    }

    // ==================== delete ====================

    @Test
    @DisplayName("delete removes contacts, entity, and logo document")
    void delete_cascadesLogo() throws IOException {
        UUID logoId = UUID.randomUUID();
        brand.setLogoDocumentId(logoId);
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));

        service.delete(brandId);

        verify(contactRepository).deleteByBrandId(brandId);
        verify(repository).delete(brand);
        verify(documentCoreService).deleteDocument(logoId);
    }

    @Test
    @DisplayName("delete without a logo does not touch DocumentCoreService")
    void delete_withoutLogo() throws IOException {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));

        service.delete(brandId);

        verify(documentCoreService, never()).deleteDocument(any());
    }

    // ==================== logo ====================

    @Test
    @DisplayName("uploadLogo rejects empty file")
    void uploadLogo_empty() {
        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> service.uploadLogo(brandId, file)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @DisplayName("uploadLogo rejects unsupported content type")
    void uploadLogo_badContentType() {
        MockMultipartFile file = new MockMultipartFile("file", "logo.gif", "image/gif", new byte[] {1, 2, 3});

        assertThatThrownBy(() -> service.uploadLogo(brandId, file)).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    @DisplayName("uploadLogo replaces prior logo document")
    void uploadLogo_replaces() throws IOException {
        UUID previousDocId = UUID.randomUUID();
        UUID newDocId = UUID.randomUUID();
        brand.setLogoDocumentId(previousDocId);

        DocumentCore newDoc = DocumentCore.builder().id(newDocId).build();

        when(repository.findById(brandId)).thenReturn(Optional.of(brand));
        when(documentCoreService.createDocument(anyString(), any(), any())).thenReturn(newDoc);
        when(repository.save(any(Brand.class))).thenAnswer(inv -> inv.getArgument(0));
        when(contactRepository.findByBrandIdOrderByLastNameAscFirstNameAsc(brandId)).thenReturn(List.of());

        MockMultipartFile file = new MockMultipartFile("file", "logo.png", "image/png", new byte[] {1, 2, 3});

        BrandResponse response = service.uploadLogo(brandId, file);

        assertThat(response.logoUrl()).isEqualTo("/v1/brands/" + brandId + "/logo");
        assertThat(brand.getLogoDocumentId()).isEqualTo(newDocId);
        verify(documentCoreService).deleteDocument(previousDocId);
    }

    @Test
    @DisplayName("deleteLogo is no-op when brand has no logo")
    void deleteLogo_noop() throws IOException {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));

        service.deleteLogo(brandId);

        verify(documentCoreService, never()).deleteDocument(any());
    }

    @Test
    @DisplayName("deleteLogo removes document and clears the id")
    void deleteLogo_clears() throws IOException {
        UUID logoId = UUID.randomUUID();
        brand.setLogoDocumentId(logoId);
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));

        service.deleteLogo(brandId);

        assertThat(brand.getLogoDocumentId()).isNull();
        verify(documentCoreService).deleteDocument(logoId);
    }

    @Test
    @DisplayName("downloadLogo throws when no logo is set")
    void downloadLogo_missing() {
        when(repository.findById(brandId)).thenReturn(Optional.of(brand));

        assertThatThrownBy(() -> service.downloadLogo(brandId)).isInstanceOf(ResourceNotFoundException.class);
    }
}
