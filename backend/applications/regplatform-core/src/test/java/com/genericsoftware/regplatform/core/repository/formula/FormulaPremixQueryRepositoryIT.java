package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.domain.formula.Formula;
import com.genericsoftware.regplatform.core.domain.formula.FormulaPremixUse;
import com.genericsoftware.regplatform.core.domain.project.Project;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.FormulaStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.ProjectStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import com.genericsoftware.regplatform.core.domain.teammember.TeamMember;
import com.genericsoftware.regplatform.core.domain.variant.Variant;
import com.genericsoftware.regplatform.core.repository.project.ProjectRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.FormulaStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.ProjectStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.formulation.RinseStatusRepository;
import com.genericsoftware.regplatform.core.repository.referencedata.rawmaterial.SiteReferenceDataRepository;
import com.genericsoftware.regplatform.core.repository.teammember.TeamMemberRepository;
import com.genericsoftware.regplatform.core.repository.variant.VariantRepository;
import com.genericsoftware.regplatform.core.service.formula.FormulaService;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for MP-691's two pre-mix READ queries, which the Mockito tests above them can only stub: the
 * ingredient picker's candidate search and the daughters list.
 *
 * <p>
 * <strong>Why this class exists.</strong> Both queries had clauses no executable test could fail on. The candidate
 * search's name match and its six ranking tiers were exercised only by terms that were formula CODES, so deleting
 * {@code OR LOWER(f.name) LIKE ...} - or collapsing the {@code CASE} to {@code ORDER BY LOWER(f.code)} - left the suite
 * green while a formulator typing a pre-mix's NAME got an empty picker (F12). The same query escaped neither
 * {@code LIKE} wildcard and capped nothing, so {@code q=%} answered with every pre-mix in the tenant and each match was
 * then summed line by line (F10). The daughters list walked the usage rows and dereferenced four LAZY associations per
 * daughter (F8); the fetch-join case below fails if any of the four joins is dropped.
 *
 * <p>
 * It runs on BOTH engines, through the two subclasses, because the wildcard and {@code ESCAPE} behaviour is exactly the
 * kind of thing H2's PostgreSQL mode only approximates.
 *
 * @see FormulaRepository#findPremixCandidates(String, String, Pageable)
 * @see FormulaPremixUseRepository#findDaughterFormulasByPremixFormulaId(UUID)
 * @since 1.0
 */
@Transactional
@DisplayName("Formula pre-mix read queries Tests")
public abstract class FormulaPremixQueryRepositoryIT {

    /** The cap the service applies; the query itself takes whatever page it is handed. */
    private static final Pageable CANDIDATE_PAGE = PageRequest.of(0, FormulaService.MAX_PREMIX_CANDIDATES);

    @Autowired
    protected FormulaRepository formulaRepository;

    @Autowired
    protected FormulaPremixUseRepository premixUseRepository;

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
    protected EntityManager entityManager;

    private Variant variant;
    private Site site;
    private TeamMember formulator;
    private FormulaStatus development;

