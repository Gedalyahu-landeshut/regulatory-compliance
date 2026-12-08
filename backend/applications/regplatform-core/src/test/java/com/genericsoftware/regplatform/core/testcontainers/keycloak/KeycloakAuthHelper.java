package com.genericsoftware.regplatform.core.testcontainers.keycloak;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

/**
 * Injectable helper service for Keycloak authentication in integration tests.
 * <p>
 * Provides convenient methods for: - Getting JWT tokens for test users - Creating authorization headers -
 * Pre-configured headers for common test users
 * <p>
 * This class is auto-registered as a Spring bean when KeycloakContainer is present.
 */
@RequiredArgsConstructor
@Slf4j
public class KeycloakAuthHelper {

    private final KeycloakContainer keycloakContainer;
    private final TestRestTemplate restTemplate = new TestRestTemplate();

    // Test user credentials from realm-dev.json
    public static final String SYSADMIN_USER = "sysadmin";
    public static final String SYSADMIN_PASSWORD = "sysadmin";

    public static final String REGAFFAIRS_USER = "regaffairs";
    public static final String REGAFFAIRS_PASSWORD = "regaffairs";

    // Client credentials from dev-realm.json
    private static final String CLIENT_ID = "dev-client";
    private static final String CLIENT_SECRET = "dev-client-secret";

    /**
     * Get JWT access token for a specific user.
     * 
     * @param username The username
     * @param password The password
     * @return JWT access token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public String getToken(String username, String password) {
        String tokenUrl = keycloakContainer.getTokenEndpoint();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> requestBody = new LinkedMultiValueMap<>();
        requestBody.add("grant_type", "password");
        requestBody.add("client_id", CLIENT_ID);
        requestBody.add("client_secret", CLIENT_SECRET);
        requestBody.add("username", username);
        requestBody.add("password", password);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, entity, Map.class);
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String token = (String) response.getBody().get("access_token");
                if (token != null) {
                    log.debug("Successfully obtained token for user: {}", username);
                    return token;
                }
            }

            // Authentication failed
            String errorMsg = String.format("Authentication failed for user '%s' - Status: %s, Body: %s", username,
                    response.getStatusCode(), response.getBody());
            log.error(errorMsg);
            throw new KeycloakAuthenticationException(errorMsg);

        } catch (Exception e) {
            if (e instanceof KeycloakAuthenticationException) {
                throw e; // Re-throw our custom exception
            }
            String errorMsg =
                    String.format("Failed to obtain token for user '%s' due to: %s", username, e.getMessage());
            log.error(errorMsg, e);
            throw new KeycloakAuthenticationException(errorMsg, e);
        }
    }

    /**
     * Get JWT token for sysadmin user (SYSTEM_ADMINISTRATOR role).
     *
     * @return JWT access token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public String sysadminToken() {
        return getToken(SYSADMIN_USER, SYSADMIN_PASSWORD);
    }

    /**
     * Get JWT token for regulatory affairs specialist user (REGULATORY_AFFAIRS_SPECIALIST role).
     *
     * @return JWT access token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public String regaffairsToken() {
        return getToken(REGAFFAIRS_USER, REGAFFAIRS_PASSWORD);
    }

    /**
     * Create HTTP headers with Authorization bearer token.
     * 
     * @param token JWT access token (must not be null)
     * @return HttpHeaders with authorization
     */
    public HttpHeaders createAuthHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);
        return headers;
    }

    /**
     * Create pre-configured authorization headers for sysadmin user.
     *
     * @return HttpHeaders with sysadmin JWT token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public HttpHeaders sysadminHeaders() {
        return createAuthHeaders(sysadminToken());
    }

    /**
     * Create pre-configured authorization headers for regulatory affairs specialist user.
     *
     * @return HttpHeaders with regulatory affairs specialist JWT token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public HttpHeaders regaffairsHeaders() {
        return createAuthHeaders(regaffairsToken());
    }

    /**
     * Create authorization headers for custom user.
     *
     * @param username Username
     * @param password Password
     * @return HttpHeaders with custom user JWT token
     * @throws KeycloakAuthenticationException if authentication fails
     */
    public HttpHeaders headersFor(String username, String password) {
        return createAuthHeaders(getToken(username, password));
    }
}
