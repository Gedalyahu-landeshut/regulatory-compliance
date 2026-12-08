package com.genericsoftware.regplatform.core.domain.inventory.impurity;

/**
 * Enum representing concentration units for impurity restrictions.
 *
 * <p>
 * Used to specify the unit for maximum allowed concentration of impurities:
 * <ul>
 * <li>PPM - Parts Per Million (1/1,000,000)</li>
 * <li>PPB - Parts Per Billion (1/1,000,000,000)</li>
 * <li>PERCENT - Percentage (1/100)</li>
 * </ul>
 *
 * <p>
 * The unit must always be stored together with the concentration value. No automatic unit conversion is performed by
 * the backend.
 *
 * @since 1.0
 */
public enum ConcentrationUnit {
    PPM, PPB, PERCENT
}
