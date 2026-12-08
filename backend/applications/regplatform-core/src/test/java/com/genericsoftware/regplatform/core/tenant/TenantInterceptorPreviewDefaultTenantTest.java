package com.genericsoftware.regplatform.core.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.genericsoftware.regplatform.core.config.HybridRoutingDataSource;
import com.genericsoftware.regplatform.core.config.ManagedPreviewProperties;
import com.genericsoftware.regplatform.core.exception.TenantNotFoundException;
import com.genericsoftware.regplatform.core.security.CustomJwtAuthenticationToken;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

class TenantInterceptorPreviewDefaultTenantTest {

    private final HybridRoutingDataSource routing = mock(HybridRoutingDataSource.class);

    @AfterEach
    void tearDown() {
        TenantContext.clear();
        SecurityContextHolder.clearContext();
    }

    private static void signIn(Map<String, Object> claims) {
        Jwt.Builder jwt = Jwt.withTokenValue("t").header("alg", "none").issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60)).claim("preferred_username", "reviewer");
        claims.forEach(jwt::claim);
        SecurityContextHolder.getContext().setAuthentication(new CustomJwtAuthenticationToken(jwt.build()));
    }

    private boolean handle(TenantInterceptor interceptor) throws Exception {
        return interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), new Object());
    }

    @Test
    void managedPreviewUsesDefaultTenantWhenClaimMissing() throws Exception {
        when(routing.isTenantConfigured("dev")).thenReturn(true);
        TenantInterceptor interceptor = new TenantInterceptor(routing, null,
                new ManagedPreviewProperties(true, "pv_1_42_abcd1234", "dev"));
        signIn(Map.of());

        assertThat(handle(interceptor)).isTrue();
        assertThat(TenantContext.getTenantId()).isEqualTo("dev");
    }

    @Test
    void explicitClaimStillWinsInManagedPreview() throws Exception {
        when(routing.isTenantConfigured("dev")).thenReturn(true);
        when(routing.isTenantConfigured("test")).thenReturn(true);
        TenantInterceptor interceptor = new TenantInterceptor(routing, null,
                new ManagedPreviewProperties(true, "pv_1_42_abcd1234", "dev"));
        signIn(Map.of("tenant_id", "test"));

        assertThat(handle(interceptor)).isTrue();
        assertThat(TenantContext.getTenantId()).isEqualTo("test");
    }

    @Test
    void defaultTenantIsIgnoredOutsideManagedPreview() {
        TenantInterceptor interceptor =
                new TenantInterceptor(routing, null, new ManagedPreviewProperties(false, "regplatform_dev", "dev"));
        signIn(Map.of());

        assertThatThrownBy(() -> handle(interceptor)).isInstanceOf(TenantNotFoundException.class);
    }

    @Test
    void unknownDefaultTenantFailsAtStartup() {
        when(routing.isTenantConfigured("nope")).thenReturn(false);
        assertThatThrownBy(() -> new TenantInterceptor(routing, null,
                new ManagedPreviewProperties(true, "pv_1_42_abcd1234", "nope")))
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("not a configured tenant");
    }
}
