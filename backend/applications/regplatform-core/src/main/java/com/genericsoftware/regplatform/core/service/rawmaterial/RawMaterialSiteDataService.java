package com.genericsoftware.regplatform.core.service.rawmaterial;

import com.genericsoftware.regplatform.core.domain.rawmaterial.composition.CompositionStatus;
import com.genericsoftware.regplatform.core.dto.rawmaterial.InciEntryResponse;
import com.genericsoftware.regplatform.core.dto.rawmaterial.RawmaterialSiteDataResponse;
import com.genericsoftware.regplatform.core.mapper.inventory.SubstanceAliasNamesMapper;
import com.genericsoftware.regplatform.core.mapper.rawmaterial.RawmaterialSiteDataMapper;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceCasValue;
import com.genericsoftware.regplatform.core.repository.inventory.SubstanceIdentifierRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceAliasRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionInventoryAssignmentRepository;
import com.genericsoftware.regplatform.core.repository.inventory.substance.SubstanceFunctionName;
import com.genericsoftware.regplatform.core.repository.rawmaterial.AllergenCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.CompositionInciRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.IngredientCompositionRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialCandidateRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialOriginShareRow;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialRepository;
import com.genericsoftware.regplatform.core.repository.rawmaterial.RawMaterialSiteDataRow;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Resolves raw materials for ONE industrial site as the formula composition grid needs them, and searches the raw
 * materials a formula line may take (MP-690 AC2, AC7, AC9, AC17-AC19; MP-733).
 *
 * <p>
 * <strong>Statement count is independent of the number of materials and substances.</strong> Resolving any number of
 * materials costs at most seven queries, one per concern, each a {@code WHERE ... IN (:ids)} flat projection: the
 * site-resolved material rows (which also carry the manufacturer), the ACTIVE compositions' ingredients, their
 * allergens, the materials' main origins, and - only when there is at least one substance - the substances' alias
 * names, CAS numbers and Function Inventory names. They are assembled in memory with maps. The search adds one
 * candidate query.
 *
 * @see RawMaterialFormulaEligibility
 * @since 1.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class RawMaterialSiteDataService {

    /** Separator of a material's CAS numbers in {@code casNumber}. */
    private static final String CAS_SEPARATOR = ", ";

    /** INCI order (AC17): most concentrated first, unknown concentrations last, then EU name. */
    private static final Comparator<CompositionInciRow> INCI_ORDER =
            Comparator.comparing(CompositionInciRow::percentageUsed, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(CompositionInciRow::euName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));

    private final RawMaterialRepository rawMaterialRepository;
    private final IngredientCompositionRepository ingredientCompositionRepository;
    private final AllergenCompositionRepository allergenCompositionRepository;
    private final SubstanceAliasRepository substanceAliasRepository;
    private final SubstanceIdentifierRepository substanceIdentifierRepository;
    private final SubstanceFunctionInventoryAssignmentRepository functionInventoryAssignmentRepository;
    private final RawMaterialOriginRepository rawMaterialOriginRepository;

    /**
     * Resolves the given raw materials at one site - one response per requested id that exists, in request order.
     * Eligibility is NOT applied here: a material already in a formula must still render after its status changed.
     *
     * @param rawMaterialIds the raw materials; duplicates are resolved once
     * @param siteId the industrial site
     * @return the site data, in request order
     */
    public List<RawmaterialSiteDataResponse> findSiteData(List<UUID> rawMaterialIds, UUID siteId) {
        log.debug("Resolving {} raw materials at site {}", rawMaterialIds.size(), siteId);
        List<UUID> distinctIds = rawMaterialIds.stream().distinct().toList();
        if (distinctIds.isEmpty()) {
            return List.of();
        }
        Map<UUID, RawMaterialSiteDataRow> rowsById = rawMaterialRepository.findSiteDataRows(distinctIds, siteId)
                .stream().collect(Collectors.toMap(RawMaterialSiteDataRow::rawMaterialId, Function.identity()));
        if (rowsById.isEmpty()) {
            return List.of();
        }
        List<RawMaterialSiteDataRow> orderedRows =
                distinctIds.stream().map(rowsById::get).filter(Objects::nonNull).toList();
        return assemble(orderedRows);
    }

    /**
     * Searches the raw materials a formula line may take at one site (AC2): a case-insensitive match on the commercial
     * name or the material's code at that site - restricted to internal statuses flagged usable in formulas. The
     * supplier, INCI names and CAS numbers are deliberately not searched (user decision, 2026-10-04).
     *
     * <p>
     * Ranked by the QUERY ({@link RawMaterialRepository#findFormulaCandidates}): exact match, then starts with the
     * term, then contains it - code before name within each tier. This method keeps that order. Every match is returned
     * - there is no result limit.
     *
     * @param query the search term; blank returns nothing
     * @param siteId the formula's industrial site
     * @return the ranked candidates, each resolved at the site
     */
    public List<RawmaterialSiteDataResponse> searchFormulaCandidates(String query, UUID siteId) {
        String needle = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return List.of();
        }
        log.debug("Searching formula candidates for '{}' at site {}", needle, siteId);
        List<UUID> rankedIds = rawMaterialRepository.findFormulaCandidates(needle, siteId).stream()
                .map(RawMaterialCandidateRow::rawMaterialId).toList();
        return findSiteData(rankedIds, siteId);
    }

    private List<RawmaterialSiteDataResponse> assemble(List<RawMaterialSiteDataRow> rows) {
        List<UUID> ids = rows.stream().map(RawMaterialSiteDataRow::rawMaterialId).toList();
        List<CompositionInciRow> inciRows = Stream.concat(
                ingredientCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE).stream(),
                allergenCompositionRepository.findInciRowsByRawMaterialIdIn(ids, CompositionStatus.ACTIVE).stream())
                .toList();
        Set<UUID> substanceIds = inciRows.stream().map(CompositionInciRow::substanceId).collect(Collectors.toSet());
        Map<UUID, Map<String, String>> aliasNames = loadAliasNames(substanceIds);
        Map<UUID, List<String>> casNumbers = loadCasNumbers(substanceIds);
        Map<UUID, List<String>> functionNames = loadFunctionNames(substanceIds);
        Map<UUID, List<RawMaterialOriginShareRow>> originsByMaterial = loadOrigins(ids);
        Map<UUID, List<CompositionInciRow>> inciByMaterial =
                inciRows.stream().collect(Collectors.groupingBy(CompositionInciRow::rawMaterialId));

        return rows.stream().map(row -> {
            List<CompositionInciRow> entries =
                    inciByMaterial.getOrDefault(row.rawMaterialId(), List.of()).stream().sorted(INCI_ORDER).toList();
            List<InciEntryResponse> inci = entries.stream().map(entry -> RawmaterialSiteDataMapper.toInciEntry(entry,
                    SubstanceAliasNamesMapper.namesOf(aliasNames, entry.substanceId()))).toList();
            return RawmaterialSiteDataMapper.toResponse(row, inci, joinCasNumbers(entries, casNumbers),
                    distinctValues(entries, functionNames),
                    originsByMaterial.getOrDefault(row.rawMaterialId(), List.of()));
        }).toList();
    }

    private Map<UUID, Map<String, String>> loadAliasNames(Collection<UUID> substanceIds) {
        if (substanceIds.isEmpty()) {
            return Map.of();
        }
        return SubstanceAliasNamesMapper.toNamesBySubstance(substanceAliasRepository.findBySubstanceIdIn(substanceIds));
    }

    private Map<UUID, List<String>> loadCasNumbers(Collection<UUID> substanceIds) {
        if (substanceIds.isEmpty()) {
            return Map.of();
        }
        return substanceIdentifierRepository.findCasValuesBySubstanceIdIn(substanceIds).stream()
                .collect(Collectors.groupingBy(SubstanceCasValue::substanceId, LinkedHashMap::new,
                        Collectors.mapping(SubstanceCasValue::casNumber, Collectors.toList())));
    }

    private Map<UUID, List<String>> loadFunctionNames(Collection<UUID> substanceIds) {
        if (substanceIds.isEmpty()) {
            return Map.of();
        }
        return functionInventoryAssignmentRepository.findFunctionNamesBySubstanceIdIn(substanceIds).stream()
                .collect(Collectors.groupingBy(SubstanceFunctionName::substanceId, LinkedHashMap::new,
                        Collectors.mapping(SubstanceFunctionName::functionName, Collectors.toList())));
    }

    private Map<UUID, List<RawMaterialOriginShareRow>> loadOrigins(Collection<UUID> rawMaterialIds) {
        return rawMaterialOriginRepository.findOriginSharesByRawMaterialIdIn(rawMaterialIds).stream()
                .collect(Collectors.groupingBy(RawMaterialOriginShareRow::rawMaterialId));
    }

    private static String joinCasNumbers(List<CompositionInciRow> entries, Map<UUID, List<String>> casNumbers) {
        String joined = String.join(CAS_SEPARATOR, distinctValues(entries, casNumbers));
        return joined.isEmpty() ? null : joined;
    }

    /**
     * Flattens the per-substance values of a material's composition entries, walking the entries in their (INCI) order;
     * a value already seen is dropped, so the first occurrence wins.
     */
    private static List<String> distinctValues(List<CompositionInciRow> entries,
            Map<UUID, List<String>> valuesBySubstance) {
        return entries.stream()
                .flatMap(entry -> valuesBySubstance.getOrDefault(entry.substanceId(), List.of()).stream()).distinct()
                .toList();
    }
}
