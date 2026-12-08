package com.genericsoftware.regplatform.core.testcontainers.keycloak;

/**
 * Exception thrown when Keycloak authentication fails in test scenarios.
 * 
 * This exception indicates that JWT token retrieval failed, which typically means: - Invalid credentials - Keycloak
 * container not ready - Network/connectivity issues - Realm configuration problems
 * 
 * In test environments, authentication failure is usually unexpected and indicates a configuration issue that should be
 * addressed immediately.
 */
public class KeycloakAuthenticationException extends RuntimeException {

    /**
     * Create exception with message.
     * 
     * @param message Error description
     */
    public KeycloakAuthenticationException(String message) {
        super(message);
    }

    /**
     * Create exception with message and cause.
     * 
     * @param message Error description
     * @param cause Root cause
     */
    public KeycloakAuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
