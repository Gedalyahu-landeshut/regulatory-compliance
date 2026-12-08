package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupComposition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for {@link MultisourcingGroupComposition} rows: a group's composition identity.
 *
 * <p>
 * The candidate probe that compares a material's composition against every group's identity is <em>not</em> here: it
 * answers in groups rather than in identity rows, and the number of {substance, percentage} pairs it compares is the
 * size of the calling composition, so it is a dynamic predicate. It lives in
 * {@link MultisourcingGroupSpecification#identityEqualTo} and runs through {@link MultisourcingGroupRepository}'s
 * {@code JpaSpecificationExecutor}.
 *
 * @see MultisourcingGroupSpecification
 * @since 1.0
 */
@Repository
public interface MultisourcingGroupCompositionRepository extends JpaRepository<MultisourcingGroupComposition, UUID> {

    /**
     * The identity rows of one group — the {substance, percentage} set its members share.
     *
     * @param groupId the group ID
     * @return the group's identity rows, in no particular order (the set carries no order)
     */
    List<MultisourcingGroupComposition> findByGroupId(UUID groupId);

    /**
     * Whether any group's identity still references this substance.
     *
     * <p>
     * Fronts {@code fk_multisourcing_group_composition_substance ... ON DELETE RESTRICT} so the substance delete path
     * can refuse readably instead of letting an opaque constraint error surface. Because a group is never deleted, that
     * refusal can be permanent.
     *
     * @param substanceId the substance ID
     * @return true if at least one group identity references the substance
     */
    boolean existsBySubstanceId(UUID substanceId);
}
