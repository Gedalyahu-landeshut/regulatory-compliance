package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceClassAssignment;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceClass;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.AllergenComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.IngredientComposition;
import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.RawMaterialComposition;
import com.genericsoftware.regplatform.core.domain.referencedata.shared.MainOrigin;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.AddSubstanceRequest;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.UpdateIngredientRequest;
import com.genericsoftware.regplatform.core.exception.BusinessRuleException;
import com.genericsoftware.regplatform.core.exception.DuplicateResourceException;
import com.genericsoftware.regplatform.core.exception.ResourceNotFoundException;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceRepository;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasValue;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceClassAssignmentRepository;
import com.genericsoftware.regplatform.core.dto.rawmaterial.composition.IngredientCompositionResponse;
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

import java.util.Map;
import java.util.Set;
import java.util.List;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngredientCompositionService Unit Tests")
class IngredientCompositionServiceTest {

    @Mock
    private IngredientCompositionRepository ingredientRepository;

    @Mock
    private RawMaterialCompositionRepository compositionRepository;

    @Mock
    private SubstanceRepository substanceRepository;

    @Mock
    private AllergenCompositionRepository allergenRepository;

    @Mock
    private SubstanceClassAssignmentRepository classAssignmentRepository;

    @Mock
    private SubstanceIdentifierRepository substanceIdentifierRepository;

    @Mock
    private MainOriginRepository mainOriginRepository;

    @Mock
    private SubstanceAliasRepository aliasRepository;

    @InjectMocks
    private IngredientCompositionService ingredientCompositionService;

    private static final UUID COMPOSITION_ID = UUID.randomUUID();
    private static final UUID SUBSTANCE_ID = UUID.randomUUID();
    private static final UUID INGREDIENT_ID = UUID.randomUUID();
    private static final UUID IDENTIFIER_ID = UUID.randomUUID();
    private static final UUID ORIGIN_ID = UUID.randomUUID();
    private static final String UPDATED_BY = "testuser";

    private static final String REQUIRED_KEY = "exception.composition.percentage.used.required";
    private static final String BELOW_MIN_KEY = "exception.composition.percentage.used.below.min";
    private static final String ABOVE_MAX_KEY = "exception.composition.percentage.used.above.max";
    private static final String RANGE_KEY = "exception.composition.invalid.percentage.range";

    private RawMaterialComposition createActiveComposition() {
        return RawMaterialComposition.builder().id(COMPOSITION_ID).status(CompositionStatus.ACTIVE).versionNumber(1)
                .ingredientCompositions(new ArrayList<>()).build();
    }

    private Substance createSubstance(boolean isAllergen) {
        Inci euName = Inci.builder().name("Test EU Name").build();
        Inci usName = Inci.builder().name("Test US Name").build();
        return Substance.builder().id(SUBSTANCE_ID).euName(euName).usName(usName).allergens26(isAllergen).build();
    }

    private SubstanceClassAssignment createAllergenClassAssignment() {
        SubstanceClass allergenClass = SubstanceClass.builder().build();
        allergenClass.setName("ALLERGEN");
        return SubstanceClassAssignment.builder().substanceClass(allergenClass).build();
    }

    private IngredientComposition createIngredientComposition(RawMaterialComposition composition, Substance substance) {
        SubstanceIdentifier identifier =
                SubstanceIdentifier.builder().id(IDENTIFIER_ID).substance(substance).source("Test Source").build();
        MainOrigin origin = MainOrigin.builder().id(ORIGIN_ID).build();

        IngredientComposition entity = IngredientComposition.builder().id(INGREDIENT_ID).composition(composition)
                .substance(substance).selectedIdentifier(identifier).percentageUsed(new BigDecimal("10.5"))
                .percentageMin(new BigDecimal("5.0")).percentageMax(new BigDecimal("15.0")).origins(origin)
                .reachRegistrationNumber("XX-XXXXXXXXX-XX-XXXX").build();

        entity.setCreatedBy(UPDATED_BY);
        return entity;
    }

