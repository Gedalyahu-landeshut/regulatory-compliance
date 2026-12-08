package com.genericsoftware.regplatform.core.exception;

/**
 * Base exception class for all application-specific exceptions.
 *
 * <p>
 * Stores the i18n message key and parameters for resolution at response time.
 */
public abstract class BaseException extends RuntimeException {
    private final String messageKey;
    private final Object[] parameters;

    /**
     * Creates a new exception with a message key and parameters for i18n resolution.
     *
     * @param messageKey the i18n message key (e.g., "exception.substance.not.found.by.id")
     * @param parameters parameters to format into the message {0}, {1}, etc.
     */
    protected BaseException(String messageKey, Object... parameters) {
        super(messageKey);
        this.messageKey = messageKey;
        this.parameters = parameters;
    }

    /**
     * Creates a new exception with a message key, parameters, and cause.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     * @param parameters parameters to format into the message
     */
    protected BaseException(String messageKey, Throwable cause, Object... parameters) {
        super(messageKey, cause);
        this.messageKey = messageKey;
        this.parameters = parameters;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public Object[] getParameters() {
        return parameters;
    }
}
