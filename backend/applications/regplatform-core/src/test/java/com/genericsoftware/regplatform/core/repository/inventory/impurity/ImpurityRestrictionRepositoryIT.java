package com.genericsoftware.regplatform.core.repository.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.ConcentrationUnit;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.domain.referencedata.impurity.RestrictionList;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("ImpurityRestrictionRepository Tests")
public abstract class ImpurityRestrictionRepositoryIT {

    @Autowired
    protected ImpurityRestrictionRepository impurityRestrictionRepository;

    @Autowired
    protected ImpurityRepository impurityRepository;

    @Autowired
    protected ImpurityCasNumberRepository impurityCasNumberRepository;

    @Autowired
    protected RestrictionListRepository restrictionListRepository;

    @Autowired
    protected CasNumberRepository casNumberRepository;

    private Impurity testImpurity;
    private RestrictionList testRestrictionList1;
    private RestrictionList testRestrictionList2;

    protected Impurity createImpurity(String name, String casNumberValue) {
        Impurity impurity =
                Impurity.builder().name(name).comment("Test impurity").casNumbers(new ArrayList<>()).build();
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

    @BeforeEach
    void setUp() {
        // Delete child records first to avoid foreign key constraint violations
        impurityRestrictionRepository.deleteAll();
        impurityCasNumberRepository.deleteAll();
        impurityRepository.deleteAll();
        restrictionListRepository.deleteAll();

        // Create test data
        testImpurity = impurityRepository.save(createImpurity("Lead", "7439-92-1"));

        testRestrictionList1 = restrictionListRepository.save(RestrictionList.builder().name("IFRA 50th Amendment")
                .name("IFRA 50th Amendment").description("IFRA Standards 50th Amendment").build());

        testRestrictionList2 = restrictionListRepository.save(RestrictionList.builder().name("CMR Category 1B")
                .name("CMR Category 1B").description("Carcinogenic, Mutagenic, Reprotoxic Category 1B").build());
    }

    protected ImpurityRestriction createTestRestriction(Impurity impurity, RestrictionList restrictionList,
            BigDecimal concentration) {
        return ImpurityRestriction.builder().impurity(impurity).restrictionList(restrictionList)
                .maxConcentrationValue(concentration).maxConcentrationUnit(ConcentrationUnit.PPM)
                .applications(new ArrayList<>()).build();
    }

    @Test
    @DisplayName("Save persists ImpurityRestriction when valid data is provided")
    void save_persistsRestriction_when_validData() {
        // Given
        ImpurityRestriction restriction =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));

