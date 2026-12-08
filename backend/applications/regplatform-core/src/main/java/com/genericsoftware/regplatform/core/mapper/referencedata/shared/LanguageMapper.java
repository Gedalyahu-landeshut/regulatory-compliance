package com.genericsoftware.regplatform.core.mapper.referencedata.shared;

import com.genericsoftware.regplatform.core.domain.referencedata.shared.Language;
import com.genericsoftware.regplatform.core.dto.referencedata.shared.LanguageResponse;

import java.util.List;

/**
 * Mapper for Language entities and DTOs.
 *
 * <p>
 * Provides static utility methods to convert between Language domain entities and their corresponding DTOs.
 * </p>
 *
 * @since 1.0
 */
public final class LanguageMapper {

    private LanguageMapper() {
        // Prevent instantiation
    }

    /**
     * Converts a Language entity to a LanguageResponse.
     *
     * @param entity the entity to convert
     * @return the response DTO
     */
    public static LanguageResponse toResponse(Language entity) {
        if (entity == null) {
            return null;
        }

        return new LanguageResponse(entity.getCode(), entity.getName(), entity.getNativeName(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Converts a list of Language entities to a list of LanguageResponse DTOs.
     *
     * @param entities the entities to convert
     * @return the response DTOs
     */
    public static List<LanguageResponse> toResponseList(List<Language> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(LanguageMapper::toResponse).toList();
    }
}
