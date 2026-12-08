package com.genericsoftware.regplatform.core.dto.rawmaterial;

import java.math.BigDecimal;

/**
 * One main origin of a raw material, with its share, as shown in the formula grid's Origins column (MP-733).
 *
 * @param name the main origin's name, e.g. {@code Natural}
 * @param percentage the origin's share of the material in percent, {@code null} when not filled in
 * @since 1.0
 */
public record RawMaterialOriginShareResponse(String name, BigDecimal percentage) {
}
