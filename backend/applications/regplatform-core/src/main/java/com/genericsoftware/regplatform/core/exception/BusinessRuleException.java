package com.genericsoftware.regplatform.core.exception;

/**
 * Exception thrown when a business rule is violated.
 *
 * <p>
 * Uses messageKey-based architecture for i18n support.
 */
public class BusinessRuleException extends BaseException {

    /**
     * Constructs a BusinessRuleException with message key.
     *
     * @param messageKey the i18n message key (e.g., "error.business.rule.violation")
     */
    public BusinessRuleException(String messageKey) {
        super(messageKey);
    }

    /**
     * Constructs a BusinessRuleException with message key and parameters.
     *
     * @param messageKey the i18n message key
     * @param parameters values to format into the message {0}, {1}, etc.
     */
    public BusinessRuleException(String messageKey, Object... parameters) {
        super(messageKey, parameters);
    }

    /**
     * Constructs a BusinessRuleException with message key and cause.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     */
    public BusinessRuleException(String messageKey, Throwable cause) {
        super(messageKey, cause);
    }
}
