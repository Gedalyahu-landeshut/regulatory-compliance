package com.genericsoftware.regplatform.core.security;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Service for validating JWT tokens with Keycloak's introspection endpoint.
 *
 * <p>
 * Performs real-time validation by calling Keycloak on every request to check if the session is still active. This
 * ensures immediate logout when sessions are terminated in Keycloak.
 *
 * <p>
 * <b>Performance Impact</b>: Adds ~10-50ms latency per request due to HTTP call to Keycloak.
 *
 * <p>
 * <b>When Token is Invalid</b>:
 *
 * <ul>
 * <li>Session terminated by admin
 * <li>User logged out from another device
 * <li>Token revoked
 * <li>Session expired on Keycloak server
 * </ul>
 *
 * @since 1.0.0
 */
@Service
@ConditionalOnProperty(name = "app.security.token-introspection.enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class KeycloakTokenValidator {

    private final RestTemplate restTemplate = new RestTemplate();
    private final BearerTokenResolver bearerTokenResolver = new DefaultBearerTokenResolver();

    @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
    private String issuerUri;

    @Value("${app.security.token-introspection.client-id}")
    private String clientId;

    @Value("${app.security.token-introspection.client-secret}")
    private String clientSecret;

    /**
     * Validates if a JWT token is still active on Keycloak server.
     *
     * <p>
     * Calls Keycloak's token introspection endpoint to check real-time token status. This catches cases where the token
     * is valid (not expired) but the session was terminated.
     *
     * @param token the JWT access token to validate
     * @return true if token is active, false otherwise
     */
    public boolean isTokenActive(String token) {
        String introspectionUrl = issuerUri + "/protocol/openid-connect/token/introspect";

        try {
            // Build introspection request
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("token", token);
            body.add("client_id", clientId);
            body.add("client_secret", clientSecret);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            // Call Keycloak introspection endpoint
            ResponseEntity<Map> response = restTemplate.postForEntity(introspectionUrl, request, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Boolean active = (Boolean) response.getBody().get("active");
                if (Boolean.FALSE.equals(active)) {
                    log.warn("Token introspection returned inactive token");
                }
                return Boolean.TRUE.equals(active);
            }

            log.error("Token introspection failed with status: {}", response.getStatusCode());
            return false;

        } catch (RestClientException e) {
            log.error("Failed to introspect token with Keycloak: {}", e.getMessage());
            // On error, fail closed (reject token)
            return false;
        }
    }

    /**
     * Extracts JWT token from HTTP request using Spring Security's bearer token resolver.
     *
     * <p>
     * Uses {@link DefaultBearerTokenResolver} which follows RFC 6750 standard for extracting bearer tokens from:
     * <ul>
     * <li>Authorization header: {@code Authorization: Bearer <token>}
     * <li>Form-encoded body parameter (if enabled)
     * <li>URI query parameter (NOT recommended by spec)
     * </ul>
     *
     * @param request the HTTP servlet request
     * @return JWT token without "Bearer " prefix, or null if not present
     * @see DefaultBearerTokenResolver
     */
    public String extractToken(HttpServletRequest request) {
        return bearerTokenResolver.resolve(request);
    }
}
