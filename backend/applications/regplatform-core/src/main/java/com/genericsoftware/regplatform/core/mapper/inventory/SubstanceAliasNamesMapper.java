package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasValue;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Static utility mapper turning batch-loaded substance alias rows into the per-substance "alias type id to alias name"
 * maps served on composition entries and in the formula grid's INCI column (MP-690 Delta 1 item 4a, AC18).
 *
 * <p>
 * Keys are alias TYPE ids as strings - admin-managed reference data, so a type added in the admin console appears with
 * no code change. Blank values are dropped: a missing key means "no name of that type".
 *
 * @since 1.0
 */
public final class SubstanceAliasNamesMapper {

    private SubstanceAliasNamesMapper() {
    }

    /**
     * Groups alias rows by substance.
     *
     * @param aliases the alias rows of any number of substances
     * @return alias names by alias-type id, by substance id; substances without a non-blank alias are absent
     */
    public static Map<UUID, Map<String, String>> toNamesBySubstance(List<SubstanceAliasValue> aliases) {
        Map<UUID, Map<String, String>> namesBySubstance = new HashMap<>();
        aliases.stream().filter(alias -> alias.value() != null && !alias.value().isBlank())
                .forEach(alias -> namesBySubstance.computeIfAbsent(alias.substanceId(), id -> new LinkedHashMap<>())
                        .put(alias.aliasTypeId().toString(), alias.value()));
        return namesBySubstance;
    }

    /**
     * Returns one substance's alias names, never {@code null}.
     *
     * @param namesBySubstance the grouped names
     * @param substanceId the substance
     * @return the substance's alias names by alias-type id, empty when it has none
     */
    public static Map<String, String> namesOf(Map<UUID, Map<String, String>> namesBySubstance, UUID substanceId) {
        return namesBySubstance.getOrDefault(substanceId, Map.of());
    }
}
