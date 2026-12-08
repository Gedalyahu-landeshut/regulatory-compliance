package com.genericsoftware.regplatform.core.repository.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.inci.InciSearchCriteria;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.substance.SubstanceAliasTypeRepository;
import com.genericsoftware.regplatform.core.repository.specification.InciSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("InciRepository Tests")
public abstract class InciRepositoryIT {

    @Autowired
    protected InciRepository inciRepository;

    @Autowired
    protected SubstanceRepository substanceRepository;

    @Autowired
    protected SubstanceAliasRepository substanceAliasRepository;

    @Autowired
    protected SubstanceAliasTypeRepository aliasTypeRepository;

    protected Inci createTestInci(String name) {
        return Inci.builder().name(name).annexReference("Ref").usMonograph("Mono").euInventorySource("EU")
                .usInventorySource("US").comment("A comment").build();
    }

    @Test
    @DisplayName("Save persists INCI when valid data is provided")
    void save_persistsInci_when_validData() {
        // Given
        Inci inci = createTestInci("TEST_INCI");

        // When
        Inci saved = inciRepository.save(inci);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(inciRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("findByName returns INCI when name exists")
    void findByName_returnsInci_when_nameExists() {
        // Given
        Inci inci = createTestInci("FIND_ME");
        inciRepository.save(inci);

        // When
        Inci found = inciRepository.findByName("FIND_ME").orElse(null);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("FIND_ME");
    }

    @Test
    @DisplayName("existsByName returns true when name exists")
    void existsByName_returnsTrue_when_nameExists() {
        // Given
        Inci inci = createTestInci("EXISTS");
        inciRepository.save(inci);

        // When
        boolean exists = inciRepository.existsByNameIgnoreCase("EXISTS");

        // Then
        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("isUsedInSubstances returns false when INCI not used in any Substance")
    void isUsedInSubstances_returnsFalse_when_inciNotUsed() {
        // Given
        Inci inci = createTestInci("UNUSED");
        Inci saved = inciRepository.save(inci);

        // When
        boolean isUsed = inciRepository.isUsedInSubstances(saved.getId());

        // Then
        assertThat(isUsed).isFalse();
    }

    @Test
    @DisplayName("isUsedInSubstances returns true when INCI used as euName in Substance")
    void isUsedInSubstances_returnsTrue_when_usedAsEuName() {
        // Given
        Inci euInci = createTestInci("EU_INCI");
        Inci usInci = createTestInci("US_INCI");
        Inci savedEu = inciRepository.save(euInci);
        Inci savedUs = inciRepository.save(usInci);

        substanceRepository.save(Substance.builder().euName(savedEu).usName(savedUs).allergens26(false).build());

        // When
        boolean isUsed = inciRepository.isUsedInSubstances(savedEu.getId());

        // Then
        assertThat(isUsed).isTrue();
    }

    @Test
    @DisplayName("isUsedInSubstances returns true when INCI used as usName in Substance")
    void isUsedInSubstances_returnsTrue_when_usedAsUsName() {
        // Given
        Inci euInci = createTestInci("EU_INCI");
        Inci usInci = createTestInci("US_INCI");
        Inci savedEu = inciRepository.save(euInci);
        Inci savedUs = inciRepository.save(usInci);

        substanceRepository.save(Substance.builder().euName(savedEu).usName(savedUs).allergens26(false).build());

        // When
        boolean isUsed = inciRepository.isUsedInSubstances(savedUs.getId());

        // Then
        assertThat(isUsed).isTrue();
    }

    @Test
    @DisplayName("isUsedInSubstanceAliases returns false when INCI name not used in any SubstanceAlias")
    void isUsedInSubstanceAliases_returnsFalse_when_notUsed() {
        // Given
        Inci inci = createTestInci("UNUSED_ALIAS");
        Inci savedInci = inciRepository.save(inci);

        // When
        boolean isUsed = inciRepository.isUsedInSubstanceAliases(savedInci.getId());

        // Then
        assertThat(isUsed).isFalse();
    }

    @Test
    @DisplayName("isUsedInSubstanceAliases returns true when INCI name used in SubstanceAlias")
    void isUsedInSubstanceAliases_returnsTrue_when_used() {
        // Given
        Inci euInci = createTestInci("EU_ALIAS");
        Inci usInci = createTestInci("US_ALIAS");
        Inci savedEu = inciRepository.save(euInci);
        Inci savedUs = inciRepository.save(usInci);

        Substance substance = substanceRepository
                .save(Substance.builder().euName(savedEu).usName(savedUs).allergens26(false).build());

        SubstanceAliasType aliasType = aliasTypeRepository.save(SubstanceAliasType.builder().name("SYNONYM").build());

        Inci aliasInci = createTestInci("ALIAS_INCI");
        Inci savedAliasInci = inciRepository.save(aliasInci);

        substanceAliasRepository
                .save(SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(savedAliasInci).build());

        // When
        boolean isUsed = inciRepository.isUsedInSubstanceAliases(savedAliasInci.getId());

        // Then
        assertThat(isUsed).isTrue();
    }

    // ============ Filter Specification Tests ============

    @Test
    @DisplayName("byUsInventorySource filters INCI by US inventory source")
    void byUsInventorySource_filtersResults_when_sourceMatches() {
        // Given
        inciRepository.save(Inci.builder().name("FDA_1").usInventorySource("FDA Approved List").build());
        inciRepository.save(Inci.builder().name("FDA_2").usInventorySource("FDA-Registered").build());
        inciRepository.save(Inci.builder().name("SUPPLIER").usInventorySource("Supplier List").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.of("FDA"), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(2);
        assertThat(results.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("byUsInventorySource is case-insensitive")
    void byUsInventorySource_matchesCaseInsensitive_when_differentCases() {
        // Given
        inciRepository.save(Inci.builder().name("FDA_UPPER").usInventorySource("FDA APPROVED").build());
        inciRepository.save(Inci.builder().name("FDA_LOWER").usInventorySource("fda list").build());
        inciRepository.save(Inci.builder().name("NO_MATCH").usInventorySource("Supplier").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.of("fda"), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("byUsInventorySource returns empty page when no matches")
    void byUsInventorySource_returnsEmptyPage_when_noMatches() {
        // Given
        inciRepository.save(Inci.builder().name("TEST").usInventorySource("FDA List").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.empty(),
                Optional.empty(), Optional.of("NonExistent"), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).isEmpty();
        assertThat(results.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("byEuInventorySource filters INCI by EU inventory source")
    void byEuInventorySource_filtersResults_when_sourceMatches() {
        // Given
        inciRepository.save(Inci.builder().name("ECHA_1").euInventorySource("ECHA Registered").build());
        inciRepository.save(Inci.builder().name("ECHA_2").euInventorySource("ECHA Listed").build());
        inciRepository.save(Inci.builder().name("EU_APPROVED").euInventorySource("EU Approved").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("ECHA")));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(2);
        assertThat(results.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("byEuInventorySource is case-insensitive")
    void byEuInventorySource_matchesCaseInsensitive_when_differentCases() {
        // Given
        inciRepository.save(Inci.builder().name("ECHA_UPPER").euInventorySource("ECHA REGISTERED").build());
        inciRepository.save(Inci.builder().name("ECHA_LOWER").euInventorySource("echa list").build());
        inciRepository.save(Inci.builder().name("NO_MATCH").euInventorySource("Other").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of("echa")));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("byEuInventorySource returns empty page when no matches")
    void byEuInventorySource_returnsEmptyPage_when_noMatches() {
        // Given
        inciRepository.save(Inci.builder().name("TEST").euInventorySource("ECHA Registered").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.of("NonExistent")));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).isEmpty();
        assertThat(results.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("byGlobalSearch filters by name field")
    void byGlobalSearch_filtersResults_when_queryMatchesNameField() {
        // Given
        inciRepository.save(Inci.builder().name("Water").build());
        inciRepository.save(Inci.builder().name("Glycerin").build());
        inciRepository.save(Inci.builder().name("Alcohol").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("water"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getName()).isEqualTo("WATER");
    }

    @Test
    @DisplayName("byGlobalSearch filters by annexReference field")
    void byGlobalSearch_filtersResults_when_queryMatchesAnnexReferenceField() {
        // Given
        inciRepository.save(Inci.builder().name("ING1").annexReference("FDA-2024-001").build());
        inciRepository.save(Inci.builder().name("ING2").annexReference("EU-2024-002").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("FDA"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getAnnexReference()).contains("FDA");
    }

    @Test
    @DisplayName("byGlobalSearch filters by usMonograph field")
    void byGlobalSearch_filtersResults_when_queryMatchesUsMonographField() {
        // Given
        inciRepository.save(Inci.builder().name("ING1").usMonograph("FDA-Approved").build());
        inciRepository.save(Inci.builder().name("ING2").usMonograph("FDA-Registered").build());
        inciRepository.save(Inci.builder().name("ING3").usMonograph("EU-Listed").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("FDA"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("byGlobalSearch filters by euInventorySource field")
    void byGlobalSearch_filtersResults_when_queryMatchesEuInventorySourceField() {
        // Given
        inciRepository.save(Inci.builder().name("ING1").euInventorySource("ECHA Registered").build());
        inciRepository.save(Inci.builder().name("ING2").euInventorySource("EU Listed").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("ECHA"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getEuInventorySource()).contains("ECHA");
    }

    @Test
    @DisplayName("byGlobalSearch filters by usInventorySource field")
    void byGlobalSearch_filtersResults_when_queryMatchesUsInventorySourceField() {
        // Given
        inciRepository.save(Inci.builder().name("ING1").usInventorySource("FDA Approved").build());
        inciRepository.save(Inci.builder().name("ING2").usInventorySource("Supplier List").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("FDA"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getUsInventorySource()).contains("FDA");
    }

    @Test
    @DisplayName("byGlobalSearch filters by comment field")
    void byGlobalSearch_filtersResults_when_queryMatchesCommentField() {
        // Given
        inciRepository.save(Inci.builder().name("ING1").comment("Water-based solvent").build());
        inciRepository.save(Inci.builder().name("ING2").comment("Oil-based ingredient").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.of("water"),
                Optional.of(TextSearchOperator.CONTAINS), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(1);
        assertThat(results.getContent().get(0).getComment()).contains("Water");
    }

    @Test
    @DisplayName("byGlobalSearch matches across multiple fields")
    void byGlobalSearch_filtersResults_when_queryMatchesMultipleFields() {
        // Given
        inciRepository.save(Inci.builder().name("ING1_FDA").build());
        inciRepository.save(Inci.builder().name("ING2").usMonograph("FDA-Registered").build());
        inciRepository.save(Inci.builder().name("ING3").usInventorySource("FDA List").build());
        inciRepository.save(Inci.builder().name("ING4").euInventorySource("FDA Related").build());
        inciRepository.save(Inci.builder().name("ING5").comment("Contains FDA reference").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.of("FDA"),
                Optional.of(TextSearchOperator.CONTAINS), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(5);
    }

    @Test
    @DisplayName("byGlobalSearch is case-insensitive")
    void byGlobalSearch_matchesCaseInsensitive_when_differentCases() {
        // Given
        inciRepository.save(Inci.builder().name("GLYCERIN").build());
        inciRepository.save(Inci.builder().name("glycerin_lower").build());
        inciRepository.save(Inci.builder().name("Glycerin_mixed").build());
        inciRepository.save(Inci.builder().name("Alcohol").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(
                new InciSearchCriteria(Optional.of("GLYCERIN"), Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(3);
    }

    @Test
    @DisplayName("byGlobalSearch returns empty page when no matches")
    void byGlobalSearch_returnsEmptyPage_when_noMatches() {
        // Given
        inciRepository.save(Inci.builder().name("Water").build());
        Pageable pageable = PageRequest.of(0, 20);

        // When
        Specification<Inci> spec =
                InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.of("NonExistentQuery"),
                        Optional.empty(), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).isEmpty();
        assertThat(results.getTotalElements()).isZero();
    }

    @Test
    @DisplayName("byGlobalSearch supports pagination")
    void byGlobalSearch_supportsPagination_when_pagingParametersProvided() {
        // Given
        for (int i = 0; i < 25; i++) {
            inciRepository.save(Inci.builder().name("Ingredient_" + i).comment("Contains water").build());
        }
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Specification<Inci> spec = InciSpecification.bySearchCriteria(new InciSearchCriteria(Optional.of("water"),
                Optional.of(TextSearchOperator.CONTAINS), Optional.empty(), Optional.empty()));
        Page<Inci> results = inciRepository.findAll(spec, pageable);

        // Then
        assertThat(results.getContent()).hasSize(10);
        assertThat(results.getTotalElements()).isEqualTo(25);
        assertThat(results.getNumber()).isZero();
        assertThat(results.getSize()).isEqualTo(10);
    }
}
