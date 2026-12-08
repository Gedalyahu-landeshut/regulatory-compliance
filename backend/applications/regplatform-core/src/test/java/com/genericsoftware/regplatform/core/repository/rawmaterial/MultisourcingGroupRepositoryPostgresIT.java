package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.config.PostgresIntegrationTest;
import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroup;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Multisourcing group repository integration tests against a real PostgreSQL container.
 *
 * <p>
 * Inherits every test of {@link MultisourcingGroupRepositoryIT} and adds <strong>one</strong> of its own, which is the
 * single documented exception to this project's "a concrete IT subclass carries only its annotation" rule. The reason
 * it cannot live in the shared base: it asserts the behaviour of {@code uq_multisourcing_group_code_lower}, a
 * <em>functional</em> unique index on {@code LOWER(code)}, and H2 has no functional indexes — so the test is meaningful
 * on this profile and on no other.
 *
 * <p>
 * The index is created by {@code @Sql} rather than inherited from V035, because <strong>no test in this repository runs
 * a migration</strong>: {@code flyway.enabled} is {@code false} on both test profiles and
 * {@code PostgresApplicationContextInitializer} forces {@code ddl-auto=create}, so every test schema is built from the
 * entity mappings. That harness is pre-existing configuration and is deliberately left alone here; creating the one
 * index this assertion needs is the narrow alternative to re-plumbing it. {@code IF NOT EXISTS} keeps the statement
 * replayable against the shared container.
 *
 * <p>
 * Requires Docker, so it runs on CI and not in an agent sandbox.
 *
 * @see MultisourcingGroupRepositoryIT
 * @since 1.0
 */
@PostgresIntegrationTest
class MultisourcingGroupRepositoryPostgresIT extends MultisourcingGroupRepositoryIT {

    @Test
    @Sql(statements = "CREATE UNIQUE INDEX IF NOT EXISTS uq_multisourcing_group_code_lower "
            + "ON multisourcing_group (LOWER(code))")
    @DisplayName("the LOWER(code) unique index rejects a Group Code that differs only in letter case")
    void uniqueIndexOnLowerCode_rejectsTheInsert_when_onlyTheLetterCaseDiffers() {
        // Given - the holder is stored upper-case, and is INACTIVE: a retired group keeps its Group Code, so being
        // inactive must not excuse the clash either
        MultisourcingGroup holder =
                groupRepository.saveAndFlush(MultisourcingGroup.builder().code("MSG-1001").active(false).build());
        assertThat(holder.getId()).isNotNull();

        // When & Then - the database refuses it, independently of the service's existsByCodeIgnoreCase pre-check.
        // A plain UNIQUE (code) would have accepted this row and minted a second group under the same visible code.
        assertThatThrownBy(
                () -> groupRepository.saveAndFlush(MultisourcingGroup.builder().code("msg-1001").active(true).build()))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
