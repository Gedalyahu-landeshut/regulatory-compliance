package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Response DTO for a Multisourcing group: the membership read, the create, the join, the identity edit and each row of
 * the All groups catalog.
 *
 * <p>
 * {@code memberCount} is a {@code COUNT} and never a member list: every surface shows a count, and member ordering and
 * comparison are a later ticket. Nothing here records a rank.
 *
 * <p>
 * {@code active} is read-only on this resource. It becomes {@code false} when the group's last member leaves and the
 * row survives — a group is never deleted. No request body carries it.
 *
 * <p>
 * <strong>{@code createdDate} and {@code createdBy} are never null on this response, by obligation.</strong> The
 * columns are nullable — {@code SystemAwareAuditingEntityListener} deliberately leaves the audit fields NULL for system
 * operations — while the approved client contract declares both non-optional. The only writer of a group row is an
 * authenticated user action, so both are populated in practice; for a row that somehow lacks them (a future migration
 * or a fix-up script) the mapper substitutes rather than propagating a null.
 *
 * @param id the group ID
 * @param code the Group Code; mandatory, unique case-insensitively across active and inactive groups
 * @param name the Group Name, or null
 * @param comment the free-text comment, or null
 * @param active false once the last member has left; the row still exists
 * @param memberCount the number of raw materials in the group, counted at read time
 * @param createdDate the creation timestamp; never null (substituted when the column is null)
 * @param modifiedDate the last modification timestamp
 * @param createdBy the user who created the group; never null (substituted when the column is null)
 * @param modifiedBy the user who last modified the group
 * @see MultisourcingGroupSummaryResponse
 * @since 1.0
 */
public record MultisourcingGroupResponse(UUID id, String code, String name, String comment, Boolean active,
        long memberCount, ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy) {
}
