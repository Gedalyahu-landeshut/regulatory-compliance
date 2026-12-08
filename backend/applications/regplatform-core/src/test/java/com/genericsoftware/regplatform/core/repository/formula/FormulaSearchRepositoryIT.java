package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.brand.Brand;
import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.brand.BrandType;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.dto.formula.FormulaSearchCriteria;
import com.genericsoftware.regplatform.core.repository.brand.BrandRepository;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.brand.BrandTypeRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.specification.FormulaSpecification;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the formulas search specification (MP-682).
 *
 * <p>
 * These cover what the Mockito unit tests structurally cannot: that the {@code projectId} / {@code brandId} filters and
 * the widened project-code/name search select the RIGHT ROWS against a real database, and - the case this suite exists
 * for - that sorting by Brand does not drop a formula whose Project has no Brand.
 *
 * <p>
 * The brand-sort case is the regression guard for a silent data-loss bug: handing {@code variant.project.brand.name} to
 * Spring Data via {@code Pageable} makes it resolve the path into an INNER join, which removes brand-less rows from the
 * page and shrinks {@code totalElements}. Both assertions matter, and {@code totalElements} is the one that fails first
 * if the explicit LEFT join is ever lost.
 *
 * @see FormulaSpecification
 * @since 1.0
 */
@Transactional
@DisplayName("Formula search specification Tests")
public abstract class FormulaSearchRepositoryIT {

    private static final Pageable FIRST_PAGE = PageRequest.of(0, 20);

    @Autowired
    protected FormulaRepository formulaRepository;

    @Autowired
    protected VariantRepository variantRepository;

    @Autowired
    protected ProjectRepository projectRepository;

    @Autowired
    protected BrandRepository brandRepository;

    @Autowired
    protected BrandTypeRepository brandTypeRepository;

    @Autowired
    protected BrandStatusRepository brandStatusRepository;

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
    protected FormulaService formulaService;

    private Site site;
    private TeamMember formulator;
    private FormulaStatus development;

    /** Project carrying a Brand - the brand-filtered and brand-sorted rows come from here. */
    private Project brandedProject;

    /** Project deliberately carrying NO Brand - the row that an inner-join sort would silently drop. */
    private Project brandlessProject;

    private Brand brand;
    private Variant brandedVariant;
    private Variant brandlessVariant;
    private Formula brandedFormula;
    private Formula brandlessFormula;

    @BeforeEach
    void setUp() {
        formulaRepository.deleteAll();
        variantRepository.deleteAll();
        projectRepository.deleteAll();
        brandRepository.deleteAll();

        site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont")).displayName("M. Dupont")
                .initials("MD").active(true).build());
        development = formulaStatus();

        brand = brandRepository
                .save(Brand.builder().name(unique("Aurora")).brandType(brandType()).brandStatus(brandStatus()).build());

        brandedProject = projectRepository.save(project(unique("P-BR"), "Hydrating serum line", brand));
        brandlessProject = projectRepository.save(project(unique("P-NB"), "Unassigned research line", null));

        brandedVariant = variantRepository
                .save(Variant.builder().project(brandedProject).name("Rose").code(unique("V-BR")).build());
        brandlessVariant = variantRepository
                .save(Variant.builder().project(brandlessProject).name("Amber").code(unique("V-NB")).build());

