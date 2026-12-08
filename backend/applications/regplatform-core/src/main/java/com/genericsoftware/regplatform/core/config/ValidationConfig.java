package com.genericsoftware.regplatform.core.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import jakarta.validation.Validator;

/**
 * Configuration for Jakarta Bean Validation with MessageSource integration.
 *
 * <p>
 * Enables validation messages to be resolved from Spring's MessageSource (messages.properties files) instead of the
 * standard ValidationMessages.properties. This allows us to use the same message files for validation and other i18n
 * messages.
 *
 * <p>
 * Supports message keys in validation annotations using the `{message.key}` syntax:
 * 
 * <pre>
 * @NotBlank(message = "{validation.country.code.required}")
 * String countryCode;
 * </pre>
 *
 * @since 1.0
 */
@Configuration
@RequiredArgsConstructor
public class ValidationConfig {

    private final MessageSource messageSource;

    /**
     * Configures the validator factory to use Spring's MessageSource for validation messages.
     *
     * <p>
     * This bean overrides the default Spring Boot validator to resolve validation messages from messages.properties
     * (and locale-specific variants) using the configured MessageSource.
     *
     * @return configured LocalValidatorFactoryBean
     */
    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean validatorFactoryBean = new LocalValidatorFactoryBean();
        validatorFactoryBean.setValidationMessageSource(messageSource);
        return validatorFactoryBean;
    }

    /**
     * Provides the JSR-303 Validator bean.
     *
     * @return the configured Validator instance
     */
    @Bean
    public Validator validatorBean(LocalValidatorFactoryBean validatorFactoryBean) {
        return validatorFactoryBean.getValidator();
    }
}
