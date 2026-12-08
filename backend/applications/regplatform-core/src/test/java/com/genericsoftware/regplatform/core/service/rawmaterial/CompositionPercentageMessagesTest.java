package com.genericsoftware.regplatform.core.service.rawmaterial;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.math.BigDecimal;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Resolves the MP-731 message keys out of the real {@code messages.properties} and {@code messages_fr.properties},
 * proving AC4's "a clear message in English AND French".
 *
 * <p>
 * Asserting the exact rendered string, rather than merely that the key exists, is what catches the two ways these
 * entries go wrong silently:
 * <ul>
 * <li>a missing French entry falls back to the English text (or to the raw key), which no key-presence check
 * notices;</li>
 * <li>MessageFormat single-quote escaping — a message <em>with</em> arguments must double every apostrophe, and a
 * message <em>without</em> arguments must not, because Spring skips MessageFormat entirely when there are no arguments
 * and a doubled apostrophe would then reach the user verbatim.</li>
 * </ul>
 *
 * <p>
 * The message source is configured as the application configures it, with <strong>one deliberate difference</strong>:
 * {@code fallbackToSystemLocale} is turned off. {@link org.springframework.context.support.ResourceBundleMessageSource}
 * and its reloadable sibling default it to {@code true}, so resolving {@link Locale#ENGLISH} merges {@code messages_en}
 * (which does not exist), then the <em>system</em> locale's bundle, then {@code messages} — and on a machine whose
 * default locale is French the English assertions below would resolve the French text and fail for a reason that has
 * nothing to do with the code. Turning it off pins each assertion to the bundle it names. This is about test
 * determinism only: the application bean keeps the default, and nothing here asserts the application's fallback
 * behaviour.
 *
 * @see com.genericsoftware.regplatform.core.config.MessageSourceConfig
 */
@DisplayName("MP-731 Composition Percentage Messages (EN + FR)")
class CompositionPercentageMessagesTest {

    private static final BigDecimal USED_BELOW = new BigDecimal("1");
    private static final BigDecimal USED_ABOVE = new BigDecimal("7");
    private static final BigDecimal MIN = new BigDecimal("2");
    private static final BigDecimal MAX = new BigDecimal("5");

    private ReloadableResourceBundleMessageSource messageSource;

    @BeforeEach
    void setUp() {
        messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        // The one deliberate difference from MessageSourceConfig - see the class javadoc: without this, an English
        // assertion resolves through the JVM's default locale bundle and can come back in another language
        messageSource.setFallbackToSystemLocale(false);
    }

    @Test
    @DisplayName("AC4: the 'percentage used required' refusal reads correctly in English")
    void required_resolvesInEnglish() {
        // When
        String message = resolve("exception.composition.percentage.used.required", Locale.ENGLISH);

        // Then
        assertThat(message).isEqualTo("The % used is required as soon as a minimum or maximum percentage is entered");
    }

    @Test
    @DisplayName("AC4: the 'percentage used required' refusal reads correctly in French, with a single apostrophe")
    void required_resolvesInFrench() {
        // When
        String message = resolve("exception.composition.percentage.used.required", Locale.FRENCH);

        // Then
        assertThat(message)
                .isEqualTo("Le % utilisé est obligatoire dès qu'un pourcentage minimum ou maximum est saisi");
    }

    @Test
    @DisplayName("AC4: the 'below the minimum' refusal names both values in English")
    void belowMin_resolvesInEnglish() {
        // When
        String message = resolve("exception.composition.percentage.used.below.min", Locale.ENGLISH, USED_BELOW, MIN);

        // Then
        assertThat(message).isEqualTo("The % used ('1') cannot be lower than the minimum percentage ('2')");
    }

    @Test
    @DisplayName("AC4: the 'below the minimum' refusal names both values in French")
    void belowMin_resolvesInFrench() {
        // When
        String message = resolve("exception.composition.percentage.used.below.min", Locale.FRENCH, USED_BELOW, MIN);

        // Then
        assertThat(message).isEqualTo("Le % utilisé ('1') ne peut pas être inférieur au pourcentage minimum ('2')");
    }

    @Test
    @DisplayName("AC4: the 'above the maximum' refusal names both values in English")
    void aboveMax_resolvesInEnglish() {
        // When
        String message = resolve("exception.composition.percentage.used.above.max", Locale.ENGLISH, USED_ABOVE, MAX);

        // Then
        assertThat(message).isEqualTo("The % used ('7') cannot be greater than the maximum percentage ('5')");
    }

    @Test
    @DisplayName("AC4: the 'above the maximum' refusal names both values in French")
    void aboveMax_resolvesInFrench() {
        // When
        String message = resolve("exception.composition.percentage.used.above.max", Locale.FRENCH, USED_ABOVE, MAX);

        // Then
        assertThat(message).isEqualTo("Le % utilisé ('7') ne peut pas être supérieur au pourcentage maximum ('5')");
    }

    @Test
    @DisplayName("AC2: the reused 'min greater than max' refusal still resolves in both languages")
    void invalidRange_resolvesInBothLanguages() {
        // When
        String english = resolve("exception.composition.invalid.percentage.range", Locale.ENGLISH, MAX, MIN);
        String french = resolve("exception.composition.invalid.percentage.range", Locale.FRENCH, MAX, MIN);

        // Then
        assertThat(english).isEqualTo("Minimum percentage ('5') cannot be greater than maximum percentage ('2')");
        assertThat(french)
                .isEqualTo("Le pourcentage minimum ('5') ne peut pas être supérieur au pourcentage maximum ('2')");
    }

    /**
     * Resolves a key the way {@code GlobalExceptionHandler} does, failing if the key is absent rather than echoing it.
     *
     * @param key the i18n message key
     * @param locale the locale to resolve in
     * @param args the message arguments
     * @return the fully formatted message
     */
    private String resolve(String key, Locale locale, Object... args) {
        return messageSource.getMessage(key, args, locale);
    }
}
