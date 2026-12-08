package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AllergenCompositionResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateAllergenRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCompositionRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.shared.MainOriginRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the MP-731 percentage rule as applied by {@link AllergenCompositionService}.
 *
 * <p>
 * The allergen table is a separate entry point from the ingredient table and has its own add and update methods, so the
 * rule is exercised again here rather than trusted from {@link IngredientCompositionServiceTest} — AC4 asks for the
 * rule on <em>every</em> add and edit of a substance or an allergen.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AllergenCompositionService Unit Tests")
class AllergenCompositionServiceTest {

    @Mock
    private AllergenCompositionRepository allergenRepository;

    @Mock
    private RawMaterialCompositionRepository compositionRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private IngredientCompositionRepository ingredientRepository;

    @Mock
    private SubstanceIdentifierRepository substanceIdentifierRepository;

    @Mock
    private MainOriginRepository mainOriginRepository;

    @Mock
    private SubstanceAliasRepository aliasRepository;

    @InjectMocks
    private AllergenCompositionService allergenCompositionService;

    private static final UUID COMPOSITION_ID = UUID.randomUUID();
    private static final UUID SUBSTANCE_ID = UUID.randomUUID();
    private static final UUID ALLERGEN_ID = UUID.randomUUID();
    private static final String UPDATED_BY = "testuser";

