package com.genericsoftware.regplatform.core.dto.variant;

import jakarta.validation.constraints.Pattern;

import java.util.Optional;

/**
 * Request DTO for updating a Variant (partial update support).
 *
 * <p>
 * {@code texture}, {@code fragrance} and {@code color} are only ever populated through this update path, never at
 * creation. As with every {@code Optional}-field update record in this codebase, an omitted key and an explicit
 * {@code null} are both deserialized as {@code Optional.empty()} - so for {@code name}, {@code code}, {@code shade},
 * {@code description}, {@code texture} and {@code fragrance} there is no way to clear a previously-set value through
 * this endpoint, only to leave it untouched or replace it with a new non-null value.
 *
 * <p>
 * {@code color} is the one exception, scoped to this field alone because a colour swatch has a genuine "clear the
 * swatch" interaction that free-text fields do not: sending {@code "color": ""} (an explicit empty string, distinct
 * from an omitted key or an explicit {@code null}) is treated as a sentinel that clears the colour back to
 * {@code null}. This is not a general pattern for this DTO - the other fields keep the standard
 * {@code Optional.ifPresent} semantics described above.
 *
 * @param name the variant name (unique within the parent project)
 * @param code the variant code (globally unique)
 * @param shade the shade/colour descriptor
 * @param description a free-text description
 * @param texture the texture descriptor
 * @param fragrance the fragrance descriptor
 * @param color the colour-swatch hex code (e.g. {@code #1a1a1a}), distinct from the free-text {@code shade} descriptor;
 * validated against {@code #RRGGBB} when present, or an empty string to clear a previously-set colour
 * @since 1.0
 */
public record UpdateVariantRequest(Optional<String> name, Optional<String> code, Optional<String> shade,
        Optional<String> description, Optional<String> texture, Optional<String> fragrance,
        Optional<@Pattern(regexp = "^$|^#[0-9A-Fa-f]{6}$",
                message = "{validation.variant.color.invalid}") String> color) {
}
