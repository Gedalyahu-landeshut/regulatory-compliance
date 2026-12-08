package com.genericsoftware.regplatform.core.repository.rawmaterial;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Flat projection of one main origin of a raw material, with its share (MP-733). Loaded for a whole set of materials in
 * one query.
 *
 * @param rawMaterialId the raw material
 * @param name the main origin's name
 * @param percentage the origin's share of the material, {@code null} when not filled in
 * @since 1.0
 */
public record RawMaterialOriginShareRow(UUID rawMaterialId, String name, BigDecimal percentage) {
}
