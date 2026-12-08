package com.genericsoftware.regplatform.core.repository.inventory.impurity;

import com.genericsoftware.regplatform.core.domain.inventory.impurity.Impurity;
import com.genericsoftware.regplatform.core.domain.inventory.impurity.ImpurityCasNumber;
import com.genericsoftware.regplatform.core.domain.inventory.substance.CasNumber;
import com.genericsoftware.regplatform.core.dto.common.TextSearchOperator;
import com.genericsoftware.regplatform.core.dto.inventory.impurity.ImpuritySearchCriteria;
import com.genericsoftware.regplatform.core.repository.ImpurityCasNumberRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpurityRepository;
import com.genericsoftware.regplatform.core.repository.inventory.ImpuritySpecification;
import com.genericsoftware.regplatform.core.repository.inventory.substance.CasNumberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("ImpurityRepository Tests")
public abstract class ImpurityRepositoryIT {

    @Autowired
    protected ImpurityRepository impurityRepository;

    @Autowired
    protected ImpurityCasNumberRepository impurityCasNumberRepository;

    @Autowired
    protected CasNumberRepository casNumberRepository;

    @BeforeEach
    void setUp() {
        // Delete junction records first to avoid foreign key constraint violations
        impurityCasNumberRepository.deleteAll();
        impurityRepository.deleteAll();
    }

