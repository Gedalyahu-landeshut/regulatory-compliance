package com.genericsoftware.regplatform.core.config;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Composite annotation for multi-tenant H2 integration tests.
 *
 * <p>
 * Configures Spring Boot test context with:
 * <ul>
 * <li>H2 in-memory databases for tenant-a and tenant-b</li>
 * <li>Multi-tenant routing datasource enabled</li>
 * <li>Schema auto-creation via Hibernate (ddl-auto: create-drop)</li>
 * <li>Flyway disabled (not needed for H2 tests)</li>
 * </ul>
 *
 * <p>
 * <b>Usage:</b>
 * 
 * <pre>
 * {@literal @}MultiTenantH2IntegrationTest
 * class MyServiceMultiTenantTest {
 *
 *     {@literal @}Test
 *     void testTenantIsolation() {
 *         TenantContext.setTenantId("tenant-a");
 *         // Test logic for tenant-a
 *
 *         TenantContext.setTenantId("tenant-b");
 *         // Test logic for tenant-b - should be isolated
 *     }
 * }
 * </pre>
 *
 * <p>
 * <b>Test Profile:</b> Loads {@code application-h2-multitenant.yaml} configuration.
 *
 * @see SpringBootTest
 * @see ActiveProfiles
 * @since 2.0
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@SpringBootTest
@ActiveProfiles("h2-multitenant")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public @interface MultiTenantH2IntegrationTest {
}
