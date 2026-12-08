package com.genericsoftware.regplatform.core.util;

/**
 * Text normalisation shared by services that must store trimmed values.
 *
 * <p>
 * <strong>The trim is wider than {@link String#strip()}, deliberately.</strong> {@code strip()} is defined by
 * {@link Character#isWhitespace(char)}, which is <em>false</em> for U+00A0, U+2007 and U+202F - all three of which the
 * browser's {@code trim()} removes. A value led by a no-break space would survive {@code strip()}, satisfy a unique
 * constraint, and land beside its visually identical twin. This trim removes every character for which
 * {@code Character.isWhitespace(c) || Character.isSpaceChar(c)} holds - a superset of the class the CHECK constraints
 * that guard these names in the database enumerate (ASCII whitespace plus U+00A0, U+2007 and U+202F).
 *
 * @since 1.0
 */
public final class TextNormalization {

    private TextNormalization() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Trims every leading and trailing space character, returning {@code null} when nothing is left.
     *
     * @param text the raw text, possibly null
     * @return the trimmed text, or {@code null} when the input is null or holds nothing but spaces
     */
    public static String trimToNull(String text) {
        if (text == null) {
            return null;
        }
        int start = 0;
        int end = text.length();
        while (start < end && isSpace(text.charAt(start))) {
            start++;
        }
        while (end > start && isSpace(text.charAt(end - 1))) {
            end--;
        }
        return start == end ? null : text.substring(start, end);
    }

    private static boolean isSpace(char character) {
        return Character.isWhitespace(character) || Character.isSpaceChar(character);
    }
}
