package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchAnalysisType;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchAnalysisTypeResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchAnalysisTypeRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchAnalysisTypeRequest;

import java.util.List;

/**
 * Static utility mapper for the {@link BatchAnalysisType} reference data entity (MP-689).
 *
 * @since 4.5
 */
public final class BatchAnalysisTypeMapper {

    private BatchAnalysisTypeMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a create request to a new entity. {@code active} is left to the entity's own default of {@code true}.
     *
     * @param request the create request
     * @return a new, unsaved BatchAnalysisType entity
     */
    public static BatchAnalysisType toEntity(CreateBatchAnalysisTypeRequest request) {
        return BatchAnalysisType.builder().code(request.code()).label(request.label()).build();
    }

    /**
     * Maps an entity to its response DTO.
     *
     * @param entity the entity
     * @return the response DTO
     */
    public static BatchAnalysisTypeResponse toResponse(BatchAnalysisType entity) {
        return new BatchAnalysisTypeResponse(entity.getId(), entity.getCode(), entity.getLabel(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    /**
     * Maps a list of entities to their response DTOs.
     *
     * @param entities the entities
     * @return the response DTOs
     */
    public static List<BatchAnalysisTypeResponse> toResponseList(List<BatchAnalysisType> entities) {
        return entities.stream().map(BatchAnalysisTypeMapper::toResponse).toList();
    }

    /**
     * Applies a partial update to an existing entity.
     *
     * @param request the update request
     * @param entity the entity to mutate
     */
    public static void updateEntity(UpdateBatchAnalysisTypeRequest request, BatchAnalysisType entity) {
        request.code().ifPresent(entity::setCode);
        request.label().ifPresent(entity::setLabel);
        request.active().ifPresent(entity::setActive);
    }
}
