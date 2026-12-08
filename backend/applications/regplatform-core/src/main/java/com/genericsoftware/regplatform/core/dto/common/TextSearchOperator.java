package com.genericsoftware.regplatform.core.dto.common;

/**
 * Defines text search operator types for text-based search queries across all modules.
 *
 * <p>
 * This enum controls how text patterns are applied when searching text fields in Substance, INCI, Impurity, and other
 * modules. Each operator generates a different SQL LIKE pattern:
 *
 * <ul>
 * <li>STARTS_WITH: Matches text at the beginning of the field (pattern: "text%")</li>
 * <li>CONTAINS: Matches text anywhere in the field (pattern: "%text%")</li>
 * </ul>
 *
 * <p>
 * Example usage in Substance search:
 *
 * <pre>
 * POST /v1/substances/search
 * {
 *   "text": "sodium",
 *   "textOperator": "STARTS_WITH"  // Finds "Sodium Chloride" but not "Monosodium Glutamate"
 * }
 * </pre>
 *
 * <p>
 * Example usage in INCI search:
 *
 * <pre>
 * GET /v1/incis/search?text=aqua&textOperator=CONTAINS  // Finds "Aqua" and "Disodium Aqua"
 * </pre>
 *
 * <p>
 * Example usage in Impurity search:
 *
 * <pre>
 * GET /v1/impurities/search?text=lead&textOperator=STARTS_WITH  // Finds "Lead Acetate" but not "Heavy Lead"
 * </pre>
 *
 * @since 1.0
 */
public enum TextSearchOperator {
    /**
     * Matches text at the beginning of the field.
     *
     * <p>
     * Generates SQL pattern: "text%"
     *
     * <p>
     * Example: "sodium" matches "Sodium Chloride" but NOT "Monosodium Glutamate"
     */
    STARTS_WITH {
        @Override
        public String applyPattern(String text) {
            return text + "%";
        }
    },

    /**
     * Matches text anywhere in the field.
     *
     * <p>
     * Generates SQL pattern: "%text%"
     *
     * <p>
     * Example: "sodium" matches both "Sodium Chloride" AND "Monosodium Glutamate"
     */
    CONTAINS {
        @Override
        public String applyPattern(String text) {
            return "%" + text + "%";
        }
    };

    /**
     * Applies the search pattern to the given text based on the operator type.
     *
     * @param text the search text to apply the pattern to (should be lowercase)
     * @return the formatted pattern string with wildcards for SQL LIKE operations
     */
    public abstract String applyPattern(String text);
}
