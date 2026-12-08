package com.genericsoftware.regplatform.core.service.formula;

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
import com.genericsoftware.regplatform.core.repository.formula.FormulaCostLineRow;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the estimated cost per kg's line query and its currency tie-break (MP-729 AC4), on a real
 * database.
 *
 * <p>
 * <b>Why this class exists.</b> The majority currency's tie-break is "first priced line in GRID order", so the order of
 * {@link FormulaPhaseLineRepository#findCostLinesByFormulaIdIn} - {@code ORDER BY l.formulaId, p.sortOrder,
 * l.sortOrder} - is part of the result. The Mockito tests hand the service rows already in order, so they cannot fail
 * if that clause is dropped or reduced. Here the rows are INSERTED in an order that differs from the grid order at both
 * levels - the second phase before the first, and within the first phase the later line before the earlier one - and
 * the currencies tie two to two, so any of those regressions changes both the row order and the chosen currency.
 *
 * <p>
 * The grid built in {@link #setUp()}:
 *
 * <pre>
 * phase A (sortOrder 0)  line 0  empty, QSP flag set   - excluded: no raw material, no pre-mix
 *                        line 1  M1  EUR 10.00/kg  10 %
 *                        line 2  M2  USD 20.00/kg  20 %
 * phase B (sortOrder 1)  line 0  M3  USD 30.00/kg  30 %
 *                        line 1  M4  EUR 40.00/kg  40 %
 * insertion order: M3, M4, M2, empty, M1
 * </pre>
 *
 * <p>
 * EUR and USD tie two to two; M1 is first in grid order, so the cost is in EUR: 10 % x 10 + 40 % x 40 = 17.00.
 *
 * @see FormulaCostService
 * @since 1.0
 */
@Transactional
@DisplayName("Formula cost per kg - line order and currency tie-break")
public abstract class FormulaCostServiceAbstractIT {

    private static final String PER_KILOGRAM_UNIT_CODE = "kg";
    private static final String WEIGHT_TYPE_CODE = "WEIGHT";
    private static final String EUR = "EUR";
    private static final String USD = "USD";

    @Autowired
    protected FormulaCostService costService;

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

    private Formula formula;
    private Site site;
    private Unit kilogram;
    private RawMaterial m1;
    private RawMaterial m2;
    private RawMaterial m3;
    private RawMaterial m4;

    @BeforeEach
    void setUp() {
        currency(EUR, "Euro");
        currency(USD, "US dollar");
        kilogram = kilogramUnit();
        site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        formula = saveFormula();

        FormulaPhase phaseB = phase(1);
        m3 = line(phaseB, 0, "30", pricedMaterial("M3", USD, "30.00"));
        m4 = line(phaseB, 1, "40", pricedMaterial("M4", EUR, "40.00"));
        FormulaPhase phaseA = phase(0);
        m2 = line(phaseA, 2, "20", pricedMaterial("M2", USD, "20.00"));
        lineRepository.save(
                FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phaseA).isQsp(true).sortOrder(0).build());
        m1 = line(phaseA, 1, "10", pricedMaterial("M1", EUR, "10.00"));
    }

    @Test
    @DisplayName("the cost lines come back in grid order - phase, then line - whatever the insertion order")
    void findCostLines_returnsGridOrder_when_insertedOutOfOrder() {
        List<FormulaCostLineRow> rows = lineRepository.findCostLinesByFormulaIdIn(List.of(formula.getId()));

        assertThat(rows).extracting(FormulaCostLineRow::rawMaterialId).containsExactly(m1.getId(), m2.getId(),
                m3.getId(), m4.getId());
    }

    @Test
    @DisplayName("an empty line is not a cost line, even when it carries the QSP flag")
    void findCostLines_excludesEmptyLine_when_itCarriesQsp() {
        List<FormulaCostLineRow> rows = lineRepository.findCostLinesByFormulaIdIn(List.of(formula.getId()));

        assertThat(rows).hasSize(4).allSatisfy(row -> assertThat(row.rawMaterialId()).isNotNull())
                .noneMatch(row -> Boolean.TRUE.equals(row.isQsp()));
    }

    @Test
    @DisplayName("a two-to-two currency tie goes to the first priced line in grid order")
    void estimateCostPerKg_picksFirstGridCurrency_when_currenciesTie() {
        Map<UUID, FormulaCostService.CostPerKg> costs = costService.estimateCostPerKg(List.of(formula.getId()));

        FormulaCostService.CostPerKg cost = costs.get(formula.getId());
        assertThat(cost.currencyCode()).isEqualTo(EUR);
        assertThat(cost.amount()).isEqualByComparingTo("17.00");
    }

    // ── fixtures ─────────────────────────────────────────────────────────────────────────────────────────────────

    private Formula saveFormula() {
        ProjectStatus projectStatus = projectStatusRepository
                .save(ProjectStatus.builder().name(unique("In progress")).color("#DBEAFE").active(true).build());
        RinseStatus rinseStatus =
                rinseStatusRepository.save(RinseStatus.builder().name(unique("Leave-on")).active(true).build());
        Project project = projectRepository.save(Project.builder().name(unique("Serum")).code(unique("P"))
                .projectStatus(projectStatus).rinseStatus(rinseStatus).build());
        Variant variant =
                variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());
        TeamMember formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont"))
                .displayName("M. Dupont").initials("MD").active(true).build());
        FormulaStatus development =
                formulaStatusRepository.save(FormulaStatus.builder().code(unique("DEVELOPMENT")).label("Development")
                        .color("#DBEAFE").locksComposition(false).displayOrder(10).standard(true).active(true).build());
        return formulaRepository.save(Formula.builder().variant(variant).code(unique("F")).name("Day cream").site(site)
                .formulator(formulator).status(development).isPremix(false).build());
    }

    private FormulaPhase phase(int sortOrder) {
        return phaseRepository.save(FormulaPhase.builder().formulaId(formula.getId()).label("Phase " + sortOrder)
                .sortOrder(sortOrder).build());
    }

    private RawMaterial line(FormulaPhase phase, int sortOrder, String percentage, RawMaterial material) {
        lineRepository.save(FormulaPhaseLine.builder().formulaId(formula.getId()).phase(phase).rawMaterial(material)
                .percentage(new BigDecimal(percentage)).sortOrder(sortOrder).build());
        return material;
    }

    /** A raw material with a code and a per-kilogram price at the formula's site. */
    private RawMaterial pricedMaterial(String name, String currencyCode, String pricePerKg) {
        RawMaterial material = rawMaterialRepository.save(RawMaterial.builder().commercialName(unique(name)).build());
        rawmaterialSiteRepository.save(RawmaterialSite.builder().rawmaterialId(material.getId()).siteId(site.getId())
                .rawmaterialCode(unique(name)).pricePerUnit(new BigDecimal(pricePerKg)).unitId(kilogram.getId())
                .currencyCode(currencyCode).build());
        return material;
    }

    private void currency(String code, String name) {
        if (!currencyRepository.existsById(code)) {
            currencyRepository.save(Currency.builder().code(code).name(name).active(true).build());
        }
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