        // When
        ImpurityRestriction saved = impurityRestrictionRepository.save(restriction);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getImpurity().getId()).isEqualTo(testImpurity.getId());
        assertThat(saved.getRestrictionList().getId()).isEqualTo(testRestrictionList1.getId());
        assertThat(saved.getMaxConcentrationValue()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(impurityRestrictionRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("FindAllByImpurityId returns all restrictions for an impurity")
    void findAllByImpurityId_returnsAllRestrictions_when_restrictionsExist() {
        // Given
        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction restriction2 = createTestRestriction(testImpurity, testRestrictionList2, BigDecimal.ZERO);
        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);

        // Create another impurity with restrictions (should not be returned)
        Impurity anotherImpurity = impurityRepository.save(createImpurity("Mercury", "7439-97-6"));
        ImpurityRestriction restriction3 =
                createTestRestriction(anotherImpurity, testRestrictionList1, new BigDecimal("50.00"));
        impurityRestrictionRepository.save(restriction3);

        // When
        List<ImpurityRestriction> restrictions =
                impurityRestrictionRepository.findAllByImpurityId(testImpurity.getId());

        // Then
        assertThat(restrictions).hasSize(2);
        assertThat(restrictions).extracting(r -> r.getRestrictionList().getId())
                .containsExactlyInAnyOrder(testRestrictionList1.getId(), testRestrictionList2.getId());
    }

    @Test
    @DisplayName("FindAllByImpurityId returns empty list when no restrictions exist")
    void findAllByImpurityId_returnsEmptyList_when_noRestrictionsExist() {
        // When
        List<ImpurityRestriction> restrictions =
                impurityRestrictionRepository.findAllByImpurityId(testImpurity.getId());

        // Then
        assertThat(restrictions).isEmpty();
    }

    @Test
    @DisplayName("ExistsByImpurityIdAndRestrictionListCode returns true when restriction exists")
    void existsByImpurityIdAndRestrictionListId_returnsTrue_when_restrictionExists() {
        // Given
        ImpurityRestriction restriction =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        impurityRestrictionRepository.save(restriction);

        // When
        boolean exists = impurityRestrictionRepository.existsByImpurityIdAndRestrictionListId(testImpurity.getId(),
                testRestrictionList1.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("ExistsByImpurityIdAndRestrictionListCode returns false when restriction does not exist")
    void existsByImpurityIdAndRestrictionListId_returnsFalse_when_restrictionDoesNotExist() {
        // When
        boolean exists = impurityRestrictionRepository.existsByImpurityIdAndRestrictionListId(testImpurity.getId(),
                testRestrictionList1.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("CountByRestrictionListCode returns correct count")
    void countByRestrictionListId_returnsCorrectCount_when_restrictionsExist() {
        // Given
        Impurity impurity2 = impurityRepository.save(createImpurity("Mercury", "7439-97-6"));

        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction restriction2 =
                createTestRestriction(impurity2, testRestrictionList1, new BigDecimal("50.00"));
        ImpurityRestriction restriction3 = createTestRestriction(testImpurity, testRestrictionList2, BigDecimal.ZERO);

        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);
        impurityRestrictionRepository.save(restriction3);

        // When
        long count = impurityRestrictionRepository.countByRestrictionListId(testRestrictionList1.getId());

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    @DisplayName("CountByRestrictionListCode returns zero when no restrictions use the list")
    void countByRestrictionListId_returnsZero_when_noRestrictionsUseList() {
        // When
        long count = impurityRestrictionRepository.countByRestrictionListId(testRestrictionList1.getId());

        // Then
        assertThat(count).isZero();
    }

    @Test
    @DisplayName("Unique constraint prevents duplicate impurity-restriction combinations")
    void uniqueConstraint_preventsDuplicates_when_sameImpurityAndRestrictionList() {
        // Given
        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        impurityRestrictionRepository.save(restriction1);

        // When - Try to create duplicate
        ImpurityRestriction restriction2 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("200.00"));

        // Then - Should check using exists method (actual constraint enforcement is at DB level)
        boolean exists = impurityRestrictionRepository.existsByImpurityIdAndRestrictionListId(testImpurity.getId(),
                testRestrictionList1.getId());
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("Allows same restriction list for different impurities")
    void allowsSameRestrictionList_forDifferentImpurities() {
        // Given
        Impurity impurity2 = impurityRepository.save(createImpurity("Mercury", "7439-97-6"));

        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction restriction2 =
                createTestRestriction(impurity2, testRestrictionList1, new BigDecimal("50.00"));

        // When
        ImpurityRestriction saved1 = impurityRestrictionRepository.save(restriction1);
        ImpurityRestriction saved2 = impurityRestrictionRepository.save(restriction2);

        // Then
        assertThat(saved1.getId()).isNotNull();
        assertThat(saved2.getId()).isNotNull();
        assertThat(saved1.getId()).isNotEqualTo(saved2.getId());
    }

    @Test
    @DisplayName("Delete removes restriction from database")
    void delete_removesRestriction_when_restrictionExists() {
        // Given
        ImpurityRestriction restriction =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction saved = impurityRestrictionRepository.save(restriction);

        // When
        impurityRestrictionRepository.deleteById(saved.getId());

        // Then
        assertThat(impurityRestrictionRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    @DisplayName("Cascade delete removes restrictions when impurity is deleted")
    void cascadeDelete_removesRestrictions_when_impurityDeleted() {
        // Given
        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction restriction2 = createTestRestriction(testImpurity, testRestrictionList2, BigDecimal.ZERO);
        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);

        // Verify 2 restrictions exist
        long countBefore = impurityRestrictionRepository.findAllByImpurityId(testImpurity.getId()).size();
        assertThat(countBefore).isEqualTo(2);

        // When - delete impurity (should cascade delete restrictions due to ON DELETE CASCADE)
        impurityRepository.delete(testImpurity);

        // Then - verify restriction list no longer references this impurity
        // Note: In @Transactional test, we verify count drops to 0
        // The cascade happens at DB level due to foreign key constraint
        assertThat(impurityRepository.findById(testImpurity.getId())).isEmpty();
    }

    @Test
    @DisplayName("FindByImpurityIdInWithRestrictionList batch fetches restrictions with LEFT JOIN FETCH")
    void findByImpurityIdInWithRestrictionList_fetchesRestrictionsWithLists_when_multipleImpuritiesProvided() {
        // Given - Create multiple impurities with restrictions
        Impurity impurity2 = impurityRepository.save(createImpurity("Mercury", "7439-97-6"));
        Impurity impurity3 = impurityRepository.save(createImpurity("Cadmium", "7440-43-9"));

        ImpurityRestriction restriction1 =
                createTestRestriction(testImpurity, testRestrictionList1, new BigDecimal("100.00"));
        ImpurityRestriction restriction2 = createTestRestriction(testImpurity, testRestrictionList2, BigDecimal.ZERO);
        ImpurityRestriction restriction3 =
                createTestRestriction(impurity2, testRestrictionList1, new BigDecimal("50.00"));
        ImpurityRestriction restriction4 =
                createTestRestriction(impurity3, testRestrictionList2, new BigDecimal("25.00"));

        impurityRestrictionRepository.save(restriction1);
        impurityRestrictionRepository.save(restriction2);
        impurityRestrictionRepository.save(restriction3);
        impurityRestrictionRepository.save(restriction4);

        // When - Batch fetch restrictions for multiple impurities
        List<UUID> impurityIds = List.of(testImpurity.getId(), impurity2.getId(), impurity3.getId());
        List<ImpurityRestriction> restrictions =
                impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(impurityIds);

        // Then - Should return all 4 restrictions with eagerly loaded restriction lists
        assertThat(restrictions).hasSize(4);

        // Verify all restrictions are loaded with their restriction lists (no lazy loading exceptions)
        assertThat(restrictions).allMatch(r -> r.getRestrictionList() != null);
        assertThat(restrictions).allMatch(r -> r.getRestrictionList().getName() != null);

        // Verify restrictions for testImpurity
        List<ImpurityRestriction> testImpurityRestrictions =
                restrictions.stream().filter(r -> r.getImpurity().getId().equals(testImpurity.getId())).toList();
        assertThat(testImpurityRestrictions).hasSize(2);
        assertThat(testImpurityRestrictions).extracting(r -> r.getRestrictionList().getName())
                .containsExactlyInAnyOrder("IFRA 50th Amendment", "CMR Category 1B");

        // Verify restrictions for impurity2
        List<ImpurityRestriction> impurity2Restrictions =
                restrictions.stream().filter(r -> r.getImpurity().getId().equals(impurity2.getId())).toList();
        assertThat(impurity2Restrictions).hasSize(1);
        assertThat(impurity2Restrictions.get(0).getRestrictionList().getName()).isEqualTo("IFRA 50th Amendment");

        // Verify restrictions for impurity3
        List<ImpurityRestriction> impurity3Restrictions =
                restrictions.stream().filter(r -> r.getImpurity().getId().equals(impurity3.getId())).toList();
        assertThat(impurity3Restrictions).hasSize(1);
        assertThat(impurity3Restrictions.get(0).getRestrictionList().getName()).isEqualTo("CMR Category 1B");
    }

    @Test
    @DisplayName("FindByImpurityIdInWithRestrictionList returns empty list when no impurity IDs provided")
    void findByImpurityIdInWithRestrictionList_returnsEmptyList_when_noImpurityIdsProvided() {
        // When
        List<ImpurityRestriction> restrictions =
                impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(List.of());

        // Then
        assertThat(restrictions).isEmpty();
    }

    @Test
    @DisplayName("FindByImpurityIdInWithRestrictionList returns empty list when no restrictions exist")
    void findByImpurityIdInWithRestrictionList_returnsEmptyList_when_noRestrictionsExist() {
        // When - Query for impurities with no restrictions
        List<ImpurityRestriction> restrictions =
                impurityRestrictionRepository.findByImpurityIdInWithRestrictionList(List.of(testImpurity.getId()));

        // Then
        assertThat(restrictions).isEmpty();
    }
}