    @Test
    @DisplayName("Should move ingredient to allergen successfully when substance is an allergen")
    void updateIngredient_movesToAllergen_when_ingredientIsAllergenAndIncludeInAllergensIsTrue() {
        // Given
        RawMaterialComposition composition = createActiveComposition();
        Substance allergenSubstance = createSubstance(true);
        IngredientComposition ingredient = createIngredientComposition(composition, allergenSubstance);
        SubstanceClassAssignment classAssignment = createAllergenClassAssignment();

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.empty(), Optional.of(true));

        AllergenComposition savedAllergen = AllergenComposition.builder().id(UUID.randomUUID()).composition(composition)
                .substance(allergenSubstance).build();

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID)).thenReturn(Optional.of(classAssignment));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
        when(allergenRepository.save(any(AllergenComposition.class))).thenReturn(savedAllergen);

        // When
        var result = ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY);

        // Then
        assertThat(result).isNull(); // Signal to caller for move handling
        verify(allergenRepository).save(any(AllergenComposition.class));
        verify(ingredientRepository).delete(ingredient);
        verify(allergenRepository, times(1)).save(any(AllergenComposition.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when moving non-allergen ingredient")
    void updateIngredient_throwsBusinessRuleException_when_substanceIsNotAllergen() {
        // Given
        RawMaterialComposition composition = createActiveComposition();
        Substance nonAllergenSubstance = createSubstance(false);
        IngredientComposition ingredient = createIngredientComposition(composition, nonAllergenSubstance);

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.empty(), Optional.of(true));

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY))
                .isInstanceOf(BusinessRuleException.class);

        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("Should throw DuplicateResourceException when allergen already exists in allergen table")
    void updateIngredient_throwsDuplicateResourceException_when_allergenAlreadyExistsInAllergenTable() {
        // Given
        RawMaterialComposition composition = createActiveComposition();
        Substance allergenSubstance = createSubstance(true);
        IngredientComposition ingredient = createIngredientComposition(composition, allergenSubstance);
        SubstanceClassAssignment classAssignment = createAllergenClassAssignment();

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.empty(), Optional.of(true));

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID)).thenReturn(Optional.of(classAssignment));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY))
                .isInstanceOf(DuplicateResourceException.class);

        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("Should throw BusinessRuleException when composition is not ACTIVE")
    void updateIngredient_throwsBusinessRuleException_when_compositionIsNotActive() {
        // Given
        RawMaterialComposition inactiveComposition = RawMaterialComposition.builder().id(COMPOSITION_ID)
                .status(CompositionStatus.DRAFT).versionNumber(1).build();
        Substance allergenSubstance = createSubstance(true);
        IngredientComposition ingredient = createIngredientComposition(inactiveComposition, allergenSubstance);

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.empty(), Optional.of(true));

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));

        // When & Then
        assertThatThrownBy(() -> ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY))
                .isInstanceOf(BusinessRuleException.class);

        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when ingredient not found")
    void updateIngredient_throwsResourceNotFoundException_when_ingredientNotFound() {
        // Given
        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.empty(), Optional.of(true));

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("Should not move to allergen when includeInAllergens is false")
    void updateIngredient_doesNotMove_when_includeInAllergensIsFalse() {
        // Given
        RawMaterialComposition composition = createActiveComposition();
        Substance allergenSubstance = createSubstance(true);
        IngredientComposition ingredient = createIngredientComposition(composition, allergenSubstance);
        SubstanceClassAssignment classAssignment = createAllergenClassAssignment();

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), new BigDecimal("12.5"), null,
                null, Optional.empty(), Optional.empty(), Optional.of(false));

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID)).thenReturn(Optional.of(classAssignment));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenReturn(ingredient);

        // When
        var result = ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY);

        // Then
        assertThat(result).isNotNull();
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
        verify(ingredientRepository).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("Should not move to allergen when includeInAllergens is not present")
    void updateIngredient_doesNotMove_when_includeInAllergensIsNotPresent() {
        // Given
        RawMaterialComposition composition = createActiveComposition();
        Substance allergenSubstance = createSubstance(true);
        IngredientComposition ingredient = createIngredientComposition(composition, allergenSubstance);
        SubstanceClassAssignment classAssignment = createAllergenClassAssignment();

        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), new BigDecimal("12.5"), null,
                null, Optional.empty(), Optional.empty(), Optional.empty());

        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(ingredient));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID)).thenReturn(Optional.of(classAssignment));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenReturn(ingredient);

        // When
        var result = ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY);

        // Then
        assertThat(result).isNotNull();
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
        verify(ingredientRepository).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("getIngredientsByComposition serves each substance's alias names from ONE batched alias query")
    void getIngredientsByComposition_servesAliasNamesFromOneQuery_when_substancesHaveAliases() {
        // Given
        UUID compositionId = UUID.randomUUID();
        UUID aliasTypeId = UUID.randomUUID();
        Substance water = substance("AQUA", "WATER");
        Substance glycerin = substance("GLYCERIN", "GLYCERIN");
        RawMaterialComposition composition =
                RawMaterialComposition.builder().id(compositionId).status(CompositionStatus.ACTIVE).build();
        List<IngredientComposition> entries = List.of(
                IngredientComposition.builder().id(UUID.randomUUID()).composition(composition).substance(water).build(),
                IngredientComposition.builder().id(UUID.randomUUID()).composition(composition).substance(glycerin)
                        .build());
        when(ingredientRepository.findByCompositionIdWithSubstance(compositionId)).thenReturn(entries);
        when(aliasRepository.findBySubstanceIdIn(Set.of(water.getId(), glycerin.getId())))
                .thenReturn(List.of(new SubstanceAliasValue(water.getId(), aliasTypeId, "EAU"),
                        new SubstanceAliasValue(glycerin.getId(), aliasTypeId, " ")));

        // When
        List<IngredientCompositionResponse> responses =
                ingredientCompositionService.getIngredientsByComposition(compositionId);

        // Then
        assertThat(responses.get(0).aliasNames()).isEqualTo(Map.of(aliasTypeId.toString(), "EAU"));
        assertThat(responses.get(1).aliasNames()).isEmpty();
        verify(aliasRepository, times(1)).findBySubstanceIdIn(Set.of(water.getId(), glycerin.getId()));
    }

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on add (AC1, AC2, AC3, AC4)
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC1: adding a substance with a min and a max but no % used is refused")
    void addIngredient_refusesWithRequiredKey_when_minAndMaxAreGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC1: adding a substance with only a min and no % used is refused")
    void addIngredient_refusesWithRequiredKey_when_onlyMinIsGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, "2", null));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC1: adding a substance with only a max and no % used is refused")
    void addIngredient_refusesWithRequiredKey_when_onlyMaxIsGivenWithoutUsed() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest(null, null, "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: adding a substance whose % used is below the min is refused")
    void addIngredient_refusesWithBelowMinKey_when_usedIsLowerThanMin() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("1", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: adding a substance whose % used is above the max is refused")
    void addIngredient_refusesWithAboveMaxKey_when_usedIsGreaterThanMax() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: adding a substance whose min is greater than its max is refused")
    void addIngredient_refusesWithRangeKey_when_minIsGreaterThanMax() {
        // Given
        givenCompositionAndSubstanceAreAddable();

        // When
        BusinessRuleException thrown = refusalOfAdd(addRequest("3", "5", "2"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: adding a substance with min <= % used <= max is accepted")
    void addIngredient_persistsEntry_when_usedIsInsideTheRange() {
        // Given
        givenCompositionAndSubstanceAreAddable();
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When
        IngredientCompositionResponse response =
                ingredientCompositionService.addIngredient(COMPOSITION_ID, addRequest("3", "2", "5"), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("3");
        verify(ingredientRepository).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC3: adding a substance with no min, no max and no % used is accepted")
    void addIngredient_persistsEntry_when_noPercentageIsGivenAtAll() {
        // Given
        givenCompositionAndSubstanceAreAddable();
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When
        IngredientCompositionResponse response =
                ingredientCompositionService.addIngredient(COMPOSITION_ID, addRequest(null, null, null), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isNull();
        verify(ingredientRepository).save(any(IngredientComposition.class));
    }

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on edit, against the values the row will hold (AC1, AC2, AC3, AC4, AC5)
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC3/AC5: emptying all three percentages on a legacy entry that has a min and a max but no % used "
            + "is accepted and stores three nulls")
    void updateIngredient_clearsAllThreePercentages_when_theRepairRequestEmptiesThemAll() {
        // Given - the legacy row AC5 is about: min=2, max=5, no % used
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient(null, "2", "5")));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the user repairs the row by emptying the three percentage fields
        IngredientCompositionResponse response = ingredientCompositionService.updateIngredient(INGREDIENT_ID,
                updateRequest(null, null, null), UPDATED_BY);

        // Then - the row is saved holding three nulls, not refused for a breach it has just removed
        assertThat(response.percentageUsed()).isNull();
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isNull();
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
    }

    @Test
    @DisplayName("AC3/AC5: clearing the min and the max while keeping the % used is accepted and the old range does "
            + "not come back")
    void updateIngredient_clearsMinAndMax_when_theRequestEmptiesThemAndKeepsUsed() {
        // Given - stored used=3, min=2, max=5
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient("3", "2", "5")));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT keeps % used = 3 and empties the range
        IngredientCompositionResponse response = ingredientCompositionService.updateIngredient(INGREDIENT_ID,
                updateRequest("3", null, null), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("3");
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("3");
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
    }

    @Test
    @DisplayName("AC5: a request whose % used is above the max it submits is refused")
    void updateIngredient_refusesWithAboveMaxKey_when_requestRaisesUsedAboveTheMax() {
        // Given - stored min=2, max=5, used=3
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient("3", "2", "5")));

        // When - the PUT resubmits the 2-5 range with % used = 7
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC5: a request whose % used is below the min it submits is refused")
    void updateIngredient_refusesWithBelowMinKey_when_requestLowersUsedBelowTheMin() {
        // Given - stored min=2, max=5, used=3
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient("3", "2", "5")));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("1", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC5: a request that moves the % used inside the range it submits is accepted")
    void updateIngredient_persistsEntry_when_requestMovesUsedInsideTheRange() {
        // Given - stored min=2, max=5, used=3
        IngredientComposition stored = storedIngredient("3", "2", "5");
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT resubmits the 2-5 range with % used = 4
        IngredientCompositionResponse response =
                ingredientCompositionService.updateIngredient(INGREDIENT_ID, updateRequest("4", "2", "5"), UPDATED_BY);

        // Then
        assertThat(response.percentageUsed()).isEqualByComparingTo("4");
        verify(ingredientRepository).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC1: a request that adds a min to an entry with no % used is refused")
    void updateIngredient_refusesWithRequiredKey_when_requestAddsMinToAnEntryWithoutUsed() {
        // Given - stored entry has no percentage at all
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient(null, null, null)));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest(null, "2", null));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: a request that raises the min above the % used it submits is refused")
    void updateIngredient_refusesWithBelowMinKey_when_requestRaisesMinAboveUsed() {
        // Given - stored min=2, max=5, used=3
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient("3", "2", "5")));

        // When - the PUT raises the min to 4 while keeping % used = 3
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("3", "4", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(BELOW_MIN_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC2: a request that pushes the min past the max it submits is refused")
    void updateIngredient_refusesWithRangeKey_when_requestPushesMinPastTheMax() {
        // Given - stored min=2, max=5, used=3
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient("3", "2", "5")));

        // When
        BusinessRuleException thrown = refusalOfUpdate(updateRequest("3", "6", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(RANGE_KEY);
        verify(ingredientRepository, never()).save(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC3: editing an entry that has no percentage at all is accepted")
    void updateIngredient_persistsEntry_when_storedEntryHasNoPercentageAtAll() {
        // Given
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(storedIngredient(null, null, null)));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT changes a non-percentage field only
        UpdateIngredientRequest request = new UpdateIngredientRequest(Optional.empty(), null, null, null,
                Optional.empty(), Optional.of("XX-1234567890-12-0001"), Optional.empty());
        IngredientCompositionResponse response =
                ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY);

        // Then - the Optional component present in the request is applied, the percentages stay empty
        assertThat(response.percentageUsed()).isNull();
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getReachRegistrationNumber()).isEqualTo("XX-1234567890-12-0001");
        assertThat(captor.getValue().getPercentageUsed()).isNull();
    }

    @Test
    @DisplayName("The non-percentage components keep partial-update semantics: one the request omits is left alone")
    void updateIngredient_keepsReachRegistrationNumber_when_theRequestOmitsIt() {
        // Given - a stored row carrying a REACH number the PUT does not mention
        IngredientComposition stored = storedIngredient("3", "2", "5");
        stored.setReachRegistrationNumber("XX-0000000000-00-0000");
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(ingredientRepository.save(any(IngredientComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT only resubmits the three percentages
        ingredientCompositionService.updateIngredient(INGREDIENT_ID, updateRequest("4", "2", "5"), UPDATED_BY);

        // Then - the omitted Optional component is untouched, unlike the three replacement percentages
        ArgumentCaptor<IngredientComposition> captor = ArgumentCaptor.forClass(IngredientComposition.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getReachRegistrationNumber()).isEqualTo("XX-0000000000-00-0000");
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("4");
    }

    // ------------------------------------------------------------------------------------------------------------
    // MP-731 - the "% used" rule on the move-to-allergen path (AC4), and the percentages the move carries
    // ------------------------------------------------------------------------------------------------------------

    @Test
    @DisplayName("AC4: a move submitted with a min and a max but no % used is refused, and nothing is written or "
            + "deleted")
    void updateIngredient_refusesWithRequiredKey_when_moveIsSubmittedWithMinAndMaxButNoUsed() {
        // Given - the legacy shape AC5 is about: min and max set, no % used
        IngredientComposition stored = storedAllergenIngredient(null, "2", "5");
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID))
                .thenReturn(Optional.of(createAllergenClassAssignment()));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);

        // When - the PUT ticks the move toggle and resubmits the breaching range
        BusinessRuleException thrown = refusalOfUpdate(moveRequest(null, "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(REQUIRED_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC4: a move submitted together with a % used above the max is refused")
    void updateIngredient_refusesWithAboveMaxKey_when_moveIsSubmittedWithUsedAboveTheMax() {
        // Given - stored min=2, max=5, used=3
        IngredientComposition stored = storedAllergenIngredient("3", "2", "5");
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID))
                .thenReturn(Optional.of(createAllergenClassAssignment()));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);

        // When - the PUT raises the % used out of the range it submits and ticks the move toggle
        BusinessRuleException thrown = refusalOfUpdate(moveRequest("7", "2", "5"));

        // Then
        assertThat(thrown.getMessageKey()).isEqualTo(ABOVE_MAX_KEY);
        verify(allergenRepository, never()).save(any(AllergenComposition.class));
        verify(ingredientRepository, never()).delete(any(IngredientComposition.class));
    }

    @Test
    @DisplayName("AC4: a move that fixes the row in the same request is accepted, and the allergen row created "
            + "carries the edited % used, not the stored null")
    void updateIngredient_movesTheEditedPercentages_when_theRequestFixesTheRowAndMoves() {
        // Given - stored min=2, max=5, used=null
        IngredientComposition stored = storedAllergenIngredient(null, "2", "5");
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID))
                .thenReturn(Optional.of(createAllergenClassAssignment()));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When - the PUT supplies the missing % used, resubmits the range and ticks the move toggle
        IngredientCompositionResponse response =
                ingredientCompositionService.updateIngredient(INGREDIENT_ID, moveRequest("3", "2", "5"), UPDATED_BY);

        // Then - the row written to the allergen table is the edited one
        assertThat(response).isNull(); // Signal to caller for move handling
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isEqualByComparingTo("3");
        assertThat(captor.getValue().getPercentageMin()).isEqualByComparingTo("2");
        assertThat(captor.getValue().getPercentageMax()).isEqualByComparingTo("5");
        verify(ingredientRepository).delete(stored);
    }

    @Test
    @DisplayName("AC3: a move of an entry with no percentage at all is accepted and stays empty")
    void updateIngredient_movesToAllergen_when_theEntryHasNoPercentageAtAll() {
        // Given
        IngredientComposition stored = storedAllergenIngredient(null, null, null);
        when(ingredientRepository.findById(INGREDIENT_ID)).thenReturn(Optional.of(stored));
        when(classAssignmentRepository.findBySubstanceId(SUBSTANCE_ID))
                .thenReturn(Optional.of(createAllergenClassAssignment()));
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
        when(allergenRepository.save(any(AllergenComposition.class))).thenAnswer(call -> call.getArgument(0));

        // When
        IngredientCompositionResponse response =
                ingredientCompositionService.updateIngredient(INGREDIENT_ID, moveRequest(null, null, null), UPDATED_BY);

        // Then
        assertThat(response).isNull();
        ArgumentCaptor<AllergenComposition> captor = ArgumentCaptor.forClass(AllergenComposition.class);
        verify(allergenRepository).save(captor.capture());
        assertThat(captor.getValue().getPercentageUsed()).isNull();
        assertThat(captor.getValue().getPercentageMin()).isNull();
        assertThat(captor.getValue().getPercentageMax()).isNull();
        verify(ingredientRepository).delete(stored);
    }

    private static Substance substance(String euName, String usName) {
        return Substance.builder().id(UUID.randomUUID()).euName(Inci.builder().name(euName).build())
                .usName(Inci.builder().name(usName).build()).build();
    }

    /**
     * Stubs the lookups {@code addIngredient} performs before it reaches the percentage rule.
     */
    private void givenCompositionAndSubstanceAreAddable() {
        when(compositionRepository.findById(COMPOSITION_ID)).thenReturn(Optional.of(createActiveComposition()));
        when(substanceRepository.findById(SUBSTANCE_ID)).thenReturn(Optional.of(createSubstance(false)));
        when(ingredientRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
        when(allergenRepository.existsByCompositionIdAndSubstanceId(COMPOSITION_ID, SUBSTANCE_ID)).thenReturn(false);
    }

    /**
     * A stored ingredient row carrying exactly the three given percentages, each {@code null} when not entered.
     */
    private IngredientComposition storedIngredient(String used, String min, String max) {
        return IngredientComposition.builder().id(INGREDIENT_ID).composition(createActiveComposition())
                .substance(createSubstance(false)).percentageUsed(decimal(used)).percentageMin(decimal(min))
                .percentageMax(decimal(max)).build();
    }

    private static AddSubstanceRequest addRequest(String used, String min, String max) {
        return new AddSubstanceRequest(SUBSTANCE_ID, null, decimal(used), decimal(min), decimal(max), null, null, null);
    }

    /**
     * An update request carrying exactly the three given percentages, each {@code null} when the client emptied the
     * field. The three have replacement semantics, so these are the values the row will hold.
     */
    private static UpdateIngredientRequest updateRequest(String used, String min, String max) {
        return new UpdateIngredientRequest(Optional.empty(), decimal(used), decimal(min), decimal(max),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    /**
     * The same update as {@link #updateRequest}, with {@code includeInAllergens} ticked.
     */
    private static UpdateIngredientRequest moveRequest(String used, String min, String max) {
        return new UpdateIngredientRequest(Optional.empty(), decimal(used), decimal(min), decimal(max),
                Optional.empty(), Optional.empty(), Optional.of(true));
    }

    /**
     * A stored ingredient row whose substance is an allergen, so the move-to-allergen path is open to it.
     */
    private IngredientComposition storedAllergenIngredient(String used, String min, String max) {
        return IngredientComposition.builder().id(INGREDIENT_ID).composition(createActiveComposition())
                .substance(createSubstance(true)).percentageUsed(decimal(used)).percentageMin(decimal(min))
                .percentageMax(decimal(max)).build();
    }

    private BusinessRuleException refusalOfAdd(AddSubstanceRequest request) {
        return assertThrows(BusinessRuleException.class,
                () -> ingredientCompositionService.addIngredient(COMPOSITION_ID, request, UPDATED_BY));
    }

    private BusinessRuleException refusalOfUpdate(UpdateIngredientRequest request) {
        return assertThrows(BusinessRuleException.class,
                () -> ingredientCompositionService.updateIngredient(INGREDIENT_ID, request, UPDATED_BY));
    }

    private static BigDecimal decimal(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
