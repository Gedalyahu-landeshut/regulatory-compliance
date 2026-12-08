package com.genericsoftware.regplatform.core.service.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.dto.company.CompanyRawMaterialResponse;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CompanyRawMaterialService.
 *
 * <p>
 * Tests the company-not-found guard, the empty-match short-circuit, and the per-site row assembly logic (including
 * splitting a raw material into multiple rows for every site it has &mdash; even sites supplied by companies other than
 * the one being viewed &mdash; once the raw material qualifies via manufacturer or supplier match).
 *
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CompanyRawMaterialService Unit Tests")
class CompanyRawMaterialServiceTest {

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private RawmaterialManufacturerRepository manufacturerRepository;

    @Mock
    private RawmaterialSiteRepository siteRepository;

    @Mock
    private RawMaterialDescriptionRepository descriptionRepository;

    @Mock
    private CompanyRepository companyRepository;

    @InjectMocks
    private CompanyRawMaterialService service;

    private UUID companyId;
    private UUID rawMaterialId;

    @BeforeEach
    void setUp() {
        companyId = UUID.randomUUID();
        rawMaterialId = UUID.randomUUID();
    }

    @Test
    @DisplayName("findByCompanyId throws ResourceNotFoundException when company not found")
    void findByCompanyId_throwsResourceNotFoundException_when_companyNotFound() {
        when(companyRepository.existsById(companyId)).thenReturn(false);

        assertThatThrownBy(() -> service.findByCompanyId(companyId)).isInstanceOf(ResourceNotFoundException.class);

        verify(rawMaterialRepository, never()).findWhereUsedByCompanyId(any());
    }