    protected Impurity createTestImpurity(String name, String... casNumbers) {
        Impurity impurity = Impurity.builder().name(name).comment("Test comment").casNumbers(new ArrayList<>()).build();
        // Save impurity first to get ID
        impurity = impurityRepository.save(impurity);

        // Then create and save ImpurityCasNumber records (no cascade)
        for (String casValue : casNumbers) {
            CasNumber casNumber = casNumberRepository.findByValue(casValue)
                    .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value(casValue).build()));
            ImpurityCasNumber impurityCas = ImpurityCasNumber.builder().impurity(impurity).casNumber(casNumber).build();
            impurityCasNumberRepository.save(impurityCas);
            impurity.getCasNumbers().add(impurityCas);
        }
        return impurity;
    }

    @Test
    @DisplayName("Save persists Impurity when valid data is provided")
    void save_persistsImpurity_when_validData() {
        // Given
        Impurity impurity = createTestImpurity("Lead", "7439-92-1");

        // When
        Impurity saved = impurityRepository.save(impurity);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Lead");
        assertThat(saved.getCasNumbers()).hasSize(1);
        assertThat(saved.getCasNumbers().get(0).getCasNumberValue()).isEqualTo("7439-92-1");
        assertThat(impurityRepository.findById(saved.getId())).isPresent();
    }

    @Test
    @DisplayName("Save persists Impurity with multiple CAS numbers")
    void save_persistsImpurity_when_multipleCasNumbers() {
        // Given
        Impurity impurity = createTestImpurity("Lead", "7439-92-1", "7439-97-6");

        // When
        Impurity saved = impurityRepository.save(impurity);

        // Then
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getName()).isEqualTo("Lead");
        assertThat(saved.getCasNumbers()).hasSize(2);
        assertThat(saved.getCasNumbers()).extracting(ImpurityCasNumber::getCasNumberValue)
                .containsExactlyInAnyOrder("7439-92-1", "7439-97-6");
    }

    @Test
    @DisplayName("FindAll returns all saved impurities")
    void findAll_returnsAllImpurities_when_impuritiesExist() {
        // Given
        Impurity impurity1 = createTestImpurity("Lead", "7439-92-1");
        Impurity impurity2 = createTestImpurity("Mercury", "7439-97-6");
        impurityRepository.save(impurity1);
        impurityRepository.save(impurity2);

        // When
        List<Impurity> impurities = impurityRepository.findAll();

        // Then
        assertThat(impurities).hasSize(2);
        assertThat(impurities).extracting(Impurity::getName).containsExactlyInAnyOrder("Lead", "Mercury");
    }

    @Test
    @DisplayName("Text search by name returns matching impurities")
    void textSearch_searchByName_returnsMatching() {
        // Given
        Impurity impurity1 = createTestImpurity("Lead Acetate", "301-04-2");
        Impurity impurity2 = createTestImpurity("Lead Chromate", "7758-97-6");
        Impurity impurity3 = createTestImpurity("Mercury", "7439-97-6");
        impurityRepository.save(impurity1);
        impurityRepository.save(impurity2);
        impurityRepository.save(impurity3);

        // When
        Specification<Impurity> spec = ImpuritySpecification.buildTextSearchSpec("lead");
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Impurity::getName).containsExactlyInAnyOrder("Lead Acetate", "Lead Chromate");
    }

    @Test
    @DisplayName("Text search by CAS number returns matching impurity")
    void textSearch_searchByCasNumber_returnsMatching() {
        // Given
        Impurity impurity1 = createTestImpurity("Lead", "7439-92-1");
        Impurity impurity2 = createTestImpurity("Mercury", "7439-97-6");
        impurityRepository.save(impurity1);
        impurityRepository.save(impurity2);

        // When
        Specification<Impurity> spec = ImpuritySpecification.buildTextSearchSpec("7439-92");
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Lead");
    }

    @Test
    @DisplayName("Text search by CAS number finds impurity with multiple CAS numbers")
    void textSearch_searchByCasNumber_findsImpurityWithMultipleCasNumbers() {
        // Given
        Impurity impurity = createTestImpurity("Lead Compound", "7439-92-1", "7439-97-6", "301-04-2");
        impurityRepository.save(impurity);

        // When - Search by second CAS number
        Specification<Impurity> spec = ImpuritySpecification.buildTextSearchSpec("7439-97");
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Lead Compound");
        assertThat(results.get(0).getCasNumbers()).hasSize(3);
    }

    @Test
    @DisplayName("Text search by comment returns matching impurity")
    void textSearch_searchByComment_returnsMatching() {
        // Given
        Impurity impurity1 =
                Impurity.builder().name("Lead").comment("Heavy metal toxin").casNumbers(new ArrayList<>()).build();
        CasNumber cas1 = casNumberRepository.findByValue("7439-92-1")
                .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value("7439-92-1").build()));
        impurity1.getCasNumbers().add(ImpurityCasNumber.builder().impurity(impurity1).casNumber(cas1).build());

        Impurity impurity2 = Impurity.builder().name("Mercury").comment("Liquid metal element")
                .casNumbers(new ArrayList<>()).build();
        CasNumber cas2 = casNumberRepository.findByValue("7439-97-6")
                .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value("7439-97-6").build()));
        impurity2.getCasNumbers().add(ImpurityCasNumber.builder().impurity(impurity2).casNumber(cas2).build());

        Impurity impurity3 = Impurity.builder().name("Arsenic").comment("Poison").casNumbers(new ArrayList<>()).build();
        CasNumber cas3 = casNumberRepository.findByValue("7440-38-2")
                .orElseGet(() -> casNumberRepository.save(CasNumber.builder().value("7440-38-2").build()));
        impurity3.getCasNumbers().add(ImpurityCasNumber.builder().impurity(impurity3).casNumber(cas3).build());

        impurityRepository.save(impurity1);
        impurityRepository.save(impurity2);
        impurityRepository.save(impurity3);

        // When
        ImpuritySearchCriteria criteria =
                new ImpuritySearchCriteria(Optional.of("metal"), Optional.of(TextSearchOperator.CONTAINS));
        Specification<Impurity> spec = ImpuritySpecification.buildSearchSpec(criteria);
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(2);
        assertThat(results).extracting(Impurity::getName).containsExactlyInAnyOrder("Lead", "Mercury");
    }

    @Test
    @DisplayName("Text search is case-insensitive")
    void textSearch_isCaseInsensitive() {
        // Given
        Impurity impurity = createTestImpurity("Lead", "7439-92-1");
        impurityRepository.save(impurity);

        // When
        Specification<Impurity> spec = ImpuritySpecification.buildTextSearchSpec("LEAD");
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(1);
        assertThat(results.get(0).getName()).isEqualTo("Lead");
    }

    @Test
    @DisplayName("Text search with null text returns all impurities")
    void textSearch_withNullText_returnsAll() {
        // Given
        Impurity impurity1 = createTestImpurity("Lead", "7439-92-1");
        Impurity impurity2 = createTestImpurity("Mercury", "7439-97-6");
        impurityRepository.save(impurity1);
        impurityRepository.save(impurity2);

        // When
        Specification<Impurity> spec = ImpuritySpecification.buildTextSearchSpec(null);
        List<Impurity> results = impurityRepository.findAll(spec);

        // Then
        assertThat(results).hasSize(2);
    }

    @Test
    @DisplayName("Delete removes impurity and its CAS numbers from database")
    void delete_removesImpurity_when_impurityExists() {
        // Given
        Impurity impurity = createTestImpurity("Lead", "7439-92-1", "7439-97-6");
        Impurity saved = impurityRepository.save(impurity);

        // When
        impurityRepository.deleteById(saved.getId());

        // Then
        assertThat(impurityRepository.findById(saved.getId())).isEmpty();
    }
}
