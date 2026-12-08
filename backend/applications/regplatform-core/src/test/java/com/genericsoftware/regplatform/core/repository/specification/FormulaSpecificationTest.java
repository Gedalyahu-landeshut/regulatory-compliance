package com.genericsoftware.regplatform.core.repository.specification;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the {@code ORDER BY} that {@link FormulaSpecification} builds for a creation-time sort (MP-702).
 *
 * <p>
 * These assert the SHAPE of the order: which terms, in which sequence and direction. That shape is what makes the order
 * total (undated rows last, ties broken by the unique, non-null {@code code}) and identical to
 * {@link FormulaRepository#findLatestByVariantIdIn}. They do not execute SQL, so they cannot prove how a given database
 * renders the {@code CASE} rank - that is the job of a database-backed test.
 *
 * @see FormulaSpecification
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
class FormulaSpecificationTest {

    /** The rank literal the specification gives an undated formula; must sort after {@link #DATED_RANK}. */
    private static final int UNDATED_RANK = 1;

    /** The rank literal the specification gives a dated formula. */
    private static final int DATED_RANK = 0;

    /**
     * Exactly what {@code findLatestByVariantIdIn} orders by within one Variant, whitespace-normalised, built from the
     * same rank literals the specification is stubbed with below.
     */
    private static final String LATEST_FORMULA_ORDER = "CASE WHEN f.createdDate IS NULL THEN " + UNDATED_RANK + " ELSE "
            + DATED_RANK + " END, f.createdDate DESC, f.code DESC";

    private static final FormulaSearchCriteria NO_FILTERS =
            new FormulaSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                    Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());

    @Mock
    private Root<Formula> root;

    @Mock
    private CriteriaQuery<Object> query;

    @Mock
    private CriteriaBuilder criteriaBuilder;

    @Mock
    private Path<Object> createdDate;

    @Mock
    private Path<Object> code;

    @Mock
    private Path<Object> name;

    @Mock
    private Predicate createdDateIsNull;

    @Mock
    private Expression<Integer> undatedLiteral;

    @Mock
    private Expression<Integer> datedLiteral;

    @Mock
    private CriteriaBuilder.Case<Integer> rankCase;

    @Mock
    private Expression<Integer> rank;

    @Mock
    private Order rankAscending;

    @Mock
    private Order createdDateDescending;

    @Mock
    private Order createdDateAscending;

    @Mock
    private Order codeDescending;

    @Mock
    private Order codeAscending;

    @Mock
    private Order nameAscending;

    @Captor
    private ArgumentCaptor<List<Order>> orderCaptor;

    @Test
    @DisplayName("Newest first orders undated last, then createdDate DESC, then code DESC - the latest-formula order")
    void orderBy_ranksUndatedLastThenNewestThenHighestCode_when_sortedByCreatedDateDescending() {
        // Given
        givenFormulaQuery();
        givenUndatedRank();
        when(criteriaBuilder.desc(createdDate)).thenReturn(createdDateDescending);
        givenCode();
        when(criteriaBuilder.desc(code)).thenReturn(codeDescending);

        // When
        applySort(Sort.by(Sort.Direction.DESC, "createdDate"));

        // Then - AC1/AC3/AC4: a total order, term for term the one findLatestByVariantIdIn uses within a Variant
        verify(query).orderBy(orderCaptor.capture());
        assertThat(orderCaptor.getValue()).containsExactly(rankAscending, createdDateDescending, codeDescending);
    }

    @Test
    @DisplayName("The undated rank is CASE WHEN createdDate IS NULL THEN 1 ELSE 0 END, ascending, so undated is last")
    void orderBy_putsUndatedFormulasAfterDatedOnes_when_sortedByCreatedDateDescending() {
        // Given
        givenFormulaQuery();
        givenUndatedRank();
        when(criteriaBuilder.desc(createdDate)).thenReturn(createdDateDescending);
        givenCode();
        when(criteriaBuilder.desc(code)).thenReturn(codeDescending);

        // When
        applySort(Sort.by(Sort.Direction.DESC, "createdDate"));

        // Then - AC2: NULL createdDate gets the HIGHER rank and the rank is ascending, so it sorts after every dated
        // formula instead of following PostgreSQL's NULLS FIRST default for DESC
        assertThat(UNDATED_RANK).isGreaterThan(DATED_RANK);
        verify(criteriaBuilder).isNull(createdDate);
        verify(rankCase).when(createdDateIsNull, undatedLiteral);
        verify(rankCase).otherwise(datedLiteral);
        verify(criteriaBuilder).asc(rank);
        verify(criteriaBuilder, never()).desc(rank);
    }

    @Test
    @DisplayName("The search's newest-first order is the very ORDER BY of findLatestByVariantIdIn (after variant.id)")
    void orderBy_matchesLatestFormulaQuery_when_sortedByCreatedDateDescending() throws NoSuchMethodException {
        // Given - the per-Variant ordering the Variants list uses to pick its "latest formula"
        String jpql = FormulaRepository.class.getMethod("findLatestByVariantIdIn", Collection.class)
                .getAnnotation(Query.class).value();
        String orderBy = jpql.substring(jpql.indexOf("ORDER BY") + "ORDER BY".length()).replaceAll("\\s+", " ").trim();

        // Then - AC3: after grouping by variant, the latest-formula query ranks by exactly the three terms the first
        // test asserts the search emits, with the same rank literals. If either side changes, both must change.
        assertThat(orderBy).isEqualTo("f.variant.id, " + LATEST_FORMULA_ORDER);
    }

    @Test
    @DisplayName("Oldest first keeps undated last and breaks ties by code ascending")
    void orderBy_ranksUndatedLastThenOldestThenLowestCode_when_sortedByCreatedDateAscending() {
        // Given
        givenFormulaQuery();
        givenUndatedRank();
        when(criteriaBuilder.asc(createdDate)).thenReturn(createdDateAscending);
        givenCode();
        when(criteriaBuilder.asc(code)).thenReturn(codeAscending);

        // When
        applySort(Sort.by(Sort.Direction.ASC, "createdDate"));

        // Then - the tiebreak follows the createdDate direction; the undated rank stays ascending
        verify(query).orderBy(orderCaptor.capture());
        assertThat(orderCaptor.getValue()).containsExactly(rankAscending, createdDateAscending, codeAscending);
    }

    @Test
    @DisplayName("A further requested key keeps its place; the code tiebreak is appended after it")
    void orderBy_appendsCodeTiebreakAfterEveryRequestedKey_when_createdDateIsFollowedByAnotherKey() {
        // Given
        givenFormulaQuery();
        givenUndatedRank();
        when(criteriaBuilder.desc(createdDate)).thenReturn(createdDateDescending);
        doReturn(name).when(root).get("name");
        when(criteriaBuilder.asc(name)).thenReturn(nameAscending);
        givenCode();
        when(criteriaBuilder.desc(code)).thenReturn(codeDescending);

        // When
        applySort(Sort.by(Sort.Order.desc("createdDate"), Sort.Order.asc("name")));

        // Then
        verify(query).orderBy(orderCaptor.capture());
        assertThat(orderCaptor.getValue()).containsExactly(rankAscending, createdDateDescending, nameAscending,
                codeDescending);
    }

    @Test
    @DisplayName("Another sort key gets neither the undated rank nor the code tiebreak")
    void orderBy_addsNoRankOrTiebreak_when_sortedByAnotherKey() {
        // Given
        givenFormulaQuery();
        doReturn(name).when(root).get("name");
        when(criteriaBuilder.asc(name)).thenReturn(nameAscending);

        // When
        applySort(Sort.by(Sort.Direction.ASC, "name"));

        // Then - other keys' behaviour is out of scope and unchanged
        verify(query).orderBy(orderCaptor.capture());
        assertThat(orderCaptor.getValue()).containsExactly(nameAscending);
        verify(criteriaBuilder, never()).selectCase();
        verify(root, never()).get("code");
    }

    @Test
    @DisplayName("The count query stays unordered even for a creation-time sort")
    void orderBy_isSkipped_when_queryIsTheCountQuery() {
        // Given - Spring Data's count query selects a Long, not a Formula
        doReturn(Long.class).when(query).getResultType();

        // When
        applySort(Sort.by(Sort.Direction.DESC, "createdDate"));

        // Then
        verify(query, never()).orderBy(anyList());
        verify(criteriaBuilder, never()).selectCase();
    }

    private void applySort(Sort sort) {
        FormulaSpecification.bySearchCriteria(NO_FILTERS, sort).toPredicate(root, query, criteriaBuilder);
    }

    private void givenFormulaQuery() {
        doReturn(Formula.class).when(query).getResultType();
    }

    private void givenUndatedRank() {
        doReturn(createdDate).when(root).get("createdDate");
        when(criteriaBuilder.isNull(createdDate)).thenReturn(createdDateIsNull);
        when(criteriaBuilder.literal(UNDATED_RANK)).thenReturn(undatedLiteral);
        when(criteriaBuilder.literal(DATED_RANK)).thenReturn(datedLiteral);
        doReturn(rankCase).when(criteriaBuilder).selectCase();
        when(rankCase.when(createdDateIsNull, undatedLiteral)).thenReturn(rankCase);
        when(rankCase.otherwise(datedLiteral)).thenReturn(rank);
        when(criteriaBuilder.asc(rank)).thenReturn(rankAscending);
    }

    private void givenCode() {
        doReturn(code).when(root).get("code");
    }
}
