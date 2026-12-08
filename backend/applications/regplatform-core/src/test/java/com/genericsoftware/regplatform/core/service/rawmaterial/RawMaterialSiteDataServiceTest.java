package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawMaterialOriginShareResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceCasValue;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasValue;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionName;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionInciRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCandidateRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginShareRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSiteDataRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RawMaterialSiteDataService Unit Tests")
class RawMaterialSiteDataServiceTest {

    private static final String TERM_AQ = "aq";

    @Mock
    private RawMaterialRepository rawMaterialRepository;

    @Mock
    private IngredientCompositionRepository ingredientCompositionRepository;

    @Mock
    private AllergenCompositionRepository allergenCompositionRepository;

    @Mock
    private SubstanceAliasRepository substanceAliasRepository;

    @Mock
    private SubstanceIdentifierRepository substanceIdentifierRepository;

    @Mock
    private SubstanceFunctionInventoryAssignmentRepository functionInventoryAssignmentRepository;

    @Mock
    private RawMaterialOriginRepository rawMaterialOriginRepository;

    @InjectMocks
    private RawMaterialSiteDataService service;

    private UUID siteId;

    @BeforeEach
    void setUp() {
        siteId = UUID.randomUUID();
    }

    private static RawMaterialSiteDataRow siteRow(UUID id, String name, String code) {
        return siteRow(id, name, code, null, null);
    }

    private static RawMaterialSiteDataRow siteRow(UUID id, String name, String code, String manufacturerName,
            String manufacturerSiteName) {
        return new RawMaterialSiteDataRow(id, name, code, "Brenntag", "ACTIVE", "#22C55E", new BigDecimal("12.5000"),
                "EUR", "kg", manufacturerName, manufacturerSiteName);
    }

