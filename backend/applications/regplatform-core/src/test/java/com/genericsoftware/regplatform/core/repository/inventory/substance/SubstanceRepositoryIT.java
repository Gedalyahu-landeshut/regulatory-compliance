package com.genericsoftware.regplatform.core.repository.inventory.substance;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceSearchCriteria;
import com.genericsoftware.regplatform.core.repository.inventory.InciRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRestrictionRepository;
import com.genericsoftware.regplatform.core.repository.specification.SubstanceSpecification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("SubstanceRepository Tests")
public abstract class SubstanceRepositoryIT {

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected InciRepository inciRepository;

    @Autowired
    protected SubstanceRestrictionRepository substanceRestrictionRepository;

    @Autowired
    protected SubstanceClassAssignmentRepository substanceClassRepository;

    private Inci euInci;
    private Inci usInci;

    @BeforeEach
    void setUp() {
        // Delete child records first to avoid foreign key constraint violations
        substanceRestrictionRepository.deleteAll();
        substanceClassRepository.deleteAll();
        substanceRepository.deleteAll();
        inciRepository.deleteAll();
        euInci = inciRepository.save(Inci.builder().name("EU_INCI").build());
        usInci = inciRepository.save(Inci.builder().name("US_INCI").build());
    }

    protected Substance createTestSubstance() {
        return Substance.builder().euName(euInci).usName(usInci).allergens26(true).build();
    }

