package com.genericsoftware.regplatform.core.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration properties for raw material code generation.
 *
 * <p>
 * Provides configurable settings for code generation including the prefix used for generated codes. Can be configured
 * via application.yaml or environment variables.
 *
 * <p>
 * Example configuration:
 *
 * <pre>
 * app:
 *   raw-material:
 *     code-generation:
 *       prefix: "SAMP-"
 * </pre>
 *
 * Or via environment variable:
 *
 * <pre>
 * RAW_MATERIAL_CODE_PREFIX=SAMP-
 * </pre>
 *
 * @since 1.0
 */
@Component
@ConfigurationProperties(prefix = "app.raw-material.code-generation")
@Getter
@Setter
public class RawMaterialCodeGenerationProperties {

    /**
     * The prefix for generated raw material codes (e.g., "SAMP-").
     *
     * <p>
     * Default: "SAMP-"
     */
    private String prefix = "SAMP-";
}
