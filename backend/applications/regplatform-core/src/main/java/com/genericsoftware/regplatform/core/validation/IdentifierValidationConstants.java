package com.genericsoftware.regplatform.core.validation;

import java.util.regex.Pattern;

/**
 * Constants for substance identifier validation.
 *
 * <p>
 * Contains regex patterns for validating CAS and EINECS numbers according to their standard formats.
 * </p>
 *
 * @since 1.0
 */
public final class IdentifierValidationConstants {

    /**
     * CAS number format: 2-7 digits, dash, 2 digits, dash, 1 digit (e.g., "7439-92-1").
     */
    public static final Pattern CAS_NUMBER_PATTERN = Pattern.compile("^\\d{2,7}-\\d{2}-\\d$");

    /**
     * EINECS number format: starts with 2-5, followed by 2 digits, dash, 3 digits, dash, 1 digit (e.g., "200-001-8").
     */
    public static final Pattern EINECS_NUMBER_PATTERN = Pattern.compile("^[2-5]\\d{2}-\\d{3}-\\d$");

    private IdentifierValidationConstants() {
        // Prevent instantiation
    }
}
