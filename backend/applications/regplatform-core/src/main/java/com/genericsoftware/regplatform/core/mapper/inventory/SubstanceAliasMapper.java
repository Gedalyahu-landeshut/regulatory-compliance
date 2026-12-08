package com.genericsoftware.regplatform.core.mapper.inventory;

import com.genericsoftware.regplatform.core.domain.inventory.Inci;
import com.genericsoftware.regplatform.core.domain.inventory.substance.Substance;
import com.genericsoftware.regplatform.core.domain.inventory.substance.SubstanceAlias;
import com.genericsoftware.regplatform.core.domain.referencedata.substance.SubstanceAliasType;
import com.genericsoftware.regplatform.core.dto.inventory.substance.CreateSubstanceAliasRequest;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasTypeWithValuesResponse;
import com.genericsoftware.regplatform.core.dto.inventory.substance.SubstanceAliasValueResponse;
import com.genericsoftware.regplatform.core.mapper.referencedata.substance.SubstanceAliasTypeMapper;
import java.util.List;

/**
 * Mapper utility for converting between SubstanceAlias domain objects and DTOs.
 *
 * <p>
 * Provides static methods for transforming SubstanceAlias entities to response DTOs and creating new entities from
 * requests.
 *
 * @since 1.0
 */
public final class SubstanceAliasMapper {

    private SubstanceAliasMapper() {
        // Private constructor to prevent instantiation
    }

    /**
     * Converts a SubstanceAlias entity to response DTO.
     *
     * @param entity the SubstanceAlias entity
     * @return response DTO with complete alias data including INCI reference
     */
    public static SubstanceAliasResponse toResponse(SubstanceAlias entity) {
        return new SubstanceAliasResponse(entity.getId(), entity.getSubstance().getId(), entity.getAliasType().getId(),
                entity.getAliasType().getName(), InciMapper.toResponse(entity.getInci()), entity.getCreatedDate(),
                entity.getCreatedBy(), entity.getModifiedDate(), entity.getModifiedBy());
    }

    /**
     * Converts a list of SubstanceAlias entities to response DTOs.
     *
     * @param entities the SubstanceAlias entities
     * @return list of response DTOs
     */
    public static List<SubstanceAliasResponse> toResponseList(List<SubstanceAlias> entities) {
        return entities.stream().map(SubstanceAliasMapper::toResponse).toList();
    }

    /**
     * Converts a CreateSubstanceAliasRequest to SubstanceAlias entity.
     *
     * @param request the creation request
     * @param substance the associated substance
     * @param aliasType the associated alias type
     * @param inci the associated INCI ingredient
     * @return SubstanceAlias entity (without audit fields, set by JPA)
     */
    public static SubstanceAlias toEntity(CreateSubstanceAliasRequest request, Substance substance,
            SubstanceAliasType aliasType, Inci inci) {
        return SubstanceAlias.builder().substance(substance).aliasType(aliasType).inci(inci).build();
    }

    /**
     * Converts a SubstanceAlias entity to a SubstanceAliasValueResponse.
     *
     * <p>
     * Creates a value response containing the INCI and assignment audit fields.
     *
     * @param alias the SubstanceAlias entity
     * @return response DTO with assignment details
     */
    public static SubstanceAliasValueResponse toAliasValueResponse(SubstanceAlias alias) {
        return new SubstanceAliasValueResponse(alias.getId(), InciMapper.toResponse(alias.getInci()),
                alias.getCreatedDate(), alias.getCreatedBy(), alias.getModifiedDate(), alias.getModifiedBy());
    }

    /**
     * Converts a SubstanceAliasType with its assigned values to a response DTO.
     *
     * <p>
     * Groups all assigned INCI values for a given alias type into the response. If no assignments exist for this alias
     * type, the values list will be empty.
     *
     * @param aliasType the SubstanceAliasType entity
     * @param assignments the list of SubstanceAlias assignments for this type
     * @return response DTO with alias type and its values
     */
    public static SubstanceAliasTypeWithValuesResponse toAliasTypeWithValuesResponse(SubstanceAliasType aliasType,
            List<SubstanceAlias> assignments) {
        List<SubstanceAliasValueResponse> values =
                assignments.stream().map(SubstanceAliasMapper::toAliasValueResponse).toList();
        return new SubstanceAliasTypeWithValuesResponse(SubstanceAliasTypeMapper.toResponse(aliasType), values);
    }
}
