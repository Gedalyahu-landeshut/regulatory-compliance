package com.genericsoftware.regplatform.core.dto.rawmaterial;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for editing a Multisourcing group's <strong>identity</strong>: Group Code, Group Name and Comment, and
 * nothing else.
 *
 * <p>
 * This record deliberately uses <strong>plain nullable components rather than {@code Optional<T>}</strong>, which is
 * {@code backend/CLAUDE.md}'s clearable-field carve-out. Jackson deserialises an omitted key and an explicit JSON
 * {@code null} to the same {@code Optional.empty()}, and {@code Optional.of(null)} throws, so an {@code Optional}
 * component can be set but never cleared — and clearing the Group Name or the Comment is a required behaviour (AC-E3):
 * blank is a real value that empties the field, exactly as leaving it empty at creation does. The carve-out's condition
 * is met: the sole client, the identity card's save, submits all three components on every write.
 *
 * <p>
 * Contract for {@code name} and {@code comment} (<strong>replacement</strong> semantics):
 *
 * <pre>
 * key omitted         column set to NULL
 * "name": null        column set to NULL
 * "name": "   "       column set to NULL (blank trims to null)
 * "name": "Glycerin"  column set to Glycerin
 * </pre>
 *
 * <p>
 * Contract for {@code code}: mandatory, so it has no cleared state. A blank one is a 400 carrying the field-level
 * pointer {@code #/code}. It stays at most 50 characters with <strong>no imposed format</strong>, and a value already
 * held by another group — active or inactive, in any letter case — is refused with the same
 * {@code exception.duplicate.multisourcing.group.code} refusal the create path returns, so the message reads
 * identically on the create dialog and on the identity card. The edited group is excluded from that comparison, so
 * re-saving a group without touching its code is not a clash with itself.
 *
 * <p>
 * This write touches identity only. The group's composition identity rows, its member list and its {@code active} flag
 * are never modified, which is what makes editing a retired group from the catalog safe: relabelling a group moves
 * nobody, revives nothing and changes who may join it not at all.
 *
 * <p>
 * Usage example:
 *
 * <pre>
 * PATCH /v1/multisourcing-groups/d4c2...
 * {
 *   "code": "MSG-1001",
 *   "name": null,
 *   "comment": "Reviewed 2026-10"
 * }
 * </pre>
 *
 * @param code the Group Code; required, at most 50 characters, no imposed format, never cleared
 * @param name the Group Name (replacement: absent or null clears the column; at most 150 characters when present)
 * @param comment the free-text comment (replacement: absent or null clears the column; at most 500 characters when
 * present)
 * @since 1.0
 */
public record UpdateMultisourcingGroupIdentityRequest(
        @NotBlank(message = "{validation.multisourcing.group.code.required}") @Size(max = 50,
                message = "{validation.multisourcing.group.code.size}") String code,
        @Size(max = 150, message = "{validation.multisourcing.group.name.size}") String name,
        @Size(max = 500, message = "{validation.multisourcing.group.comment.size}") String comment) {
}
