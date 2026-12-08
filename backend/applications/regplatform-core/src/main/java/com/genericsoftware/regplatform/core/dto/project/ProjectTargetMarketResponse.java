package com.genericsoftware.regplatform.core.dto.project;

/**
 * One target market of a project (MP-729, Regulatory card) - a {@code country} row (a country or a zone such as EU),
 * linked through {@code project_target_market}.
 *
 * <p>
 * A country deactivated after it was linked is still returned, so a saved project keeps reading what it saved.
 *
 * @param code the country code, the value {@code UpdateProjectRequest#targetMarketCodes} sends back
 * @param name the display name
 * @since 1.0
 */
public record ProjectTargetMarketResponse(String code, String name) {
}
