package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for creating a Multisourcing group, with the issuing raw material as its first member.
 *
 * <p>
 * The group's composition identity is <strong>not</strong> carried here: the server derives it from
 * {@code rawMaterialId}'s ACTIVE composition (ingredient and allergen entries merged, percentages summed per
 * substance), so a client cannot declare who is interchangeable with whom.
 *
 * <p>
 * {@code rawMaterialId} is resolved before anything is written — an unknown one is a 404 rather than a group with a
 * dangling member. This is not an authorization check: tenancy is schema-based and there is no per-material ownership
 * model.
 *
 * <p>
 * The bounds below are the same numbers the create dialog validates against, so the two layers cannot disagree about
 * what is acceptable. {@code code} has <strong>no imposed format</strong> — no pattern and no prefix — and is unique
 * case- and whitespace-insensitively across active and inactive groups; the service normalises and checks it, and
 * {@code uq_multisourcing_group_code_lower} is the backstop.
 *
 * <p>
 * A blank {@code name} or {@code comment} is a legal value and is stored as {@code NULL}.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * POST /v1/multisourcing-groups
 * {
 *   "rawMaterialId": "6b1f...",
 *   "code": "MSG-1001",
 *   "name": "Glycerin 99.5%",
 *   "comment": "Interchangeable across three manufacturers"
 * }
 * </pre>
 *
 * @param rawMaterialId the raw material that becomes the group's first member; required
 * @param code the Group Code; required, at most 50 characters, no imposed format
 * @param name the optional Group Name; at most 150 characters, blank stored as NULL
 * @param comment the optional free-text comment; at most 500 characters, blank stored as NULL
 * @since 1.0
 */
public record CreateMultisourcingGroupRequest(
        @NotNull(message = "{validation.multisourcing.group.rawmaterial.id.required}") UUID rawMaterialId,
        @NotBlank(message = "{validation.multisourcing.group.code.required}") @Size(max = 50,
                message = "{validation.multisourcing.group.code.size}") String code,
        @Size(max = 150, message = "{validation.multisourcing.group.name.size}") String name,
        @Size(max = 500, message = "{validation.multisourcing.group.comment.size}") String comment) {
}