    @BeforeEach
    void setUp() {
        premixUseRepository.deleteAll();
        formulaRepository.deleteAll();
        site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont")).displayName("M. Dupont")
                .initials("MD").active(true).build());
        development = formulaStatus();
        Project project = projectRepository.save(Project.builder().code(unique("P")).name("Hydrating serum line")
                .projectStatus(projectStatus()).rinseStatus(rinseStatus()).build());
        variant = variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());
    }

    // -----------------------------------------------------------------
    // findPremixCandidates - the ingredient picker's query
    // -----------------------------------------------------------------

    @Test
    @DisplayName("F12: a term that occurs only in the NAME finds the pre-mix - the picker is not code-only")
    void findPremixCandidates_findsThePremix_when_theTermOccursOnlyInItsName() {
        savePremix("PMX-0001", "Preservative base");

        List<PremixCandidateRow> candidates = search("preservative");

        assertThat(candidates).extracting(PremixCandidateRow::code).containsExactly("PMX-0001");
        assertThat(candidates).extracting(PremixCandidateRow::name).containsExactly("Preservative base");
    }

    @Test
    @DisplayName("F12: a code that STARTS WITH the term outranks a pre-mix that only has it in its name")
    void findPremixCandidates_ranksTheCodeMatchFirst_when_theOtherMatchIsOnItsName() {
        savePremix("ZZZ-0002", "Base cream");
        savePremix("BASE-0001", "Thickener");

        List<PremixCandidateRow> candidates = search("base");

        // Were the six tiers collapsed to ORDER BY LOWER(f.code), BASE-0001 would still come first by accident, so
        // the code-starts-with candidate is deliberately the ALPHABETICALLY LATER one.
        assertThat(candidates).extracting(PremixCandidateRow::code).containsExactly("BASE-0001", "ZZZ-0002");
    }

    @Test
    @DisplayName("F12: an EXACT code match outranks both a code that starts with the term and a name match")
    void findPremixCandidates_ranksTheExactCodeFirst_when_threeTiersMatch() {
        savePremix("AAA-CONTAINS-BASE", "Nothing");
        savePremix("BASE-STARTS", "Nothing either");
        savePremix("ZBASE", "Base of everything");

        List<PremixCandidateRow> candidates = search("zbase");

        assertThat(candidates).extracting(PremixCandidateRow::code).containsExactly("ZBASE");
    }

    @Test
    @DisplayName("F10: a term of '%' matches the pre-mix whose name contains a literal per cent, not every pre-mix")
    void findPremixCandidates_matchesTheWildcardLiterally_when_theTermIsAPerCentSign() {
        savePremix("PMX-0001", "Glycerin 99% base");
        savePremix("PMX-0002", "Preservative base");

        List<PremixCandidateRow> candidates = search("%");

        assertThat(candidates).extracting(PremixCandidateRow::code).containsExactly("PMX-0001");
    }

    @Test
    @DisplayName("F10: an underscore in the term matches an underscore, not any single character")
    void findPremixCandidates_matchesTheUnderscoreLiterally_when_theTermCarriesOne() {
        savePremix("PMX_0001", "Underscored");
        savePremix("PMX-0001", "Hyphenated");

        List<PremixCandidateRow> candidates = search("pmx_0001");

        assertThat(candidates).extracting(PremixCandidateRow::code).containsExactly("PMX_0001");
    }

    @Test
    @DisplayName("F10: the query answers with at most the page it is handed, however many pre-mixes match")
    void findPremixCandidates_answersOnePageOnly_when_everyPremixMatches() {
        int cap = 3;
        for (int index = 0; index < cap + 2; index++) {
            savePremix("PMX-CAP-" + index, "Capped base " + index);
        }

        List<PremixCandidateRow> candidates =
                formulaRepository.findPremixCandidates("pmx-cap", "pmx-cap", PageRequest.of(0, cap));

        assertThat(candidates).hasSize(cap);
        assertThat(search("pmx-cap")).hasSize(cap + 2);
    }

    @Test
    @DisplayName("a formula that is not a pre-mix is never a candidate, whatever its code")
    void findPremixCandidates_answersNothing_when_theMatchIsNotAPremix() {
        formulaRepository.save(formula("PMX-NOT-A-PREMIX", "Day cream", false));

        assertThat(search("pmx-not")).isEmpty();
    }

    // -----------------------------------------------------------------
    // findDaughterFormulasByPremixFormulaId - the /daughters list
    // -----------------------------------------------------------------

    @Test
    @DisplayName("F8: each daughter arrives with its variant, site, formulator and status ALREADY initialised")
    void findDaughterFormulas_initialisesEveryRenderedAssociation_when_twoFormulasConsumeThePremix() {
        Formula premix = savePremix("PMX-BASE-01", "Preservative base");
        Formula second = formulaRepository.save(formula("F-0002", "Night cream", false));
        Formula first = formulaRepository.save(formula("F-0001", "Day cream", false));
        recordUse(second, premix);
        recordUse(first, premix);
        entityManager.flush();
        entityManager.clear();

        List<Formula> daughters = premixUseRepository.findDaughterFormulasByPremixFormulaId(premix.getId());

        assertThat(daughters).extracting(Formula::getCode).containsExactly("F-0001", "F-0002");
        assertThat(daughters).allSatisfy(daughter -> {
            assertThat(Hibernate.isInitialized(daughter.getVariant())).isTrue();
            assertThat(Hibernate.isInitialized(daughter.getSite())).isTrue();
            assertThat(Hibernate.isInitialized(daughter.getFormulator())).isTrue();
            assertThat(Hibernate.isInitialized(daughter.getStatus())).isTrue();
        });
    }

    @Test
    @DisplayName("F8: a pre-mix nothing consumes answers with an empty list, not with a null")
    void findDaughterFormulas_answersEmpty_when_nothingConsumesThePremix() {
        Formula premix = savePremix("PMX-BASE-01", "Preservative base");

        assertThat(premixUseRepository.findDaughterFormulasByPremixFormulaId(premix.getId())).isEmpty();
    }

    // -----------------------------------------------------------------
    // findIsPremixById - the upward half of the nesting ceiling
    // -----------------------------------------------------------------

    @Test
    @DisplayName("F6: the flag projection answers true for a pre-mix, false for a final formula and empty for no row")
    void findIsPremixById_answersTheFlag_when_theFormulaExists() {
        Formula premix = savePremix("PMX-BASE-01", "Preservative base");
        Formula finalFormula = formulaRepository.save(formula("F-0001", "Day cream", false));

        assertThat(formulaRepository.findIsPremixById(premix.getId())).contains(true);
        assertThat(formulaRepository.findIsPremixById(finalFormula.getId())).contains(false);
        assertThat(formulaRepository.findIsPremixById(UUID.fromString("00000000-0000-0000-0000-000000000000")))
                .isEmpty();
    }

    // -----------------------------------------------------------------
    // Fixtures
    // -----------------------------------------------------------------

    /** Searches the way {@code FormulaService} does for a term carrying no wildcard of its own. */
    private List<PremixCandidateRow> search(String term) {
        return formulaRepository.findPremixCandidates(term, escape(term), CANDIDATE_PAGE);
    }

    /** The service's own escaping, repeated here so the pattern this query receives is the one it receives live. */
    private static String escape(String term) {
        return term
                .replace(FormulaRepository.LIKE_ESCAPE_CHARACTER,
                        FormulaRepository.LIKE_ESCAPE_CHARACTER + FormulaRepository.LIKE_ESCAPE_CHARACTER)
                .replace("%", FormulaRepository.LIKE_ESCAPE_CHARACTER + "%")
                .replace("_", FormulaRepository.LIKE_ESCAPE_CHARACTER + "_");
    }

    private Formula savePremix(String code, String name) {
        return formulaRepository.save(formula(code, name, true));
    }

    private Formula formula(String code, String name, boolean isPremix) {
        return Formula.builder().variant(variant).code(code).name(name).site(site).formulator(formulator)
                .status(development).isPremix(isPremix).build();
    }

    private void recordUse(Formula daughter, Formula premix) {
        premixUseRepository.save(FormulaPremixUse.builder().formula(daughter).premixFormula(premix).build());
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

    /** Suffixes a value so rows left behind by other classes cannot collide on a unique column. */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
