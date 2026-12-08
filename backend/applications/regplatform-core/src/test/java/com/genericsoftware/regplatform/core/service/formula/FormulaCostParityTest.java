package com.genericsoftware.regplatform.core.service.formula;

import com.genericsoftware.regplatform.core.dto.formula.PremixTreeNodeResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.repository.formula.FormulaCostLineRow;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaCostService.CostPerKg;
import com.genericsoftware.regplatform.core.service.rawmaterial.RawMaterialSiteDataService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Holds the server's cost per kg to the formula editor's cost footer, case by case (MP-729 AC4: the variant figure must
 * EQUAL the footer's).
 *
 * <p>
 * Every expected figure in {@code cost-parity/cost-parity-cases.json} was produced by running the REAL
 * {@code estimateCost} / {@code premixLinePricePerKg} / {@code summariseComposition} of
 * {@code frontend/src/domains/formulation/features/formulas/lib/composition-math.ts} - imported as-is, nothing copied -
 * so a change to either side that makes them disagree fails here. Each case is driven through
 * {@link FormulaCostService} (exclusions, currency pick, QSP, pre-mix pricing) with its collaborators mocked from the
 * case's inputs, and the {@code Math.round} edges through {@link FormulaCostMath#jsMathRound(double)} directly.
 *
 * <p>
 * Regenerate the fixture after changing the cost rules on the client, or after adding a case, from
 * {@code backend/applications/regplatform-core} (Node 22.6 or later, no package needed):
 *
 * <pre>
 * node --experimental-strip-types --no-warnings src/test/resources/cost-parity/generate-cost-parity-fixture.mjs
 * </pre>
 *
 * @see FormulaCostMath
 * @since 1.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FormulaCostMath parity with composition-math.ts")
class FormulaCostParityTest {

    private static final String FIXTURE = "cost-parity/cost-parity-cases.json";
    private static final UUID FORMULA = UUID.fromString("00000000-0000-0000-0000-0000000000f1");
    private static final UUID SITE = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final int NODE_DEPTH = 1;
    private static final ObjectMapper JSON = new ObjectMapper();

    @Mock
    private FormulaPhaseLineRepository lineRepository;

    @Mock
    private RawMaterialSiteDataService siteDataService;

    @Mock
    private FormulaCompositionService compositionService;

    @InjectMocks
    private FormulaCostService service;

    // ── fixture ────────────────────────────────────────────────────────────────────────────────────────────────────

    private static JsonNode fixture() throws IOException {
        try (InputStream stream = FormulaCostParityTest.class.getClassLoader().getResourceAsStream(FIXTURE)) {
            assertThat(stream).as("the parity fixture must be on the test classpath at " + FIXTURE).isNotNull();
            return JSON.readTree(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    static Stream<Named<JsonNode>> cases() throws IOException {
        return elements(fixture().get("cases")).map(testCase -> Named.of(testCase.get("name").asText(), testCase));
    }

    static Stream<Named<JsonNode>> mathRoundEdges() throws IOException {
        return elements(fixture().get("mathRound")).map(edge -> Named.of("Math.round(" + edge.get("x") + ")", edge));
    }

    private static Stream<JsonNode> elements(JsonNode array) {
        return StreamSupport.stream(array.spliterator(), false);
    }

    private static BigDecimal decimal(JsonNode node) {
        return node == null || node.isNull() ? null : new BigDecimal(node.asText());
    }

    private static String text(JsonNode node) {
        return node == null || node.isNull() ? null : node.asText();
    }

    /** A stable id per fixture key, so a line and its site data meet. */
    private static UUID idOf(String key) {
        return UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));
    }

    // ── tests ──────────────────────────────────────────────────────────────────────────────────────────────────────

    @ParameterizedTest(name = "{0}")
    @MethodSource("cases")
    @DisplayName("the variant's cost per kg equals the footer's")
    void estimateCostPerKg_equalsFooterFigure_when_sameComposition(JsonNode testCase) {
        // Given
        stubCase(testCase);
        JsonNode expected = testCase.get("expected");

        // When
        CostPerKg cost = service.estimateCostPerKg(List.of(FORMULA)).get(FORMULA);

        // Then
        if (expected.get("costPerKg").isNull()) {
            assertThat(cost).isNull();
            return;
        }
        double expectedFigure = expected.get("costPerKg").doubleValue();
        assertThat(cost).isNotNull();
        assertThat(cost.amount()).isEqualTo(BigDecimal.valueOf(expectedFigure));
        assertThat(cost.currencyCode()).isEqualTo(expected.get("currencyCode").asText());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("mathRoundEdges")
    @DisplayName("jsMathRound agrees with JavaScript's Math.round")
    void jsMathRound_equalsJavaScriptMathRound_when_edgeValue(JsonNode edge) {
        double rounded = FormulaCostMath.jsMathRound(edge.get("x").doubleValue());

        // within(0.0): JSON prints JavaScript's -0 as 0, so the sign of a zero cannot be compared from the fixture.
        assertThat(rounded).isCloseTo(edge.get("expected").doubleValue(), within(0.0));
    }

    // ── stubbing: only what the case's path calls (strict stubs) ────────────────────────────────────────────────────

    private void stubCase(JsonNode testCase) {
        BigDecimal referenceWeightG = decimal(testCase.get("referenceWeightG"));
        List<FormulaCostLineRow> lines = new ArrayList<>();
        boolean hasRawMaterialLine = false;
        for (JsonNode line : testCase.get("lines")) {
            UUID rawMaterialId = line.has("material") ? idOf(line.get("material").asText()) : null;
            UUID premixId = line.has("premix") ? idOf(line.get("premix").asText()) : null;
            hasRawMaterialLine |= rawMaterialId != null;
            lines.add(new FormulaCostLineRow(FORMULA, SITE, referenceWeightG, rawMaterialId, premixId,
                    decimal(line.get("percentage")), line.get("qsp").asBoolean()));
        }
        when(lineRepository.findCostLinesByFormulaIdIn(List.of(FORMULA))).thenReturn(lines);
        if (hasRawMaterialLine) {
            when(siteDataService.findSiteData(anyList(), eq(SITE))).thenReturn(siteData(testCase.get("materials")));
        }
        if (testCase.has("premixes")) {
            stubPremixes(testCase.get("premixes"));
        }
    }

    /** The site rows of the case's materials; a material absent from the fixture has no site row at all. */
    private static List<RawmaterialSiteDataResponse> siteData(JsonNode materials) {
        List<RawmaterialSiteDataResponse> rows = new ArrayList<>();
        if (materials != null) {
            materials.fields()
                    .forEachRemaining(entry -> rows.add(new RawmaterialSiteDataResponse(idOf(entry.getKey()),
                            entry.getKey(), text(entry.getValue().get("code")), true, List.of(), null, null, null, null,
                            decimal(entry.getValue().get("price")), text(entry.getValue().get("currency")),
                            text(entry.getValue().get("unit")), null, null, List.of(), List.of())));
        }
        return rows;
    }

    private void stubPremixes(JsonNode premixes) {
        Map<UUID, List<PremixTreeNodeResponse>> nodesByPremix = new HashMap<>();
        premixes.fields().forEachRemaining(
                entry -> nodesByPremix.put(idOf(entry.getKey()), elements(entry.getValue()).map(this::node).toList()));
        when(compositionService.findPremixTreeNodes(Map.of(SITE, Set.copyOf(nodesByPremix.keySet()))))
                .thenReturn(Map.of(SITE, nodesByPremix));
    }

    /** A tree node as {@code GET /v1/formulas/{id}/premix-tree} serves it: a nested pre-mix carries no price. */
    private PremixTreeNodeResponse node(JsonNode node) {
        BigDecimal percent = decimal(node.get("percent"));
        if (node.has("children")) {
            return new PremixTreeNodeResponse(UUID.randomUUID(), NODE_DEPTH, null, UUID.randomUUID(), "Nested",
                    List.of(), percent, true, false, null, null, null, null, false, null,
                    elements(node.get("children")).map(this::node).toList());
        }
        return new PremixTreeNodeResponse(UUID.randomUUID(), NODE_DEPTH, UUID.randomUUID(), null, "Leaf", List.of(),
                percent, true, false, text(node.get("code")), decimal(node.get("price")), text(node.get("currency")),
                text(node.get("unit")), false, null, List.of());
    }
}
