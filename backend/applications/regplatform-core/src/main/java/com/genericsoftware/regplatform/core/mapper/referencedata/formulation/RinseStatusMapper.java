package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.RinseStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateRinseStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.RinseStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateRinseStatusRequest;

import java.util.List;

/**
 * Static utility mapper for RinseStatus entity.
 *
 * @since 1.0
 */
public final class RinseStatusMapper {

    private RinseStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static RinseStatus toEntity(CreateRinseStatusRequest request) {
        return RinseStatus.builder().name(request.name()).build();
    }

    public static RinseStatusResponse toResponse(RinseStatus entity) {
        return new RinseStatusResponse(entity.getId(), entity.getName(), entity.getActive(), entity.getCreatedDate(),
                entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<RinseStatusResponse> toResponseList(List<RinseStatus> entities) {
        return entities.stream().map(RinseStatusMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateRinseStatusRequest request, RinseStatus entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
