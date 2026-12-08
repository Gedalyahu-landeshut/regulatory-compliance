package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceIdentifier;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceIdentifierResponse;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper for converting between SubstanceIdentifier entities and DTOs. Handles the conversion of collections of CAS and
 * EINECS numbers.
 */
public final class SubstanceIdentifierMapper {

    private SubstanceIdentifierMapper() {
    }

    /**
     * Convert a request DTO to an entity (without CAS/EINECS associations). The CAS and EINECS numbers need to be
     * handled separately by the service.
     *
     * @param request the request DTO
     * @param substance the parent substance entity
     * @return the SubstanceIdentifier entity
     */
    public static SubstanceIdentifier toEntity(SubstanceIdentifierRequest request, Substance substance) {
        return SubstanceIdentifier.builder().source(request.source()).substance(substance).build();
    }

    /**
     * Convert a list of request DTOs to entities.
     *
     * @param requests the list of request DTOs
     * @param substance the parent substance entity
     * @return the list of SubstanceIdentifier entities
     */
    public static List<SubstanceIdentifier> toEntityList(List<SubstanceIdentifierRequest> requests,
            Substance substance) {
        if (requests == null) {
            return Collections.emptyList();
        }
        return requests.stream().map(req -> toEntity(req, substance)).collect(Collectors.toList());
    }

    /**
     * Convert an entity to a response DTO.
     *
     * @param entity the SubstanceIdentifier entity
     * @return the response DTO
     */
    public static SubstanceIdentifierResponse toResponse(SubstanceIdentifier entity) {
        // Extract CAS numbers from associations
        Set<String> casNumbers = entity.getCasNumbers().stream().map(assoc -> assoc.getCasNumber().getValue())
                .collect(Collectors.toSet());

        // Extract EINECS numbers from associations
        Set<String> einecsNumbers = entity.getEinecsNumbers().stream().map(assoc -> assoc.getEinecsNumber().getValue())
                .collect(Collectors.toSet());

        return new SubstanceIdentifierResponse(entity.getId(), casNumbers, einecsNumbers, entity.getSource(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Convert a list of entities to response DTOs.
     *
     * @param entities the list of SubstanceIdentifier entities
     * @return the list of response DTOs
     */
    public static List<SubstanceIdentifierResponse> toResponseList(List<SubstanceIdentifier> entities) {
        if (entities == null) {
            return Collections.emptyList();
        }
        return entities.stream().map(SubstanceIdentifierMapper::toResponse).collect(Collectors.toList());
    }
}
