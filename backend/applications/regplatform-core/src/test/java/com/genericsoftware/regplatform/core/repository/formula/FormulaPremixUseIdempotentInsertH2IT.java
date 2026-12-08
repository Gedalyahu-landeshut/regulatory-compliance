package com.genericsoftware.regplatform.core.repository.formula;

import com.genericsoftware.regplatform.core.config.H2IntegrationTest;
import com.genericsoftware.regplatform.core.domain.formula.Formula;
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
import com.genericsoftware.regplatform.core.util.DateTimeUtils;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

/**
 * Integration tests for {@link FormulaPremixUseRepository#insertUseIfAbsent(UUID, UUID, UUID, String, ZonedDateTime)} -
 * the idempotent write MP-691 reconciliation relies on.
 *
 * <p>
 * <strong>What makes these cases real:</strong> {@code uq_formula_premix_use} exists in the schema under test. It is
 * created by V028 in a deployed database, and no harness here runs Flyway - so {@code FormulaPremixUse} DECLARES the
 * constraint on its {@code @Table}, which is what puts it into the H2 schema Hibernate generates. Without it a second
 * insert of the same pair would simply add a second row and the test below would pass while proving nothing.
 *
 * <p>
 * <strong>Why the statement has no conflict target:</strong> H2 2.3.232 parses the bare {@code ON CONFLICT DO NOTHING}
 * and rejects {@code ON CONFLICT (formula_id, premix_formula_id)} with a syntax error, so a targeted statement could be
 * executed by no test harness in this repository. The bare form is equivalent on this table: the only other unique
 * index is the primary key, and {@code id} is a freshly generated UUID per call.
 *
 * @see FormulaPremixUseRepository
 * @since 1.0
 */
@H2IntegrationTest
@Transactional
@DisplayName("Formula pre-mix usage - idempotent insert (H2)")
class FormulaPremixUseIdempotentInsertH2IT {

    private static final String AUDIT_USER = "mdupont";

    @Autowired
    private FormulaRepository formulaRepository;

    @Autowired
    private FormulaPremixUseRepository premixUseRepository;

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

    private Formula daughter;
    private Formula premix;

    @BeforeEach
    void setUp() {
        Site site = siteRepository.save(Site.builder().code(unique("SITE")).name("Lyon Plant").active(true).build());
        TeamMember formulator = teamMemberRepository.save(TeamMember.builder().username(unique("mdupont"))
                .displayName("M. Dupont").initials("MD").active(true).build());
        FormulaStatus development = formulaStatus();
        Project project = projectRepository.save(Project.builder().code(unique("P")).name("Hydrating serum line")
                .projectStatus(projectStatus()).rinseStatus(rinseStatus()).build());
        Variant variant =
                variantRepository.save(Variant.builder().project(project).name("Rose").code(unique("V")).build());

        daughter = formulaRepository.save(Formula.builder().variant(variant).code(unique("F")).name("Day cream")
                .site(site).formulator(formulator).status(development).isPremix(false).build());
        premix = formulaRepository.save(Formula.builder().variant(variant).code(unique("PMX")).name("Preservative base")
                .site(site).formulator(formulator).status(development).isPremix(true).build());
    }

    @Test
    @DisplayName("the first insert records the pair and answers 1")
    void insertUseIfAbsent_recordsThePair_when_nothingIsRecordedYet() {
        int inserted = insert();

        entityManager.clear();

        assertThat(inserted).isEqualTo(1);
        assertThat(premixUseRepository.findPremixFormulaIdsByFormulaId(daughter.getId()))
                .containsExactly(premix.getId());
    }

    @Test
    @DisplayName("inserting the SAME pair twice does not throw, answers 0 the second time and leaves ONE row")
    void insertUseIfAbsent_isIdempotent_when_theSamePairIsInsertedTwice() {
        insert();

        int second = insert();

        entityManager.clear();
        assertThat(second).isZero();
        assertThat(premixUseRepository.findPremixFormulaIdsByFormulaId(daughter.getId()))
                .containsExactly(premix.getId());
        assertThat(premixUseRepository.countByPremixFormula_Id(premix.getId())).isEqualTo(1L);
    }

    @Test
    @DisplayName("a reconciliation run twice over the same referenced set raises nothing")
    void insertUseIfAbsent_raisesNothing_when_theReconciliationRunsTwice() {
        assertThatCode(() -> {
            insert();
            insert();
            entityManager.flush();
        }).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("the audit columns are written by the statement, which bypasses the auditing listener")
    void insertUseIfAbsent_writesTheAuditColumns_when_theRowIsInserted() {
        insert();

        entityManager.clear();

        assertThat(premixUseRepository.findByFormula_Id(daughter.getId())).singleElement().satisfies(use -> {
            assertThat(use.getCreatedBy()).isEqualTo(AUDIT_USER);
            assertThat(use.getModifiedBy()).isEqualTo(AUDIT_USER);
            assertThat(use.getCreatedDate()).isNotNull();
        });
    }

    private int insert() {
        return premixUseRepository.insertUseIfAbsent(UUID.randomUUID(), daughter.getId(), premix.getId(), AUDIT_USER,
                DateTimeUtils.nowUtc());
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
     * Suffixes a value so repeated runs and the rows other tests leave behind cannot collide on a unique column. Eight
     * hex characters, because {@code project.code} and {@code variant.code} are {@code VARCHAR(20)}.
     *
     * @param prefix the readable prefix
     * @return a unique value
     */
    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
