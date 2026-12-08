package com.genericsoftware.regplatform.core.repository.inventory.substance;

import static org.assertj.core.api.Assertions.*;

import com.genericsoftware.regplatform.core.domain.inventory.*;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestriction;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceRestrictionType;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.Country;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUse;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceApplicationAndUseCategory;
import com.genericsoftware.regplatform.core.dto.inventory.substance.restriction.SubstanceRestrictionSearchCriteria;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceApplicationAndUseRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.CountryRepository;
import com.genericsoftware.regplatform.core.repository.specification.RegulatoryRestrictionSpecification;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

/**
 * Abstract base class for SubstanceRestrictionRepository integration tests.
 *
 * <p>
 * Contains all repository test logic. Concrete implementations configure H2 or Postgres profiles. Tests verify CRUD
 * operations, custom query methods, relationships, specifications, and database constraints. Transaction management
 * provided by @DataJpaTest in concrete implementations.
 *
 * @since 1.0
 */
@DisplayName("SubstanceRestrictionRepository Integration Tests")
public abstract class SubstanceRestrictionRepositoryIT {

    @Autowired
    protected SubstanceRestrictionRepository restrictionRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    @Autowired
    protected CountryRepository countryRepository;

    @Autowired
    protected SubstanceApplicationAndUseRepository substanceApplicationAndUseRepository;

    @Autowired
    protected SubstanceClassAssignmentRepository classRepository;

    protected Substance testSubstance;
    protected Country testCountry;
    protected SubstanceApplicationAndUse testSubstanceApplicationAndUse1;
    protected SubstanceApplicationAndUse testSubstanceApplicationAndUse2;

    @BeforeEach
    void setUp() {
        restrictionRepository.deleteAll();
        classRepository.deleteAll();
        substanceRepository.deleteAll();
        inciRepository.deleteAll();
        countryRepository.deleteAll();
        substanceApplicationAndUseRepository.deleteAll();

        // Create test substance
        Inci euInci = inciRepository.save(Inci.builder().name("PHENOXYETHANOL").build());
        Inci usInci = inciRepository.save(Inci.builder().name("PHENOXYETHANOL_US").build());

        testSubstance = new Substance();
        testSubstance.setEuName(euInci);
        testSubstance.setUsName(usInci);
        testSubstance = substanceRepository.save(testSubstance);

        // Create test country
        testCountry = Country.builder().code("EU").name("European Union").region("Europe").build();
        testCountry = countryRepository.save(testCountry);

        // Create test substanceApplicationsAndUses
        testSubstanceApplicationAndUse1 = SubstanceApplicationAndUse.builder().name("Lips Test")
                .category(SubstanceApplicationAndUseCategory.TARGET_AREA).description("Lip products").build();
        testSubstanceApplicationAndUse1 = substanceApplicationAndUseRepository.save(testSubstanceApplicationAndUse1);

        testSubstanceApplicationAndUse2 = SubstanceApplicationAndUse.builder().name("General Case Test")
                .category(SubstanceApplicationAndUseCategory.OTHER).description("General use").build();
        testSubstanceApplicationAndUse2 = substanceApplicationAndUseRepository.save(testSubstanceApplicationAndUse2);
    }

    @Nested
    @DisplayName("Save Operations")
    class SaveOperations {

