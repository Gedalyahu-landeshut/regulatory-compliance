package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.formula.NotIncludedLevel;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the pre-mix reference and the "Not included" pair on a composition line (MP-691).
 *
 * <p>
 * <strong>These tests do NOT exercise the migration.</strong> The {@code h2} profile sets
 * {@code spring.flyway.enabled: false} and {@code ddl-auto: create-drop}, so the schema under test is generated from
 * the entity annotations: the five named {@code CHECK} constraints, the named foreign key and the index of the MP-691
 * migration do not exist here and are deliberately not asserted - a test that claimed to verify them would pass or fail
 * for the wrong reason. What an entity-generated schema genuinely can prove is covered: the three fields map, persist
 * and reload, the level round-trips as its STRING code, a pre-mix line and a raw-material line keep their references
 * apart, and the composition query initialises the referenced formula so the mapper never lazy-loads.
 * {@code PremixLineMigrationSqlTest} guards the migration's own text; the constraints themselves are first executed by
 * Flyway at application startup.
 *
 * <p>
 * <strong>It also EXECUTES the four MP-691 query methods that are plain JPQL</strong> -
 * {@link FormulaPhaseLineRepository#findDistinctPremixFormulaIdsByFormulaId(UUID)},
 * {@link FormulaPhaseLineRepository#findFilledLineShares(java.util.Collection)},
 * {@code countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull} and
 * {@link FormulaPhaseLineRepository#clearNotIncludedLevels(UUID)}. Each case is written so that deleting the predicate
 * under test leaves the suite RED: the filled-shares case seeds empty rows (one of them carrying {@code is_qsp}) that
 * must not come back, and the clear case spans TWO formulas so the {@code formulaId} predicate has something to fail
 * on.
 *
 * <p>
 * <strong>{@code copyLines} is NOT exercised here, and cannot be.</strong> It and
 * {@code FormulaPhaseRepository#copyPhases} are native statements casting to {@code TIMESTAMPTZ}, a type alias H2 2.x
 * does not know ({@code Unknown data type: "TIMESTAMPTZ"}) - so both have been PostgreSQL-only since MP-690 wrote them,
 * independently of MP-691. {@code FormulaPhaseLineCopyLinesColumnsTest} guards its column list textually instead.
 *
 * @see FormulaPhaseLine
 * @see FormulaPhaseLineRepository
 * @since 1.0
 */
@H2IntegrationTest
@Transactional
@DisplayName("Formula line pre-mix reference and Not included (H2)")
class FormulaPhaseLinePremixH2IT {

    private static final BigDecimal EIGHT_PERCENT = new BigDecimal("8.00000");
    private static final String TYPED_LOT = "LOT-TYPED-1";

    @Autowired
    private FormulaRepository formulaRepository;

    @Autowired
    private FormulaPhaseRepository phaseRepository;

    @Autowired
    private FormulaPhaseLineRepository lineRepository;

    @Autowired
    private RawMaterialRepository rawMaterialRepository;

    @Autowired
    private VariantRepository variantRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private ProjectStatusRepository projectStatusRepository;

    @Autowired
    private RinseStatusRepository rinseStatusRepository;

    @Autowired
    private FormulaStatusRepository formulaStatusRepository;

    @Autowired
    private SiteReferenceDataRepository siteRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private EntityManager entityManager;

    private Variant variant;
    private Site site;
    private TeamMember formulator;
    private FormulaStatus development;

    /** The formula being edited - the one that consumes the pre-mix. */
    private Formula formula;

    /** The formula used as an ingredient. */
    private Formula premix;

    @BeforeEach
    void setUp() {
        site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont")).displayName("M. Dupont")
                .initials("MD").active(true).build());
        development = formulaStatus();

        Project project = projectRepository.save(Project.builder().code(unique("P")).name("Hydrating serum line")
                .projectStatus(projectStatus()).rinseStatus(rinseStatus()).build());
        variant = variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());

        formula = formulaRepository.save(formula(unique("F"), "Day cream", false));
        premix = formulaRepository.save(formula(unique("PMX"), "Preservative base", true));
    }

    @Test
    @DisplayName("a pre-mix line persists and reloads its three new values")
    void save_persistsPremixReferenceAndNotIncludedPair_when_lineIsAPremixLine() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        UUID lineId = lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.THIS_PREMIX)).getId();

        entityManager.flush();
        entityManager.clear();

        FormulaPhaseLine reloaded = lineRepository.findById(lineId).orElseThrow();
        assertThat(reloaded.getPremixFormula().getId()).isEqualTo(premix.getId());
        assertThat(reloaded.getPremixFormula().getCode()).isEqualTo(premix.getCode());
        assertThat(reloaded.getRawMaterial()).isNull();
        assertThat(reloaded.getNotIncluded()).isTrue();
        assertThat(reloaded.getNotIncludedLevel()).isEqualTo(NotIncludedLevel.THIS_PREMIX);
    }

    @Test
    @DisplayName("not_included is never null: the builder defaults it to false and no level is set")
    void save_defaultsNotIncludedToFalse_when_theBuilderDoesNotSetIt() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        UUID lineId = lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase)
                .percentage(EIGHT_PERCENT).sortOrder(0).build()).getId();

        entityManager.flush();
        entityManager.clear();

        FormulaPhaseLine reloaded = lineRepository.findById(lineId).orElseThrow();
        assertThat(reloaded.getNotIncluded()).isNotNull().isFalse();
        assertThat(reloaded.getNotIncludedLevel()).isNull();
        assertThat(reloaded.getPremixFormula()).isNull();
    }

    @Test
    @DisplayName("the level is stored as its STRING code, not as an ordinal")
    void save_storesTheLevelAsItsCode_when_aLevelIsSet() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        UUID lineId = lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.FINAL_FORMULA)).getId();

        entityManager.flush();
        entityManager.clear();

        Object stored =
                entityManager.createNativeQuery("SELECT not_included_level FROM formula_phase_line WHERE id = :id")
                        .setParameter("id", lineId).getSingleResult();
        assertThat(stored).hasToString(NotIncludedLevel.FINAL_FORMULA.name());
    }

    @Test
    @DisplayName("the composition query initialises the referenced pre-mix formula - no lazy load in the mapper")
    void findCompositionByFormulaId_initialisesThePremixFormula_when_aLineReferencesOne() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.THIS_PREMIX));

        entityManager.flush();
        entityManager.clear();

        List<FormulaPhaseLine> lines = lineRepository.findCompositionByFormulaId(formula.getId());
        entityManager.clear();

        assertThat(lines).hasSize(1);
        Formula referenced = lines.getFirst().getPremixFormula();
        assertThat(Hibernate.isInitialized(referenced)).isTrue();
        assertThat(referenced.getCode()).isEqualTo(premix.getCode());
        assertThat(referenced.getName()).isEqualTo(premix.getName());
    }

    @Test
    @DisplayName("a raw-material line keeps the empty pre-mix reference and the unticked flag beside a pre-mix line")
    void save_keepsTheTwoReferencesApart_when_bothKindsOfLineSitInOnePhase() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.THIS_PREMIX));
        RawMaterial material =
                rawMaterialRepository.save(RawMaterial.builder().commercialName(unique("Glycerin")).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).rawMaterial(material)
                .percentage(EIGHT_PERCENT).lot(TYPED_LOT).sortOrder(1).build());

        entityManager.flush();
        entityManager.clear();

        List<FormulaPhaseLine> lines = lineRepository.findCompositionByFormulaId(formula.getId());
        assertThat(lines).hasSize(2);

        FormulaPhaseLine premixLine = lines.getFirst();
        assertThat(premixLine.getPremixFormula().getId()).isEqualTo(premix.getId());
        assertThat(premixLine.getRawMaterial()).isNull();

        FormulaPhaseLine materialLine = lines.get(1);
        assertThat(materialLine.getRawMaterial().getId()).isEqualTo(material.getId());
        assertThat(materialLine.getPremixFormula()).isNull();
        assertThat(materialLine.getNotIncluded()).isFalse();
        assertThat(materialLine.getNotIncludedLevel()).isNull();
        assertThat(materialLine.getLot()).isEqualTo(TYPED_LOT);
    }

    @Test
    @DisplayName("findDistinctPremixFormulaIdsByFormulaId answers ONE id when two lines name the same pre-mix")
    void findDistinctPremixFormulaIdsByFormulaId_deduplicates_when_twoLinesNameOnePremix() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.THIS_PREMIX));
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).premixFormula(premix)
                .percentage(EIGHT_PERCENT).sortOrder(1).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).sortOrder(2).build());

        entityManager.flush();
        entityManager.clear();

        assertThat(lineRepository.findDistinctPremixFormulaIdsByFormulaId(formula.getId()))
                .containsExactly(premix.getId());
    }

    @Test
    @DisplayName("findFilledLineShares returns the FILLED lines only - an empty line is absent even carrying is_qsp")
    void findFilledLineShares_skipsEmptyLines_when_thePhaseHoldsAllFourStates() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        RawMaterial material =
                rawMaterialRepository.save(RawMaterial.builder().commercialName(unique("Water")).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).rawMaterial(material)
                .percentage(new BigDecimal("30.00000")).isQsp(false).sortOrder(0).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).premixFormula(premix)
                .percentage(new BigDecimal("20.00000")).isQsp(false).sortOrder(1).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase)
                .percentage(new BigDecimal("99.00000")).isQsp(false).sortOrder(2).build());
        // An EMPTY line carrying the QSP flag is storable today, and must still contribute nothing: counted, it would
        // silently take any pre-mix's total to 100 and suppress AC5's warning.
        lineRepository.save(
                FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).isQsp(true).sortOrder(3).build());

        entityManager.flush();
        entityManager.clear();

        List<PremixLineShareRow> shares = lineRepository.findFilledLineShares(List.of(formula.getId()));

        assertThat(shares).hasSize(2);
        assertThat(shares).extracting(PremixLineShareRow::percentage)
                .allSatisfy(percentage -> assertThat(percentage).isNotNull());
        assertThat(shares).extracting(PremixLineShareRow::isQsp).containsOnly(false);
        assertThat(shares).extracting(row -> row.percentage().stripTrailingZeros().toPlainString())
                .containsExactlyInAnyOrder("30", "20");
    }

    @Test
    @DisplayName("countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull counts the ticked line that has NO level")
    void countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull_countsTheIncompleteLine_when_bothShapesExist() {
        FormulaPhase phase = savePhase(formula, "A", 0);
        lineRepository.save(premixLine(formula, phase, 0, NotIncludedLevel.FINAL_FORMULA));
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).premixFormula(premix)
                .percentage(EIGHT_PERCENT).notIncluded(true).sortOrder(1).build());
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).premixFormula(premix)
                .percentage(EIGHT_PERCENT).sortOrder(2).build());

        entityManager.flush();
        entityManager.clear();

        assertThat(lineRepository.countByFormulaIdAndNotIncludedTrueAndNotIncludedLevelIsNull(formula.getId()))
                .isEqualTo(1L);
    }

    @Test
    @DisplayName("clearNotIncludedLevels clears ONE formula's levels, keeps the flag, and leaves the other formula alone")
    void clearNotIncludedLevels_clearsOneFormulaOnly_when_twoFormulasHoldTickedLines() {
        FormulaPhase editedPhase = savePhase(formula, "A", 0);
        UUID clearedId = lineRepository.save(premixLine(formula, editedPhase, 0, NotIncludedLevel.THIS_PREMIX)).getId();
        FormulaPhase otherPhase = savePhase(premix, "A", 0);
        UUID untouchedId = lineRepository
                .save(FormulaPhaseLine.builder().formulaId(premix.getId()).phase(otherPhase).percentage(EIGHT_PERCENT)
                        .notIncluded(true).notIncludedLevel(NotIncludedLevel.FINAL_FORMULA).sortOrder(0).build())
                .getId();

        entityManager.flush();
        int cleared = lineRepository.clearNotIncludedLevels(formula.getId());
        entityManager.clear();

        assertThat(cleared).isEqualTo(1);
        FormulaPhaseLine reloaded = lineRepository.findById(clearedId).orElseThrow();
        assertThat(reloaded.getNotIncludedLevel()).isNull();
        assertThat(reloaded.getNotIncluded()).isTrue();
        FormulaPhaseLine untouched = lineRepository.findById(untouchedId).orElseThrow();
        assertThat(untouched.getNotIncludedLevel()).isEqualTo(NotIncludedLevel.FINAL_FORMULA);
    }

    private FormulaPhase savePhase(Formula owner, String label, int sortOrder) {
        return phaseRepository
                .save(FormulaPhase.builder().formulaId(owner.getId()).label(label).sortOrder(sortOrder).build());
    }

    private FormulaPhaseLine premixLine(Formula owner, FormulaPhase phase, int sortOrder, NotIncludedLevel level) {
        return FormulaPhaseLine.builder().formulaId(owner.getId()).phase(phase).premixFormula(premix)
                .percentage(EIGHT_PERCENT).sortOrder(sortOrder).notIncluded(true).notIncludedLevel(level).build();
    }

    private Formula formula(String code, String name, boolean isPremix) {
        return Formula.builder().variant(variant).code(code).name(name).site(site).formulator(formulator)
                .status(development).isPremix(isPremix).build();
    }

    private ProjectStatus projectStatus() {
        return projectStatusRepository.findAll().stream().findFirst().orElseGet(() -> projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build()));
    }

    private RinseStatus rinseStatus() {
        return rinseStatusRepository.findAll().stream().findFirst().orElseGet(
                () -> rinseStatusRepository.save(RinseStatus.builder().name(unique("Rinse off")).active(true).build()));
    }

    private FormulaStatus formulaStatus() {
        return formulaStatusRepository.findAll().stream().findFirst()
                .orElseGet(() -> formulaStatusRepository
                        .save(FormulaStatus.builder().code(unique("DEVELOPMENT")).label("Development").color("#DBEAFE")
                                .locksComposition(false).displayOrder(10).standard(true).active(true).build()));
    }

    /**
     * Suffixes a value so repeated runs and the rows other tests leave behind cannot collide on a unique column.
     *
     * <p>
     * The suffix is kept to eight hex characters because {@code project.code} and {@code variant.code} are
     * {@code VARCHAR(20)} - a longer one overflows the column and fails the insert rather than the assertion.
     *
     * @param prefix the readable prefix, short enough that {@code prefix + "-" + 8 chars} fits in 20
     * @return a unique value
     */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
