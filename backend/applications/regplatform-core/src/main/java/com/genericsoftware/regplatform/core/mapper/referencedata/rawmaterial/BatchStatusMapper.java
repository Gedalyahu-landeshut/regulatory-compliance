package com.genericsoftware.regplatform.core.mapper.referencedata.rawmaterial;

import com.genericsoftware.regplatform.core.domain.referencedata.rawmaterial.BatchStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.BatchStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.CreateBatchStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.rawmaterial.UpdateBatchStatusRequest;

import java.util.List;

/**
 * Static utility mapper for the BatchStatus reference data entity (MP-647).
 *
 * @since 1.0
 */
public final class BatchStatusMapper {

    private BatchStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    /**
     * Maps a create request to a new entity. {@code standard} and {@code system} are always {@code false}: every status
     * created through the admin endpoint is a custom status.
     *
     * @param request the create request
     * @return a new, unsaved BatchStatus entity
     */
    public static BatchStatus toEntity(CreateBatchStatusRequest request) {
        return BatchStatus.builder().code(request.code()).label(request.label()).color(request.color()).standard(false)
                .system(false).build();
    }

    public static BatchStatusResponse toResponse(BatchStatus entity) {
        return new BatchStatusResponse(entity.getId(), entity.getCode(), entity.getLabel(), entity.getColor(),
                entity.getStandard(), entity.getSystem(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<BatchStatusResponse> toResponseList(List<BatchStatus> entities) {
        return entities.stream().map(BatchStatusMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateBatchStatusRequest request, BatchStatus entity) {
        request.code().ifPresent(entity::setCode);
        request.label().ifPresent(entity::setLabel);
        request.color().ifPresent(entity::setColor);
        request.active().ifPresent(entity::setActive);
    }
}