    private static final String REQUIRED_KEY = "exception.composition.percentage.used.required";
    private static final String BELOW_MIN_KEY = "exception.composition.percentage.used.below.min";
    private static final String ABOVE_MAX_KEY = "exception.composition.percentage.used.above.max";
    private static final String RANGE_KEY = "exception.composition.invalid.percentage.range";

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on add (AC1, AC2, AC3, AC4)
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC1: adding an allergen with a min and a max but no % used is refused")
    void addAllergen_refusesWithRequiredKey_when_minAndMaxAreGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC1: adding an allergen with only a min and no % used is refused")
    void addAllergen_refusesWithRequiredKey_when_onlyMinIsGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, "2", null));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC1: adding an allergen with only a max and no % used is refused")
    void addAllergen_refusesWithRequiredKey_when_onlyMaxIsGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, null, "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: adding an allergen whose % used is below the min is refused")
    void addAllergen_refusesWithBelowMinKey_when_usedIsLowerThanMin() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("1", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: adding an allergen whose % used is above the max is refused")
    void addAllergen_refusesWithAboveMaxKey_when_usedIsGreaterThanMax() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: adding an allergen whose min is greater than its max is refused")
    void addAllergen_refusesWithRangeKey_when_minIsGreaterThanMax() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("3", "5", "2"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: adding an allergen with min <= % used <= max is accepted")
    void addAllergen_persistsEntry_when_usedIsInsideTheRange() {
        // Given
        givenCompositionAndSubstanceAreAddable();
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When
        AllergenCompositionResponse response =
                allergenCompositionService.addAllergen(COMPOSITION_ID, addRequest("3", "2", "5"), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("3");
        verify(allergenRepository).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC3: adding an allergen with no min, no max and no % used is accepted")
    void addAllergen_persistsEntry_when_noPercentageIsGivenAtAll() {
        // Given
        givenCompositionAndSubstanceAreAddable();
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When
        AllergenCompositionResponse response =
                allergenCompositionService.addAllergen(COMPOSITION_ID, addRequest(null, null, null), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isNull();
        verify(allergenRepository).save(any(AllergenComposition.class));
    }

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on edit, against the values the row will hold (AC1, AC2, AC3, AC4, AC5)
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC3/AC5: emptying all three percentages on a legacy allergen that has a min and a max but no % "
            + "used is accepted and stores three nulls")
    void updateAllergen_clearsAllThreePercentages_when_theRepairRequestEmptiesThemAll() {
        // Given - the legacy row AC5 is about: min=2, max=5, no % used
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen(null, "2", "5")));
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the user repairs the row by emptying the three percentage fields
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, updateRequest(null, null, null), UPDATED_BY);

        // Then - the row is saved holding three nulls, not refused for a breach it has just removed
        assertThat(response.percentageUsed()).isNull();
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isNull();
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
    }

    @Test
    @DisplayName("AC3/AC5: clearing the min and the max while keeping the % used is accepted and the old range does "
            + "not come back")
    void updateAllergen_clearsMinAndMax_when_theRequestEmptiesThemAndKeepsUsed() {
        // Given - stored used=3, min=2, max=5
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT keeps % used = 3 and empties the range
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, updateRequest("3", null, null), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("3");
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("3");
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
    }

    @Test
    @DisplayName("AC5: a request whose % used is above the max it submits is refused")
    void updateAllergen_refusesWithAboveMaxKey_when_requestRaisesUsedAboveTheMax() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));

        // When - the PUT resubmits the 2-5 range with % used = 7
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC5: a request whose % used is below the min it submits is refused")
    void updateAllergen_refusesWithBelowMinKey_when_requestLowersUsedBelowTheMin() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("1", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC5: a request that moves the % used inside the range it submits is accepted")
    void updateAllergen_persistsEntry_when_requestMovesUsedInsideTheRange() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT resubmits the 2-5 range with % used = 4
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, updateRequest("4", "2", "5"), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("4");
        verify(allergenRepository).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC1: a request that adds a max to an allergen with no % used is refused")
    void updateAllergen_refusesWithRequiredKey_when_requestAddsMaxToAnEntryWithoutUsed() {
        // Given - stored entry has no percentage at all
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen(null, null, null)));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest(null, null, "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: a request that lowers the max below the % used it submits is refused")
    void updateAllergen_refusesWithAboveMaxKey_when_requestLowersMaxBelowUsed() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));

        // When - the PUT lowers the max to 2.5 while keeping % used = 3
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("3", "2", "2.5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC2: a request that pushes the max below the min it submits is refused")
    void updateAllergen_refusesWithRangeKey_when_requestPushesMaxBelowTheMin() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("3", "2", "1"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC3: editing an allergen that has no percentage at all is accepted")
    void updateAllergen_persistsEntry_when_storedEntryHasNoPercentageAtAll() {
        // Given
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen(null, null, null)));
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT changes a non-percentage field only
        UpdateAllergenRequest request = new UpdateAllergenRequest(Optional.empty(), null, null, null, Optional.empty(),
                Optional.of("XX-1234567890-12-0001"), Optional.empty());
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, request, UPDATED_BY);

        // Then - the Optional component present in the request is applied, the percentages stay empty
        assertThat(response.percentageUsed()).isNull();
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getReachRegistrationNumber()).isEqualTo("XX-1234567890-12-0001");
        assertThat(captor.getValue().getPercentageUsed()).isNull();
    }

    @Test
    @DisplayName("The non-percentage components keep partial-update semantics: one the request omits is left alone")
    void updateAllergen_keepsReachRegistrationNumber_when_theRequestOmitsIt() {
        // Given - a stored row carrying a REACH number the PUT does not mention
        AllergenComposition stored = storedAllergen("3", "2", "5");
        stored.setReachRegistrationNumber("XX-0000000000-00-0000");
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(stored));
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT only resubmits the three percentages
        allergenCompositionService.updateAllergen(ALLERGEN_ID, updateRequest("4", "2", "5"), UPDATED_BY);

        // Then - the omitted Optional component is untouched, unlike the three replacement percentages
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getReachRegistrationNumber()).isEqualTo("XX-0000000000-00-0000");
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("4");
    }

    @Test
    @DisplayName("The move to the ingredient table deletes the source row and writes no allergen row")
    void updateAllergen_movesToIngredient_when_includeInMainIngredientsIsTrue() {
        // Given - the move itself is what is under test, so the request carries no percentage to breach the rule
        AllergenComposition stored = storedAllergen("3", "2", "5");
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(stored));

        // When
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, moveRequest(null, null, null), UPDATED_BY);

        // Then
        assertThat(response).isNull(); // Signal to caller for move handling
        verify(ingredientRepository).save(any(IngredientComposition.class));
        verify(allergenRepository).delete(stored);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
    }

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on the move-to-ingredient path (AC4), and the percentages the move carries
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC4: a move submitted with a min and a max but no % used is refused, and nothing is written or "
            + "deleted")
    void updateAllergen_refusesWithRequiredKey_when_moveIsSubmittedWithMinAndMaxButNoUsed() {
        // Given - the legacy shape AC5 is about: min and max set, no % used
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen(null, "2", "5")));

        // When - the PUT ticks the override toggle and resubmits the breaching range
        BusinessRuleException thrown = refusalOfUpdate(moveRequest(null, "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
        verify(allergenRepository, never()).delete(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC4: a move submitted together with a % used above the max is refused")
    void updateAllergen_refusesWithAboveMaxKey_when_moveIsSubmittedWithUsedAboveTheMax() {
        // Given - stored min=2, max=5, used=3
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(storedAllergen("3", "2", "5")));

        // When - the PUT raises the % used out of the range it submits and ticks the override toggle
        BusinessRuleException thrown = refusalOfUpdate(moveRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
        verify(allergenRepository, never()).delete(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("AC4: a move that fixes the row in the same request is accepted, and the ingredient row created "
            + "carries the edited % used, not the stored null")
    void updateAllergen_movesTheEditedPercentages_when_theRequestFixesTheRowAndMoves() {
        // Given - stored min=2, max=5, used=null
        AllergenComposition stored = storedAllergen(null, "2", "5");
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(stored));

        // When - the PUT supplies the missing % used, resubmits the range and ticks the override toggle
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, moveRequest("3", "2", "5"), UPDATED_BY);

        // Then - the row written to the ingredient table is the edited one
        assertThat(response).isNull();
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("3");
        assertThat(captor.getValue().getPercentageMin()).isEqualByComparingTo("2");
        assertThat(captor.getValue().getPercentageMax()).isEqualByComparingTo("5");
        verify(allergenRepository).delete(stored);
    }

    @Test
    @DisplayName("AC3: a move of an allergen with no percentage at all is accepted and stays empty")
    void updateAllergen_movesToIngredient_when_theEntryHasNoPercentageAtAll() {
        // Given
        AllergenComposition stored = storedAllergen(null, null, null);
        when(allergenRepository.findById(ALLERGEN_ID)).thenReturn(Optional.of(stored));

        // When
        AllergenCompositionResponse response =
                allergenCompositionService.updateAllergen(ALLERGEN_ID, moveRequest(null, null, null), UPDATED_BY);

        // Then
        assertThat(response).isNull();
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isNull();
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
        verify(allergenRepository).delete(stored);
    }

    /**
     * Stubs the lookups {@code addAllergen} performs before it reaches the percentage rule.
     */
    private void givenCompositionAndSubstanceAreAddable() {
        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.of(activeComposition()));
        when(substanceRepository.findById(SUBSTANCE_ID)).thenReturn(Optional.of(allergenSubstance()));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
        when(ingredientRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
    }

    /**
     * A stored allergen row carrying exactly the three given percentages, each {@code null} when not entered.
     */
    private AllergenComposition storedAllergen(String used, String min, String max) {
        return AllergenComposition.builder().id(ALLERGEN_ID).composition(activeComposition())
                .substance(allergenSubstance()).percentageUsed(decimal(used)).percentageMin(decimal(min))
                .percentageMax(decimal(max)).build();
    }

    private static RawMaterialComposition activeComposition() {
        return RawMaterialComposition.builder().id(COMPOSITION_ID).status(CompositionStatus.ACTIVE).versionNumber(1)
                .build();
    }

    private static Substance allergenSubstance() {
        return Substance.builder().id(SUBSTANCE_ID).euName(Inci.builder().name("Test EU Name").build())
                .usName(Inci.builder().name("Test US Name").build()).allergens26(true).build();
    }

    private static AddSubstanceRequest addRequest(String used, String min, String max) {
        return new AddSubstanceRequest(SUBSTANCE_ID, null, decimal(used), decimal(min), decimal(max), null, null, null);
    }

    /**
     * An update request carrying exactly the three given percentages, each {@code null} when the client emptied the
     * field. The three have replacement semantics, so these are the values the row will hold.
     */
    private static UpdateAllergenRequest updateRequest(String used, String min, String max) {
        return new UpdateAllergenRequest(Optional.empty(), decimal(used), decimal(min), decimal(max), Optional.empty(),
                Optional.empty(), Optional.empty());
    }

    /**
     * The same update as {@link #updateRequest}, with {@code includeInMainIngredients} ticked.
     */
    private static UpdateAllergenRequest moveRequest(String used, String min, String max) {
        return new UpdateAllergenRequest(Optional.empty(), decimal(used), decimal(min), decimal(max), Optional.empty(),
                Optional.empty(), Optional.of(true));
    }

    private BusinessRuleException refusalOfAdd(AddSubstanceRequest request) {
        return assertThrows(BusinessRuleException.class,
                () -> allergenCompositionService.addAllergen(COMPOSITION_ID, request, UPDATED_BY));
    }

    private BusinessRuleException refusalOfUpdate(UpdateAllergenRequest request) {
        return assertThrows(BusinessRuleException.class,
                () -> allergenCompositionService.updateAllergen(ALLERGEN_ID, request, UPDATED_BY));
    }

    private static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
