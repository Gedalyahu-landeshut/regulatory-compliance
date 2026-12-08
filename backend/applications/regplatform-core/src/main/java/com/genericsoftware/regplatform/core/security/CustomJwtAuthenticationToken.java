package com.genericsoftware.regplatform.core.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

/**
 * Custom JWT Authentication Token that extracts username from Keycloak's preferred_username claim instead of the
 * default sub claim (which contains a UUID).
 *
 * <p>
 * This implementation also provides convenient methods to access both the username and Keycloak user ID, and handles
 * Keycloak-specific authority extraction from realm_access and resource_access claims.
 *
 * <p>
 * Usage in SecurityConfig:
 * 
 * <pre>
 * .oauth2ResourceServer(oauth2 -> oauth2
 *     .jwt(jwt -> jwt.jwtAuthenticationConverter(CustomJwtAuthenticationToken::new)))
 * </pre>
 *
 * @since 1.0
 */
public class CustomJwtAuthenticationToken extends JwtAuthenticationToken {

    /**
     * Constructor that takes only JWT and extracts authorities internally. This allows using
     * CustomJwtAuthenticationToken::new as a method reference.
     *
     * @param jwt the JWT token from Keycloak
     */
    public CustomJwtAuthenticationToken(Jwt jwt) {
        super(jwt, extractAuthorities(jwt));
    }

    /**
     * Returns the username from the preferred_username claim. This overrides the default behavior which returns the sub
     * claim (UUID).
     *
     * @return the username, or "system" if not available
     */
    @Override
    public String getName() {
        return getUsername();
    }

    /**
     * Get the username from Keycloak's preferred_username claim.
     *
     * @return the username, or "system" as fallback
     */
    public String getUsername() {
        String username = getToken().getClaimAsString("preferred_username");
        return username != null ? username : "system";
    }

    /**
     * Get the Keycloak user ID (UUID) from the sub claim.
     *
     * @return the Keycloak user UUID
     */
    public String getId() {
        return getToken().getSubject();
    }

    /**
     * Get the email from Keycloak's email claim.
     *
     * @return the email, or {@code null} if not present on the token
     */
    public String getEmail() {
        return getToken().getClaimAsString("email");
    }

    /**
     * Extract authorities from Keycloak JWT token structure.
     *
     * <p>
     * Keycloak stores roles in non-standard JWT claims:
     * <ul>
     * <li>realm_access.roles - Realm-level roles</li>
     * <li>resource_access.{client-id}.roles - Client-specific roles</li>
     * </ul>
     *
     * <p>
     * Each role is converted to a Spring Security GrantedAuthority with "ROLE_" prefix.
     *
     * @param jwt the JWT token
     * @return collection of granted authorities extracted from the token
     */
    private static Collection<GrantedAuthority> extractAuthorities(Jwt jwt) {
        var authorities = new ArrayList<GrantedAuthority>();

        // Extract realm roles from realm_access.roles claim
        var realmAccess = jwt.getClaimAsMap("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            @SuppressWarnings("unchecked")
            var roles = (Collection<String>) realmAccess.get("roles");
            roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
        }

        // Extract client-specific roles from resource_access.{client-id}.roles claim
        var resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null) {
            @SuppressWarnings("unchecked")
            var clientAccess = (Map<String, Object>) resourceAccess.get("dev-client");
            if (clientAccess != null && clientAccess.containsKey("roles")) {
                @SuppressWarnings("unchecked")
                var clientRoles = (Collection<String>) clientAccess.get("roles");
                clientRoles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role)));
            }
        }

        return authorities;
    }
}
