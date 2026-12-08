package com.genericsoftware.regplatform.core.dto.inventory.inci;

/**
 * Response DTO indicating whether an INCI is currently in use.
 *
 * <p>
 * Provides information about INCI usage status to determine if deletion is allowed.
 *
 * @param used true if the INCI is referenced by any Substance or SubstanceAlias, false otherwise
 * @since 1.0
 */
public record InciUsageResponse(boolean used) {
}
