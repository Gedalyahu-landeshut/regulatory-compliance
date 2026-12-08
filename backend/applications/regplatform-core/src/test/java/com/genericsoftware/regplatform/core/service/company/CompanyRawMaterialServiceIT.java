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
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for CompanyRawMaterialService, exercising the full assembled service (and therefore
 * {@code RawMaterialRepository.findWhereUsedByCompanyId}) against real saved entities.
 *
 * @since 1.0
 */
@Transactional
@DisplayName("CompanyRawMaterialService Integration Tests")
public abstract class CompanyRawMaterialServiceIT {

    @Autowired
    protected CompanyRawMaterialService service;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawmaterialManufacturerRepository manufacturerRepository;

    @Autowired
    protected RawmaterialSiteRepository siteRepository;

    @Autowired
    protected RawMaterialDescriptionRepository descriptionRepository;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected ProductTypeRepository productTypeRepository;

    @Autowired
    protected SiteReferenceDataRepository siteReferenceDataRepository;

    protected Company manufacturerCompany;
    protected Company supplierCompany;
    protected Company otherCompany;
    protected Site site;

    @BeforeEach
    void setUpCompanyRawMaterialFixtures() {
        manufacturerCompany = companyRepository.save(Company.builder().name("Symrise AG").build());
        supplierCompany = companyRepository.save(Company.builder().name("Univar Solutions").build());
        otherCompany = companyRepository.save(Company.builder().name("Unrelated Company").build());
        site = siteReferenceDataRepository.save(Site.builder().code("SITE-1").name("Main Site").build());
    }

    @Test
    @DisplayName("findByCompanyId throws ResourceNotFoundException when company does not exist")
    void findByCompanyId_throwsResourceNotFoundException_when_companyDoesNotExist() {
        assertThatThrownBy(() -> service.findByCompanyId(UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findByCompanyId returns empty list when company has no matching raw materials")
    void findByCompanyId_returnsEmptyList_when_noMatch() {
        List<CompanyRawMaterialResponse> result = service.findByCompanyId(manufacturerCompany.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByCompanyId returns raw material with null supplierName when company is manufacturer only")
    void findByCompanyId_returnsRawMaterial_when_companyIsManufacturerOnly() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Emulium Delta").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(manufacturerCompany.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).id()).isEqualTo(rawMaterial.getId());
        assertThat(result.get(0).manufacturerName()).isEqualTo("Symrise AG");
        assertThat(result.get(0).supplierName()).isNull();
    }

    @Test
    @DisplayName("findByCompanyId returns raw material with null manufacturerName when company is supplier only")
    void findByCompanyId_returnsRawMaterial_when_companyIsSupplierOnly() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Sepimax Zen").build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(site.getId()).site(site)
                .supplierCompanyId(supplierCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(supplierCompany.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).manufacturerName()).isNull();
        assertThat(result.get(0).supplierName()).isEqualTo("Univar Solutions");
        assertThat(result.get(0).siteName()).isEqualTo("Main Site");
    }

    @Test
    @DisplayName("findByCompanyId returns one row with both names populated when company is manufacturer and supplier")
    void findByCompanyId_returnsOneRow_when_companyIsBothManufacturerAndSupplier() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Tinogard TT").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(site.getId()).site(site)
                .supplierCompanyId(manufacturerCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(manufacturerCompany.getId());

        assertThat(result).hasSize(1);
        assertThat(result.get(0).manufacturerName()).isEqualTo("Symrise AG");
        assertThat(result.get(0).supplierName()).isEqualTo("Symrise AG");
    }

    @Test
    @DisplayName("findByCompanyId does not return an unrelated raw material")
    void findByCompanyId_doesNotReturnUnrelatedRawMaterial() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Euxyl PE 9010").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(otherCompany.getId());

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findByCompanyId returns both sites, each with its own supplier, when a matching raw material has mixed suppliers")
    void findByCompanyId_returnsBothSites_when_multiSiteRawMaterialHasMixedSuppliers() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Aristoflex AVC").build());
        Site otherSite = siteReferenceDataRepository.save(Site.builder().code("SITE-2").name("Second Site").build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(site.getId()).site(site)
                .supplierCompanyId(supplierCompany.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(otherSite.getId())
                .site(otherSite).supplierCompanyId(otherCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(supplierCompany.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(response -> rawMaterial.getId().equals(response.id()));
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Main Site",
                "Second Site");
        assertThat(result).extracting(CompanyRawMaterialResponse::supplierName)
                .containsExactlyInAnyOrder("Univar Solutions", "Unrelated Company");
    }

    @Test
    @DisplayName("findByCompanyId returns every site of a raw material matched only via manufacturer, each with its own supplier")
    void findByCompanyId_returnsAllSites_when_matchedOnlyViaManufacturerWithMixedSuppliers() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Tinofix TN").build());
        Site secondSite = siteReferenceDataRepository.save(Site.builder().code("SITE-3").name("Third Site").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(site.getId()).site(site)
                .supplierCompanyId(supplierCompany.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(secondSite.getId())
                .site(secondSite).supplierCompanyId(otherCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(manufacturerCompany.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(response -> "Symrise AG".equals(response.manufacturerName()));
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Main Site",
                "Third Site");
        assertThat(result).extracting(CompanyRawMaterialResponse::supplierName)
                .containsExactlyInAnyOrder("Univar Solutions", "Unrelated Company");
    }

    @Test
    @DisplayName("findByCompanyId returns one row per site when the company supplies the same raw material at multiple sites")
    void findByCompanyId_returnsOneRowPerSite_when_companySuppliesRawMaterialAtMultipleSites() {
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Cetiol Ultimate").build());
        Site secondSite = siteReferenceDataRepository.save(Site.builder().code("SITE-2").name("Second Site").build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(site.getId()).site(site)
                .supplierCompanyId(supplierCompany.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(secondSite.getId())
                .site(secondSite).supplierCompanyId(supplierCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(supplierCompany.getId());

        assertThat(result).hasSize(2);
        assertThat(result).allMatch(response -> rawMaterial.getId().equals(response.id()));
        assertThat(result).allMatch(response -> "Univar Solutions".equals(response.supplierName()));
        assertThat(result).extracting(CompanyRawMaterialResponse::siteName).containsExactlyInAnyOrder("Main Site",
                "Second Site");
    }

    @Test
    @DisplayName("findByCompanyId resolves productTypeName when a description exists, null when it does not")
    void findByCompanyId_resolvesProductTypeName_when_descriptionExists() {
        RawMaterial withDescription =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Dermofeel Toco 70").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(withDescription.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());
        ProductType productType = productTypeRepository.save(ProductType.builder().name("Active Ingredient").build());
        descriptionRepository.save(RawMaterialDescription.builder().rawMaterialId(withDescription.getId())
                .productType(productType).build());

        RawMaterial withoutDescription =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Sensiva SC 50").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(withoutDescription.getId())
                .manufacturerCompanyId(manufacturerCompany.getId()).build());

        List<CompanyRawMaterialResponse> result = service.findByCompanyId(manufacturerCompany.getId());

        assertThat(result).hasSize(2);
        CompanyRawMaterialResponse withDescriptionResponse =
                result.stream().filter(r -> r.id().equals(withDescription.getId())).findFirst().orElseThrow();
        CompanyRawMaterialResponse withoutDescriptionResponse =
                result.stream().filter(r -> r.id().equals(withoutDescription.getId())).findFirst().orElseThrow();
        assertThat(withDescriptionResponse.productTypeName()).isEqualTo("Active Ingredient");
        assertThat(withoutDescriptionResponse.productTypeName()).isNull();
    }
}
