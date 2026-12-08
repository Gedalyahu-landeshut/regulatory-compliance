package com.genericsoftware.regplatform.core.mapper.referencedata.formulation;

import com.genericsoftware.regplatform.core.domain.referencedata.formulation.MilestoneStatus;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.CreateMilestoneStatusRequest;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.MilestoneStatusResponse;
import com.genericsoftware.regplatform.core.dto.referencedata.formulation.UpdateMilestoneStatusRequest;

import java.util.List;

/**
 * Static utility mapper for MilestoneStatus entity.
 *
 * @since 1.0
 */
public final class MilestoneStatusMapper {

    private MilestoneStatusMapper() {
        throw new AssertionError("Cannot instantiate utility class");
    }

    public static MilestoneStatus toEntity(CreateMilestoneStatusRequest request) {
        return MilestoneStatus.builder().name(request.name()).build();
    }

    public static MilestoneStatusResponse toResponse(MilestoneStatus entity) {
        return new MilestoneStatusResponse(entity.getId(), entity.getName(), entity.getActive(),
                entity.getCreatedDate(), entity.getModifiedDate(), entity.getCreatedBy(), entity.getModifiedBy());
    }

    public static List<MilestoneStatusResponse> toResponseList(List<MilestoneStatus> entities) {
        return entities.stream().map(MilestoneStatusMapper::toResponse).toList();
    }

    public static void updateEntity(UpdateMilestoneStatusRequest request, MilestoneStatus entity) {
        request.name().ifPresent(entity::setName);
        request.active().ifPresent(entity::setActive);
    }
}
