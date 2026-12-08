package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.time.ZonedDateTime;
import java.util.UUID;

/**
 * Flat projection of one All-groups catalog row (MP-701 AC-E4): the group's own columns plus its member
 * <strong>count</strong>, read in the same query as the rows.
 *
 * <p>
 * The count is a grouped subquery rather than {@code members.size()} on a lazy collection, and the member list is not
 * fetch-joined: the catalog shows a count and nothing else, and one extra query per row would be one per row per page
 * change.
 *
 * @param id the group ID
 * @param code the Group Code
 * @param name the Group Name, or null
 * @param comment the free-text comment, or null
 * @param active false once the group's last member left; the catalog lists it all the same
 * @param createdDate the creation timestamp, possibly null for a system-written row
 * @param modifiedDate the last modification timestamp, possibly null
 * @param createdBy the creating user, possibly null for a system-written row
 * @param modifiedBy the last modifying user, possibly null
 * @param memberCount the number of raw materials in the group
 * @since 1.0
 */
public record MultisourcingGroupCatalogRow(UUID id, String code, String name, String comment, Boolean active,
        ZonedDateTime createdDate, ZonedDateTime modifiedDate, String createdBy, String modifiedBy, Long memberCount) {
}
