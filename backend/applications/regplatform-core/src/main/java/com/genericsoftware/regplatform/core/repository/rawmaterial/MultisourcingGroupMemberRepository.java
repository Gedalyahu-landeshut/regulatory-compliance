package com.genericsoftware.regplatform.core.repository.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.MultisourcingGroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for {@link MultisourcingGroupMember} rows: which raw material belongs to which group.
 *
 * <p>
 * Every read here is keyed on an id column ({@code rawmaterial_id} or {@code group_id}) rather than on an association,
 * because {@code group} is an HQL reserved word and the association is mapped read-only.
 *
 * @since 1.0
 */
@Repository
public interface MultisourcingGroupMemberRepository extends JpaRepository<MultisourcingGroupMember, UUID> {

    /**
     * The membership of one raw material, if it has one.
     *
     * <p>
     * At most one row can exist — {@code uq_multisourcing_group_member_rawmaterial} — which is why this returns an
     * {@link Optional} rather than a list.
     *
     * @param rawmaterialId the raw material ID
     * @return the membership row, or empty when the material belongs to no group
     */
    Optional<MultisourcingGroupMember> findByRawmaterialId(UUID rawmaterialId);

    /**
     * Whether a raw material already belongs to a group.
     *
     * @param rawmaterialId the raw material ID
     * @return true if the material is already a member of some group
     */
    boolean existsByRawmaterialId(UUID rawmaterialId);

    /**
     * How many members a group currently has. Answers "did the last member just leave?".
     *
     * @param groupId the group ID
     * @return the member count
     */
    long countByGroupId(UUID groupId);

    /**
     * Removes a raw material's membership. A no-op when it has none.
     *
     * @param rawmaterialId the raw material ID
     */
    void deleteByRawmaterialId(UUID rawmaterialId);

    /**
     * Member counts for a whole set of groups, in one grouped query.
     *
     * <p>
     * This is the batched alternative to one {@code COUNT} per row, which on the candidate list would be one query per
     * row per debounced keystroke. Groups with no member are absent from the result, so a caller reads the count as
     * zero by default rather than expecting one row per id.
     *
     * @param groupIds the groups to count; callers return early on an empty set
     * @return one row per group that has at least one member
     */
    @Query("""
            SELECT new com.genericsoftware.regplatform.core.repository.rawmaterial.MultisourcingGroupMemberCountRow(
                   m.groupId, COUNT(m.id))
            FROM MultisourcingGroupMember m
            WHERE m.groupId IN :groupIds
            GROUP BY m.groupId
            """)
    List<MultisourcingGroupMemberCountRow> countMembersByGroupIdIn(@Param("groupIds") Collection<UUID> groupIds);
}
