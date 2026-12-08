package com.genericsoftware.regplatform.core.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TextNormalization Unit Tests")
class TextNormalizationTest {

    private static final String NO_BREAK_SPACE = String.valueOf((char) 0x00A0);
    private static final String FIGURE_SPACE = String.valueOf((char) 0x2007);
    private static final String NARROW_NO_BREAK_SPACE = String.valueOf((char) 0x202F);

    @Test
    @DisplayName("trimToNull returns null for null")
    void trimToNull_returnsNull_when_inputIsNull() {
        assertThat(TextNormalization.trimToNull(null)).isNull();
    }

    @Test
    @DisplayName("trimToNull returns null when nothing but spaces is left, including no-break spaces")
    void trimToNull_returnsNull_when_onlySpaces() {
        assertThat(TextNormalization.trimToNull("")).isNull();
        assertThat(TextNormalization.trimToNull(" \t\n ")).isNull();
        assertThat(TextNormalization.trimToNull(NO_BREAK_SPACE + FIGURE_SPACE + NARROW_NO_BREAK_SPACE)).isNull();
    }

    @Test
    @DisplayName("trimToNull removes the spaces String.strip() leaves standing")
    void trimToNull_removesNoBreakSpaces_that_stripKeeps() {
        String padded = NO_BREAK_SPACE + FIGURE_SPACE + "Tank 1" + NARROW_NO_BREAK_SPACE + " ";

        assertThat(padded.strip()).isNotEqualTo("Tank 1");
        assertThat(TextNormalization.trimToNull(padded)).isEqualTo("Tank 1");
    }

    @Test
    @DisplayName("trimToNull keeps interior spaces")
    void trimToNull_keepsInteriorSpaces_when_textHasThem() {
        assertThat(TextNormalization.trimToNull("  Tank  1 ")).isEqualTo("Tank  1");
    }
}
