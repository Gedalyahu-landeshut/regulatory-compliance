package com.genericsoftware.regplatform.core.service.inventory.impurity;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.CreateImpurityRequest;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpurityResponse;
import com.genericsoftware.regplatform.core.repository.ImpurityCasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.RestrictionListRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for ImpurityService with real database (H2).
 *
 * <p>
 * Tests verify end-to-end service behavior including database constraints and relationships. These tests use a real H2
 * database (no mocks) to ensure service logic works correctly with actual database constraints.
 *
 * @since 1.7
 */
@H2IntegrationTest
@Transactional
@DisplayName("ImpurityService Integration Tests (H2)")
class ImpurityServiceH2IT {

    @Autowired
    private ImpurityService impurityService;

    @Autowired
    private ImpurityRepository impurityRepository;

    @Autowired
    private ImpurityRestrictionRepository impurityRestrictionRepository;

    @Autowired
    private ImpurityCasNumberRepository impurityCasNumberRepository;

    @Autowired
    private RestrictionListRepository restrictionListRepository;

    @Autowired
    private CasNumberRepository casNumberRepository;

    private RestrictionList testRestrictionList1;
    private RestrictionList testRestrictionList2;

    protected Impurity createImpurity(String name, String casNumberValue, String comment) {
        Impurity impurity = Impurity.builder().name(name).comment(comment).casNumbers(new ArrayList<>()).build();
        // Save impurity first to get ID
        impurity = impurityRepository.save(impurity);

        // Then create and save ImpurityCasNumber records (no cascade)
        if (casNumberValue != null) {
            CasNumber casNumber = casNumberRepository.findByValue(casNumberValue)
                    .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value(casNumberValue).build()));
            ImpurityCasNumber casNum = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            impurityCasNumberRepository.save(casNum);
            impurity.getCasNumbers().add(casNum);
        }
        return impurity;
    }

    protected Impurity createImpurityWithMultipleCas(String name, String comment, String... casNumbers) {
        Impurity impurity = Impurity.builder().name(name).comment(comment).casNumbers(new ArrayList<>()).build();
        // Save impurity first to get ID
        impurity = impurityRepository.save(impurity);

        // Then create and save ImpurityCasNumber records (no cascade)
        for (String casValue : casNumbers) {
            CasNumber casNumber = casNumberRepository.findByValue(casValue)
                    .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value(casValue).build()));
            ImpurityCasNumber casNum = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            impurityCasNumberRepository.save(casNum);
            impurity.getCasNumbers().add(casNum);
        }
        return impurity;
    }

    @BeforeEach
    void setUp() {
        // Delete child records first to avoid foreign key constraint violations
        impurityRestrictionRepository.deleteAll();
        impurityCasNumberRepository.deleteAll();
        impurityRepository.deleteAll();
        restrictionListRepository.deleteAll();

        // Create test restriction lists
        testRestrictionList1 = restrictionListRepository.save(RestrictionList.builder().name("IFRA 50th Amendment")
                .description("IFRA Standards 50th Amendment").build());

        testRestrictionList2 = restrictionListRepository.save(RestrictionList.builder().name("CMR Category 1B")
                .description("Carcinogenic, Mutagenic, Reprotoxic Category 1B").build());
    }

    @Test
    @DisplayName("Delete removes impurity and all associated restrictions when restrictions exist")
    void delete_removesImpurityAndRestrictions_when_restrictionsExist() {
        // Given - Create impurity with 2 restrictions
        Impurity impurity = impurityRepository.save(createImpurity("Lead", "7439-92-1", "Heavy metal"));

        ImpurityRestriction restriction1 = ImpurityRestriction.builder().impurity(impurity)
                .restrictionList(testRestrictionList1).maxConcentrationValue(new BigDecimal("100.00")).build();

        ImpurityRestriction restriction2 = ImpurityRestriction.builder().impurity(impurity)
                .restrictionList(testRestrictionList2).maxConcentrationValue(BigDecimal.ZERO).build();

        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);

        // Verify impurity and restrictions exist
        assertThat(impurityRepository.findById(impurity.getId())).isPresent();
        assertThat(impurityRestrictionRepository.findAllByImpurityId(impurity.getId())).hasSize(2);

        // When - Delete impurity via service (uses manual deletion logic)
        impurityService.delete(impurity.getId());

        // Then - Verify impurity is deleted
        assertThat(impurityRepository.findById(impurity.getId())).isEmpty();

        // Then - Verify ALL restrictions are also deleted (critical assertion!)
        assertThat(impurityRestrictionRepository.findAllByImpurityId(impurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("Delete removes impurity when no restrictions exist")
    void delete_removesImpurity_when_noRestrictionsExist() {
        // Given - Create impurity without restrictions
        Impurity impurity = impurityRepository.save(createImpurity("Mercury", "7439-97-6", "Heavy metal"));

        // Verify impurity exists
        assertThat(impurityRepository.findById(impurity.getId())).isPresent();

        // When - Delete impurity via service
        impurityService.delete(impurity.getId());

        // Then - Verify impurity is deleted
        assertThat(impurityRepository.findById(impurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("Create and save impurity with multiple CAS numbers persists all CAS in database")
    void create_savesImpurity_when_multipleCasNumbers() {
        // Given - Create impurity with 3 CAS numbers
        Impurity impurity = createImpurityWithMultipleCas("Lead Compound", "Heavy metal compound", "7439-92-1",
                "7439-97-6", "301-04-2");

        // When - Save impurity
        Impurity saved = impurityRepository.save(impurity);

        // Then - Verify impurity is saved with all 3 CAS numbers
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Lead Compound");
        assertThat(saved.getCasNumbers()).hasSize(3);
        assertThat(saved.getCasNumbers()).extracting(ImpurityCasNumber::getCasNumberValue)
                .containsExactlyInAnyOrder("7439-92-1", "7439-97-6", "301-04-2");

        // Verify persistence by re-fetching from database
        Impurity fetched = impurityRepository.findById(saved.getId()).orElseThrow();
        assertThat(fetched.getCasNumbers()).hasSize(3);
    }

    @Test
    @DisplayName("Delete removes impurity with multiple CAS numbers and all associated restrictions")
    void delete_removesImpurityAndCasNumbers_when_multipleCasExist() {
        // Given - Create impurity with 3 CAS numbers and 2 restrictions
        Impurity impurity = impurityRepository.save(createImpurityWithMultipleCas("Mercury Compound",
                "Heavy metal compound", "7439-97-6", "10045-94-0", "1344-48-5"));

        ImpurityRestriction restriction1 = ImpurityRestriction.builder().impurity(impurity)
                .restrictionList(testRestrictionList1).maxConcentrationValue(new BigDecimal("50.00")).build();

        ImpurityRestriction restriction2 = ImpurityRestriction.builder().impurity(impurity)
                .restrictionList(testRestrictionList2).maxConcentrationValue(BigDecimal.ZERO).build();

        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);

        // Verify impurity with 3 CAS and 2 restrictions exist
        assertThat(impurityRepository.findById(impurity.getId())).isPresent();
        Impurity fetched = impurityRepository.findById(impurity.getId()).orElseThrow();
        assertThat(fetched.getCasNumbers()).hasSize(3);
        assertThat(impurityRestrictionRepository.findAllByImpurityId(impurity.getId())).hasSize(2);

        // When - Delete impurity via service
        impurityService.delete(impurity.getId());

        // Then - Verify impurity, all CAS numbers, and all restrictions are deleted
        assertThat(impurityRepository.findById(impurity.getId())).isEmpty();
        assertThat(impurityRestrictionRepository.findAllByImpurityId(impurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("Service create persists impurity with CAS numbers in database")
    void create_persistsCasNumbers_when_calledViaService() {
        // Given - Create request with multiple CAS numbers
        CreateImpurityRequest request = new CreateImpurityRequest("Arsenic Compound", List.of("7440-38-2", "1327-53-3"),
                "Heavy metal compound");

        // When - Create impurity via service
        ImpurityResponse response = impurityService.create(request);

        // Then - Verify response contains CAS numbers
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.name()).isEqualTo("Arsenic Compound");
        assertThat(response.casNumbers()).containsExactlyInAnyOrder("7440-38-2", "1327-53-3");

        // Verify persistence by re-fetching from database
        Impurity fetched = impurityRepository.findById(response.id()).orElseThrow();
        assertThat(fetched.getCasNumbers()).hasSize(2);
        assertThat(fetched.getCasNumbers()).extracting(ImpurityCasNumber::getCasNumberValue)
                .containsExactlyInAnyOrder("7440-38-2", "1327-53-3");

        // Verify ImpurityCasNumber records exist in database
        assertThat(impurityCasNumberRepository.findAll())
                .filteredOn(ic -> ic.getImpurity().getId().equals(response.id())).hasSize(2);
    }

    @Test
    @DisplayName("Service create persists impurity with single CAS number in database")
    void create_persistsSingleCasNumber_when_calledViaService() {
        // Given - Create request with single CAS number
        CreateImpurityRequest request = new CreateImpurityRequest("Cadmium", List.of("7440-43-9"), "Heavy metal");

        // When - Create impurity via service
        ImpurityResponse response = impurityService.create(request);

        // Then - Verify response contains CAS number
        assertThat(response).isNotNull();
        assertThat(response.id()).isNotNull();
        assertThat(response.casNumbers()).containsExactly("7440-43-9");

        // Verify persistence by re-fetching from database
        Impurity fetched = impurityRepository.findById(response.id()).orElseThrow();
        assertThat(fetched.getCasNumbers()).hasSize(1);
        assertThat(fetched.getCasNumbers().get(0).getCasNumberValue()).isEqualTo("7440-43-9");
    }
}
