package com.genericsoftware.regplatform.core.domain.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.Site;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Persistence-mapping tests for the three MP-724 entities - {@link EquipmentType}, {@link Action} and {@link Equipment}
 * - run on H2 and on the PostgreSQL 17 Testcontainer.
 *
 * <p>
 * <strong>Why these tests write rows:</strong> both harnesses build their schema from the entity annotations (H2
 * {@code create-drop}, PostgreSQL {@code create}) with Flyway disabled, and Hibernate only WARNS when a generated
 * {@code CREATE TABLE} is rejected. A green context therefore proves nothing about the {@code action} table name
 * (design doc §4.2, OQ1): the proof is a row actually written to, and read back from, a table literally named
 * {@code action}, which {@link #persistAction_roundTrips_when_nameIsValid()} and
 * {@link #nativeCount_readsTheActionTable_when_aRowWasWritten()} do on each engine.
 *
 * <p>
 * <strong>What this does NOT verify:</strong> the Flyway migration. Its CHECK constraints are not declared on the
 * entities and so are absent here; the unique constraint {@code uq_equipment_site_name} is present only because
 * {@link Equipment} declares it on {@code @Table}. The migration SQL is first executed by the
 * {@code flyway-compatibility} PR check and by application startup.
 *
 * <p>
 * Uses the {@link EntityManager} directly: these tests exercise the mapping, not a repository.
 *
 * @since 1.0
 */
@Transactional
@DisplayName("MP-724 equipment reference data - persistence mapping")
public abstract class EquipmentReferenceDataPersistenceIT {

    @Autowired
    protected EntityManager entityManager;

    private Site siteA;
    private Site siteB;
    private EquipmentType tankType;

    @BeforeEach
    void setUp() {
        siteA = persist(Site.builder().code(unique("SITE")).name("Lyon Plant").build());
        siteB = persist(Site.builder().code(unique("SITE")).name("Orleans Plant").build());
        tankType = persist(EquipmentType.builder().name(unique("Tank")).build());
    }

    @Test
    @DisplayName("an Action row is written to the action table and read back")
    void persistAction_roundTrips_when_nameIsValid() {
        Action weigh = persist(Action.builder().name(unique("Weigh")).build());
        UUID id = weigh.getId();
        String name = weigh.getName();
        entityManager.clear();

        Action found = entityManager.find(Action.class, id);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo(name);
        assertThat(found.getActive()).isTrue();
    }

    @Test
    @DisplayName("native SQL against the unquoted action table sees the written row")
    void nativeCount_readsTheActionTable_when_aRowWasWritten() {
        String name = unique("Heat");
        persist(Action.builder().name(name).build());

        Number count = (Number) entityManager.createNativeQuery("SELECT COUNT(*) FROM action WHERE name = :name")
                .setParameter("name", name).getSingleResult();

        assertThat(count.longValue()).isEqualTo(1L);
    }

    @Test
    @DisplayName("an Action with a duplicate name is refused by uq_action_name")
    void persistAction_isRefused_when_nameAlreadyExists() {
        String name = unique("Mix");
        persist(Action.builder().name(name).build());

        assertThatThrownBy(() -> persist(Action.builder().name(name).build())).isInstanceOf(PersistenceException.class)
                .satisfies(
                        ex -> assertThat(causeChainMessages(ex).toLowerCase(Locale.ROOT)).contains("uq_action_name"));
    }

    @Test
    @DisplayName("an EquipmentType row is written and read back, active by default")
    void persistEquipmentType_roundTrips_when_nameIsValid() {
        UUID id = tankType.getId();
        String name = tankType.getName();
        entityManager.clear();

        EquipmentType found = entityManager.find(EquipmentType.class, id);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo(name);
        assertThat(found.getActive()).isTrue();
    }

    @Test
    @DisplayName("an Equipment row keeps its type, site and description")
    void persistEquipment_roundTrips_when_typeAndSiteAreSet() {
        Equipment tank = persist(Equipment.builder().name("Tank 1").equipmentType(tankType).site(siteA)
                .description("Stainless steel, 500 L").build());
        UUID id = tank.getId();
        entityManager.clear();

        Equipment found = entityManager.find(Equipment.class, id);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("Tank 1");
        assertThat(found.getEquipmentType().getId()).isEqualTo(tankType.getId());
        assertThat(found.getSite().getId()).isEqualTo(siteA.getId());
        assertThat(found.getDescription()).isEqualTo("Stainless steel, 500 L");
        assertThat(found.getActive()).isTrue();
    }

    @Test
    @DisplayName("the same equipment name on two different sites is accepted (AC4)")
    void persistEquipment_isAccepted_when_sameNameOnAnotherSite() {
        persist(Equipment.builder().name("Tank 1").equipmentType(tankType).site(siteA).build());

        assertThatCode(() -> persist(Equipment.builder().name("Tank 1").equipmentType(tankType).site(siteB).build()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("the same equipment name twice on one site is refused by uq_equipment_site_name (AC4)")
    void persistEquipment_isRefused_when_sameNameOnSameSite() {
        persist(Equipment.builder().name("Tank 1").equipmentType(tankType).site(siteA).build());

        assertThatThrownBy(
                () -> persist(Equipment.builder().name("Tank 1").equipmentType(tankType).site(siteA).build()))
                .isInstanceOf(PersistenceException.class)
                .satisfies(ex -> assertThat(causeChainMessages(ex).toLowerCase(Locale.ROOT))
                        .contains("uq_equipment_site_name"));
    }

    private <T> T persist(T entity) {
        entityManager.persist(entity);
        entityManager.flush();
        return entity;
    }

    private static String unique(String prefix) {
        return prefix + "-" + UUID.randomUUID();
    }

    private static String causeChainMessages(Throwable throwable) {
        StringBuilder messages = new StringBuilder();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            messages.append(current.getMessage()).append('\n');
        }
        return messages.toString();
    }
}