    @Test
    @DisplayName("findByCompanyId returns empty list without further lookups when no raw material matches")
    void findByCompanyId_returnsEmptyList_when_noMatch() {
        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).isEmpty();
        verify(manufacturerRepository, never()).findAllByRawmaterialIdIn(any());
        verify(siteRepository, never()).findAllByRawmaterialIdIn(any());
        verify(descriptionRepository, never()).findAllById(any());
    }

    @Test
    @DisplayName("findByCompanyId resolves manufacturer, supplier, site, and product type names for a single site")
    void findByCompanyId_resolvesNames_when_manufacturerAndSupplierAndProductTypeExist() {
        UUID manufacturerCompanyId = companyId;
        UUID siteId = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Emulium Delta").build();
        Site site = Site.builder().id(siteId).name("Lyon Plant").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId)))
                .thenReturn(List.of(RawmaterialManufacturer.builder().rawmaterialId(rawMaterialId)
                        .manufacturerCompanyId(manufacturerCompanyId).build()));
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId)))
                .thenReturn(List.of(RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteId)
                        .supplierCompanyId(companyId).site(site).rawmaterialCode("RM-LYON-001").build()));
        ProductType productType = ProductType.builder().name("Emulsifier").build();
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List
                .of(RawMaterialDescription.builder().rawMaterialId(rawMaterialId).productType(productType).build()));
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(manufacturerCompanyId).name("Symrise AG").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(1);
        CompanyRawMaterialResponse response = result.get(0);
        assertThat(response.id()).isEqualTo(rawMaterialId);
        assertThat(response.commercialName()).isEqualTo("Emulium Delta");
        assertThat(response.manufacturerName()).isEqualTo("Symrise AG");
        assertThat(response.supplierName()).isEqualTo("Symrise AG");
        assertThat(response.siteName()).isEqualTo("Lyon Plant");
        assertThat(response.rawMaterialCode()).isEqualTo("RM-LYON-001");
        assertThat(response.productTypeName()).isEqualTo("Emulsifier");
    }

    @Test
    @DisplayName("findByCompanyId leaves manufacturerName and productTypeName null when absent")
    void findByCompanyId_leavesFieldsNull_when_manufacturerAndDescriptionAbsent() {
        UUID siteId = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Sepimax Zen").build();
        Site site = Site.builder().id(siteId).name("Antwerp Site").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of());
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId)))
                .thenReturn(List.of(RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteId)
                        .supplierCompanyId(companyId).site(site).build()));
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List.of());
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(companyId).name("Brenntag").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(1);
        CompanyRawMaterialResponse response = result.get(0);
        assertThat(response.manufacturerName()).isNull();
        assertThat(response.supplierName()).isEqualTo("Brenntag");
        assertThat(response.siteName()).isEqualTo("Antwerp Site");
        assertThat(response.productTypeName()).isNull();
    }

    @Test
    @DisplayName("findByCompanyId returns one row per site when the company supplies multiple sites of the same raw material")
    void findByCompanyId_returnsOneRowPerSite_when_companySuppliesMultipleSites() {
        UUID siteIdA = UUID.randomUUID();
        UUID siteIdB = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Aristoflex AVC").build();
        Site siteA = Site.builder().id(siteIdA).name("Site A").build();
        Site siteB = Site.builder().id(siteIdB).name("Site B").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of());
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of(
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteIdA).supplierCompanyId(companyId)
                        .site(siteA).build(),
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteIdB).supplierCompanyId(companyId)
                        .site(siteB).build()));
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List.of());
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(companyId).name("Ashland Specialty Ingredients").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Site A",
                "Site B");
        assertThat(result).allMatch(response -> "Ashland Specialty Ingredients".equals(response.supplierName()));
        assertThat(result).allMatch(response -> rawMaterialId.equals(response.id()));
    }

    @Test
    @DisplayName("findByCompanyId includes sites supplied by a different company once the raw material qualifies")
    void findByCompanyId_includesOtherCompanySites_when_rawMaterialHasMixedSuppliers() {
        UUID otherSupplierCompanyId = UUID.randomUUID();
        UUID ownSiteId = UUID.randomUUID();
        UUID otherSiteId = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Cetiol Ultimate").build();
        Site ownSite = Site.builder().id(ownSiteId).name("Own Site").build();
        Site otherSite = Site.builder().id(otherSiteId).name("Other Site").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of());
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of(
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(ownSiteId).supplierCompanyId(companyId)
                        .site(ownSite).build(),
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(otherSiteId)
                        .supplierCompanyId(otherSupplierCompanyId).site(otherSite).build()));
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List.of());
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(companyId).name("Barentz").build(),
                        Company.builder().id(otherSupplierCompanyId).name("Univar Solutions").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(2);
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Own Site",
                "Other Site");
        assertThat(result).extracting(CompanyRawMaterialResponse::supplierName).containsExactlyInAnyOrder("Barentz",
                "Univar Solutions");
    }

    @Test
    @DisplayName("findByCompanyId shows every site (with its real supplier) when matched only via manufacturer")
    void findByCompanyId_showsAllSites_when_matchedOnlyViaManufacturerWithMultipleSuppliers() {
        UUID supplierAId = UUID.randomUUID();
        UUID supplierBId = UUID.randomUUID();
        UUID siteAId = UUID.randomUUID();
        UUID siteBId = UUID.randomUUID();
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Sepicalm VG").build();
        Site siteA = Site.builder().id(siteAId).name("Site A").build();
        Site siteB = Site.builder().id(siteBId).name("Site B").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId)))
                .thenReturn(List.of(RawmaterialManufacturer.builder().rawmaterialId(rawMaterialId)
                        .manufacturerCompanyId(companyId).build()));
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of(
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteAId).supplierCompanyId(supplierAId)
                        .site(siteA).build(),
                RawmaterialSite.builder().rawmaterialId(rawMaterialId).siteId(siteBId).supplierCompanyId(supplierBId)
                        .site(siteB).build()));
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List.of());
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(companyId).name("Seppic").build(),
                        Company.builder().id(supplierAId).name("Supplier A Co").build(),
                        Company.builder().id(supplierBId).name("Supplier B Co").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(response -> "Seppic".equals(response.manufacturerName()));
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Site A",
                "Site B");
        assertThat(result).extracting(CompanyRawMaterialResponse::supplierName)
                .containsExactlyInAnyOrder("Supplier A Co", "Supplier B Co");
    }

    @Test
    @DisplayName("findByCompanyId produces a single null-supplier row when matched via manufacturer and no sites exist")
    void findByCompanyId_producesSingleNullSupplierRow_when_matchedOnlyViaManufacturer() {
        RawMaterial rawMaterial = RawMaterial.builder().id(rawMaterialId).commercialName("Sepicalm VG").build();

        when(companyRepository.existsById(companyId)).thenReturn(true);
        when(rawMaterialRepository.findWhereUsedByCompanyId(companyId)).thenReturn(List.of(rawMaterial));
        when(manufacturerRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId)))
                .thenReturn(List.of(RawmaterialManufacturer.builder().rawmaterialId(rawMaterialId)
                        .manufacturerCompanyId(companyId).build()));
        when(siteRepository.findAllByRawmaterialIdIn(List.of(rawMaterialId))).thenReturn(List.of());
        when(descriptionRepository.findAllById(List.of(rawMaterialId))).thenReturn(List.of());
        when(companyRepository.findByIdIn(any()))
                .thenReturn(List.of(Company.builder().id(companyId).name("Seppic").build()));

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(companyId);

        assertThat(result).hasSize(1);
        CompanyRawMaterialResponse response = result.get(0);
        assertThat(response.manufacturerName()).isEqualTo("Seppic");
        assertThat(response.supplierName()).isNull();
        assertThat(response.siteName()).isNull();
        assertThat(response.rawMaterialCode()).isNull();
    }
}
