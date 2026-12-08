package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.util.UUID;

/**
 * Response DTO for one row of the Multisourcing-group candidate list: the groups a raw material may join.
 *
 * <p>
 * A group reaches this list only when its stored composition identity is <strong>exactly</strong> the calling
 * material's — same substances at the same percentages, ingredients and allergens taken together, order irrelevant,
 * compared on the substance id and never on any of its names — <em>and</em> the group is active, <em>and</em> it does
 * not already hold the material. A group differing by one percentage or by one allergen is <strong>absent</strong> from
 * the result, never flagged: the client must not be able to show one.
 *
 * <p>
 * The list carries no {@code active} flag, because every row in it is active by construction, and no audit fields: the
 * assign dialog renders a code, a name, a comment and a count.
 *
 * @param id the group ID
 * @param code the Group Code
 * @param name the Group Name, or null
 * @param comment the free-text comment, or null
 * @param memberCount the number of raw materials already in the group, counted at read time
 * @see MultisourcingGroupResponse
 * @since 1.0
 */
public record MultisourcingGroupSummaryResponse(UUID id, String code, String name, String comment, long memberCount) {
}
