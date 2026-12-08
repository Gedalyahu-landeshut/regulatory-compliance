package com.genericsoftware.regplatform.core.service.referencedata.formulation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Proves the MP-724 message keys exist in BOTH {@code messages.properties} and {@code messages_fr.properties}, and read
 * correctly in French.
 *
 * <p>
 * A key missing from the French bundle renders as the English text (or the raw key) to a French user, which no request
 * test notices unless it happens to send {@code Accept-Language: fr} for that exact key.
 *
 * @since 1.0
 */
@DisplayName("MP-724 equipment reference data messages (EN + FR)")
class EquipmentReferenceDataMessagesTest {

    private static final Set<String> KEY_PREFIXES = Set.of("validation.equipment.", "validation.action.",
            "exception.equipment.", "exception.action.", "exception.site.in.use.by.equipment");

    private ReloadableResourceBundleMessageSource messageSource;

    @BeforeEach
    void setUp() {
        messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages");
        messageSource.setDefaultEncoding("UTF-8");
        // Pin each assertion to the bundle it names rather than to the JVM's default locale
        messageSource.setFallbackToSystemLocale(false);
    }

    @Test
    @DisplayName("every MP-724 key in the English bundle has a French translation that differs from the English text")
    void everyEnglishKey_hasADistinctFrenchTranslation() throws IOException {
        Properties english = load("/messages.properties");
        Properties french = load("/messages_fr.properties");

        Set<String> keys =
                english.stringPropertyNames().stream().filter(key -> KEY_PREFIXES.stream().anyMatch(key::startsWith))
                        .collect(Collectors.toCollection(TreeSet::new));

        assertThat(keys).isNotEmpty();
        assertThat(keys).allSatisfy(key -> {
            assertThat(french.getProperty(key)).as("French text of %s", key).isNotBlank();
            assertThat(french.getProperty(key)).as("French text of %s", key).isNotEqualTo(english.getProperty(key));
        });
    }

    @Test
    @DisplayName("a French message without arguments keeps single apostrophes, because Spring skips MessageFormat for it")
    void frenchMessagesWithoutArguments_doNotDoubleTheApostrophe() throws IOException {
        Properties english = load("/messages.properties");
        Properties french = load("/messages_fr.properties");

        Set<String> keys =
                english.stringPropertyNames().stream().filter(key -> KEY_PREFIXES.stream().anyMatch(key::startsWith))
                        .filter(key -> !hasArguments(english, key)).collect(Collectors.toCollection(TreeSet::new));

        assertThat(keys).isNotEmpty();
        assertThat(keys).allSatisfy(
                key -> assertThat(french.getProperty(key)).as("French text of %s", key).doesNotContain("''"));
    }

    @Test
    @DisplayName("the equipment description size message reads correctly in English and in French")
    void descriptionSize_resolvesInBothLanguages() {
        assertThat(messageSource.getMessage("validation.equipment.description.size", null, Locale.ENGLISH))
                .isEqualTo("Equipment description must not exceed 2000 characters");
        assertThat(messageSource.getMessage("validation.equipment.description.size", null, Locale.FRENCH))
                .isEqualTo("La description de l'équipement ne doit pas dépasser 2000 caractères");
    }

    private static boolean hasArguments(Properties bundle, String key) {
        return bundle.getProperty(key).contains("{0}");
    }

    private static Properties load(String resource) throws IOException {
        Properties properties = new Properties();
        try (InputStream stream = EquipmentReferenceDataMessagesTest.class.getResourceAsStream(resource);
                InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }
}
