package com.genericsoftware.regplatform.core.service.variant;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhase;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPhaseLine;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawMaterial;
import com.genericsoftware.regplatform.core.domain.rawmaterial.RawmaterialSite;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Currency;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Unit;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.UnitType;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.variant.VariantResponse;
import com.genericsoftware.regplatform.core.dto.variant.VariantSearchCriteria;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseLineRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaPhaseRepository;
import com.genericsoftware.regplatform.core.repository.formula.FormulaRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawmaterialSiteRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.CurrencyRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.UnitTypeRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves, on a real database, that a page of variants costs a number of SQL statements that does not grow with the
 * number of variants or of distinct pre-mixes their latest formulas use (MP-729 AC4, review finding on
 * {@code FormulaCostService}).
 *
 * <p>
 * <b>Why this class exists.</b> The Mockito tests can count calls to a mocked collaborator, but not the statements a
 * real Hibernate session prepares - an un-batched lookup hidden behind a batched-looking call, or a lazy load in a
 * mapper, is invisible to them. Here Hibernate's own {@link Statistics#getPrepareStatementCount()} is read around one
 * {@link VariantService#search} call, for a project of {@value #FEW} variants and one of {@value #MANY}, and the two
 * counts must be equal.
 *
 * <p>
 * Each variant's only - so latest - formula uses its OWN two-level pre-mix, built from its own raw materials:
 *
 * <pre>
 * formula F_i   pre-mix P_i     40 %                         F_i = round2(0.4 x 7.00 + 0.6 x 5) = 5.80 EUR
 *               raw M_c,i       60 %   EUR 5.00/kg
 * pre-mix P_i   pre-mix S_i     50 %                         P_i = round2(0.5 x 4.00 + 0.5 x 10) = 7.00 EUR
 *               raw M_a,i       50 %   EUR 10.00/kg
 * pre-mix S_i   raw M_b,i      100 %   EUR 4.00/kg           S_i = round2(1.0 x 4) = 4.00 EUR
 * </pre>
 *
 * <p>
 * The persistence context is flushed and CLEARED before each measurement, so nothing the fixture saved is answered from
 * the first-level cache - a {@code findById} that the cache would hide is counted.
 *
 * @see VariantService#search(VariantSearchCriteria, org.springframework.data.domain.Pageable)
 * @since 1.0
 */
@Transactional
@Slf4j
@DisplayName("Variant search - statement count independent of variants and pre-mixes")
public abstract class VariantSearchStatementCountAbstractIT {

    /** The smaller page: variants, each with its own two-level pre-mix. */
    private static final int FEW = 2;

    /** The larger page: five times as many variants and distinct pre-mixes. */
    private static final int MANY = 10;

    /** The variants list's page size in the frontend ({@code variants.ts}); every variant fits in one page. */
    private static final int PAGE_SIZE = 500;

    private static final String EUR = "EUR";
    private static final String PER_KILOGRAM_UNIT_CODE = "kg";
    private static final String WEIGHT_TYPE_CODE = "WEIGHT";
    private static final String EXPECTED_COST = "5.80";

    @Autowired
    protected VariantService variantService;

    @Autowired
    protected EntityManager entityManager;

    @Autowired
    protected EntityManagerFactory entityManagerFactory;

    @Autowired
    protected FormulaPhaseLineRepository lineRepository;

    @Autowired
    protected FormulaPhaseRepository phaseRepository;

    @Autowired
    protected FormulaRepository formulaRepository;

    @Autowired
    protected VariantRepository variantRepository;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected ProjectStatusRepository projectStatusRepository;

    @Autowired
    protected RinseStatusRepository rinseStatusRepository;

    @Autowired
    protected FormulaStatusRepository formulaStatusRepository;

    @Autowired
    protected SiteReferenceDataRepository siteRepository;

    @Autowired
    protected TeamMemberRepository teamMemberRepository;

    @Autowired
    protected RawMaterialRepository rawMaterialRepository;

    @Autowired
    protected RawmaterialSiteRepository rawmaterialSiteRepository;

    @Autowired
    protected UnitRepository unitRepository;

    @Autowired
    protected UnitTypeRepository unitTypeRepository;

    @Autowired
    protected CurrencyRepository currencyRepository;

    private Statistics statistics;
    private boolean statisticsWereEnabled;
    private Site site;
    private Unit kilogram;
    private ProjectStatus projectStatus;
    private RinseStatus rinseStatus;
    private TeamMember formulator;
    private FormulaStatus development;
    private Variant premixOwner;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statisticsWereEnabled = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);

        if (!currencyRepository.existsById(EUR)) {
            currencyRepository.save(Currency.builder().code(EUR).name("Euro").active(true).build());
        }
        kilogram = kilogramUnit();
        site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        projectStatus = projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build());
        rinseStatus = rinseStatusRepository.save(RinseStatus.builder().name(unique("Leave-on")).active(true).build());
        formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont")).displayName("M. Dupont")
                .initials("MD").active(true).build());
        development =
                formulaStatusRepository.save(FormulaStatus.builder().code(unique("DEVELOPMENT")).label("Development")
                        .color("#DBEAFE").locksComposition(false).displayOrder(10).standard(true).active(true).build());
        premixOwner = variantRepository
                .save(Variant.builder().project(saveProject()).name("Pre-mixes").code(unique("V")).build());
    }

    @AfterEach
    void restoreStatistics() {
        statistics.setStatisticsEnabled(statisticsWereEnabled);
    }

    @Test
    @DisplayName("the search prepares as many statements for 10 variants with 10 distinct pre-mixes as for 2")
    void search_preparesSameStatementCount_when_moreVariantsUseMoreDistinctPremixes() {
        Project few = projectWithVariants(FEW);
        Project many = projectWithVariants(MANY);

        long fewStatements = statementsToSearch(few);
        long manyStatements = statementsToSearch(many);

        log.info("Variant search statements: {} variant(s) -> {}, {} variant(s) -> {}", FEW, fewStatements, MANY,
                manyStatements);
        assertThat(manyStatements).as("statements for %d variants vs %d", MANY, FEW).isEqualTo(fewStatements);
    }

    @Test
    @DisplayName("every variant carries its latest formula's cost, priced through its two-level pre-mix: 5.80 EUR")
    void search_returnsHandComputedCost_when_latestFormulaUsesTwoLevelPremix() {
        Project many = projectWithVariants(MANY);
        flushAndClear();

        Page<VariantResponse> page = search(many);

        assertThat(page.getContent()).hasSize(MANY).allSatisfy(variant -> {
            assertThat(variant.estCostPerKg()).isEqualByComparingTo(EXPECTED_COST);
            assertThat(variant.estCostCurrencyCode()).isEqualTo(EUR);
        });
    }

    // ── measurement ──────────────────────────────────────────────────────────────────────────────────────────────

    private long statementsToSearch(Project project) {
        flushAndClear();
        statistics.clear();
        Page<VariantResponse> page = search(project);
        long prepared = statistics.getPrepareStatementCount();
        assertThat(page.getContent()).allSatisfy(variant -> assertThat(variant.estCostPerKg()).isNotNull());
        return prepared;
    }

    private Page<VariantResponse> search(Project project) {
        return variantService.search(new VariantSearchCriteria(Optional.of(project.getId()), Optional.empty()),
                PageRequest.of(0, PAGE_SIZE));
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    // ── fixtures ─────────────────────────────────────────────────────────────────────────────────────────────────

    /** A project whose {@code count} variants each have one formula using its own two-level pre-mix. */
    private Project projectWithVariants(int count) {
        Project project = saveProject();
        for (int index = 0; index < count; index++) {
            Variant variant = variantRepository
                    .save(Variant.builder().project(project).name("Variant " + index).code(unique("V")).build());
            Formula inner = saveFormula(premixOwner, true);
            rawLine(phaseOf(inner), 0, "100", pricedMaterial("Mb", "4.00"));
            Formula outer = saveFormula(premixOwner, true);
            FormulaPhase outerPhase = phaseOf(outer);
            premixLine(outerPhase, 0, "50", inner);
            rawLine(outerPhase, 1, "50", pricedMaterial("Ma", "10.00"));
            Formula formula = saveFormula(variant, false);
            FormulaPhase phase = phaseOf(formula);
            premixLine(phase, 0, "40", outer);
            rawLine(phase, 1, "60", pricedMaterial("Mc", "5.00"));
        }
        return project;
    }

    private Project saveProject() {
        return projectRepository.save(Project.builder().name(unique("Serum")).code(unique("P"))
                .projectStatus(projectStatus).rinseStatus(rinseStatus).build());
    }

    private Formula saveFormula(Variant variant, boolean premix) {
        return formulaRepository.save(Formula.builder().variant(variant).code(unique("F")).name("Formula").site(site)
                .formulator(formulator).status(development).isPremix(premix).build());
    }

    private FormulaPhase phaseOf(Formula formula) {
        return phaseRepository
                .save(FormulaPhase.builder().formulaId(formula.getId()).label("Phase A").sortOrder(0).build());
    }

    private void rawLine(FormulaPhase phase, int sortOrder, String percentage, RawMaterial material) {
        lineRepository.save(FormulaPhaseLine.builder().formulaId(phase.getFormulaId()).phase(phase)
                .rawMaterial(material).percentage(new BigDecimal(percentage)).sortOrder(sortOrder).build());
    }

    private void premixLine(FormulaPhase phase, int sortOrder, String percentage, Formula premix) {
        lineRepository.save(FormulaPhaseLine.builder().formulaId(phase.getFormulaId()).phase(phase)
                .premixFormula(premix).percentage(new BigDecimal(percentage)).sortOrder(sortOrder).build());
    }

    /** A raw material with a code and a per-kilogram EUR price at the formulas' site. */
    private RawMaterial pricedMaterial(String name, String pricePerKg) {
        RawMaterial material = rawMaterialRepository.save(RawMaterial.builder().commercialName(unique(name)).build());
        rawmaterialSiteRepository.save(RawmaterialSite.builder().rawmaterialId(material.getId()).siteId(site.getId())
                .rawmaterialCode(unique(name)).pricePerUnit(new BigDecimal(pricePerKg)).unitId(kilogram.getId())
                .currencyCode(EUR).build());
        return material;
    }

    /** The {@code kg} unit the price must be quoted in - reused when present, created (and rolled back) otherwise. */
    private Unit kilogramUnit() {
        return unitRepository.findByCode(PER_KILOGRAM_UNIT_CODE).orElseGet(() -> {
            UnitType weight = unitTypeRepository.findByCode(WEIGHT_TYPE_CODE).orElseGet(() -> unitTypeRepository
                    .save(UnitType.builder().code(WEIGHT_TYPE_CODE).name("Weight").active(true).build()));
            return unitRepository
                    .save(Unit.builder().code(PER_KILOGRAM_UNIT_CODE).name("Kilogram").unitType(weight).build());
        });
    }

    /** Suffixes a value so rows left behind by other classes cannot collide on a unique column. */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
