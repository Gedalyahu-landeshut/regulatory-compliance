package com.genericsoftware.regplatform.core.dto.error;

/**
 * RFC 9457 compliant validation error representation.
 *
 * <p>
 * Represents a single validation error with JSON Pointer (RFC 6901) to indicate the location of the error in the
 * request.
 *
 * <p>
 * Example:
 *
 * <pre>
 * {
 *   "detail": "Impurity name is required",
 *   "pointer": "#/name"
 * }
 * </pre>
 *
 * @param detail Human-readable error message (localized)
 * @param pointer JSON Pointer (RFC 6901) indicating error location (e.g., "#/name", "#/address/city")
 * @since 1.0
 * @see <a href="https://www.rfc-editor.org/rfc/rfc9457.html">RFC 9457 - Problem Details for HTTP APIs</a>
 * @see <a href="https://www.rfc-editor.org/rfc/rfc6901.html">RFC 6901 - JSON Pointer</a>
 */
public record ValidationError(String detail, String pointer) {
}
