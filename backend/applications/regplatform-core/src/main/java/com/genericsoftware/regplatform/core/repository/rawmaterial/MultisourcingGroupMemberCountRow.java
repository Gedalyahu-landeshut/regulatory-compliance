package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.util.UUID;

/**
 * Flat projection of one group's member count, read for a whole set of groups in a single grouped query.
 *
 * <p>
 * This is what keeps the candidate list at a fixed two queries instead of one count per row. The candidate endpoint is
 * hit on every debounced keystroke of the assign dialog, so a per-row count would be a per-row-per-keystroke query.
 *
 * @param groupId the group ID
 * @param memberCount the number of raw materials in that group
 * @since 1.0
 */
public record MultisourcingGroupMemberCountRow(UUID groupId, Long memberCount) {
}
