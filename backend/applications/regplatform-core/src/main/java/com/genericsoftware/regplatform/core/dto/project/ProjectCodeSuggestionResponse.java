package com.genericsoftware.regplatform.core.dto.project;

/**
 * Response DTO for a suggested (not yet reserved) Project Code.
 *
 * @param code the suggested code, e.g. "PRJ5235MA"
 * @since 1.0
 */
public record ProjectCodeSuggestionResponse(String code) {
}