    private void givenNoComposition(Collection<UUID> ids) {
        when(ingredientCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                .thenReturn(List.of());
        when(allergenCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                .thenReturn(List.of());
    }

    @Nested
    @DisplayName("searchFormulaCandidates")
    class SearchFormulaCandidates {

        @Test
        @DisplayName("keeps the query's ranked order")
        void searchFormulaCandidates_keepsQueryOrder_when_matchesRanked() {
            UUID first = UUID.randomUUID();
            UUID second = UUID.randomUUID();
            UUID third = UUID.randomUUID();
            when(rawMaterialRepository.findFormulaCandidates(TERM_AQ, siteId))
                    .thenReturn(List.of(new RawMaterialCandidateRow(first, "Zeta", "AQ01"),
                            new RawMaterialCandidateRow(second, "Aqua soft", null),
                            new RawMaterialCandidateRow(third, "Alpha", "PAR-AQ02")));
            List<UUID> ranked = List.of(first, second, third);
            when(rawMaterialRepository.findSiteDataRows(ranked, siteId))
                    .thenReturn(List.of(siteRow(third, "Alpha", "PAR-AQ02"), siteRow(first, "Zeta", "AQ01"),
                            siteRow(second, "Aqua soft", null)));
            givenNoComposition(ranked);

            List<RawmaterialSiteDataResponse> results = service.searchFormulaCandidates("  AQ ", siteId);

            assertThat(results).extracting(RawmaterialSiteDataResponse::rawMaterialId)
                    .containsExactlyElementsOf(ranked);
        }

        @Test
        @DisplayName("returns nothing and queries nothing for a blank term")
        void searchFormulaCandidates_returnsEmpty_when_termBlank() {
            assertThat(service.searchFormulaCandidates("   ", siteId)).isEmpty();
            assertThat(service.searchFormulaCandidates(null, siteId)).isEmpty();
            verifyNoInteractions(rawMaterialRepository);
        }

        @Test
        @DisplayName("returns every match, with no result limit")
        void searchFormulaCandidates_returnsEveryMatch_when_manyMatch() {
            List<RawMaterialCandidateRow> matches = IntStream.range(0, 12)
                    .mapToObj(i -> new RawMaterialCandidateRow(UUID.randomUUID(), "Aqua " + (char) ('a' + i), null))
                    .toList();
            when(rawMaterialRepository.findFormulaCandidates(TERM_AQ, siteId)).thenReturn(matches);
            List<UUID> expected = matches.stream().map(RawMaterialCandidateRow::rawMaterialId).toList();
            when(rawMaterialRepository.findSiteDataRows(expected, siteId)).thenReturn(List.of());

            assertThat(service.searchFormulaCandidates("aq", siteId)).isEmpty();
            verify(rawMaterialRepository).findSiteDataRows(expected, siteId);
        }

        @Test
        @DisplayName("issues no site-data query when nothing matches")
        void searchFormulaCandidates_returnsEmpty_when_noMatch() {
            when(rawMaterialRepository.findFormulaCandidates(TERM_AQ, siteId))
                    .thenReturn(List.of());

            assertThat(service.searchFormulaCandidates("aq", siteId)).isEmpty();
            verify(rawMaterialRepository, never()).findSiteDataRows(any(Collection.class), any(UUID.class));
        }
    }

    @Nested
    @DisplayName("findSiteData")
    class FindSiteData {

        @Test
        @DisplayName("aggregates ingredients and allergens by concentration with US and alias names and CAS numbers")
        void findSiteData_aggregatesInciAndCas_when_activeCompositionExists() {
            UUID rm = UUID.randomUUID();
            UUID water = UUID.randomUUID();
            UUID linalool = UUID.randomUUID();
            UUID glycerin = UUID.randomUUID();
            UUID aliasType = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Aqua", "AQ01")));
            when(ingredientCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                    .thenReturn(
                            List.of(new CompositionInciRow(rm, glycerin, "GLYCERIN", "GLYCERIN", new BigDecimal("5")),
                                    new CompositionInciRow(rm, water, "AQUA", "WATER", new BigDecimal("90"))));
            when(allergenCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                    .thenReturn(List.of(new CompositionInciRow(rm, linalool, "LINALOOL", " ", new BigDecimal("0.01"))));
            Set<UUID> substances = Set.of(water, linalool, glycerin);
            when(substanceAliasRepository.findBySubstanceIdIn(substances))
                    .thenReturn(List.of(new SubstanceAliasValue(water, aliasType, "EAU")));
            when(substanceIdentifierRepository.findCasValuesBySubstanceIdIn(substances)).thenReturn(
                    List.of(new SubstanceCasValue(water, "7732-18-5"), new SubstanceCasValue(glycerin, "56-81-5"),
                            new SubstanceCasValue(linalool, "78-70-6"), new SubstanceCasValue(water, "7732-18-5")));

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.inci()).extracting(InciEntryResponse::euName).containsExactly("AQUA", "GLYCERIN",
                    "LINALOOL");
            assertThat(response.inci().get(0).namesByType())
                    .isEqualTo(Map.of("US", "WATER", aliasType.toString(), "EAU"));
            assertThat(response.inci().get(2).namesByType()).isEmpty();
            assertThat(response.casNumber()).isEqualTo("7732-18-5, 56-81-5, 78-70-6");
            assertThat(response.compositionKnown()).isTrue();
            assertThat(response.rawMaterialSiteCode()).isEqualTo("AQ01");
            assertThat(response.unitCode()).isEqualTo("kg");
        }

        @Test
        @DisplayName("serves an empty INCI list and no CAS when there is no ACTIVE composition (AC19)")
        void findSiteData_servesEmptyInci_when_noActiveComposition() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Bare", null)));
            givenNoComposition(ids);

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.inci()).isEmpty();
            assertThat(response.casNumber()).isNull();
            assertThat(response.compositionKnown()).isTrue();
            assertThat(response.rawMaterialSiteCode()).isNull();
            verifyNoInteractions(substanceAliasRepository, substanceIdentifierRepository,
                    functionInventoryAssignmentRepository);
        }

        @Test
        @DisplayName("answers in request order, resolves duplicates once and skips unknown ids")
        void findSiteData_keepsRequestOrder_when_idsRepeatedOrUnknown() {
            UUID first = UUID.randomUUID();
            UUID second = UUID.randomUUID();
            UUID unknown = UUID.randomUUID();
            List<UUID> distinct = List.of(second, unknown, first);
            when(rawMaterialRepository.findSiteDataRows(distinct, siteId))
                    .thenReturn(List.of(siteRow(first, "First", "F1"), siteRow(second, "Second", "S1")));
            List<UUID> found = List.of(second, first);
            givenNoComposition(found);

            List<RawmaterialSiteDataResponse> results =
                    service.findSiteData(List.of(second, unknown, first, second), siteId);

            assertThat(results).extracting(RawmaterialSiteDataResponse::rawMaterialId).containsExactly(second, first);
        }

        @Test
        @DisplayName("queries nothing for an empty id list")
        void findSiteData_returnsEmpty_when_noIds() {
            assertThat(service.findSiteData(List.of(), siteId)).isEmpty();
            verify(rawMaterialRepository, never()).findSiteDataRows(any(Collection.class), any(UUID.class));
        }
    }

    @Nested
    @DisplayName("findSiteData - manufacturer, functions and origins (MP-733)")
    class ColumnData {

        private static final String HUMECTANT = "Humectant";
        private static final String SOLVENT = "Solvent";
        private static final String EMOLLIENT = "Emollient";

        @Test
        @DisplayName("serves the manufacturer and its site when both are set")
        void findSiteData_servesManufacturerAndSite_when_bothSet() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId))
                    .thenReturn(List.of(siteRow(rm, "Aqua", "AQ01", "BASF", "Ludwigshafen")));
            givenNoComposition(ids);

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.manufacturerName()).isEqualTo("BASF");
            assertThat(response.manufacturerSiteName()).isEqualTo("Ludwigshafen");
        }

        @Test
        @DisplayName("serves the manufacturer with a null site when the manufacturer has no site")
        void findSiteData_servesNullSite_when_manufacturerHasNoSite() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId))
                    .thenReturn(List.of(siteRow(rm, "Aqua", "AQ01", "BASF", null)));
            givenNoComposition(ids);

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.manufacturerName()).isEqualTo("BASF");
            assertThat(response.manufacturerSiteName()).isNull();
        }

        @Test
        @DisplayName("serves null manufacturer fields and empty functions and origins when there is nothing")
        void findSiteData_servesNullsAndEmptyLists_when_noManufacturerFunctionOrOrigin() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Bare", null)));
            givenNoComposition(ids);
            when(rawMaterialOriginRepository.findOriginSharesByRawMaterialIdIn(ids)).thenReturn(List.of());

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.manufacturerName()).isNull();
            assertThat(response.manufacturerSiteName()).isNull();
            assertThat(response.functions()).isNotNull().isEmpty();
            assertThat(response.origins()).isNotNull().isEmpty();
        }

        @Test
        @DisplayName("lists each function once, most concentrated substance first, first occurrence winning")
        void findSiteData_listsDistinctFunctionsInInciOrder_when_substancesShareAFunction() {
            UUID rm = UUID.randomUUID();
            UUID water = UUID.randomUUID();
            UUID glycerin = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Aqua", "AQ01")));
            when(ingredientCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                    .thenReturn(
                            List.of(new CompositionInciRow(rm, glycerin, "GLYCERIN", "GLYCERIN", new BigDecimal("5")),
                                    new CompositionInciRow(rm, water, "AQUA", "WATER", new BigDecimal("90"))));
            when(allergenCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE))
                    .thenReturn(List.of());
            // The query orders by name across substances; the service must re-walk them in INCI order.
            when(functionInventoryAssignmentRepository.findFunctionNamesBySubstanceIdIn(Set.of(water, glycerin)))
                    .thenReturn(List.of(new SubstanceFunctionName(glycerin, EMOLLIENT),
                            new SubstanceFunctionName(glycerin, HUMECTANT), new SubstanceFunctionName(water, HUMECTANT),
                            new SubstanceFunctionName(water, SOLVENT)));

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.functions()).containsExactly(HUMECTANT, SOLVENT, EMOLLIENT);
        }

        @Test
        @DisplayName("reads functions from the ACTIVE composition only, ignoring a non-ACTIVE one")
        void findSiteData_ignoresNonActiveComposition_when_resolvingFunctions() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Draft", "D1")));
            // The material only has a DRAFT composition, so the ACTIVE-filtered queries find nothing.
            givenNoComposition(ids);

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.functions()).isEmpty();
            verify(ingredientCompositionRepository, never()).findInciRowsByRawMaterialIdIn(ids,
                    CompositionStatus.DRAFT);
            verify(allergenCompositionRepository, never()).findInciRowsByRawMaterialIdIn(ids, CompositionStatus.DRAFT);
            verifyNoInteractions(functionInventoryAssignmentRepository);
        }

        @Test
        @DisplayName("keeps the origins' display order and serves a missing percentage as null")
        void findSiteData_keepsOriginOrderAndNullPercentage_when_originsSet() {
            UUID rm = UUID.randomUUID();
            List<UUID> ids = List.of(rm);
            when(rawMaterialRepository.findSiteDataRows(ids, siteId)).thenReturn(List.of(siteRow(rm, "Aqua", "AQ01")));
            givenNoComposition(ids);
            when(rawMaterialOriginRepository.findOriginSharesByRawMaterialIdIn(ids))
                    .thenReturn(List.of(new RawMaterialOriginShareRow(rm, "Vegetal", new BigDecimal("60.0000")),
                            new RawMaterialOriginShareRow(rm, "Mineral", null),
                            new RawMaterialOriginShareRow(rm, "Animal", new BigDecimal("40.0000"))));

            RawmaterialSiteDataResponse response = service.findSiteData(ids, siteId).get(0);

            assertThat(response.origins()).containsExactly(
                    new RawMaterialOriginShareResponse("Vegetal", new BigDecimal("60.0000")),
                    new RawMaterialOriginShareResponse("Mineral", null),
                    new RawMaterialOriginShareResponse("Animal", new BigDecimal("40.0000")));
        }

        @Test
        @DisplayName("resolves a mixed batch in one query per concern and keeps each material's data apart")
        void findSiteData_batchesEachConcernOnce_when_idsMixed() {
            UUID full = UUID.randomUUID();
            UUID bare = UUID.randomUUID();
            UUID unknown = UUID.randomUUID();
            UUID water = UUID.randomUUID();
            List<UUID> requested = List.of(bare, unknown, full);
            when(rawMaterialRepository.findSiteDataRows(requested, siteId)).thenReturn(
                    List.of(siteRow(full, "Full", "F1", "BASF", "Ludwigshafen"), siteRow(bare, "Bare", "B1")));
            List<UUID> found = List.of(bare, full);
            when(ingredientCompositionRepository.findInciRowsByRawMaterialIdIn(found, CompositionStatus.ACTIVE))
                    .thenReturn(List.of(new CompositionInciRow(full, water, "AQUA", "WATER", new BigDecimal("90"))));
            when(allergenCompositionRepository.findInciRowsByRawMaterialIdIn(found, CompositionStatus.ACTIVE))
                    .thenReturn(List.of());
            when(functionInventoryAssignmentRepository.findFunctionNamesBySubstanceIdIn(Set.of(water)))
                    .thenReturn(List.of(new SubstanceFunctionName(water, SOLVENT)));
            when(rawMaterialOriginRepository.findOriginSharesByRawMaterialIdIn(found))
                    .thenReturn(List.of(new RawMaterialOriginShareRow(full, "Mineral", new BigDecimal("100"))));

            List<RawmaterialSiteDataResponse> results = service.findSiteData(requested, siteId);

            assertThat(results).extracting(RawmaterialSiteDataResponse::rawMaterialId).containsExactly(bare, full);
            RawmaterialSiteDataResponse bareResponse = results.get(0);
            assertThat(bareResponse.manufacturerName()).isNull();
            assertThat(bareResponse.functions()).isEmpty();
            assertThat(bareResponse.origins()).isEmpty();
            RawmaterialSiteDataResponse fullResponse = results.get(1);
            assertThat(fullResponse.manufacturerName()).isEqualTo("BASF");
            assertThat(fullResponse.manufacturerSiteName()).isEqualTo("Ludwigshafen");
            assertThat(fullResponse.functions()).containsExactly(SOLVENT);
            assertThat(fullResponse.origins())
                    .containsExactly(new RawMaterialOriginShareResponse("Mineral", new BigDecimal("100")));
            verify(functionInventoryAssignmentRepository).findFunctionNamesBySubstanceIdIn(Set.of(water));
            verify(rawMaterialOriginRepository).findOriginSharesByRawMaterialIdIn(found);
        }
    }

    @Nested
    @DisplayName("RawMaterialFormulaEligibility")
    class Eligibility {

        @Test
        @DisplayName("isEligible accepts only a status ticked usable in formulas")
        void isEligible_readsFlag_when_statusPresent() {
            assertThat(RawMaterialFormulaEligibility.isEligible(true)).isTrue();
            assertThat(RawMaterialFormulaEligibility.isEligible(false)).isFalse();
        }

        @Test
        @DisplayName("isEligible refuses a raw material with no internal status (AC8)")
        void isEligible_returnsFalse_when_noStatus() {
            assertThat(RawMaterialFormulaEligibility.isEligible(null)).isFalse();
        }
    }

    @Test
    @DisplayName("searchFormulaCandidates searches with the trimmed, lower-cased term at the formula's site")
    void searchFormulaCandidates_normalisesTerm_when_searching() {
        when(rawMaterialRepository.findFormulaCandidates(anyString(), eq(siteId))).thenReturn(List.of());

        service.searchFormulaCandidates("  Gly ", siteId);

        verify(rawMaterialRepository).findFormulaCandidates("gly", siteId);
    }
}