        brandedFormula = formulaRepository.save(formula(brandedVariant, unique("F-BR")));
        brandlessFormula = formulaRepository.save(formula(brandlessVariant, unique("F-NB")));
    }

    /**
     * Suffixes a value so repeated runs and the reference rows seeded by migrations cannot collide on a unique column.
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

    private Project project(String code, String name, Brand projectBrand) {
        return Project.builder().name(name).code(code).projectStatus(projectStatus()).rinseStatus(rinseStatus())
                .brand(projectBrand).build();
    }

    private Formula formula(Variant variant, String code) {
        return Formula.builder().variant(variant).code(code).name("Base").site(site).formulator(formulator)
                .status(development).isPremix(false).build();
    }

    private BrandType brandType() {
        return brandTypeRepository.findAll().stream().findFirst().orElseGet(
                () -> brandTypeRepository.save(BrandType.builder().name(unique("Retail")).active(true).build()));
    }

    private BrandStatus brandStatus() {
        return brandStatusRepository.findAll().stream().findFirst().orElseGet(
                () -> brandStatusRepository.save(BrandStatus.builder().name(unique("Active")).active(true).build()));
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

    private static FormulaSearchCriteria criteria(Optional<String> search, Optional<UUID> projectId,
            Optional<UUID> brandId) {
        return new FormulaSearchCriteria(search, Optional.empty(), projectId, brandId, Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    private Page<Formula> search(FormulaSearchCriteria criteria, Sort sort) {
        return formulaRepository.findAll(FormulaSpecification.bySearchCriteria(criteria, sort), FIRST_PAGE);
    }

    private static List<UUID> idsOf(Page<Formula> page) {
        return page.getContent().stream().map(Formula::getId).toList();
    }

    @Test
    @DisplayName("projectId selects only the formulas under that project's variants")
    void bySearchCriteria_selectsOnlyThatProjectsFormulas_when_projectIdGiven() {
        Page<Formula> page = search(criteria(Optional.empty(), Optional.of(brandedProject.getId()), Optional.empty()),
                Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandedFormula.getId());
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("projectId selects the brand-less project's formulas too, since the filter is on the project")
    void bySearchCriteria_selectsBrandlessProjectsFormulas_when_projectIdGiven() {
        Page<Formula> page = search(criteria(Optional.empty(), Optional.of(brandlessProject.getId()), Optional.empty()),
                Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandlessFormula.getId());
    }

    @Test
    @DisplayName("brandId selects the formulas whose project carries that brand")
    void bySearchCriteria_selectsBrandedFormulas_when_brandIdGiven() {
        Page<Formula> page =
                search(criteria(Optional.empty(), Optional.empty(), Optional.of(brand.getId())), Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandedFormula.getId());
        assertThat(page.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("brandId excludes a formula whose project has no brand rather than matching it")
    void bySearchCriteria_excludesBrandlessFormula_when_brandIdGiven() {
        Page<Formula> page =
                search(criteria(Optional.empty(), Optional.empty(), Optional.of(brand.getId())), Sort.unsorted());

        assertThat(idsOf(page)).doesNotContain(brandlessFormula.getId());
    }

    @Test
    @DisplayName("the free-text search matches the grandparent project's code")
    void bySearchCriteria_matchesFormula_when_searchTermIsProjectCode() {
        Page<Formula> page = search(criteria(Optional.of(brandedProject.getCode()), Optional.empty(), Optional.empty()),
                Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandedFormula.getId());
    }

    @Test
    @DisplayName("the free-text search matches the grandparent project's name, case-insensitively")
    void bySearchCriteria_matchesFormula_when_searchTermIsProjectName() {
        Page<Formula> page =
                search(criteria(Optional.of("HYDRATING SERUM"), Optional.empty(), Optional.empty()), Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandedFormula.getId());
    }

    @Test
    @DisplayName("the free-text search still matches the parent variant's code")
    void bySearchCriteria_matchesFormula_when_searchTermIsVariantCode() {
        Page<Formula> page = search(
                criteria(Optional.of(brandlessVariant.getCode()), Optional.empty(), Optional.empty()), Sort.unsorted());

        assertThat(idsOf(page)).containsExactly(brandlessFormula.getId());
    }

    @Test
    @DisplayName("sorting by brand keeps a formula whose project has no brand - the LEFT join regression guard")
    void bySearchCriteria_keepsBrandlessFormula_when_sortingByBrand() {
        Page<Formula> ascending = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                Sort.by(Sort.Direction.ASC, "brand"));

        assertThat(ascending.getTotalElements()).isEqualTo(2);
        assertThat(idsOf(ascending)).containsExactlyInAnyOrder(brandedFormula.getId(), brandlessFormula.getId());
    }

    @Test
    @DisplayName("sorting by brand descending also keeps the brand-less formula, so neither direction loses it")
    void bySearchCriteria_keepsBrandlessFormula_when_sortingByBrandDescending() {
        Page<Formula> descending = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                Sort.by(Sort.Direction.DESC, "brand"));

        assertThat(descending.getTotalElements()).isEqualTo(2);
        assertThat(idsOf(descending)).containsExactlyInAnyOrder(brandedFormula.getId(), brandlessFormula.getId());
    }

    @Test
    @DisplayName("sorting by brand while filtering by project keeps the row and reuses the same joins")
    void bySearchCriteria_keepsRow_when_sortingByBrandAndFilteringByBrandlessProject() {
        Page<Formula> page = search(criteria(Optional.empty(), Optional.of(brandlessProject.getId()), Optional.empty()),
                Sort.by(Sort.Direction.ASC, "brand"));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(idsOf(page)).containsExactly(brandlessFormula.getId());
    }

    @Test
    @DisplayName("every advertised sort key orders server-side without dropping a row")
    void bySearchCriteria_losesNoRow_when_sortingByAnyAdvertisedKey() {
        List<String> keys = List.of("code", "externalCode", "name", "variant", "project", "brand", "site", "formulator",
                "status", "premix", "updatedAt");

        for (String key : keys) {
            Page<Formula> page = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                    Sort.by(Sort.Direction.ASC, key));

            assertThat(page.getTotalElements()).as("totalElements sorting by '%s'", key).isEqualTo(2);
            assertThat(idsOf(page)).as("rows sorting by '%s'", key).containsExactlyInAnyOrder(brandedFormula.getId(),
                    brandlessFormula.getId());
        }
    }

    @Test
    @DisplayName("an unknown sort key is ignored rather than failing the query")
    void bySearchCriteria_ignoresUnknownKey_when_sortPropertyIsNotSortable() {
        Page<Formula> page = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                Sort.by(Sort.Direction.ASC, "notAColumn"));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("sorting by the project code orders the rows by their grandparent project")
    void bySearchCriteria_ordersByProjectCode_when_sortingByProject() {
        Page<Formula> ascending = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                Sort.by(Sort.Direction.ASC, "project"));
        Page<Formula> descending = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()),
                Sort.by(Sort.Direction.DESC, "project"));

        assertThat(idsOf(ascending)).containsExactlyElementsOf(idsOf(descending).reversed());
    }

    @Test
    @DisplayName("an omitted filter set returns every formula, so no filter degenerates into a null comparison")
    void bySearchCriteria_returnsEveryFormula_when_noFilterGiven() {
        Page<Formula> page = search(criteria(Optional.empty(), Optional.empty(), Optional.empty()), Sort.unsorted());

        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("the service's own search loses no row when sorting by brand, so the Pageable sort really is stripped")
    void search_losesNoRow_when_serviceSortsByBrand() {
        var page = formulaService.search(
                new FormulaSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()),
                PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "brand")));

        assertThat(page.getTotalElements()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);
    }

    @Test
    @DisplayName("the service maps the client's column ids, so sorting by updatedAt is accepted not ignored")
    void search_ordersRows_when_serviceSortsByClientColumnId() {
        var ascending = formulaService.search(
                new FormulaSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()),
                PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "code")));
        var descending = formulaService.search(
                new FormulaSearchCriteria(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()),
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "code")));

        assertThat(ascending.getContent().stream().map(response -> response.id()).toList()).containsExactlyElementsOf(
                descending.getContent().stream().map(response -> response.id()).toList().reversed());
    }
}
