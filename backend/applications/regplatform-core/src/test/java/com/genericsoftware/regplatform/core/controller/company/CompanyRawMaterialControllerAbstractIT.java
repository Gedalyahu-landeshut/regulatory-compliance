package com.genericsoftware.regplatform.core.controller.company;

import com.genericsoftware.regplatform.core.domain.company.Company;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterialDescription;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialManufacturer;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.ProductType;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.repository.company.CompanyRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialDescriptionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialManufacturerRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.ProductTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.testcontainers.keycloak.KeycloakAuthHelper;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Abstract base class for CompanyRawMaterialController integration tests.
 *
 * <p>
 * Tests end-to-end the company "where used" raw materials endpoint via REST API with real Keycloak authentication.
 * Note: NOT @Transactional because MockMvc makes real HTTP requests that don't participate in test transactions.
 * </p>
 *
 * @since 1.0
 */
@DisplayName("CompanyRawMaterialController Integration Tests")
abstract class CompanyRawMaterialControllerAbstractIT {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected KeycloakAuthHelper authHelper;

    @Autowired
    protected CompanyRepository companyRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawmaterialManufacturerRepository manufacturerRepository;

    @Autowired
    protected RawmaterialSiteRepository siteRepository;

    @Autowired
    protected RawMaterialDescriptionRepository descriptionRepository;

    @Autowired
    protected ProductTypeRepository productTypeRepository;

    @Autowired
    protected SiteReferenceDataRepository siteReferenceDataRepository;

    protected HttpHeaders authHeaders;
    protected Company company;

    @BeforeEach
    void setUp() {
        authHeaders = authHelper.sysadminHeaders();
        company = companyRepository.save(Company.builder().name("Symrise AG " + UUID.randomUUID()).build());
    }

    @AfterEach
    void tearDown() {
        manufacturerRepository.deleteAll();
        siteRepository.deleteAll();
        descriptionRepository.deleteAll();
        rawMaterialRepository.deleteAll();
        productTypeRepository.deleteAll();
        siteReferenceDataRepository.deleteAll();
        companyRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /raw-materials returns 200 with the matching raw material when authenticated")
    void findByCompanyId_returns200WithMatchingRawMaterial_when_authenticated() throws Exception {
        // Given
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Emulium Delta").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(company.getId()).build());
        ProductType productType = productTypeRepository.save(ProductType.builder().name("Emulsifier").build());
        descriptionRepository.save(
                RawMaterialDescription.builder().rawMaterialId(rawMaterial.getId()).productType(productType).build());
        authHeaders.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", company.getId()).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(rawMaterial.getId().toString()))
                .andExpect(jsonPath("$[0].commercialName").value("Emulium Delta"))
                .andExpect(jsonPath("$[0].manufacturerName").value(company.getName()))
                .andExpect(jsonPath("$[0].supplierName", nullValue())).andExpect(jsonPath("$[0].siteName", nullValue()))
                .andExpect(jsonPath("$[0].productTypeName").value("Emulsifier"));
    }

    @Test
    @DisplayName("GET /raw-materials returns 200 with one row per site when the company supplies multiple sites")
    void findByCompanyId_returnsOneRowPerSite_when_companySuppliesMultipleSites() throws Exception {
        // Given
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Aristoflex AVC").build());
        Site firstSite = siteReferenceDataRepository.save(Site.builder().code("SITE-1").name("First Site").build());
        Site secondSite = siteReferenceDataRepository.save(Site.builder().code("SITE-2").name("Second Site").build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(firstSite.getId())
                .site(firstSite).supplierCompanyId(company.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(secondSite.getId())
                .site(secondSite).supplierCompanyId(company.getId()).build());
        authHeaders.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", company.getId()).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(rawMaterial.getId().toString()))
                .andExpect(jsonPath("$[0].supplierName").value(company.getName()))
                .andExpect(jsonPath("$[1].id").value(rawMaterial.getId().toString()))
                .andExpect(jsonPath("$[1].supplierName").value(company.getName()));
    }

    @Test
    @DisplayName("GET /raw-materials returns 200 with all sites (and their real suppliers) when matched only via manufacturer")
    void findByCompanyId_returnsAllSites_when_matchedOnlyViaManufacturerWithDifferentSuppliers() throws Exception {
        // Given
        Company supplierA = companyRepository.save(Company.builder().name("Supplier A " + UUID.randomUUID()).build());
        Company supplierB = companyRepository.save(Company.builder().name("Supplier B " + UUID.randomUUID()).build());
        RawMaterial rawMaterial =
                rawMaterialRepository.save(RawMaterial.builder().commercialName("Sepicalm VG").build());
        Site firstSite = siteReferenceDataRepository.save(Site.builder().code("SITE-1").name("First Site").build());
        Site secondSite = siteReferenceDataRepository.save(Site.builder().code("SITE-2").name("Second Site").build());
        manufacturerRepository.save(RawmaterialManufacturer.builder().rawmaterialId(rawMaterial.getId())
                .manufacturerCompanyId(company.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(firstSite.getId())
                .site(firstSite).supplierCompanyId(supplierA.getId()).build());
        siteRepository.save(RawmaterialSite.builder().rawmaterialId(rawMaterial.getId()).siteId(secondSite.getId())
                .site(secondSite).supplierCompanyId(supplierB.getId()).build());
        authHeaders.set("Accept-Language", "en");

        // When & Then
        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", company.getId()).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].manufacturerName").value(company.getName()))
                .andExpect(jsonPath("$[1].manufacturerName").value(company.getName()));
    }

    @Test
    @DisplayName("GET /raw-materials returns 200 with empty array when company has no raw materials")
    void findByCompanyId_returns200WithEmptyArray_when_noRawMaterials() throws Exception {
        authHeaders.set("Accept-Language", "en");

        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", company.getId()).headers(authHeaders))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    @DisplayName("GET /raw-materials returns 404 with English message when company not found")
    void findByCompanyId_returns404WithEnglishMessage_when_companyNotFound() throws Exception {
        UUID nonExistentCompanyId = UUID.randomUUID();
        authHeaders.set("Accept-Language", "en");

        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", nonExistentCompanyId).headers(authHeaders))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.detail").value("Company with ID '" + nonExistentCompanyId + "' not found"));
    }

    @Test
    @DisplayName("GET /raw-materials returns 404 with French message when company not found")
    void findByCompanyId_returns404WithFrenchMessage_when_companyNotFound() throws Exception {
        UUID nonExistentCompanyId = UUID.randomUUID();
        authHeaders.set("Accept-Language", "fr");

        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", nonExistentCompanyId).headers(authHeaders))
                .andExpect(status().isNotFound()).andExpect(
                        jsonPath("$.detail").value("Entreprise avec l'ID '" + nonExistentCompanyId + "' introuvable"));
    }

    @Test
    @DisplayName("GET /raw-materials returns 401 when not authenticated")
    void findByCompanyId_returns401_when_notAuthenticated() throws Exception {
        mockMvc.perform(get("/v1/companies/{companyId}/raw-materials", company.getId()))
                .andExpect(status().isUnauthorized());
    }
}