        @Test
        @DisplayName("Save persists restriction when valid data provided")
        void save_persistsRestriction_when_validDataProvided() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));

            // When
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // Then
            assertThat(saved.getId()).isNotNull();
            assertThat(saved.getSubstance().getId()).isEqualTo(testSubstance.getId());
            assertThat(saved.getCountry().getCode()).isEqualTo("EU");
            assertThat(saved.getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.REGULATED);
            assertThat(saved.getMaximumPercentage()).isEqualByComparingTo(new BigDecimal("1.000000"));
            assertThat(saved.getSubstanceApplicationsAndUses()).hasSize(1);
        }

        @Test
        @DisplayName("Save persists restriction with multiple substanceApplicationsAndUses")
        void save_persistsRestriction_when_multipleApplicationsProvided() {
            // Given
            SubstanceRestriction restriction =
                    createValidRestriction(testSubstance, testCountry, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse1, testSubstanceApplicationAndUse2),
                            LocalDate.of(2024, 1, 15));

            // When
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // Then
            assertThat(saved.getSubstanceApplicationsAndUses()).hasSize(2);
            assertThat(saved.getSubstanceApplicationsAndUses()).extracting(SubstanceApplicationAndUse::getName)
                    .containsExactlyInAnyOrder("Lips Test", "General Case Test");
        }

        @Test
        @DisplayName("Save updates existing restriction when ID matches")
        void save_updatesExistingRestriction_when_idMatches() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);
            UUID originalId = saved.getId();

            // When
            saved.setSubstanceRestrictionType(SubstanceRestrictionType.FORBIDDEN);
            saved.setMaximumPercentage(new BigDecimal("0.500000"));
            saved.setObservations("Updated observation");
            SubstanceRestriction updated = restrictionRepository.save(saved);

            // Then
            assertThat(updated.getId()).isEqualTo(originalId);
            assertThat(updated.getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.FORBIDDEN);
            assertThat(updated.getMaximumPercentage()).isEqualByComparingTo(new BigDecimal("0.500000"));
            assertThat(updated.getObservations()).isEqualTo("Updated observation");
        }
    }

    @Nested
    @DisplayName("Find Operations")
    class FindOperations {

        @Test
        @DisplayName("Find by ID returns restriction when exists")
        void findById_returnsRestriction_when_exists() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("2.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            Optional<SubstanceRestriction> found = restrictionRepository.findById(saved.getId());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.REGULATED);
            assertThat(found.get().getSubstance().getId()).isEqualTo(testSubstance.getId());
        }

        @Test
        @DisplayName("Find by ID returns empty when not exists")
        void findById_returnsEmpty_when_notExists() {
            // Given
            UUID nonExistentId = UUID.randomUUID();

            // When
            Optional<SubstanceRestriction> found = restrictionRepository.findById(nonExistentId);

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Find by ID and substance ID returns restriction when both match")
        void findByIdAndSubstanceId_returnsRestriction_when_bothMatch() {
            // Given
            SubstanceRestriction restriction =
                    createValidRestriction(testSubstance, testCountry, SubstanceRestrictionType.LISTED, null,
                            List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            Optional<SubstanceRestriction> found =
                    restrictionRepository.findByIdAndSubstanceId(saved.getId(), testSubstance.getId());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo(saved.getId());
            assertThat(found.get().getSubstance().getId()).isEqualTo(testSubstance.getId());
        }

        @Test
        @DisplayName("Find by ID and substance ID returns empty when substance mismatch")
        void findByIdAndSubstanceId_returnsEmpty_when_substanceMismatch() {
            // Given
            SubstanceRestriction restriction =
                    createValidRestriction(testSubstance, testCountry, SubstanceRestrictionType.LISTED, null,
                            List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            Optional<SubstanceRestriction> found =
                    restrictionRepository.findByIdAndSubstanceId(saved.getId(), UUID.randomUUID());

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Find by substance ID returns all restrictions for substance")
        void findBySubstanceId_returnsAllRestrictions_when_substanceExists() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            Country country2 = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(country2);

            restrictionRepository
                    .save(createValidRestriction(testSubstance, country2, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<SubstanceRestriction> found = restrictionRepository.findBySubstanceId(testSubstance.getId(), pageable);

            // Then
            assertThat(found.getContent()).hasSize(2);
            assertThat(found.getContent()).allMatch(r -> r.getSubstance().getId().equals(testSubstance.getId()));
        }

        @Test
        @DisplayName("Find by substance ID returns empty page when no restrictions")
        void findBySubstanceId_returnsEmptyPage_when_noRestrictions() {
            // Given
            Pageable pageable = PageRequest.of(0, 10);

            // When
            Page<SubstanceRestriction> found = restrictionRepository.findBySubstanceId(testSubstance.getId(), pageable);

            // Then
            assertThat(found.getContent()).isEmpty();
            assertThat(found.getTotalElements()).isZero();
        }

        @Test
        @DisplayName("Find by substance ID respects pagination")
        void findBySubstanceId_respectsPagination_when_multipleRestrictionsExist() {
            // Given
            for (int i = 0; i < 5; i++) {
                Country country = Country.builder().code("C" + i).name("Country " + i).region("Region").build();
                countryRepository.save(country);
                restrictionRepository.save(createValidRestriction(testSubstance, country,
                        SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                        List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));
            }

            Pageable pageable = PageRequest.of(0, 3, Sort.by("id"));

            // When
            Page<SubstanceRestriction> found = restrictionRepository.findBySubstanceId(testSubstance.getId(), pageable);

            // Then
            assertThat(found.getContent()).hasSize(3);
            assertThat(found.getTotalElements()).isEqualTo(5);
            assertThat(found.getTotalPages()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Find Potential Duplicate Operations")
    class FindPotentialDuplicateOperations {

        @Test
        @DisplayName("Find potential duplicate returns match when exists")
        void findPotentialDuplicate_returnsMatch_when_exists() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            restrictionRepository.save(restriction);

            // When
            Optional<SubstanceRestriction> found = restrictionRepository.findPotentialDuplicate(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, null);

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getSubstance().getId()).isEqualTo(testSubstance.getId());
            assertThat(found.get().getCountry().getCode()).isEqualTo("EU");
            assertThat(found.get().getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.REGULATED);
        }

        @Test
        @DisplayName("Find potential duplicate returns empty when no match")
        void findPotentialDuplicate_returnsEmpty_when_noMatch() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            restrictionRepository.save(restriction);

            // When - Different restriction type
            Optional<SubstanceRestriction> found = restrictionRepository.findPotentialDuplicate(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.FORBIDDEN, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, null);

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Find potential duplicate excludes specified ID")
        void findPotentialDuplicate_excludesSpecifiedId_when_excludeIdProvided() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When - Exclude the saved restriction ID
            Optional<SubstanceRestriction> found = restrictionRepository.findPotentialDuplicate(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, saved.getId());

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Find potential duplicate finds other matching restriction when exclude ID provided")
        void findPotentialDuplicate_findsOtherMatch_when_excludeIdProvided() {
            // Given
            SubstanceRestriction restriction1 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved1 = restrictionRepository.save(restriction1);

            SubstanceRestriction restriction2 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved2 = restrictionRepository.save(restriction2);

            // When - Exclude first restriction, should find second
            Optional<SubstanceRestriction> found = restrictionRepository.findPotentialDuplicate(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, saved1.getId());

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getId()).isEqualTo(saved2.getId());
        }

        @Test
        @DisplayName("Find all potential duplicates returns all matches when multiple exist")
        void findAllPotentialDuplicates_returnsAllMatches_when_multipleExist() {
            // Given
            SubstanceRestriction restriction1 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved1 = restrictionRepository.save(restriction1);

            SubstanceRestriction restriction2 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved2 = restrictionRepository.save(restriction2);

            // When - Find all duplicates
            List<SubstanceRestriction> found = restrictionRepository.findAllPotentialDuplicates(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, null);

            // Then
            assertThat(found).hasSize(2);
            assertThat(found).extracting(SubstanceRestriction::getId).containsExactlyInAnyOrder(saved1.getId(),
                    saved2.getId());
        }

        @Test
        @DisplayName("Find all potential duplicates returns empty list when no matches")
        void findAllPotentialDuplicates_returnsEmptyList_when_noMatches() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            restrictionRepository.save(restriction);

            // When - Different restriction type
            List<SubstanceRestriction> found = restrictionRepository.findAllPotentialDuplicates(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.FORBIDDEN, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, null);

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Find all potential duplicates excludes specified ID")
        void findAllPotentialDuplicates_excludesSpecifiedId_when_excludeIdProvided() {
            // Given
            SubstanceRestriction restriction1 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved1 = restrictionRepository.save(restriction1);

            SubstanceRestriction restriction2 = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved2 = restrictionRepository.save(restriction2);

            // When - Exclude first restriction
            List<SubstanceRestriction> found = restrictionRepository.findAllPotentialDuplicates(testSubstance.getId(),
                    "EU", SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"), "Test observation", null,
                    null, null, LocalDate.of(2024, 1, 15), null, null, null, null, null, saved1.getId());

            // Then - Should only find second restriction
            assertThat(found).hasSize(1);
            assertThat(found.get(0).getId()).isEqualTo(saved2.getId());
        }
    }

    @Nested
    @DisplayName("Exists Operations")
    class ExistsOperations {

        @Test
        @DisplayName("Exists by ID and substance ID returns true when both match")
        void existsByIdAndSubstanceId_returnsTrue_when_bothMatch() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            boolean exists = restrictionRepository.existsByIdAndSubstanceId(saved.getId(), testSubstance.getId());

            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Exists by ID and substance ID returns false when substance mismatch")
        void existsByIdAndSubstanceId_returnsFalse_when_substanceMismatch() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            boolean exists = restrictionRepository.existsByIdAndSubstanceId(saved.getId(), UUID.randomUUID());

            // Then
            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("Exists by ID and substance ID returns false when ID not exists")
        void existsByIdAndSubstanceId_returnsFalse_when_idNotExists() {
            // When
            boolean exists = restrictionRepository.existsByIdAndSubstanceId(UUID.randomUUID(), testSubstance.getId());

            // Then
            assertThat(exists).isFalse();
        }
    }

    @Nested
    @DisplayName("Delete Operations")
    class DeleteOperations {

        @Test
        @DisplayName("Delete by ID removes restriction when exists")
        void deleteById_removesRestriction_when_exists() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When
            restrictionRepository.deleteById(saved.getId());

            // Then
            assertThat(restrictionRepository.findById(saved.getId())).isEmpty();
        }

        @Test
        @DisplayName("Delete all removes all restrictions")
        void deleteAll_removesAllRestrictions_when_called() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            Country country2 = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(country2);

            restrictionRepository
                    .save(createValidRestriction(testSubstance, country2, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            // When
            restrictionRepository.deleteAll();

            // Then
            assertThat(restrictionRepository.findAll()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Specification Operations")
    class SpecificationOperations {

        @Test
        @DisplayName("Find all with specification filters by country code")
        void findAll_filtersByCountryCode_when_specificationProvided() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            Country usCountry = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(usCountry);

            restrictionRepository
                    .save(createValidRestriction(testSubstance, usCountry, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            SubstanceRestrictionSearchCriteria criteria =
                    new SubstanceRestrictionSearchCriteria(Optional.of("EU"), Optional.empty());
            Specification<SubstanceRestriction> spec = RegulatoryRestrictionSpecification.bySearchCriteria(criteria);

            // When
            List<SubstanceRestriction> results = restrictionRepository.findAll(spec);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getCountry().getCode()).isEqualTo("EU");
        }

        @Test
        @DisplayName("Find all with specification filters by restriction type")
        void findAll_filtersByRestrictionType_when_specificationProvided() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            Country usCountry = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(usCountry);

            restrictionRepository
                    .save(createValidRestriction(testSubstance, usCountry, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            SubstanceRestrictionSearchCriteria criteria = new SubstanceRestrictionSearchCriteria(Optional.empty(),
                    Optional.of(SubstanceRestrictionType.FORBIDDEN));
            Specification<SubstanceRestriction> spec = RegulatoryRestrictionSpecification.bySearchCriteria(criteria);

            // When
            List<SubstanceRestriction> results = restrictionRepository.findAll(spec);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.FORBIDDEN);
        }

        @Test
        @DisplayName("Find all with specification combines multiple criteria")
        void findAll_combinesMultipleCriteria_when_specificationProvided() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            restrictionRepository
                    .save(createValidRestriction(testSubstance, testCountry, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            Country usCountry = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(usCountry);

            restrictionRepository.save(createValidRestriction(testSubstance, usCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("2.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            SubstanceRestrictionSearchCriteria criteria = new SubstanceRestrictionSearchCriteria(Optional.of("EU"),
                    Optional.of(SubstanceRestrictionType.REGULATED));
            Specification<SubstanceRestriction> spec = RegulatoryRestrictionSpecification.bySearchCriteria(criteria);

            // When
            List<SubstanceRestriction> results = restrictionRepository.findAll(spec);

            // Then
            assertThat(results).hasSize(1);
            assertThat(results.get(0).getCountry().getCode()).isEqualTo("EU");
            assertThat(results.get(0).getSubstanceRestrictionType()).isEqualTo(SubstanceRestrictionType.REGULATED);
        }

        @Test
        @DisplayName("Find all with specification and pagination returns page")
        void findAll_returnsPage_when_specificationAndPaginationProvided() {
            // Given
            for (int i = 0; i < 5; i++) {
                Country country = Country.builder().code("EU" + i).name("EU Country " + i).region("Europe").build();
                countryRepository.save(country);
                restrictionRepository.save(createValidRestriction(testSubstance, country,
                        SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                        List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));
            }

            SubstanceRestrictionSearchCriteria criteria = new SubstanceRestrictionSearchCriteria(Optional.empty(),
                    Optional.of(SubstanceRestrictionType.REGULATED));
            Specification<SubstanceRestriction> spec = RegulatoryRestrictionSpecification.bySearchCriteria(criteria);
            Pageable pageable = PageRequest.of(0, 3, Sort.by("id"));

            // When
            Page<SubstanceRestriction> page = restrictionRepository.findAll(spec, pageable);

            // Then
            assertThat(page.getTotalElements()).isEqualTo(5);
            assertThat(page.getTotalPages()).isEqualTo(2);
            assertThat(page.getContent()).hasSize(3);
        }
    }

    @Nested
    @DisplayName("Relationship Operations")
    class RelationshipOperations {

        @Test
        @DisplayName("Save persists with ManyToOne country relationship")
        void save_persistsWithManyToOneCountry_when_restrictionSaved() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));

            // When
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // Then
            assertThat(saved.getCountry()).isNotNull();
            assertThat(saved.getCountry().getCode()).isEqualTo("EU");
            assertThat(saved.getCountry().getName()).isEqualTo("European Union");
        }

        @Test
        @DisplayName("Save persists with ManyToOne substance relationship")
        void save_persistsWithManyToOneSubstance_when_restrictionSaved() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));

            // When
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // Then
            assertThat(saved.getSubstance()).isNotNull();
            assertThat(saved.getSubstance().getId()).isEqualTo(testSubstance.getId());
        }

        @Test
        @DisplayName("Save persists with ManyToMany substanceApplicationsAndUses")
        void save_persistsWithManyToManyApplications_when_multipleApplicationsProvided() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1, testSubstanceApplicationAndUse2),
                    LocalDate.of(2024, 1, 15));

            // When
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // Then - Verify within same transaction
            assertThat(saved.getSubstanceApplicationsAndUses()).hasSize(2);
            assertThat(saved.getSubstanceApplicationsAndUses()).extracting(SubstanceApplicationAndUse::getId)
                    .containsExactlyInAnyOrder(testSubstanceApplicationAndUse1.getId(),
                            testSubstanceApplicationAndUse2.getId());
        }

        @Test
        @DisplayName("Update substanceApplicationsAndUses persists changes")
        void update_persistsApplicationChanges_when_applicationsModified() {
            // Given
            SubstanceRestriction restriction = createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15));
            SubstanceRestriction saved = restrictionRepository.save(restriction);

            // When - Change substanceApplicationsAndUses and save
            saved.setSubstanceApplicationsAndUses(List.of(testSubstanceApplicationAndUse2));
            SubstanceRestriction updated = restrictionRepository.save(saved);

            // Then - Verify within same transaction
            assertThat(updated.getSubstanceApplicationsAndUses()).hasSize(1);
            assertThat(updated.getSubstanceApplicationsAndUses()).extracting(SubstanceApplicationAndUse::getId)
                    .containsExactly(testSubstanceApplicationAndUse2.getId());
        }
    }

    @Nested
    @DisplayName("Count Operations")
    class CountOperations {

        @Test
        @DisplayName("Count returns total number of restrictions")
        void count_returnsTotalNumber_when_called() {
            // Given
            restrictionRepository.save(createValidRestriction(testSubstance, testCountry,
                    SubstanceRestrictionType.REGULATED, new BigDecimal("1.000000"),
                    List.of(testSubstanceApplicationAndUse1), LocalDate.of(2024, 1, 15)));

            Country usCountry = Country.builder().code("US").name("United States").region("North America").build();
            countryRepository.save(usCountry);

            restrictionRepository
                    .save(createValidRestriction(testSubstance, usCountry, SubstanceRestrictionType.FORBIDDEN, null,
                            List.of(testSubstanceApplicationAndUse2), LocalDate.of(2024, 1, 15)));

            // When
            long count = restrictionRepository.count();

            // Then
            assertThat(count).isEqualTo(2);
        }

        @Test
        @DisplayName("Count returns zero when no restrictions exist")
        void count_returnsZero_when_noRestrictionsExist() {
            // When
            long count = restrictionRepository.count();

            // Then
            assertThat(count).isZero();
        }
    }

    // Helper method to createProductType valid test restriction
    private SubstanceRestriction createValidRestriction(Substance substance, Country country,
            SubstanceRestrictionType substanceRestrictionType, BigDecimal maximumPercentage,
            List<SubstanceApplicationAndUse> substanceApplicationsAndUses, LocalDate dateOfRevision) {
        return SubstanceRestriction.builder().substance(substance).country(country)
                .substanceRestrictionType(substanceRestrictionType).maximumPercentage(maximumPercentage)
                .substanceApplicationsAndUses(substanceApplicationsAndUses).observations("Test observation")
                .dateOfRevision(dateOfRevision).build();
    }
}
