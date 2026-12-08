package com.genericsoftware.regplatform.core.exception;

/**
 * Exception thrown when attempting to delete a resource that is currently in use.
 *
 * <p>
 * This exception maps to HTTP 409 Conflict status code.
 *
 * @since 1.0
 */
public class ResourceInUseException extends BaseException {

    /**
     * Creates a new ResourceInUseException with a message key and parameters.
     *
     * @param messageKey the i18n message key
     * @param parameters parameters to format into the message
     */
    public ResourceInUseException(String messageKey, Object... parameters) {
        super(messageKey, parameters);
    }

    /**
     * Creates a new ResourceInUseException with a message key, cause, and parameters.
     *
     * @param messageKey the i18n message key
     * @param cause the root cause exception
     * @param parameters parameters to format into the message
     */
    public ResourceInUseException(String messageKey, Throwable cause, Object... parameters) {
        super(messageKey, cause, parameters);
    }
}