    @Test
    @DisplayName("Save persists Substance when valid data is provided")
    void save_persistsSubstance_when_validData() {
        // Given
        Substance substance = createTestSubstance();

        // When
        Substance saved = substanceRepository.save(substance);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(substanceRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("existsByEuNameIdAndUsNameId returns true when substance with same EU and US name combination exists")
    void existsByEuNameIdAndUsNameId_returnsTrue_when_combinationExists() {
        // Given
        Substance substance = createTestSubstance();
        substanceRepository.save(substance);

        // When
        boolean exists = substanceRepository.existsByEuNameIdAndUsNameId(euInci.getId(), usInci.getId());

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEuNameIdAndUsNameId returns false when substance with same combination does not exist")
    void existsByEuNameIdAndUsNameId_returnsFalse_when_combinationDoesNotExist() {
        // Given
        Inci anotherEuInci = inciRepository.save(Inci.builder().name("ANOTHER_EU_INCI").build());
        Inci anotherUsInci = inciRepository.save(Inci.builder().name("ANOTHER_US_INCI").build());

        // When
        boolean exists = substanceRepository.existsByEuNameIdAndUsNameId(anotherEuInci.getId(), anotherUsInci.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("existsByEuNameIdAndUsNameIdAndIdNot properly excludes the specified substance ID")
    void existsByEuNameIdAndUsNameIdAndIdNot_properlyExcludes_specifiedId() {
        // Given - Create substance1 with euInci/usInci
        Substance substance1 = createTestSubstance();
        Substance saved1 = substanceRepository.save(substance1);

        // Create additional INcIs for another substance
        Inci otherEuInci = inciRepository.save(Inci.builder().name("OTHER_EU").build());
        Inci otherUsInci = inciRepository.save(Inci.builder().name("OTHER_US").build());

        // Create substance2 with DIFFERENT eu/us names
        Substance substance2 = Substance.builder().euName(otherEuInci).usName(otherUsInci).allergens26(false).build();
        Substance saved2 = substanceRepository.save(substance2);

        // When - check if another substance (besides saved2) exists with otherEuInci/otherUsInci combination
        // This should return false because only saved2 has this combination, and we're excluding it
        boolean exists = substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(otherEuInci.getId(),
                otherUsInci.getId(), saved2.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("existsByEuNameIdAndUsNameIdAndIdNot returns false when no other substance with combination exists")
    void existsByEuNameIdAndUsNameIdAndIdNot_returnsFalse_when_noOtherSubstanceExists() {
        // Given
        Substance substance = createTestSubstance();
        Substance saved = substanceRepository.save(substance);

        // When
        boolean exists =
                substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(euInci.getId(), usInci.getId(), saved.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("existsByEuNameIdAndUsNameIdAndIdNot excludes the same substance from check")
    void existsByEuNameIdAndUsNameIdAndIdNot_excludesSameSubstance_fromCheck() {
        // Given
        Substance substance = createTestSubstance();
        Substance saved = substanceRepository.save(substance);

        // When - check for the exact same substance combination but excluding the same ID
        // should return false because we're excluding that substance itself
        boolean exists =
                substanceRepository.existsByEuNameIdAndUsNameIdAndIdNot(euInci.getId(), usInci.getId(), saved.getId());

        // Then
        assertThat(exists).isFalse();
    }

    @Test
    @DisplayName("findAll should sort by euName.name alphabetically ascending")
    void findAll_sortsByEuNameAscending() {
        // Given: Create test data with known INCI names in non-alphabetical order
        Inci inciEuC = inciRepository.save(Inci.builder().name("Cetyl Alcohol").build());
        Inci inciEuA = inciRepository.save(Inci.builder().name("Aqua").build());
        Inci inciEuB = inciRepository.save(Inci.builder().name("Butylene Glycol").build());
        Inci inciUs = inciRepository.save(Inci.builder().name("US Monograph").build());

        substanceRepository.save(Substance.builder().euName(inciEuC).usName(inciUs).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEuA).usName(inciUs).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEuB).usName(inciUs).allergens26(false).build());

        // When: Sort by euName.name ascending
        Pageable pageable = PageRequest.of(0, 10, Sort.by("euName.name").ascending());
        Page<Substance> result = substanceRepository.findAll(pageable);

        // Then: Results should be alphabetically ordered by EU INCI name
        assertThat(result.getContent()).hasSize(3).extracting(s -> s.getEuName().getName().toUpperCase())
                .containsExactly("AQUA", "BUTYLENE GLYCOL", "CETYL ALCOHOL");
    }

    @Test
    @DisplayName("findAll should sort by usName.name alphabetically descending")
    void findAll_sortsByUsNameDescending() {
        // Given: Create test data with known US monograph names
        Inci inciEu = inciRepository.save(Inci.builder().name("Water").build());
        Inci inciUsA = inciRepository.save(Inci.builder().name("US Monograph A").build());
        Inci inciUsB = inciRepository.save(Inci.builder().name("US Monograph B").build());
        Inci inciUsC = inciRepository.save(Inci.builder().name("US Monograph C").build());

        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsA).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsC).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsB).allergens26(false).build());

        // When: Sort by usName.name descending
        Pageable pageable = PageRequest.of(0, 10, Sort.by("usName.name").descending());
        Page<Substance> result = substanceRepository.findAll(pageable);

        // Then: Results should be reverse alphabetically ordered by US monograph name
        assertThat(result.getContent()).hasSize(3).extracting(s -> s.getUsName().getName().toUpperCase())
                .containsExactly("US MONOGRAPH C", "US MONOGRAPH B", "US MONOGRAPH A");
    }

    @Test
    @DisplayName("findAll should sort by multiple fields (euName.name, usName.name)")
    void findAll_sortsByMultipleFields() {
        // Given: Create substances with same EU name but different US names
        Inci inciEuA = inciRepository.save(Inci.builder().name("Aqua").build());
        Inci inciEuB = inciRepository.save(Inci.builder().name("Butylene Glycol").build());
        Inci inciUsX = inciRepository.save(Inci.builder().name("US X").build());
        Inci inciUsY = inciRepository.save(Inci.builder().name("US Y").build());

        substanceRepository.save(Substance.builder().euName(inciEuA).usName(inciUsY).allergens26(false).build()); // Aqua,
                                                                                                                  // US
                                                                                                                  // Y
        substanceRepository.save(Substance.builder().euName(inciEuA).usName(inciUsX).allergens26(false).build()); // Aqua,
                                                                                                                  // US
                                                                                                                  // X
        substanceRepository.save(Substance.builder().euName(inciEuB).usName(inciUsY).allergens26(false).build()); // Butylene
                                                                                                                  // Glycol,
                                                                                                                  // US
                                                                                                                  // Y

        // When: Sort by euName.name ascending, then usName.name ascending
        Pageable pageable =
                PageRequest.of(0, 10, Sort.by("euName.name").ascending().and(Sort.by("usName.name").ascending()));
        Page<Substance> result = substanceRepository.findAll(pageable);

        // Then: First sorted by EU name, then by US name within same EU name
        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getContent().get(0).getEuName().getName().toUpperCase()).isEqualTo("AQUA");
        assertThat(result.getContent().get(0).getUsName().getName().toUpperCase()).isEqualTo("US X"); // Aqua sorted by
                                                                                                      // US
                                                                                                      // name
        assertThat(result.getContent().get(1).getEuName().getName().toUpperCase()).isEqualTo("AQUA");
        assertThat(result.getContent().get(1).getUsName().getName().toUpperCase()).isEqualTo("US Y");
        assertThat(result.getContent().get(2).getEuName().getName().toUpperCase()).isEqualTo("BUTYLENE GLYCOL");
        assertThat(result.getContent().get(2).getUsName().getName().toUpperCase()).isEqualTo("US Y");
    }

    @Test
    @DisplayName("findAll should accept unmapped sort fields like id and allergens26")
    void findAll_acceptsUnmappedSortFields() {
        // Given: Create some test substances
        Inci inciEu1 = inciRepository.save(Inci.builder().name("Water 1").build());
        Inci inciUs1 = inciRepository.save(Inci.builder().name("US Monograph 1").build());
        Inci inciEu2 = inciRepository.save(Inci.builder().name("Water 2").build());
        Inci inciUs2 = inciRepository.save(Inci.builder().name("US Monograph 2").build());

        substanceRepository.save(Substance.builder().euName(inciEu1).usName(inciUs1).allergens26(true).build());
        substanceRepository.save(Substance.builder().euName(inciEu2).usName(inciUs2).allergens26(false).build());

        // When: Sort by unmapped fields (id, allergens26) - these should not be transformed
        Pageable pageableById = PageRequest.of(0, 10, Sort.by("id").ascending());
        Pageable pageableByAllergen = PageRequest.of(0, 10, Sort.by("allergens26").ascending());

        // Then: Queries should execute successfully without error
        Page<Substance> resultById = substanceRepository.findAll(pageableById);
        Page<Substance> resultByAllergen = substanceRepository.findAll(pageableByAllergen);

        assertThat(resultById.getContent()).hasSize(2);
        assertThat(resultByAllergen.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("search with sorting by euName.name should return alphabetically ordered results")
    void search_sortsByEuNameAscending() {
        // Given: Create test data with known INCI names in non-alphabetical order
        Inci inciEuC = inciRepository.save(Inci.builder().name("Cetyl Alcohol").build());
        Inci inciEuA = inciRepository.save(Inci.builder().name("Aqua").build());
        Inci inciEuB = inciRepository.save(Inci.builder().name("Butylene Glycol").build());
        Inci inciUs = inciRepository.save(Inci.builder().name("US Monograph").build());

        substanceRepository.save(Substance.builder().euName(inciEuC).usName(inciUs).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEuA).usName(inciUs).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEuB).usName(inciUs).allergens26(false).build());

        // When: Search with empty criteria + sort by euName.name ascending
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        Pageable pageable = PageRequest.of(0, 10, Sort.by("euName.name").ascending());
        Specification<Substance> spec = SubstanceSpecification.bySearchCriteria(criteria);
        Page<Substance> result = substanceRepository.findAll(spec, pageable);

        // Then: Results should be alphabetically ordered by EU INCI name
        assertThat(result.getContent()).hasSize(3).extracting(s -> s.getEuName().getName().toUpperCase())
                .containsExactly("AQUA", "BUTYLENE GLYCOL", "CETYL ALCOHOL");
    }

    @Test
    @DisplayName("search with sorting by usName.name should return reverse alphabetically ordered results")
    void search_sortsByUsNameDescending() {
        // Given: Create test data with known US monograph names
        Inci inciEu = inciRepository.save(Inci.builder().name("Water").build());
        Inci inciUsA = inciRepository.save(Inci.builder().name("US Monograph A").build());
        Inci inciUsB = inciRepository.save(Inci.builder().name("US Monograph B").build());
        Inci inciUsC = inciRepository.save(Inci.builder().name("US Monograph C").build());

        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsA).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsC).allergens26(false).build());
        substanceRepository.save(Substance.builder().euName(inciEu).usName(inciUsB).allergens26(false).build());

        // When: Search with empty criteria + sort by usName.name descending
        SubstanceSearchCriteria criteria = new SubstanceSearchCriteria(Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
        Pageable pageable = PageRequest.of(0, 10, Sort.by("usName.name").descending());
        Specification<Substance> spec = SubstanceSpecification.bySearchCriteria(criteria);
        Page<Substance> result = substanceRepository.findAll(spec, pageable);

        // Then: Results should be reverse alphabetically ordered by US monograph name
        assertThat(result.getContent()).hasSize(3).extracting(s -> s.getUsName().getName().toUpperCase())
                .containsExactly("US MONOGRAPH C", "US MONOGRAPH B", "US MONOGRAPH A");
    }
}
