package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.Lab;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateLabRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.LabResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateLabRequest;

import java.util.List;

/**
 * Static utility mapper for Lab entity.
 *
 * @since 1.0
 */
public final class LabMapper {

    private LabMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static Lab toEntity(CreateLabRequest request) {
        return Lab.builder().name(request.name()).build();
    }

    public static LabResponse toResponse(Lab entity) {
        return new LabResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<LabResponse> toResponseList(List<Lab> entities) {
        return entities.stream().map(LabMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateLabRequest request, Lab entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
